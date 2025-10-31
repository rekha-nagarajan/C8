/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 * Author :Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.SignalR;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payhuddle.DPASConnectCTL.Constants.StatusConstants;
import com.payhuddle.DPASConnectCTL.Utils.CommonUtils;
import com.payhuddle.KernelManager.KernelManager;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * WebSocket server implementation for handling terminal connections and message exchange.
 * Implements singleton pattern for proper resource management and thread safety.
 */
public class ServerConnection extends WebSocketServer {

    // Default timeout for response waiting (20 seconds)
    private static final int DEFAULT_TIMEOUT = 20000;

    // Lock object for synchronization
    private static final Object LOCK = new Object();

    // Timeout for connection closure (1 second)
    private static final int CONNECTION_CLOSE_TIMEOUT = 100;

    // Map to store response queues for each client
    private static final ConcurrentHashMap<String, BlockingQueue<byte[]>> responseQueues = new ConcurrentHashMap<>();

    // Singleton instance
    private static ServerConnection instance;

    // Map to store active client connections
    private final Map<String, WebSocket> clients = new ConcurrentHashMap<>();

    // Scheduler for timed operations
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    /**
     * Private constructor for singleton pattern
     *
     * @param port The port number to bind the server to
     */
    private ServerConnection(int port) {
        super(new InetSocketAddress(port));
    }

    /**
     * Gets the singleton instance of the ServerConnection
     *
     * @param port The port number to use for the server
     * @return The ServerConnection instance
     */
    public static ServerConnection getInstance(int port) {
        if (instance == null) {
            synchronized (ServerConnection.class) {
                if (instance == null) {
                    System.out.println("Get Instance....");
                    instance = new ServerConnection(port);
                }
            }
        }
        return instance;
    }

    /**
     * Checks if a terminal ID is registered with the system
     *
     * @param clientID The terminal ID to check
     * @return true if the ID is registered, false otherwise
     */
    public boolean isMatchTerminalRegisteredID(String clientID) {
        List<String> registeredIDList = KernelManager.registeredID;
        for (String id : registeredIDList) {
            if (id.equals(clientID)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Called when a new WebSocket connection is established
     *
     * @param conn      The WebSocket connection
     * @param handshake The handshake data from the client
     */
    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("New client trying to connect: " + conn.getRemoteSocketAddress());

        // Get client ID from handshake headers
        String clientId = handshake.getFieldValue("Unique-ID");
        boolean result = isMatchTerminalRegisteredID(clientId);

        // Reject if no ID provided
        if (clientId.isEmpty()) {
            System.out.println("Connection rejected: No Unique-ID provided.");
            conn.close(1008, "Unique-ID required");
            return;
        }

        // Reject if ID is not authorized
        if (!result) {
            System.out.println("Connection rejected: Unauthorized Unique-ID: " + clientId);
            conn.close(1008, "Invalid Registered ID");
            return;
        }

        synchronized (LOCK) {
            // Check if a connection already exists for this registerID
            WebSocket existingConn = clients.get(clientId);
            if (existingConn != null && existingConn.isOpen()) {
                System.out.println("Closing existing connection for registerID: " + clientId + " to allow reconnection");
                existingConn.close(1000, "New connection established with same registerID");
                // Clean up the old connection immediately
                clients.remove(clientId);
                responseQueues.remove(clientId);
            }

            // Store the new connection and create response queue
            clients.put(clientId, conn);
            responseQueues.put(clientId, new LinkedBlockingQueue<>());

            System.out.println("Client successfully connected with ID: " + clientId);
        }
    }

    /**
     * Called when a WebSocket connection is closed
     *
     * @param conn   The WebSocket connection
     * @param code   The status code
     * @param reason The reason for closure
     * @param remote Whether the closure was initiated by the remote host
     */
    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        synchronized (LOCK) {
            // Find the client ID associated with this connection
            String clientId = clients.entrySet().stream().filter(entry -> entry.getValue() == conn).map(Map.Entry::getKey).findFirst().orElse(null);

            if (clientId != null) {
                // Clean up resources
                clients.remove(clientId);
                responseQueues.remove(clientId);
                System.out.println("Client disconnected: " + clientId + " (Code: " + code + ", Reason: " + reason + ")");
            }
        }
    }

    /**
     * Called when a message is received from a client
     *
     * @param conn    The WebSocket connection
     * @param message The received message
     */
    @Override
    public void onMessage(WebSocket conn, String message) {
        try {
            // Find the client ID associated with this connection
            String clientId = clients.entrySet().stream().filter(entry -> entry.getValue() == conn).map(Map.Entry::getKey).findFirst().orElse(null);

            //   System.out.println("Received: " + message);

            // Parse the JSON message
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonResponse = objectMapper.readTree(message);
            JsonNode data = jsonResponse.get("data");

            // Handle the response data
            handleResponse(clientId, data);
        } catch (Exception e) {
            System.out.println("Error processing message: " + message + " - " + e.getMessage());
        }
    }

    /**
     * Sends a command to the specified client
     *
     * @param clientId The client ID to send to
     * @param cmdData  The command data to send
     */
    public void sendCommand(String clientId, byte[] cmdData) {
        sendJsonRequest(clientId, "CMD", Map.of("cmd", CommonUtil.bytesToHex(cmdData)));
    }

    /**
     * Sends a cryptographic operation request to the client
     *
     * @param clientID   The client ID to send to
     * @param algorithm  The cryptographic algorithm to use
     * @param requestMap The request data
     */
    public void crypto(String clientID, String algorithm, Map<String, byte[]> requestMap) {
        Map<String, String> requestData = new HashMap<>();
        // Convert byte arrays to hex strings
        for (Map.Entry<String, byte[]> entry : requestMap.entrySet()) {
            requestData.put(entry.getKey(), CommonUtil.bytesToHex(entry.getValue()));
        }

        sendJsonRequest(clientID, algorithm, requestData);
    }

    /**
     * Sends a JSON request to a client
     *
     * @param clientID  The client ID to send to
     * @param operation The operation to perform
     * @param data      The data to send
     */
    private void sendJsonRequest(String clientID, String operation, Object data) {
        WebSocket client = clients.get(clientID);
        if (client != null && client.isOpen()) {
            try {
                // Create JSON request
                Map<String, Object> jsonRequest = new HashMap<>();
                jsonRequest.put("operation", operation);
                jsonRequest.put("data", data);

                // Convert to JSON string and send
                String jsonString = new ObjectMapper().writeValueAsString(jsonRequest);
                client.send(jsonString);
                System.out.println("Sent request: " + jsonString);
            } catch (Exception e) {
                System.out.println("Error sending request to " + clientID + ": " + e);
            }
        } else {
            System.out.println("Client not connected: " + clientID);
        }
    }

    /**
     * Gets a command response from the specified client
     *
     * @param clientID The client ID to get response from
     * @return The response data
     */
    public byte[] getCmdResponse(String clientID) {
        return retrieveResponse(clientID);
    }

    /**
     * Gets a cryptographic operation response from the specified client
     *
     * @param clientID The client ID to get response from
     * @return The response data
     */
    public byte[] getCryptoResponse(String clientID) {
        return retrieveResponse(clientID);
    }

    /**
     * Gets a PIN entry response from the specified client
     *
     * @param clientID The client ID to get response from
     * @return The response data
     */
    public Object getPinEntry(String clientID) {
        return retrieveResponse(clientID);
    }

    /**
     * Retrieves a response from the specified client's queue
     *
     * @param clientID The client ID to get response from
     * @return The response data or failure indicator if timeout occurs
     */
    private byte[] retrieveResponse(String clientID) {
        try {
            System.out.println("retrieve Response : " + clientID);

            // Get the response queue for this client
            BlockingQueue<byte[]> responseQueue = responseQueues.get(clientID);

            if (responseQueue == null) {
                return new byte[]{0x01}; // Failure response
            }

            // Wait for response with timeout
            byte[] response = responseQueue.poll(DEFAULT_TIMEOUT, TimeUnit.MILLISECONDS);
            System.out.println("retrieve Response : " + CommonUtil.bytesToHex(response));

            if (response != null) {
                return response;
            } else {
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return new byte[]{0x01}; // Failure response
    }

    /**
     * Sends signal data to the specified client and schedules connection closure
     *
     * @param clientID The client ID to send to
     * @param data     The data to send
     */
    public void sendSignalData(String clientID, byte[] data) {
        try {
            // Prepare and send the signal data
            Map<String, Object> requestMap = new HashMap<>();
            requestMap.put("outSignal", CommonUtils.bytesToHex(data));
            sendJsonRequest(clientID, "OUT", requestMap);
            if (data[0] != StatusConstants.ONLINE_REQUIRED) {
                System.out.println("Signal is 0A, keeping connection open for: " + clientID);
                // Capture the current connection reference to avoid closing a new connection
                final WebSocket currentConnection = clients.get(clientID);

                // Schedule connection closure after a delay
                scheduler.schedule(() -> {
                    synchronized (LOCK) {
                        WebSocket client = clients.get(clientID);

                        // Only close if it's the SAME connection object that sent the signal
                        if (client != null && client.isOpen() && client == currentConnection) {
                            client.close(1000, "Transaction completed");
                            clients.remove(clientID);
                            System.out.println("Connection closed for terminal: " + clientID);
                        } else if (client != currentConnection) {
                            System.out.println("Skipping scheduled closure for " + clientID + " - new connection detected");
                        }
                    }
                }, CONNECTION_CLOSE_TIMEOUT, TimeUnit.MILLISECONDS);
            }
            else if (data.length>=5 && data[4] ==(byte) 0x30) {
                System.out.println("Signal is 30, keeping connection open for: " + clientID);
            }else{
                System.out.println("keeping connection open for: " + clientID);

            }
        } catch (Exception e) {
            System.out.println("Error in sendSignalData" + e);
            throw new RuntimeException("Failed to send signal data: " + e.getMessage(), e);
        }
    }

    /**
     * Called when a WebSocket error occurs
     *
     * @param conn The WebSocket connection
     * @param ex   The exception that occurred
     */
    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.out.println("WebSocket error" + ex);
    }

    /**
     * Called when the server starts successfully
     */
    @Override
    public void onStart() {
        System.out.println("web Socket started..");
    }

    /**
     * Shuts down the server and cleans up resources
     */
    public void shutdown() {
        synchronized (LOCK) {
            // Close all client connections
            clients.values().forEach(client -> client.close(1001, "Server shutting down"));
            clients.clear();
            responseQueues.clear();
        }
        // Shutdown the scheduler
        scheduler.shutdown();
        System.out.println("Server shutdown completed");
    }

    /**
     * Sends a PIN entry request to the specified client
     *
     * @param clientID   The client ID to send to
     * @param stringName The name of the PIN entry operation
     * @param requestMap The request data
     */
    public void pinEntry(String clientID, String stringName, Map<String, byte[]> requestMap) {
        sendJsonRequest(clientID, stringName, requestMap);
    }

    /**
     * Sends log data to the specified client
     *
     * @param clientID The client ID to send to
     * @param data     The log data to send
     */
    public void logData(String clientID, String data) {
        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("log", data);
        sendJsonRequest(clientID, "LOG", requestMap);
    }

    /**
     * Handles response messages from clients
     *
     * @param clientId The client ID that sent the response
     * @param data     The response data
     */
    private void handleResponse(String clientId, JsonNode data) {
        if ("success".equals(data.get("status").asText())) {
            // Convert hex response to bytes
            String responseHex = data.get("response").asText();
            byte[] responseBytes = CommonUtil.hexToByteArray(responseHex);

            // Add response to the client's queue
            BlockingQueue<byte[]> queue = responseQueues.get(clientId);
            if (queue != null) {
                queue.offer(responseBytes);
            } else {
                System.out.println("No response queue found for " + clientId);
            }
        }
    }
}