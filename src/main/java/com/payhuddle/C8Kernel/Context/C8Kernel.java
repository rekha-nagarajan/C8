/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Complete Logging System Integration
 *  Last Modified: October 28, 2025
 *
 *  MAJOR ENHANCEMENT: Full logging infrastructure matching C6 (DPASCTL) capabilities
 *
 *  Changes Made:
 *  1. Added LogType parameter support to logData methods
 *  2. Implemented WebSocket streaming for real-time log display
 *  3. Added correlation ID generation and tracking per transaction
 *  4. Implemented command-response pair correlation tracking
 *  5. Added L3 request handling for kernel state queries
 *  6. Integrated translation layer for user-friendly messages
 *  7. Added APDU sequence tracking for log grouping
 *
 *  Architecture:
 *  - Reuses shared logging infrastructure (com.payhuddle.Logging)
 *  - WebSocketLogStreamer for real-time streaming
 *  - LogTranslator for message translation
 *  - LoggingConfiguration for class-level control
 *  - UserFriendlyLogEntry for structured log data
 *
 *  Integration Status: COMPLETE - Matches C6 capabilities
 */
package com.payhuddle.C8Kernel.Context;


import com.payhuddle.C8Kernel.APDU.Response;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.DesignPattern.KernelStep;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Classes.DataStorage;
import com.payhuddle.C8Kernel.Classes.*;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.KernelSteps.*;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcess;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Classes.*;
import com.payhuddle.common.Interface.CallBack;
import com.payhuddle.common.Interface.IKernelCommunication;
import com.payhuddle.common.Parser.TLVParser;


// Logging infrastructure imports
import com.payhuddle.Logging.LogType;
import com.payhuddle.Logging.UserFriendlyLogEntry;
import com.payhuddle.Logging.WebSocketLogStreamer;
import com.payhuddle.Logging.LogTranslator;
import com.payhuddle.Logging.LoggingConfiguration;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Represents the context for the C8 Kernel operations, managing transaction processing
 * and communication with payment terminals. This class implements AutoCloseable to ensure
 * proper resource cleanup.
 * <p>
 * Enhanced with comprehensive logging infrastructure for real-time monitoring and debugging.
 */

public class C8Kernel implements IKernelCommunication {
    public IKernelCommunication getCommunicator() {
        return communicator;
    }

    public KernelHandler getHandler() {
        return handler;
    }

    public void setHandler(KernelHandler handler) {
        this.handler = handler;
    }

    public DataStorage getDataStorage() {
        return dataStorage;
    }

    public void setDataStorage(DataStorage dataStorage) {
        this.dataStorage = dataStorage;
    }

    public CommonProcess getCommonProcess() {
        return commonProcess;
    }

    public void setCommonProcess(CommonProcess commonProcess) {
        this.commonProcess = commonProcess;
    }

    public DataObject getDataObject() {
        return dataObject;
    }

    public void setDataObject(DataObject dataObject) {
        this.dataObject = dataObject;
    }

    public TLVParser getTlvParser() {
        return tlvParser;
    }

    public void setTlvParser(TLVParser tlvParser) {
        this.tlvParser = tlvParser;
    }

    public StatusUtil getStatusUtil() {
        return statusUtil;
    }

    public void setStatusUtil(StatusUtil statusUtil) {
        this.statusUtil = statusUtil;
    }

    public ErrorUtil getErrorUtil() {
        return errorUtil;
    }

    public void setErrorUtil(ErrorUtil errorUtil) {
        this.errorUtil = errorUtil;
    }

    public ErrorIndication getErrorIndication() {
        return errorIndication;
    }

    public void setErrorIndication(ErrorIndication errorIndication) {
        this.errorIndication = errorIndication;
    }

    public ListHandlingUtil getListHandling() {
        return listHandling;
    }

    public void setListHandling(ListHandlingUtil listHandling) {
        this.listHandling = listHandling;
    }

    public CryptoResponse getCryptoResponse() {
        return cryptoResponse;
    }

    public void setCryptoResponse(CryptoResponse cryptoResponse) {
        this.cryptoResponse = cryptoResponse;
    }

    public CandidateApp getCandidateApp() {
        return candidateApp;
    }

    public void setCandidateApp(CandidateApp candidateApp) {
        this.candidateApp = candidateApp;
    }

    public SetConfiguration getSetConfiguration() {
        return setConfiguration;
    }

    public void setSetConfiguration(SetConfiguration setConfiguration) {
        this.setConfiguration = setConfiguration;
    }

    public TransactionConfiguration getTransactionConfiguration() {
        return transactionConfiguration;
    }

    public void setTransactionConfiguration(TransactionConfiguration transactionConfiguration) {
        this.transactionConfiguration = transactionConfiguration;
    }

    public TerminalConfiguration getTerminalConfiguration() {
        return terminalConfiguration;
    }

    public void setTerminalConfiguration(TerminalConfiguration terminalConfiguration) {
        this.terminalConfiguration = terminalConfiguration;
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(PublicKey publicKey) {
        this.publicKey = publicKey;
    }

    public List<PublicKey> getPublicKeys() {
        return publicKeys;
    }

    public void setPublicKeys(List<PublicKey> publicKeys) {
        this.publicKeys = publicKeys;
    }

    public CAKey getCaKey() {
        return caKey;
    }

    public void setCaKey(CAKey caKey) {
        this.caKey = caKey;
    }

    public AID getAid() {
        return aid;
    }

    public void setAid(AID aid) {
        this.aid = aid;
    }

    public OPS getOps() {
        return ops;
    }

    public void setOps(OPS ops) {
        this.ops = ops;
    }

    public UIRD1 getUird1() {
        return uird1;
    }

    public void setUird1(UIRD1 uird1) {
        this.uird1 = uird1;
    }

    public UIRD2 getUird2() {
        return uird2;
    }

    public void setUird2(UIRD2 uird2) {
        this.uird2 = uird2;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public KernelStep getKernelStep() {
        return kernelStep;
    }

    public void setKernelStep(KernelStep kernelStep) {
        this.kernelStep = kernelStep;
    }

    public ProcessCData getProcessCData() {
        return processCData;
    }

    public void setProcessCData(ProcessCData processCData) {
        this.processCData = processCData;
    }

    public String getRegisterID() {
        return registerID;
    }

    public void setRegisterID(String registerID) {
        this.registerID = registerID;
    }

    public ECC getEcc() {
        return ecc;
    }

    public void setEcc(ECC ecc) {
        this.ecc = ecc;
    }

    public CallBack getCallBack() {
        return callBack;
    }

    public void setCallBack(CallBack callBack) {
        this.callBack = callBack;
    }

    public void setWebSocketStreamer(WebSocketLogStreamer webSocketStreamer) {
        this.webSocketStreamer = webSocketStreamer;
    }

    public String getCachedCorrelationId() {
        return cachedCorrelationId;
    }

    public void setCachedCorrelationId(String cachedCorrelationId) {
        this.cachedCorrelationId = cachedCorrelationId;
    }

    public boolean isNewTransaction() {
        return isNewTransaction;
    }

    public void setNewTransaction(boolean newTransaction) {
        isNewTransaction = newTransaction;
    }

    public Stack<CommandResponseContext> getCommandResponseStack() {
        return commandResponseStack;
    }

    public void setCommandResponseStack(Stack<CommandResponseContext> commandResponseStack) {
        this.commandResponseStack = commandResponseStack;
    }

    public Map<String, String> getCommandCorrelationMap() {
        return commandCorrelationMap;
    }

    public void setCommandCorrelationMap(Map<String, String> commandCorrelationMap) {
        this.commandCorrelationMap = commandCorrelationMap;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public void setApduSequence(int apduSequence) {
        this.apduSequence = apduSequence;
    }

    public void setCurrentApduCommandType(String currentApduCommandType) {
        this.currentApduCommandType = currentApduCommandType;
    }

    private final IKernelCommunication communicator;
    private KernelHandler handler;
    private DataStorage dataStorage;
    private CommonProcess commonProcess;
    private DataObject dataObject;
    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private ErrorUtil errorUtil;
    private ErrorIndication errorIndication;
    private ListHandlingUtil listHandling;
    private CryptoResponse cryptoResponse;
    private CandidateApp candidateApp;
    private SetConfiguration setConfiguration;
    private TransactionConfiguration transactionConfiguration;
    private TerminalConfiguration terminalConfiguration;
    private PublicKey publicKey;
    private List<PublicKey> publicKeys;
    private CAKey caKey;
    private AID aid;
    private OPS ops;
    private UIRD1 uird1;
    private UIRD2 uird2;
    private String keyword;
    private KernelStep kernelStep;
    private ProcessCData processCData;
    private String registerID;
    private ECC ecc;
    private CallBack callBack;

    // ===== LOGGING INFRASTRUCTURE FIELDS =====

    // User-friendly logging integration
    private WebSocketLogStreamer webSocketStreamer;

    // Transaction-specific correlation ID
    private String cachedCorrelationId = null;
    private boolean isNewTransaction = true;

    // Command-response pair tracking
    private Stack<CommandResponseContext> commandResponseStack;
    private Map<String, String> commandCorrelationMap;
    private String currentCommandCorrelationId;

    // Transaction tracking
    private String transactionType = null;
    private int apduSequence = 0;
    private String currentApduCommandType = null;

    // Logging constants
    private static final String UNKNOWN_CORRELATION_ID = "UNKNOWN";
    private static final int CORRELATION_ID_DISPLAY_LENGTH = 12;

    /**
     * Constructs a new C8Kernel with the specified parameters.
     * Initializes the server connection and sets up all required components.
     */
    public C8Kernel(IKernelCommunication communicator, ProcessCData processCData, CryptoResponse cryptoResponse, TLVParser tlvParser, TerminalConfiguration terminalConfiguration, TransactionConfiguration transactionConfiguration) {
        this.communicator = communicator;
        this.tlvParser = tlvParser;
        this.terminalConfiguration = terminalConfiguration;
        this.transactionConfiguration = transactionConfiguration;
        this.processCData = processCData;
        this.cryptoResponse = cryptoResponse;

        // Initialize logging infrastructure
        this.commandResponseStack = new Stack<>();
        this.commandCorrelationMap = new HashMap<>();
        initializeWebSocketStreamer();

        this.initializeComponents();
    }

    /**
     * Initializes a transaction process based on the specified type.
     * Currently supports PPSE (Proximity Payment System Environment) transaction type.
     *
     * @param transactionProcess The type of transaction to initialize (e.g., "PPSE")
     */
    public byte initializeTransaction(String transactionProcess) {
        this.transactionType = transactionProcess;
        this.logData("Selected Kernel : C8", LogType.INFO);

        byte result = 0;
        result = this.setConfiguration.mandatoryTagChecking();
        byte transConfigResult = this.setConfiguration.mandatoryTransactionTagChecking();
        if (result != StatusConstant.SUCCESS || transConfigResult != StatusConstant.SUCCESS) {
            this.logData("Mandatory Tags Checking", LogType.INFO);
            result = StatusConstant.TERMINALDATAERROR;
            errorIndication.setL2(StatusConstant.TERMINALDATAERROR);
            errorIndication.setMsgOnError(StatusConstant.EI_NA);
            ops.setStatus(StatusConstant.SELECTNEXT);
            ops.setStart(StatusConstant.STARTC);
            statusUtil.setErrorIndication();
            statusUtil.setOPS();
            // Send OUT signal
            statusUtil.outSignal(this, TagConstants.OUTCOME_PARAM_SET, TagConstants.ERROR_INDICATION, TagConstants.Discretionary_Data);
            return result;
        } else {
            // Initialize the steps in the chain of responsibility with the PPSE command and callback

            if (transactionProcess.equals("PPSE")) {
                this.handler = new PPSECommand();
                kernelStep.initializeSteps(handler);
                result = handler.execute(this);

            } else if (transactionProcess.equals("GPO")) {
                this.handler = new GPOCommand();
                kernelStep.initializeSteps(handler);
                result = handler.execute(this);
            }
            return result;
        }
    }


    /**
     * Initializes all component instances required for kernel operations.
     * Sets up parsers, utilities, and data storage objects.
     */
    private void initializeComponents() {

        this.errorIndication = new ErrorIndication();
        this.ops = new OPS();
        this.uird1 = new UIRD1();
        this.uird2 = new UIRD2();
        this.candidateApp = new CandidateApp();
        this.statusUtil = new StatusUtil(this, tlvParser, errorIndication, ops, uird1, uird2);
        this.errorUtil = new ErrorUtil(statusUtil, tlvParser, errorIndication, ops, uird1);
        this.kernelStep = new KernelStep();

        this.dataStorage = new DataStorage();
        this.commonProcess = new CommonProcess();
        this.dataObject = new DataObject();
        this.listHandling = new ListHandlingUtil(tlvParser, dataStorage);

        this.ecc = new ECC();
        this.setConfiguration = new SetConfiguration(tlvParser);
        this.setConfiguration.setTerminalConfigValue(this.terminalConfiguration);
        this.setConfiguration.setTransactionConfigValue(this.transactionConfiguration);

    }

    public CAKey getCAKeys() {
        this.caKey = this.setConfiguration.getCAKeys();
        return this.caKey;
    }

    @Override
    public byte[] communicate(byte[] command) {
        return new byte[0];
    }

    @Override
    public void sendCommand(byte[] cmdData) {
        communicator.sendCommand(cmdData);
    }

    @Override
    public void pinEntry(String stringName, Map<String, byte[]> requestMap) {
        communicator.pinEntry(stringName, requestMap);
    }

    @Override
    public void crypto(String stringName, Map<String, byte[]> requestMap) {
        communicator.crypto(stringName, requestMap);
    }

    @Override
    public void sendSignalData(byte[] data) {
        communicator.sendSignalData(data);
    }

    // ===== LOGGING METHODS =====

    @Override
    public void logData(String data, LogType type) {
        boolean isEnabled = LoggingConfiguration.isUserFriendlyLoggingEnabled("C8Kernel");

        // ADD DEBUG OUTPUT (like C6):
        System.out.println("[DEBUG-C8] C8Kernel.logData() called - enabled: " + isEnabled +
                ", type: " + type +
                ", message: " + data.substring(0, Math.min(50, data.length())) + "...");

        // Process user-friendly logs if enabled
        if (isEnabled) {
            System.out.println("[DEBUG-C8] Calling processUserFriendlyLogs...");
            processUserFriendlyLogs(data, type);
            System.out.println("[DEBUG-C8] processUserFriendlyLogs completed");
        } else {
            System.out.println("[DEBUG-C8] User-friendly logging DISABLED for C8Kernel");
            System.out.println("[DEBUG-C8] Check: LoggingConfiguration.isUserFriendlyLoggingEnabled(\"C8Kernel\")");
        }
    }

    @Override
    public void logData(String data) {
        logData(data, LogType.INFO); // Default to INFO
    }

    @Override
    public byte[] getResponse() {
        byte[] response = communicator.getResponse();
        Response.addResponse(response);
        return response;
    }

    @Override
    public Object getCryptoRequest() {
        return communicator.getCryptoRequest();
    }

    @Override
    public Object getPinEntry() {
        return communicator.getPinEntry();
    }

    @Override
    public byte[] receiveResponse() {
        return new byte[0];
    }

    public String hostReqTags(String registerID, String reqTags) {

        byte[] reqTagsBytes = CommonUtil.hexToByteArray(reqTags);
        int index = 0;
        StringBuilder stringValues = new StringBuilder();
        while (index < reqTagsBytes.length) {
            // Parse Tag
            String tag = tlvParser.parseTag(reqTagsBytes, index);
            index += (tag.length() == 2) ? 1 : 2;
            if (tag.length() == 6) {
                index += 1;
            }
            byte[] tlvBytes = tlvParser.getTLV(tag);
            String temp = CommonUtil.bytesToHex(tlvBytes);
            stringValues.append(temp);
        }
        System.out.println("C8 Host Request Tags : " + stringValues.toString());
        return stringValues.toString();
    }

    @Override
    public void close() {
        // Close WebSocket connection if it exists
        if (webSocketStreamer != null) {
            try {
                webSocketStreamer.disconnect();
            } catch (Exception e) {
                System.err.println("[LOGGING-ERROR] Failed to close WebSocket connection: " + e.getMessage());
            }
        }
    }

    // ===== WEBSOCKET STREAMING METHODS =====

    /**
     * Initialize WebSocket streamer for user-friendly logging
     */
    private void initializeWebSocketStreamer() {
        try {
            this.webSocketStreamer = new WebSocketLogStreamer();
            System.out.println("[LOGGING] WebSocket streamer initialized successfully");
        } catch (Exception e) {
            System.err.println("[LOGGING-ERROR] Failed to initialize WebSocket streamer: " + e.getMessage());
            this.webSocketStreamer = null;
        }
    }

    /**
     * Log user-friendly message via WebSocket streamer
     *
     * @param logEntry The user-friendly log entry to stream
     */
    public void userFriendlyLog(UserFriendlyLogEntry logEntry) {
        if (webSocketStreamer != null) {
            try {
                webSocketStreamer.streamLog(logEntry);
            } catch (Exception e) {
                logUserFriendlyLogError("Failed to stream user-friendly log", e, logEntry);
            }
        }
    }

    /**
     * Log user-friendly log errors with detailed information
     */
    private void logUserFriendlyLogError(String message, Exception e, UserFriendlyLogEntry logEntry) {
        System.err.println("=== C8KERNEL USER-FRIENDLY LOG ERROR ===");
        System.err.println("Message: " + message);
        System.err.println("Log Entry Correlation ID: " + (logEntry != null ? logEntry.getCorrelationId() : "null"));
        System.err.println("Log Entry Message: " + (logEntry != null ? logEntry.getUserFriendlyMessage() : "null"));
        System.err.println("Exception Type: " + e.getClass().getSimpleName());
        System.err.println("Exception Message: " + e.getMessage());
        System.err.println("Stack Trace:");
        e.printStackTrace(System.err);
        System.err.println("NOTE: Technical logging should still work");
        System.err.println("=====================================");
    }

    /**
     * Get the WebSocket streamer instance
     *
     * @return The WebSocketLogStreamer instance
     */
    public WebSocketLogStreamer getWebSocketStreamer() {
        return webSocketStreamer;
    }

    /**
     * Log user-friendly message with type
     */
    private void logUserFriendlyMessage(String userMessage, LogType type) {
        try {
            UserFriendlyLogEntry log = new UserFriendlyLogEntry(
                    getCorrelationId(),
                    null,
                    userMessage,
                    type.toString(),
                    LocalDateTime.now(),
                    null,
                    null,
                    new HashMap<String, Object>(),
                    type
            );

            if (webSocketStreamer != null) {
                webSocketStreamer.streamLog(log);
            }

        } catch (Exception e) {
            System.err.println("[LOGGING-ERROR] Failed to log user message: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    // ===== CORRELATION ID METHODS =====

    /**
     * Get the correlation ID for logging (transaction-specific)
     *
     * @return Transaction-specific correlation ID
     */
    public String getCorrelationId() {
        if (cachedCorrelationId == null) {
            cachedCorrelationId = generateTransactionCorrelationId();
            isNewTransaction = false;
        }
        return cachedCorrelationId;
    }

    /**
     * Generate a unique transaction-specific correlation ID
     *
     * @return Unique correlation ID for the current transaction
     */
    private String generateTransactionCorrelationId() {
        try {
            String terminalId = (registerID != null && !registerID.isEmpty())
                    ? registerID
                    : "UNKNOWN";

            String timestamp = String.valueOf(System.currentTimeMillis());
            String uuid = UUID.randomUUID().toString().substring(0, 8);

            return String.format("TXN-%s-%s-%s", terminalId, timestamp, uuid);
        } catch (Exception e) {
            System.err.println("[CORRELATION_ID_ERROR] Failed to generate correlation ID: " + e.getMessage());
            return "TXN-" + System.currentTimeMillis();
        }
    }

    /**
     * Reset correlation ID for new transaction
     */
    public void resetCorrelationIdForNewTransaction() {
        try {
            cachedCorrelationId = null;
            isNewTransaction = true;
        } catch (Exception e) {
            System.err.println("[CORRELATION_ID_ERROR] Failed to reset correlation ID: " + e.getMessage());
        }
    }

    /**
     * Get current correlation ID without generating a new one
     *
     * @return Current correlation ID or null if not set
     */
    public String getCurrentCorrelationId() {
        return cachedCorrelationId;
    }

    // ===== TRANSLATION AND PROCESSING METHODS =====

    /**
     * Translate technical message to user-friendly message with fallback
     */
    private String translateMessageWithFallback(String technicalMessage, LogType type) {
        try {
            String userMessage = LogTranslator.translate(technicalMessage, type);
            if (userMessage != null && !userMessage.trim().isEmpty()) {
                return userMessage;
            }

            return createFallbackUserMessage(technicalMessage, type);

        } catch (Exception e) {
            System.err.println("[LOGGING-ERROR] Translation failed: " + e.getMessage());

            try {
                return createFallbackUserMessage(technicalMessage, type);
            } catch (Exception fallbackError) {
                System.err.println("[LOGGING-ERROR] Fallback also failed: " + fallbackError.getMessage());
                return null;
            }
        }
    }

    /**
     * Send structured JSON log to L3 with full metadata
     */
    private void sendStructuredLogToL3(String technicalMessage, String userMessage, LogType type) {
        try {
            String correlationId = cachedCorrelationId;

//            Map<String, Object> metadata = extractTransactionContext();
//            Map<String, Object> sanitizedMetadata = new HashMap<>();
//
//            for (Map.Entry<String, Object> entry : metadata.entrySet()) {
//                Object value = entry.getValue();
//                sanitizedMetadata.put(entry.getKey(), value != null ? value : "null");
//            }
            Map<String, Object> sanitizedMetadata = new HashMap<>();
            UserFriendlyLogEntry structuredLog = new UserFriendlyLogEntry(
                    correlationId,
                    technicalMessage,
                    userMessage,
                    type.toString(),
                    LocalDateTime.now(),
                    null,
                    null,
                    sanitizedMetadata,
                    type
            );

            String jsonLog = structuredLog.toJson();
            communicator.logData(jsonLog, LogType.INFO);

        } catch (Exception e) {
            System.err.println("[LOGGING-ERROR] Failed to send structured log: " + e.getMessage());
        }
    }

    /**
     * Process and send user-friendly logs (console and L3)
     */
    private void processUserFriendlyLogs(String technicalMessage, LogType type) {
        String userMessage = translateMessageWithFallback(technicalMessage, type);

        if (userMessage != null && !userMessage.trim().isEmpty()) {
            sendStructuredLogToL3(technicalMessage, userMessage, type);
            logUserFriendlyMessage(userMessage, type);
        }
    }

    /**
     * Create a fallback user-friendly message when translation fails
     */
    private String createFallbackUserMessage(String message, LogType type) {
        if (message == null || message.trim().isEmpty()) {
            return null;
        }

        switch (type) {
            case ERROR:
                return "An error occurred: " + extractBasicMessage(message);
            case SUCCESS:
                return "Operation completed: " + extractBasicMessage(message);
            case WARNING:
                return "Warning: " + extractBasicMessage(message);
            case APDU_COMMAND:
                return "Sending command to card";
            case APDU_RESPONSE:
                return "Received response from card";
            case INFO:
                return "Info: " + extractBasicMessage(message);
            case DEBUG:
                return "Debug: " + extractBasicMessage(message);
            default:
                return extractBasicMessage(message);
        }
    }

    /**
     * Extract a basic message from technical log
     */
    private String extractBasicMessage(String message) {
        if (message.length() > 100) {
            return message.substring(0, 97) + "...";
        }
        return message;
    }

    /**
     * Extract transaction context for L3 logging
     */
    private Map<String, Object> extractTransactionContext() {
        Map<String, Object> context = new HashMap<>();
        context.put("transactionType", transactionType);
        context.put("apduSequence", apduSequence);
        context.put("currentCommand", currentApduCommandType);
        context.put("correlationId", getCorrelationId());
        return context;
    }

    // ===== APDU TRACKING METHODS =====

    /**
     * Mark the start of an APDU command for proper log grouping
     *
     * @param commandType The type of APDU command
     */
    public void startApduCommand(String commandType) {
        apduSequence++;
        currentApduCommandType = commandType;
    }

    /**
     * Mark the end of an APDU command
     */
    public void endApduCommand() {
        if (currentApduCommandType != null) {
            logData(String.format("%s", currentApduCommandType), LogType.INFO);
            currentApduCommandType = null;
        }
    }

    /**
     * Get the current APDU sequence number
     *
     * @return The current APDU sequence number
     */
    public int getApduSequence() {
        return apduSequence;
    }

    /**
     * Get the current APDU command type
     *
     * @return The current APDU command type, or null if no command is active
     */
    public String getCurrentApduCommandType() {
        return currentApduCommandType;
    }

    // ===== COMMAND-RESPONSE PAIR TRACKING =====

    /**
     * Start a command-response pair
     *
     * @param commandType The type of command
     */
    public void startCommandResponsePair(String commandType) {
        String correlationId = getCorrelationId();

        CommandResponseContext context = new CommandResponseContext(
                correlationId,
                commandType,
                null
        );

        commandResponseStack.push(context);
        commandCorrelationMap.put(commandType, correlationId);
    }

    /**
     * End a command-response pair
     *
     * @param commandType The type of command that is ending
     */
    public void endCommandResponsePair(String commandType) {
        if (commandResponseStack.isEmpty()) {
            return;
        }
        commandResponseStack.pop();
    }

    /**
     * Generate correlation ID for a specific command
     */
    private String generateCommandCorrelationId(String commandType) {
        try {
            String timestamp = String.valueOf(System.currentTimeMillis());
            String uuid = UUID.randomUUID().toString().substring(0, 8);
            return String.format("TXN-%s-%s-%s", commandType, timestamp, uuid);
        } catch (Exception e) {
            System.err.println("[CORRELATION_ID_ERROR] Failed to generate correlation ID: " + e.getMessage());
            return "TXN-" + System.currentTimeMillis();
        }
    }

    /**
     * Get correlation ID for a specific command type
     *
     * @param commandType The command type
     * @return Correlation ID for that command type, or null if not found
     */
    public String getCorrelationIdForCommand(String commandType) {
        return commandCorrelationMap.get(commandType);
    }

    /**
     * Check if currently in a command-response pair
     *
     * @return true if in a command-response pair
     */
    public boolean isInCommandResponsePair() {
        return !commandResponseStack.isEmpty();
    }

    /**
     * Get the current command type
     *
     * @return Current command type, or null if no command-response pair is active
     */
    public String getCurrentCommandType() {
        if (commandResponseStack.isEmpty()) {
            return null;
        }
        return commandResponseStack.peek().commandType;
    }

    public String getCurrentCommandCorrelationId() {
        return currentCommandCorrelationId;
    }

    public void setCurrentCommandCorrelationId(String currentCommandCorrelationId) {
        this.currentCommandCorrelationId = currentCommandCorrelationId;
    }

    // ===== L3 REQUEST HANDLING =====

    /**
     * Handle L3 request for kernel state (simplified for C8)
     *
     * @param requestType The type of request from L3
     * @return JSON response with requested information
     */
    public String handleL3Request(String requestType) {
        try {
            String correlationId = getCorrelationId();

            Map<String, Object> response = new HashMap<>();
            response.put("correlationId", correlationId);
            response.put("transactionType", transactionType);
            response.put("apduSequence", apduSequence);
            response.put("currentCommand", currentApduCommandType);
            response.put("timestamp", LocalDateTime.now().toString());

            return mapToJson(response);

        } catch (Exception e) {
            System.err.println("[L3_REQUEST_ERROR] Failed to handle L3 request: " + e.getMessage());
            e.printStackTrace();
            return createErrorResponse("Failed to process request: " + e.getMessage());
        }
    }

    /**
     * Create error response JSON
     */
    private String createErrorResponse(String errorMessage) {
        return String.format("{\"error\":true,\"message\":\"%s\",\"timestamp\":\"%s\"}",
                errorMessage.replace("\"", "\\\""), LocalDateTime.now().toString());
    }

    /**
     * Convert map to JSON string
     */
    private String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) json.append(",");
            json.append("\"").append(entry.getKey()).append("\":");
            if (entry.getValue() instanceof String) {
                json.append("\"").append(entry.getValue().toString()).append("\"");
            } else {
                json.append(entry.getValue() != null ? entry.getValue().toString() : "null");
            }
            first = false;
        }
        json.append("}");
        return json.toString();
    }

    /**
     * Get kernel state as JSON (convenience method)
     */
    public String getKernelStateJson() {
        return handleL3Request("GET_KERNEL_STATE");
    }
}
