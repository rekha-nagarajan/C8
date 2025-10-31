package com.payhuddle.C8Kernel.Enums;

/**
 * Enum representing the current state of the payment kernel
 * Used for tracking transaction flow and providing visibility to L3
 */
public enum KernelState {
    IDLE("Idle - No transaction in progress"),
    INITIALIZING("Initializing transaction"),
    PPSE_PROCESSING("Processing PPSE - Payment System Environment"),
    APPLICATION_SELECTION("Selecting payment application"),
    INITIATE_APPLICATION("Initiating application processing"),
    READ_APPLICATION_DATA("Reading application data"),
    PROCESSING_RESTRICTIONS("Validating processing restrictions"),
    CARDHOLDER_VERIFICATION("Verifying cardholder"),
    TERMINAL_ACTION_ANALYSIS("Analyzing terminal action"),
    COMPLETION("Completing transaction"),
    DATA_STORAGE("Processing data storage"),
    TEARING_RECOVERY("Processing tearing recovery"),
    ERROR("Error state"),
    COMPLETED("Transaction completed");
    
    private final String description;
    
    KernelState(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
