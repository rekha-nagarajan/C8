/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.AbstractClass;

import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;

/**
 * The GPODecisionHandler class handles the decision logic for GPO (Get Processing Options).
 * It determines which handler to execute based on the keyword present in the context.
 */
public class GPODecisionHandler extends KernelHandler {
    private final KernelHandler readRecordCommand;
    private final KernelHandler readDataCommand;
    private final KernelHandler exchangeRelayResistanceCommand;
    private final KernelHandler cpS2021222324;
    private final KernelHandler cpS2021;

    /**
     * Constructor to initialize the GPODecisionHandler with the appropriate handlers.
     *
     * @param readRecordCommand the handler for the read record command
     * @param readDataCommand the handler for the read data command
     * @param exchangeRelayResistanceCommand the handler for the exchange relay resistance command
     * @param cpS2021 the handler for the cpS2021 command
     * @param cpS2021222324 the handler for the cpS2021222324 command
     */
    public GPODecisionHandler(KernelHandler readRecordCommand,
                              KernelHandler readDataCommand,
                              KernelHandler exchangeRelayResistanceCommand,
                              KernelHandler cpS2021,
                              KernelHandler cpS2021222324) {
        this.readRecordCommand = readRecordCommand;
        this.readDataCommand = readDataCommand;
        this.exchangeRelayResistanceCommand = exchangeRelayResistanceCommand;
        this.cpS2021 = cpS2021;
        this.cpS2021222324 = cpS2021222324;
    }

    /**
     * Executes the appropriate handler based on the keyword present in the context.
     *
     * @param context the C8Kernel containing the necessary configurations
     * @return the result status of the command execution
     */
    @Override
    public byte execute(C8Kernel context) {
        byte result = 0;
        while (true) {
            // Determine which handler to execute based on the context's keyword
            if (context.getKeyword() == KeywordConstant.RR) {
                result = readRecordCommand.execute(context);
                if(result != StatusConstant.SUCCESS){
                    return result;
                }
            } else if (context.getKeyword() == KeywordConstant.RD) {
                result = readDataCommand.execute(context);
                if(result != StatusConstant.SUCCESS){
                    return result;
                }
            } else if (context.getKeyword() == KeywordConstant.RRP) {
                result = exchangeRelayResistanceCommand.execute(context);
                if(result != StatusConstant.SUCCESS){
                    return result;
                }
            } else if (context.getKeyword() == KeywordConstant.S2021222324) {
                result = cpS2021222324.execute(context);
                if(result != StatusConstant.SUCCESS){
                    return result;
                }
            } else {
                return result;
            }
        }
    }
}
