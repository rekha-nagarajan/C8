package com.payhuddle.C8Kernel.Enums;

/**
 * Enum representing the current process step within a kernel state
 * Used for granular tracking of transaction flow
 */
public enum ProcessStep {
    START_TRANSACTION("Starting transaction"),
    VALIDATE_CONFIGURATION("Validating configuration"),
    PPSE_COMMAND("Sending PPSE command"),
    PPSE_RESPONSE("Processing PPSE response"),
    FINAL_SELECT_COMMAND("Sending final select command"),
    FINAL_SELECT_RESPONSE("Processing final select response"),
    INITIATE_APPLICATION_COMMAND("Sending initiate application command"),
    INITIATE_APPLICATION_RESPONSE("Processing initiate application response"),
    READ_DATA_COMMAND("Sending read data command"),
    READ_DATA_RESPONSE("Processing read data response"),
    PROCESSING_RESTRICTIONS("Validating processing restrictions"),
    CARDHOLDER_VERIFICATION("Performing cardholder verification"),
    TERMINAL_ACTION_ANALYSIS("Performing terminal action analysis"),
    TERMINAL_RISK_MANAGEMENT("Performing terminal risk management"),
    FIRST_GENERATE_AC("Generating first AC"),
    SECOND_GENERATE_AC("Generating second AC"),
    COMPLETION("Completing transaction"),
    DATA_STORAGE_READ("Reading data storage"),
    DATA_STORAGE_WRITE("Writing data storage"),
    TEARING_RECOVERY_CHECK("Checking tearing recovery"),
    ERROR_HANDLING("Handling error"),
    TRANSACTION_DECLINED("Transaction declined"),
    TRANSACTION_APPROVED("Transaction approved");
    
    private final String description;
    
    ProcessStep(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
