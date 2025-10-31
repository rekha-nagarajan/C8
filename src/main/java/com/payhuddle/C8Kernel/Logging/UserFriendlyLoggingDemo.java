package com.payhuddle.C8Kernel.Logging;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.DPASConnectCTL.Context.DPASCTL;
import com.payhuddle.Logging.LoggingConfiguration;

/**
 * UserFriendlyLoggingDemo - Demonstration of English-like logging
 * 
 * This class demonstrates how to use the user-friendly logging system
 * to get English-like log messages instead of technical ones.
 * 
 * USAGE:
 * 1. Run this class to see the difference between technical and user-friendly logs
 * 2. Change the logging mode to see different behaviors
 * 
 * Created: 2024-12-19
 */
public class UserFriendlyLoggingDemo {
    
    public static void main(String[] args) {
        System.out.println("=== USER-FRIENDLY LOGGING DEMO ===\n");
        
        // Demo 1: Test Tool Mode (user-friendly enabled)
        System.out.println("1. TEST TOOL MODE (User-friendly logging enabled):");
        System.out.println("==================================================");
        demoTestToolMode();
        
        System.out.println("\n" + "=".repeat(60) + "\n");
        
        // Demo 2: POS Machine Mode (user-friendly disabled)
        System.out.println("2. POS MACHINE MODE (User-friendly logging disabled):");
        System.out.println("=====================================================");
        demoPOSMachineMode();
        
        System.out.println("\n" + "=".repeat(60) + "\n");
        
        // Demo 3: Class-level control
        System.out.println("3. CLASS-LEVEL CONTROL DEMO:");
        System.out.println("============================");
        demoClassLevelControl();
    }
    
    /**
     * Demonstrate test tool mode with user-friendly logging
     */
    private static void demoTestToolMode() {
        // Enable test tool mode
        System.setProperty("dpas.logging.mode", "test-tool");
        LoggingConfiguration.resetToDefault();
        
        System.out.println("Logging Mode: " + LoggingConfiguration.getLoggingMode());
        System.out.println("Global Enabled: " + LoggingConfiguration.isGlobalUserFriendlyEnabled());
        System.out.println("Enabled Classes: " + LoggingConfiguration.getEnabledClasses());
        System.out.println();
        
        // Create contexts with user-friendly logging
        C8Kernel cvmContext = C8Factory.createTestContext("CardholderVerification");
        C8Kernel prContext = C8Factory.createTestContext("ProcessingRestrictions");
        C8Kernel ppseContext = C8Factory.createTestContext("PPSECommand");
        
        // Simulate some logging
        System.out.println("--- CardholderVerification Logs ---");
        cvmContext.logData("[CVM] Starting CVM processing execution");
        cvmContext.logData("[CVM] CVM required by terminal");
        cvmContext.logData("[CVM] Online PIN request");
        cvmContext.logData("[CVM] Signature verification required");
        
        System.out.println("\n--- ProcessingRestrictions Logs ---");
        prContext.logData("[PR] Amount validation started");
        prContext.logData("[PR] Currency validation completed");
        prContext.logData("[PR] Geographic restrictions checked");
        
        System.out.println("\n--- PPSECommand Logs ---");
        ppseContext.logData("[PPSE] Payment system environment initialized");
        ppseContext.logData("[PPSE] AID list retrieved");
    }
    
    /**
     * Demonstrate POS machine mode without user-friendly logging
     */
    private static void demoPOSMachineMode() {
        // Enable POS machine mode
        System.setProperty("dpas.logging.mode", "pos-machine");
        LoggingConfiguration.resetToDefault();
        
        System.out.println("Logging Mode: " + LoggingConfiguration.getLoggingMode());
        System.out.println("Global Enabled: " + LoggingConfiguration.isGlobalUserFriendlyEnabled());
        System.out.println("Enabled Classes: " + LoggingConfiguration.getEnabledClasses());
        System.out.println();
        
        // Create contexts without user-friendly logging
        C8Kernel cvmContext = C8Factory.createTestContext("CardholderVerification");
        C8Kernel prContext = C8Factory.createTestContext("ProcessingRestrictions");
        
        // Simulate some logging (only technical logs will appear)
        System.out.println("--- CardholderVerification Logs (Technical Only) ---");
        cvmContext.logData("[CVM] Starting CVM processing execution");
        cvmContext.logData("[CVM] CVM required by terminal");
        cvmContext.logData("[CVM] Online PIN request");
        
        System.out.println("\n--- ProcessingRestrictions Logs (Technical Only) ---");
        prContext.logData("[PR] Amount validation started");
        prContext.logData("[PR] Currency validation completed");
    }
    
    /**
     * Demonstrate class-level control
     */
    private static void demoClassLevelControl() {
        // Enable test tool mode
        System.setProperty("dpas.logging.mode", "test-tool");
        LoggingConfiguration.resetToDefault();
        
        // Disable specific classes
        LoggingConfiguration.disableForClass("ProcessingRestrictions");
        
        System.out.println("Enabled Classes: " + LoggingConfiguration.getEnabledClasses());
        System.out.println("Disabled Classes: " + LoggingConfiguration.getDisabledClasses());
        System.out.println();
        
        // Create contexts
        C8Kernel cvmContext = C8Factory.createTestContext("CardholderVerification");
        C8Kernel prContext = C8Factory.createTestContext("ProcessingRestrictions");
        
        // Simulate logging
        System.out.println("--- CardholderVerification Logs (User-friendly enabled) ---");
        cvmContext.logData("[CVM] CVM required by terminal");
        cvmContext.logData("[CVM] Online PIN request");
        
        System.out.println("\n--- ProcessingRestrictions Logs (User-friendly disabled) ---");
        prContext.logData("[PR] Amount validation started");
        prContext.logData("[PR] Currency validation completed");
    }
}
















