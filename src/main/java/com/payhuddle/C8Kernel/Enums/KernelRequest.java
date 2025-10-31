package com.payhuddle.C8Kernel.Enums;

/**
 * Enum representing valid L3 request types for kernel state and configuration
 * Used for validating incoming requests from L3
 */
public enum KernelRequest {
    GET_KERNEL_STATE("Get only dynamic kernel state"),
    GET_TRANSACTION_STATE("Get only current transaction context");

    // Note: GET_ALL_STATE and GET_TERMINAL_CONFIG removed - L3 should maintain its own terminal config

    private final String description;

    KernelRequest(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Validate if the given operation string is a valid request type
     *
     * @param operation The operation string to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValid(String operation) {
        try {
            for (KernelRequest req : values()) {
                if (req.name().equals(operation)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            System.err.println("[KernelRequest] Error validating request type: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get list of supported request types for error messages
     *
     * @return Comma-separated string of supported request types
     */
    public static String getSupportedTypes() {
        StringBuilder types = new StringBuilder();
        for (int i = 0; i < values().length; i++) {
            if (i > 0) types.append(", ");
            types.append(values()[i].name());
        }
        return types.toString();
    }
}

