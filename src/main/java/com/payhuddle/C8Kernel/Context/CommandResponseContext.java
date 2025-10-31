/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  Created: October 28, 2025
 *  Purpose: Track command-response pair correlation for logging
 *  
 *  This class provides context for command-response pair tracking in the C8 kernel,
 *  enabling correlation of logs between commands sent to the card and their responses.
 */
package com.payhuddle.C8Kernel.Context;

public class CommandResponseContext {
    public final String correlationId;
    public final String commandType;
    public final String processStep; // Can be null for C8
    
    public CommandResponseContext(String correlationId, String commandType, String processStep) {
        this.correlationId = correlationId;
        this.commandType = commandType;
        this.processStep = processStep;
    }
}

