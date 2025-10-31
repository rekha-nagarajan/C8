/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.AbstractClass;

import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;

/**
 * The EDADecisionHandler class handles the decision logic for EDA (Extended Data Authentication).
 * It determines which handler to execute based on the keyword present in the context.
 */
public class EDADecisionHandler extends KernelHandler {
    private final KernelHandler writeDataCommand;
    private final KernelHandler cpS2930;

    /**
     * Constructor to initialize the EDADecisionHandler with the appropriate handlers.
     *
     * @param writeDataCommand the handler for the write data command
     * @param cpS2930 the handler for the cpS2930 command
     */
    public EDADecisionHandler(KernelHandler writeDataCommand, KernelHandler cpS2930) {
        this.writeDataCommand = writeDataCommand;
        this.cpS2930 = cpS2930;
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
        if (context.getKeyword() == KeywordConstant.s2930) {
            result = cpS2930.execute(context);
        } else if (context.getKeyword() == KeywordConstant.WRITE_DATA_COMMAND) {
            result = writeDataCommand.execute(context);
        }
        return result;
    }
}
