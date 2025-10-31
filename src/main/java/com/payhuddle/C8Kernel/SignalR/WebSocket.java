/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 * Author: Rekha Nagarajan
 *
 * ENHANCED VERSION - Logging System Integration
 * Last Modified: October 28, 2025
 * Changes: Reviewed for logging integration (logData method is pass-through to server)
 *          WebSocket streaming infrastructure already in place
 */
package com.payhuddle.C8Kernel.SignalR;

import com.payhuddle.Interface.CallBack;

import java.util.Map;

/**
 * WebSocket implementation of the CallBack interface for handling
 * communication between the C8 Kernel and payment terminals via SignalR.
 * Manages server connections and command transmission.
 * <p>
 * This class serves as an adapter between the kernel's callback interface
 * and the actual WebSocket server implementation.
 */
public class WebSocket implements CallBack {

    /**
     * The SignalR server connection instance
     */
    private static ServerConnection serverConnection;

    /**
     * The registered terminal ID for this connection
     */
    private final String registerID;

    /**
     * Constructs a new WebSocket callback handler for a specific terminal
     *
     * @param registeredID The unique terminal identifier
     */
    public WebSocket(String registeredID) {
        this.registerID = registeredID;
    }

    /**
     * Sends an APDU command to the connected terminal.
     *
     * @param cmdData The command data to be sent as byte array
     * @throws IllegalStateException if server connection is not established
     */
    @Override
    public void apduCmd(byte[] cmdData) {
        verifyServerConnection();
        serverConnection.sendCommand(registerID, cmdData);
    }

    /**
     * Executes a cryptographic operation through the server connection.
     *
     * @param stringName Name of the cryptographic operation to perform
     * @param requestMap Parameters for the cryptographic operation as key-value pairs
     * @throws IllegalStateException if server connection is not established
     */
    @Override
    public void cryptoRequest(String stringName, Map<String, byte[]> requestMap) {
        verifyServerConnection();
        serverConnection.crypto(registerID, stringName, requestMap);
    }

    /**
     * Initiates PIN entry on the terminal.
     *
     * @param stringName Name/type of the PIN entry operation
     * @param requestMap Configuration parameters for PIN entry
     * @throws IllegalStateException if server connection is not established
     */
    @Override
    public void pinEntry(String stringName, Map<String, byte[]> requestMap) {
        verifyServerConnection();
        serverConnection.pinEntry(registerID, stringName, requestMap);
    }

    /**
     * Sends signal data to the connected terminal.
     *
     * @param data The signal data to be sent as byte array
     * @throws IllegalStateException if server connection is not established
     */
    @Override
    public void sendSignalData(byte[] data) {
        verifyServerConnection();
        serverConnection.sendSignalData(registerID, data);
    }

    /**
     * Logs data through the server connection for debugging purposes.
     *
     * @param data The data to be logged
     * @throws IllegalStateException if server connection is not established
     */
    @Override
    public void logData(String data) {
        verifyServerConnection();
        serverConnection.logData(registerID, data);
    }

    /**
     * Initializes and starts the SignalR server.
     *
     * @param port The port number to start the server on
     * @throws RuntimeException if server fails to start or is interrupted
     */
    public void startServer(int port) {
        System.out.println("Initializing WebSocket server on port " + port + "...");
        try {
            this.serverConnection = ServerConnection.getInstance(port);
            // Allow time for server initialization
            Thread.sleep(5000);
            System.out.println("WebSocket server started successfully");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Server startup interrupted", e);
        }
    }

    /**
     * Stops the SignalR server with a grace period for cleanup.
     * Performs graceful shutdown with a 1-second timeout.
     * Logs any interruption during shutdown.
     */
    public void stopServer() {
        try {
            if (serverConnection != null) {
                System.out.println("Initiating server shutdown...");
                serverConnection.stop(1000); // 1 second grace period
                System.out.println("Server shutdown completed");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Server shutdown interrupted: " + e.getMessage());
        }
    }

    /**
     * Retrieves command response from the terminal.
     *
     * @return byte array containing the response data
     * @throws IllegalStateException if server connection is not established
     */
    public byte[] getResponse() {
        verifyServerConnection();
        return serverConnection.getCmdResponse(registerID);
    }

    /**
     * Retrieves cryptographic operation result.
     *
     * @return Object containing the cryptographic result
     * @throws IllegalStateException if server connection is not established
     */
    public Object getCryptoRequest() {
        verifyServerConnection();
        return serverConnection.getCryptoResponse(registerID);
    }

    /**
     * Retrieves PIN entry result from terminal.
     *
     * @return Object containing the PIN entry result
     * @throws IllegalStateException if server connection is not established
     */
    @Override
    public Object getpinEntry() {
        verifyServerConnection();
        return serverConnection.getPinEntry(registerID);
    }

    /**
     * Verifies the server connection is established and valid.
     *
     * @throws IllegalStateException if server is not connected
     */
    private void verifyServerConnection() {
        if (serverConnection == null) {
            throw new IllegalStateException("Server connection not established");
        }
    }
}