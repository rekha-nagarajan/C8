/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.KernelManager.services;

import com.payhuddle.common.Parser.JsonConfigParser;
import com.payhuddle.common.Classes.TerminalConfiguration;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles terminal registration, configuration updates, and terminal lifecycle management.
 */
public class TerminalRegistrationService {

    private final Map<String, Map<String, TerminalConfiguration>> terminalConfigMap;
    private final List<String> registeredID;

    public TerminalRegistrationService(Map<String, Map<String, TerminalConfiguration>> terminalConfigMap,
                                       List<String> registeredID) {
        this.terminalConfigMap = terminalConfigMap;
        this.registeredID = registeredID;
    }

    /**
     * Registers a new terminal with the kernel
     *
     * @param jsonConfig JSON string containing terminal configuration
     * @return registration ID if successful, error message otherwise
     */
    public String registerTerminal(String jsonConfig) {
        if (jsonConfig == null || jsonConfig.trim().isEmpty()) {
            System.err.println("JSON configuration is null or empty for terminal registration");
            return "Error: JSON configuration is null or empty.";
        }

        try {
            // Generate unique registration ID
            String registrationID = UUID.randomUUID().toString();
            System.out.println("Registering terminal with ID: " + registrationID);

            // Parse and validate configuration
            Map<String, TerminalConfiguration> terminalConfiguration = parseTerminalConfiguration(jsonConfig, registrationID);
            if (terminalConfiguration == null) {
                return "Error: Failed to parse terminal configuration";
            }

            // Store configuration and register terminal
            terminalConfigMap.put(registrationID, terminalConfiguration);
            registeredID.add(registrationID);

            System.out.println("Terminal registered successfully with ID: " + registrationID);
            return registrationID;

        } catch (Exception e) {
            System.err.println("Error during terminal registration: " + e.getMessage());
            return "Error: Terminal registration failed - " + e.getMessage();
        }
    }

    /**
     * Updates configuration for an existing terminal
     *
     * @param registrationId Registration ID of the terminal
     * @param jsonConfig New JSON configuration string
     * @return Success/error message
     */
    public String updateTerminalConfig(String registrationId, String jsonConfig) {
        if (!isValidRegistrationId(registrationId)) {
            System.err.println("Invalid registration ID for terminal config update: " + registrationId);
            return "Error: Invalid registration ID.";
        }

        if (jsonConfig == null || jsonConfig.trim().isEmpty()) {
            return "Error: Configuration cannot be null or empty.";
        }

        try {
            // Parse new configuration
            Map<String, TerminalConfiguration> terminalConfiguration = parseTerminalConfiguration(jsonConfig, registrationId);
            if (terminalConfiguration == null) {
                return "Error: Failed to parse terminal configuration.";
            }

            // Update stored configuration
            terminalConfigMap.put(registrationId, terminalConfiguration);
            System.out.println("Terminal configuration updated successfully for ID: " + registrationId);
            return "Terminal configuration updated successfully";

        } catch (Exception e) {
            System.err.println("Error updating terminal configuration for ID: " + registrationId + " - " + e.getMessage());
            return "Error: Failed to update terminal configuration - " + e.getMessage();
        }
    }

    /**
     * Removes a terminal from the registration system
     *
     * @param registrationId Registration ID of the terminal to remove
     * @return Success/error message
     */
    public String unregisterTerminal(String registrationId) {
        if (!isValidRegistrationId(registrationId)) {
            return "Error: Invalid registration ID.";
        }

        try {
            terminalConfigMap.remove(registrationId);
            registeredID.remove(registrationId);

            System.out.println("Terminal unregistered successfully: " + registrationId);
            return "Terminal unregistered successfully";

        } catch (Exception e) {
            System.err.println("Error unregistering terminal: " + registrationId + " - " + e.getMessage());
            return "Error: Failed to unregister terminal - " + e.getMessage();
        }
    }

    /**
     * Gets terminal configuration by registration ID
     *
     * @param registrationId Registration ID of the terminal
     * @return TerminalConfiguration object or null if not found
     */
    public Map<String, TerminalConfiguration> getTerminalConfiguration(String registrationId) {
        return terminalConfigMap.get(registrationId);
    }

    /**
     * Checks if a terminal is registered
     *
     * @param registrationId Registration ID to check
     * @return true if terminal is registered, false otherwise
     */
    public boolean isTerminalRegistered(String registrationId) {
        return registeredID.contains(registrationId) && terminalConfigMap.containsKey(registrationId);
    }

    /**
     * Gets the count of registered terminals
     *
     * @return Number of registered terminals
     */
    public int getRegisteredTerminalCount() {
        return registeredID.size();
    }

    /**
     * Gets list of all registered terminal IDs
     *
     * @return List of registration IDs
     */
    public List<String> getAllRegisteredIds() {
        return List.copyOf(registeredID);
    }

    /**
     * Validates registration ID format and existence
     */
    private boolean isValidRegistrationId(String registrationId) {
        return registrationId != null &&
                !registrationId.trim().isEmpty() &&
                terminalConfigMap.containsKey(registrationId);
    }

    /**
     * Parses terminal configuration from JSON string
     */
    private Map<String, TerminalConfiguration> parseTerminalConfiguration(String jsonConfig, String registrationId) {
        try {
            JsonConfigParser jsonConfigParser = new JsonConfigParser();
            //TerminalConfiguration terminalConfiguration = jsonConfigParser.terminalConfigParse(jsonConfig);
            Map<String, TerminalConfiguration> schemeMap = jsonConfigParser.parseSchemeTerminalMap(jsonConfig);
            if (schemeMap == null) {
                System.err.println("Failed to parse terminal configuration for ID: " + registrationId);
                return null;
            }

            return schemeMap;

        } catch (Exception e) {
            System.err.println("Exception parsing terminal configuration for ID: " + registrationId + " - " + e.getMessage());
            return null;
        }
    }


}
