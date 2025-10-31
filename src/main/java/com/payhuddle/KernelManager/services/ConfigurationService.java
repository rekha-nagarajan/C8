/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *
 * Service class responsible for loading and managing kernel configurations.
 */
package com.payhuddle.KernelManager.services;

import com.payhuddle.KernelApplication;
import lombok.Getter;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Handles loading and managing kernel configuration from properties files.
 */
@Getter
public class ConfigurationService {

    // Kernel support flags
    private boolean entryPointEnabled;
    private boolean isC8Enabled;
    private boolean isC6Enabled;
    private boolean isDpasCTEnabled;
    private boolean isEMVCTEnabled;
    private boolean isVCPSEnabled;

    /**
     * Constructor - Automatically loads configuration on instantiation
     */
    public ConfigurationService() {
        loadConfiguration();
    }

    /**
     * Loads kernel configuration from Application.properties file
     */
    private void loadConfiguration() {
        Properties properties = new Properties();
        try (InputStream inputStream = KernelApplication.class.getResourceAsStream("/Application.properties")) {
            if (inputStream == null) {
                System.err.println("Application.properties file not found in resources");
                throw new RuntimeException("Configuration file not found");
            }

            properties.load(inputStream);

            // Load kernel support flags with default values
            isC8Enabled = Boolean.parseBoolean(properties.getProperty("isC8Enabled", "false"));
            isC6Enabled = Boolean.parseBoolean(properties.getProperty("isC6Enabled", "false"));
            isDpasCTEnabled = Boolean.parseBoolean(properties.getProperty("isDpasCTEnabled", "false"));
            isEMVCTEnabled = Boolean.parseBoolean(properties.getProperty("isEMVCTEnabled", "false"));
            isVCPSEnabled = Boolean.parseBoolean(properties.getProperty("isVCPSEnabled", "false"));

            logConfigurationStatus();

        } catch (IOException e) {
            System.err.println("Failed to load configuration from Application.properties: " + e.getMessage());
            throw new RuntimeException("Failed to load kernel configuration", e);
        }
    }

    /**
     * Logs the current configuration status
     */
    private void logConfigurationStatus() {
        System.out.println("Kernel Configuration Loaded:");
        System.out.println("C8 Enabled: " + isC8Enabled);
        System.out.println("C6 Enabled: " + isC6Enabled);
        System.out.println("DPAS CT Enabled: " + isDpasCTEnabled);
        System.out.println("EMV CT Enabled: " + isEMVCTEnabled);
        System.out.println("VCPS Enabled: " + isVCPSEnabled);
    }

    /**
     * Sets the entry point enabled flag
     */
    public void setEntryPointEnabled(boolean entryPointEnabled) {
        this.entryPointEnabled = entryPointEnabled;
        System.out.println("Entry point flag set to: " + entryPointEnabled);
    }

    /**
     * Checks if a specific kernel is supported
     *
     * @param kernelType The kernel type to check (c8, c6, visa, dpas_contact, emv_contact)
     * @return true if the kernel is enabled, false otherwise
     */
    public boolean isKernelSupported(String kernelType) {
        if (kernelType == null) return false;

        return switch (kernelType.toLowerCase().trim()) {
            case "c8" -> isC8Enabled;
            case "c6" -> isC6Enabled;
            case "visa" -> isVCPSEnabled;
            case "dpas_contact", "dpascontact" -> isDpasCTEnabled;
            case "emv_contact", "emvcontact" -> isEMVCTEnabled;
            default -> false;
        };
    }

    /**
     * Gets a formatted configuration summary
     */
    public String getConfigurationSummary() {
        return String.format(
                "Configuration Summary - C8:%s, C6:%s, DPAS_CT:%s, EMV_CT:%s, VCPS:%s, EntryPoint:%s",
                isC8Enabled, isC6Enabled, isDpasCTEnabled, isEMVCTEnabled, isVCPSEnabled, entryPointEnabled
        );
    }

    /**
     * Reloads configuration from properties file
     */
    public void reloadConfiguration() {
        loadConfiguration();
    }
}