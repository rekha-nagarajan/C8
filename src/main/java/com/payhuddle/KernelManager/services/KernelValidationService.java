/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.KernelManager.services;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles validation of kernel selections against backend configuration
 * and manages entry point configuration.
 */
public class KernelValidationService {

    private final ConfigurationService configurationService;

    public KernelValidationService(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    /**
     * Validates and configures entry point based on JSON configuration
     *
     * @param jsonConfig JSON string containing UI selections and entry point configuration
     * @return Status message with supported/unsupported kernel information
     */
    public String validateAndConfigureEntryPoint(String jsonConfig) {
        if (jsonConfig == null || jsonConfig.trim().isEmpty()) {
            System.err.println("JSON configuration is null or empty");
            return "Error: JSON configuration is null or empty.";
        }

        try {
            JSONObject jsonObject = new JSONObject(jsonConfig);

            // Set entry point flag
            boolean entrypointFlag = jsonObject.getBoolean("entrypointFlag");
            configurationService.setEntryPointEnabled(entrypointFlag);

            // Get UI kernel selections
            List<String> selectedKernels = extractSelectedKernels(jsonObject);
            System.out.println("UI selected kernels: " + selectedKernels);

            // Validate selections against backend configuration
            ValidationResult validation = validateKernelSelections(selectedKernels);

            // Build and return response message
            return buildResponseMessage(entrypointFlag, validation);

        } catch (Exception e) {
            System.err.println("Error parsing JSON configuration: " + e.getMessage());
            return "Error: Failed to parse JSON configuration - " + e.getMessage();
        }
    }

    /**
     * Extracts selected kernel types from JSON configuration
     */
    private List<String> extractSelectedKernels(JSONObject jsonObject) {
        List<String> selectedKernels = new ArrayList<>();

        if (jsonObject.has("selectedKernels")) {
            JSONArray kernelArray = jsonObject.getJSONArray("selectedKernels");
            for (int i = 0; i < kernelArray.length(); i++) {
                selectedKernels.add(kernelArray.getString(i).toLowerCase().trim());
            }
        }

        return selectedKernels;
    }

    /**
     * Validates selected kernels against backend configuration
     */
    private ValidationResult validateKernelSelections(List<String> selectedKernels) {
        ValidationResult result = new ValidationResult();

        for (String kernel : selectedKernels) {
            String displayName = getDisplayName(kernel);

            if (configurationService.isKernelSupported(kernel)) {
                result.addSupported(displayName);
            } else {
                result.addUnsupported(displayName);
                System.out.println("Kernel not supported: " + kernel);
            }
        }

        return result;
    }

    /**
     * Maps kernel identifiers to display names
     */
    private String getDisplayName(String kernel) {
        return switch (kernel.toLowerCase().trim()) {
            case "c8" -> "C8";
            case "c6" -> "C6";
            case "visa" -> "Visa";
            case "dpas_contact", "dpascontact" -> "DPAS Contact";
            case "emv_contact", "emvcontact" -> "EMV Contact";
            default -> kernel.toUpperCase();
        };
    }

    /**
     * Builds response message based on validation results
     */
    private String buildResponseMessage(boolean entrypointFlag, ValidationResult validation) {
        StringBuilder response = new StringBuilder();

        response.append(entrypointFlag ? "Entry Point is Enabled. " : "Entry Point is not Enabled. ");

        List<String> supported = validation.getSupportedKernels();
        List<String> unsupported = validation.getUnsupportedKernels();

        if (!unsupported.isEmpty() && !supported.isEmpty()) {
            response.append(String.join(", ", unsupported))
                    .append(" kernel(s) not supported. You can continue transaction with ")
                    .append(String.join(", ", supported))
                    .append(" cards.");
        } else if (!unsupported.isEmpty()) {
            response.append("Selected kernel(s) ")
                    .append(String.join(", ", unsupported))
                    .append(" are not supported.");
        } else if (!supported.isEmpty()) {
            response.append("Supported kernels: ")
                    .append(String.join(", ", supported));
        } else {
            response.append("No kernel types selected.");
        }

        return response.toString();
    }

    /**
     * Helper class for validation results
     */
    private static class ValidationResult {
        private final List<String> supportedKernels = new ArrayList<>();
        private final List<String> unsupportedKernels = new ArrayList<>();

        public void addSupported(String kernel) {
            supportedKernels.add(kernel);
        }

        public void addUnsupported(String kernel) {
            unsupportedKernels.add(kernel);
        }

        public List<String> getSupportedKernels() {
            return supportedKernels;
        }

        public List<String> getUnsupportedKernels() {
            return unsupportedKernels;
        }
    }
}
