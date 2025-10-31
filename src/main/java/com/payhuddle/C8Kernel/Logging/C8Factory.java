package com.payhuddle.C8Kernel.Logging;

import com.payhuddle.C8Kernel.Context.C8Kernel;


import com.payhuddle.C8Kernel.Context.UserFriendlyLoggingContext;
import com.payhuddle.Logging.LoggingConfiguration;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.ProcessCData;
import com.payhuddle.common.Classes.TerminalConfiguration;
import com.payhuddle.common.Classes.TransactionConfiguration;
import com.payhuddle.common.Interface.IKernelCommunication;
import com.payhuddle.common.Parser.TLVParser;

/**
 * C8Factory - Factory for creating C8Kernel contexts with logging control
 * 
 * This factory creates C8Kernel contexts with appropriate logging capabilities
 * based on configuration and class requirements.
 * 
 * FEATURES:
 * - Automatic logging context selection
 * - Class-level logging control
 * - Easy context creation
 * - Configuration-based behavior
 * 
 * Created: 2024-12-19
 * Following User-Friendly Logging System Design
 */
public class C8Factory {
    
    // ============================================================================
    // CONTEXT CREATION METHODS
    // ============================================================================
    
    /**
     * Create a C8Kernel context with appropriate logging capabilities
     * 
     * @param kernelComm The kernel communication interface
     * @param cryptoResponse The crypto response object
     * @param tlvParser The TLV parser
     * @param terminalConfig The terminal configuration
     * @param transactionConfig The transaction configuration
     * @param className The name of the class using this context
     * @return C8Kernel context with appropriate logging capabilities
     */
    public static C8Kernel createContext(
                                           IKernelCommunication kernelComm,
                                           ProcessCData processCData,
                                           CryptoResponse cryptoResponse,
                                           TLVParser tlvParser,
                                           TerminalConfiguration terminalConfig,
                                           TransactionConfiguration transactionConfig,
                                           String className) {

        // Create base context
        C8Kernel baseContext = new C8Kernel(
                kernelComm, processCData, cryptoResponse, tlvParser,
                terminalConfig, transactionConfig
        );

        // Wrap with user-friendly logging if enabled for this class
        if (LoggingConfiguration.isUserFriendlyLoggingEnabled(className)) {
            return new UserFriendlyLoggingContext(baseContext, className);
        }

        return baseContext;
    }
    
    /**
     * Create a C8Kernel context with default parameters
     * 
     * @param className The name of the class using this context
     * @return C8Kernel context with appropriate logging capabilities
     */
    public static C8Kernel createContext(String className) {
        return createContext(
            null, // Will be set by the application
            null, // Will be set by the application
            null, // Will be set by the application
            null, // Will be set by the application
            null, // Will be set by the application
            null, // Will be set by the application
            className
        );
    }
    
    /**
     * Create a test context with mock objects
     * 
     * @param className The name of the class using this context
     * @return C8Kernel context with appropriate logging capabilities
     */
    public static C8Kernel createTestContext(String className) {
        // Create mock objects for testing
        IKernelCommunication mockComm = createMockKernelCommunication();
        CryptoResponse mockCryptoResponse = createMockCryptoResponse();
        TLVParser mockTlvParser = createMockTlvParser();
        TerminalConfiguration mockTerminalConfig = createMockTerminalConfiguration();
        TransactionConfiguration mockTransactionConfig = createMockTransactionConfiguration();
        
        return createContext(
            mockComm, createMockProcessCData(), mockCryptoResponse, mockTlvParser,
            mockTerminalConfig, mockTransactionConfig, className
        );
    }
    
    // ============================================================================
    // CONVENIENCE METHODS FOR COMMON CLASSES
    // ============================================================================
    
    /**
     * Create context for CardholderVerification
     */
    public static C8Kernel createCardholderVerificationContext() {
        return createTestContext("CardholderVerification");
    }
    
    /**
     * Create context for ProcessingRestrictions
     */
    public static C8Kernel createProcessingRestrictionsContext() {
        return createTestContext("ProcessingRestrictions");
    }
    
    /**
     * Create context for PPSECommand
     */
    public static C8Kernel createPPSECommandContext() {
        return createTestContext("PPSECommand");
    }
    
    /**
     * Create context for FinalSelectResponse
     */
    public static C8Kernel createFinalSelectResponseContext() {
        return createTestContext("FinalSelectResponse");
    }
    
    /**
     * Create context for PutDataCommand
     */
    public static C8Kernel createPutDataCommandContext() {
        return createTestContext("PutDataCommand");
    }
    
    // ============================================================================
    // MOCK OBJECT CREATION (For testing)
    // ============================================================================
    
    /**
     * Create a mock kernel communication object
     * 
     * @return Mock IKernelCommunication
     */
    private static IKernelCommunication createMockKernelCommunication() {
        // This would be replaced with actual mock implementation
        // For now, return null - the application will set this
        return null;
    }
    
    /**
     * Create a mock process C data object
     * 
     * @return Mock ProcessCData
     */
    private static ProcessCData createMockProcessCData() {
        // This would be replaced with actual mock implementation
        // For now, return null - the application will set this
        return null;
    }
    
    /**
     * Create a mock crypto response object
     * 
     * @return Mock CryptoResponse
     */
    private static CryptoResponse createMockCryptoResponse() {
        // This would be replaced with actual mock implementation
        // For now, return null - the application will set this
        return null;
    }
    
    /**
     * Create a mock TLV parser object
     * 
     * @return Mock TLVParser
     */
    private static TLVParser createMockTlvParser() {
        // This would be replaced with actual mock implementation
        // For now, return null - the application will set this
        return null;
    }
    
    /**
     * Create a mock terminal configuration object
     * 
     * @return Mock TerminalConfiguration
     */
    private static TerminalConfiguration createMockTerminalConfiguration() {
        // This would be replaced with actual mock implementation
        // For now, return null - the application will set this
        return null;
    }
    
    /**
     * Create a mock transaction configuration object
     * 
     * @return Mock TransactionConfiguration
     */
    private static TransactionConfiguration createMockTransactionConfiguration() {
        // This would be replaced with actual mock implementation
        // For now, return null - the application will set this
        return null;
    }
    
    // ============================================================================
    // UTILITY METHODS
    // ============================================================================
    
    /**
     * Check if a class has user-friendly logging enabled
     * 
     * @param className The class name to check
     * @return true if user-friendly logging is enabled for this class
     */
    public static boolean isUserFriendlyLoggingEnabled(String className) {
        return LoggingConfiguration.isUserFriendlyLoggingEnabled(className);
    }
    
    /**
     * Get logging configuration information
     * 
     * @return String representation of logging configuration
     */
    public static String getLoggingConfigurationInfo() {
        return "Logging Mode: " + LoggingConfiguration.getLoggingMode() + 
               ", Global Enabled: " + LoggingConfiguration.isGlobalUserFriendlyEnabled() +
               ", Enabled Classes: " + LoggingConfiguration.getEnabledClasses();
    }
    
    /**
     * Print logging configuration
     */
    public static void printLoggingConfiguration() {
        LoggingConfiguration.printConfiguration();
    }
}






