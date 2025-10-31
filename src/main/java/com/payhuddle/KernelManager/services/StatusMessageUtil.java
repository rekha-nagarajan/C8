/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.KernelManager.services;

import com.payhuddle.C8Kernel.Constants.StatusConstant;

/**
 * Utility class that provides status code to message conversion functionality.
 */
public class StatusMessageUtil {

    // Private constructor to prevent instantiation
    private StatusMessageUtil() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Converts status code to human-readable message
     *
     * @param result Status code
     * @return Status message
     */
    public static String getStatusMessage(byte result) {
        // Handle special case for online request
        if (result == (byte) 0x0A) {
            result = StatusConstant.ONLINEREQUEST;
        }

        return switch (result) {
            case StatusConstant.SUCCESS ->
                    "Transaction completed successfully";
            case StatusConstant.PARSINGERROR ->
                    "Error: Configuration parsing failed";
            case StatusConstant.DECRYPTIONFAILED ->
                    "Error: Decryption operation failed";
            case StatusConstant.NO_ENTRY_POINT ->
                    "Error: Entry point not enabled";
            case StatusConstant.TERMINALDATAERROR ->
                    "Error: Invalid terminal configuration";
            case StatusConstant.TRY_ANOTHER_INTERFACE ->
                    "Status: Try different communication interface";
            case StatusConstant.ONLINEREQUEST ->
                    "Status: Transaction requires online authorization";
            case 0x32 ->
                    "Status: Transaction terminated - CA PK failed";
            case 0x27 ->
                    "Error: Client not connected";
            case 0x03 ->
                    "Status: Transaction declined";
            case (byte) 0x40 ->
                    "Status: Transaction terminated";
            default ->
                    "Error: Unknown transaction error (Code: " + String.format("0x%02X", result) + ")";
        };
    }

    /**
     * Gets a detailed status message with additional context
     *
     * @param result Status code
     * @param context Additional context information
     * @return Detailed status message
     */
    public static String getDetailedStatusMessage(byte result, String context) {
        String baseMessage = getStatusMessage(result);
        if (context != null && !context.trim().isEmpty()) {
            return baseMessage + " [Context: " + context + "]";
        }
        return baseMessage;
    }

    /**
     * Checks if the status code indicates success
     *
     * @param result Status code
     * @return true if status indicates success, false otherwise
     */
    public static boolean isSuccess(byte result) {
        return result == StatusConstant.SUCCESS;
    }

    /**
     * Checks if the status code indicates an error
     *
     * @param result Status code
     * @return true if status indicates error, false otherwise
     */
    public static boolean isError(byte result) {
        return switch (result) {
            case StatusConstant.PARSINGERROR,
                    StatusConstant.DECRYPTIONFAILED,
                    StatusConstant.NO_ENTRY_POINT,
                    StatusConstant.TERMINALDATAERROR,
                    0x27 -> true;
            default -> false;
        };
    }

    /**
     * Checks if the status code indicates a transaction should continue
     *
     * @param result Status code
     * @return true if transaction should continue, false otherwise
     */
    public static boolean shouldContinueTransaction(byte result) {
        return switch (result) {
            case StatusConstant.SUCCESS,
                    StatusConstant.ONLINEREQUEST,
                    (byte) 0x0A -> true;
            default -> false;
        };
    }

    /**
     * Gets the severity level of a status code
     *
     * @param result Status code
     * @return Severity level (INFO, WARNING, ERROR)
     */
    public static StatusSeverity getSeverity(byte result) {
        if (isError(result)) {
            return StatusSeverity.ERROR;
        } else if (result == StatusConstant.TRY_ANOTHER_INTERFACE ||
                result == StatusConstant.ONLINEREQUEST ||
                result == (byte) 0x40) {
            return StatusSeverity.WARNING;
        } else {
            return StatusSeverity.INFO;
        }
    }

    /**
     * Enumeration for status severity levels
     */
    public enum StatusSeverity {
        INFO,
        WARNING,
        ERROR
    }

    /**
     * Creates a formatted log message for status codes
     *
     * @param result Status code
     * @param operation Operation being performed
     * @param registrationId Terminal registration ID
     * @return Formatted log message
     */
    public static String createLogMessage(byte result, String operation, String registrationId) {
        StatusSeverity severity = getSeverity(result);
        String message = getStatusMessage(result);

        return String.format("[%s] Terminal: %s, Operation: %s, Status: %s (0x%02X)",
                severity, registrationId, operation, message, result);
    }
}
