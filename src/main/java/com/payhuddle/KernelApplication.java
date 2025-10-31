/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle;

import com.payhuddle.DPASConnectCTL.SignalR.ServerConnection;
import com.payhuddle.Logging.LoggingConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.util.Properties;

@SpringBootApplication
public class KernelApplication {

    public static void main(String[] args) {
        // Configure logging system
        configureLoggingSystem();

        // Force enable global user-friendly logging
        LoggingConfiguration.enableAllLoggers();
        System.out.println("[LOGGING] All user-friendly loggers enabled");

        // Enable ONLY the main context classes that actually check the configuration
        LoggingConfiguration.enableForClass("TransactionProcessorService");  // C6 wrapper (optional)
        LoggingConfiguration.enableForClass("DPASCTL");                      // C6 kernel (REQUIRED)
        LoggingConfiguration.enableForClass("C8Kernel");                     // C8 kernel (REQUIRED)
        LoggingConfiguration.enableForClass("EntryPoint");                   // EntryPoint (REQUIRED)

// Debug verification
        System.out.println("[DEBUG] Global enabled: " + LoggingConfiguration.isGlobalUserFriendlyEnabled());
        System.out.println("[DEBUG] DPASCTL enabled: " + LoggingConfiguration.isUserFriendlyLoggingEnabled("DPASCTL"));
        System.out.println("[DEBUG] C8Kernel enabled: " + LoggingConfiguration.isUserFriendlyLoggingEnabled("C8Kernel"));
        System.out.println("[DEBUG] EntryPoint enabled: " + LoggingConfiguration.isUserFriendlyLoggingEnabled("EntryPoint"));

//        // Enable user-friendly logging for key classes
//        LoggingConfiguration.enableForClass("TransactionProcessorService");
//        LoggingConfiguration.enableForClass("DPASCTL");      // C6 Kernel
//        LoggingConfiguration.enableForClass("C8Kernel");     // C8 Kernel
//        LoggingConfiguration.enableForClass("EntryPoint");   // EntryPoint
//        LoggingConfiguration.enableForClass("PPSECommand");
//        LoggingConfiguration.enableForClass("PPSEResponse");
//        LoggingConfiguration.enableForClass("InitiateApplicationCommand");
//        LoggingConfiguration.enableForClass("ProcessingRestrictions");
//        LoggingConfiguration.enableForClass("CardholderVerification");
//
//        // Debug: Verify DPASCTL is enabled
//        System.out.println("[DEBUG] Global enabled: " + LoggingConfiguration.isGlobalUserFriendlyEnabled());
//        System.out.println("[DEBUG] DPASCTL enabled: " + LoggingConfiguration.isUserFriendlyLoggingEnabled("C8Kernel"));
//        System.out.println("[DEBUG] Enabled Classes: " + LoggingConfiguration.getEnabledClasses());

        SpringApplication.run(KernelApplication.class, args);
        int portnumber;
        {
            Properties properties = new Properties();
            try {
                properties.load(KernelApplication.class.getResourceAsStream("/Application.properties"));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            String property = properties.getProperty("ServerConnection");
            String property1 = properties.getProperty("ServerPort");
            portnumber = Integer.parseInt(property1);
        }
        ServerConnection serverConnection =  ServerConnection.getInstance(portnumber);
        serverConnection.start();
    }

    /**
     * Configure the logging system based on environment and requirements
     */
    private static void configureLoggingSystem() {
        // Check if we're in a production environment
        boolean isProduction = isProductionEnvironment();

        if (isProduction) {
            // Production: Disable WebSocket to avoid connection errors
            System.setProperty("websocket.enabled", "false");
            System.out.println("[LOGGING] Production mode: WebSocket disabled");
        } else {
            // Development/Test: Try to enable WebSocket, but gracefully degrade if unavailable
            System.setProperty("websocket.enabled", "true");
            System.out.println("[LOGGING] Development mode: WebSocket enabled with graceful degradation");
        }

        // Set logging mode based on environment
        if (isProduction) {
            LoggingConfiguration.setLoggingMode(LoggingConfiguration.MODE_POS_MACHINE);
        } else {
            LoggingConfiguration.setLoggingMode(LoggingConfiguration.MODE_TEST_TOOL);
        }
    }

    /**
     * Determine if we're running in a production environment
     */
    private static boolean isProductionEnvironment() {
        // Check for production indicators
        String profile = System.getProperty("spring.profiles.active");
        if ("prod".equals(profile) || "production".equals(profile)) {
            return true;
        }

        // Check environment variables
        String env = System.getenv("ENVIRONMENT");
        if ("production".equalsIgnoreCase(env) || "prod".equalsIgnoreCase(env)) {
            return true;
        }

        // Check if WebSocket server is available (simple test)
        return !isWebSocketServerAvailable();
    }

    /**
     * Simple check if WebSocket server is available
     */
    private static boolean isWebSocketServerAvailable() {
        try {
            // Try to connect to WebSocket server (quick timeout)
            java.net.Socket socket = new java.net.Socket();
            socket.connect(new java.net.InetSocketAddress("localhost", 8887), 1000); // 1 second timeout
            socket.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
