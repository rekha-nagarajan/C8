package com.payhuddle.C8Kernel.Context;


import com.payhuddle.Logging.LogTranslator;
import com.payhuddle.Logging.LogType;
import com.payhuddle.Logging.LoggingConfiguration;
import com.payhuddle.Logging.UserFriendlyLogEntry;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.TerminalConfiguration;
import com.payhuddle.common.Classes.TransactionConfiguration;
import com.payhuddle.common.Parser.TLVParser;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * UserFriendlyLoggingContext - Decorator for user-friendly logging
 *
 * This class wraps the original C8Kernel context and adds user-friendly
 * logging capabilities while preserving all existing functionality.
 *
 * FEATURES:
 * - Class-level logging control
 * - Technical + user-friendly dual logging
 * - Zero impact on domain classes
 * - Configurable enable/disable
 *
 * Created: 2024-12-19
 * Following User-Friendly Logging System Design
 */
public class UserFriendlyLoggingContext extends C8Kernel {

    // ============================================================================
    // FIELDS
    // ============================================================================

    private final C8Kernel originalContext;
    private final String className;
    private final boolean userFriendlyEnabled;
    private final List<String> userMessages = new ArrayList<>();

    // ============================================================================
    // CONSTRUCTOR
    // ============================================================================

    /**
     * Create a user-friendly logging context wrapper
     *
     * @param originalContext The original C8Kernel context to wrap
     * @param className The name of the class using this context
     */
    public UserFriendlyLoggingContext(C8Kernel originalContext, String className) {
        // Initialize parent with same parameters as original context (MUST be first)
        super(
                originalContext.getCommunicator(),
                originalContext.getProcessCData(),
                originalContext.getCryptoResponse(),
                originalContext.getTlvParser(),
                originalContext.getTerminalConfiguration(),
                originalContext.getTransactionConfiguration()
        );

        // Validate input parameters
        if (originalContext == null) {
            throw new IllegalArgumentException("Original context cannot be null");
        }
        if (className == null || className.trim().isEmpty()) {
            throw new IllegalArgumentException("Class name cannot be null or empty");
        }

        this.originalContext = originalContext;
        this.className = className.trim();
        this.userFriendlyEnabled = LoggingConfiguration.isUserFriendlyLoggingEnabled(this.className);

        // Log context creation
        if (userFriendlyEnabled) {
            System.out.println("[LOGGING] User-friendly logging enabled for: " + this.className);
        }
    }

    // ============================================================================
    // LOGGING METHODS
    // ============================================================================

    /**
     * Enhanced logData method with user-friendly translation
     *
     * @param message The technical log message
     * @param type The log message type
     */
    @Override
    public void logData(String message, LogType type) {
        // Always call original method (preserves existing behavior for technical debugging)
        originalContext.logData(message, type);

        // Add user-friendly translation if enabled for this class
        if (userFriendlyEnabled) {
            try {
                String userMessage = LogTranslator.translate(message, type);
                if (userMessage != null && !userMessage.trim().isEmpty()) {
                    logUserMessage(userMessage, type);
                } else {
                    // Fallback: Create a basic user-friendly message when translation fails
                    String fallbackMessage = createFallbackMessage(message, type);
                    if (fallbackMessage != null) {
                        logUserMessage(fallbackMessage, type);
                    }
                }
            } catch (Exception e) {
                // Log detailed translation error
                logTranslationError("Failed to translate message", e, message, type);
                // Try fallback logging
                try {
                    String fallbackMessage = createFallbackMessage(message, type);
                    if (fallbackMessage != null) {
                        logUserMessage(fallbackMessage, type);
                    }
                } catch (Exception fallbackError) {
                    logFallbackError("Fallback logging also failed", fallbackError, message, type);
                }
            }
        }
    }

    /**
     * Log user-friendly message with type
     *
     * @param userMessage The user-friendly message
     * @param type The log message type
     */
    private void logUserMessage(String userMessage, LogType type) {
        try {
            String formattedMessage = String.format("[USER-%s][%s] %s", className, type, userMessage);
            userMessages.add(formattedMessage);

            // Create complete UserFriendlyLogEntry with proper values
            UserFriendlyLogEntry log = new UserFriendlyLogEntry(
                    className,                           // correlationId (class name)
                    null,                               // technicalMessage
                    userMessage,                        // userFriendlyMessage
                    type.toString(),                     // level (log type as string)
                    LocalDateTime.now(),                 // timestamp (LocalDateTime)
                    null,                               // kernelState
                    null,                               // processStep
                    new HashMap<String, Object>(),      // metadata
                    type                                // logType enum
            );

            // Use the original context's user-friendly logging method
            originalContext.userFriendlyLog(log);

        } catch (Exception e) {
            // Log detailed user message error
            logUserMessageError("Failed to log user message", e, userMessage, type);
        }
    }

    // ============================================================================
    // USER MESSAGE MANAGEMENT
    // ============================================================================

    /**
     * Get all user-friendly messages logged by this context
     *
     * @return List of user-friendly messages
     */
    public List<String> getUserMessages() {
        return new ArrayList<>(userMessages);
    }

    /**
     * Get user-friendly messages for a specific pattern
     *
     * @param pattern The pattern to search for
     * @return List of matching user-friendly messages
     */
    public List<String> getUserMessages(String pattern) {
        List<String> matchingMessages = new ArrayList<>();
        for (String message : userMessages) {
            if (message.contains(pattern)) {
                matchingMessages.add(message);
            }
        }
        return matchingMessages;
    }

    /**
     * Clear all user-friendly messages
     */
    public void clearUserMessages() {
        userMessages.clear();
    }

    /**
     * Get the number of user-friendly messages logged
     *
     * @return Count of user-friendly messages
     */
    public int getUserMessageCount() {
        return userMessages.size();
    }

    // ============================================================================
    // CONTEXT INFORMATION
    // ============================================================================

    /**
     * Get the class name using this context
     *
     * @return The class name
     */
    public String getClassName() {
        return className;
    }

    /**
     * Check if user-friendly logging is enabled for this context
     *
     * @return true if user-friendly logging is enabled
     */
    public boolean isUserFriendlyEnabled() {
        return userFriendlyEnabled;
    }

    /**
     * Get the original context (for advanced usage)
     *
     * @return The original C8Kernel context
     */
    public C8Kernel getOriginalContext() {
        return originalContext;
    }

    // ============================================================================
    // DELEGATION METHODS (Preserve all C8Kernel functionality)
    // ============================================================================

    // All methods delegate to the original context to preserve functionality


    @Override
    public CryptoResponse getCryptoResponse() {
        return originalContext.getCryptoResponse();
    }

    @Override
    public void setCryptoResponse(CryptoResponse cryptoResponse) {
        originalContext.setCryptoResponse(cryptoResponse);
    }

    @Override
    public TLVParser getTlvParser() {
        return originalContext.getTlvParser();
    }

    @Override
    public void setTlvParser(TLVParser tlvParser) {
        originalContext.setTlvParser(tlvParser);
    }

    @Override
    public TerminalConfiguration getTerminalConfiguration() {
        return originalContext.getTerminalConfiguration();
    }

    @Override
    public void setTerminalConfiguration(TerminalConfiguration terminalConfiguration) {
        originalContext.setTerminalConfiguration(terminalConfiguration);
    }

    @Override
    public TransactionConfiguration getTransactionConfiguration() {
        return originalContext.getTransactionConfiguration();
    }

    @Override
    public void setTransactionConfiguration(TransactionConfiguration transactionConfiguration) {
        originalContext.setTransactionConfiguration(transactionConfiguration);
    }

    // ============================================================================
    // UTILITY METHODS
    // ============================================================================

    /**
     * Print context information
     */
    public void printContextInfo() {
        System.out.println("=== USER-FRIENDLY LOGGING CONTEXT ===");
        System.out.println("Class: " + className);
        System.out.println("User-Friendly Enabled: " + userFriendlyEnabled);
        System.out.println("User Messages Count: " + userMessages.size());
        System.out.println("=====================================");
    }

    /**
     * Print all user-friendly messages
     */
    public void printUserMessages() {
        System.out.println("=== USER-FRIENDLY MESSAGES FOR " + className + " ===");
        for (int i = 0; i < userMessages.size(); i++) {
            System.out.println((i + 1) + ". " + userMessages.get(i));
        }
        System.out.println("===============================================");
    }

    /**
     * Create a fallback user-friendly message when translation fails
     *
     * @param message The technical message
     * @param type The log type
     * @return A basic user-friendly message or null
     */
    private String createFallbackMessage(String message, LogType type) {
        if (message == null || message.trim().isEmpty()) {
            return null;
        }

        // Create basic user-friendly messages based on log type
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
                return "Info" + extractBasicMessage(message);
            case DEBUG:
                return "Debug: " + extractBasicMessage(message);
            default:
                return "" + extractBasicMessage(message);
        }
    }

    /**
     * Extract a basic message from technical log
     *
     * @param message The technical message
     * @return A simplified message
     */
    private String extractBasicMessage(String message) {
        if (message.length() > 100) {
            return message.substring(0, 97) + "...";
        }
        return message;
    }

    /**
     * Log translation errors with detailed information
     */
    private void logTranslationError(String message, Exception e, String originalMessage, LogType type) {
        System.err.println("=== LOGGING TRANSLATION ERROR ===");
        System.err.println("Message: " + message);
        System.err.println("Class: " + className);
        System.err.println("Log Type: " + type);
        System.err.println("Original Message: " + (originalMessage != null ? originalMessage.substring(0, Math.min(100, originalMessage.length())) + "..." : "null"));
        System.err.println("Exception Type: " + e.getClass().getSimpleName());
        System.err.println("Exception Message: " + e.getMessage());
        System.err.println("Stack Trace:");
        e.printStackTrace(System.err);
        System.err.println("NOTE: Fallback logging will be attempted");
        System.err.println("=====================================");
    }

    /**
     * Log fallback errors with detailed information
     */
    private void logFallbackError(String message, Exception e, String originalMessage, LogType type) {
        System.err.println("=== LOGGING FALLBACK ERROR ===");
        System.err.println("Message: " + message);
        System.err.println("Class: " + className);
        System.err.println("Log Type: " + type);
        System.err.println("Original Message: " + (originalMessage != null ? originalMessage.substring(0, Math.min(100, originalMessage.length())) + "..." : "null"));
        System.err.println("Exception Type: " + e.getClass().getSimpleName());
        System.err.println("Exception Message: " + e.getMessage());
        System.err.println("Stack Trace:");
        e.printStackTrace(System.err);
        System.err.println("WARNING: Both translation and fallback logging failed!");
        System.err.println("=====================================");
    }

    /**
     * Log user message errors with detailed information
     */
    private void logUserMessageError(String message, Exception e, String userMessage, LogType type) {
        System.err.println("=== LOGGING USER MESSAGE ERROR ===");
        System.err.println("Message: " + message);
        System.err.println("Class: " + className);
        System.err.println("Log Type: " + type);
        System.err.println("User Message: " + (userMessage != null ? userMessage.substring(0, Math.min(100, userMessage.length())) + "..." : "null"));
        System.err.println("Exception Type: " + e.getClass().getSimpleName());
        System.err.println("Exception Message: " + e.getMessage());
        System.err.println("Stack Trace:");
        e.printStackTrace(System.err);
        System.err.println("NOTE: Technical logging should still work");
        System.err.println("=====================================");
    }
}






