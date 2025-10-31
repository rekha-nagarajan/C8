/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.Utils;

import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Classes.UIRD1;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.common.Parser.TLVParser;

/**
 * The ErrorUtil class provides utility methods to handle error scenarios in the kernel. It updates the status, user interface messages, and outcome
 * parameters accordingly.
 * <p>
 * This class interacts with:
 * ErrorIndication for setting error details.
 * UIRD1 for updating user interface responses.
 * OPS for managing outcome parameters.
 * StatusUtil for coordinating status updates.
 * TLVParser for extracting necessary tag values.
 */
public class ErrorUtil {
    private final StatusUtil statusUtil;
    private final TLVParser tlvParser;
    private final ErrorIndication errorIndication;
    private final OPS ops;
    private final UIRD1 uird1;

    /**
     * Constructs an ErrorUtil instance with required dependencies.
     *
     * @param statusUtil      Utility for managing status updates.
     * @param tlvParser       Parser for extracting TLV-based information.
     * @param errorIndication Object storing error-related details.
     * @param ops             Outcome Parameter Set (OPS) object.
     * @param uird1           User Interface Request Data 1 (UIRD1) object.
     */
    public ErrorUtil(StatusUtil statusUtil, TLVParser tlvParser, ErrorIndication errorIndication, OPS ops, UIRD1 uird1) {
        this.statusUtil = statusUtil;
        this.tlvParser = tlvParser;
        this.errorIndication = errorIndication;
        this.ops = ops;
        this.uird1 = uird1;
    }

    /**
     * Handles a specific error scenario represented by code s202122232425E
     * This method updates the error indication, user interface response, and outcome parameters accordingly.
     * Sets 'Message ID' in UIRD1 to ERROR_OTHER_CARD.
     * Sets 'Status' in UIRD1 to NOT_READY.
     * Ends the application process.
     *
     * @param status The status byte representing the error condition.
     */
    public void s202122232425E(C8Kernel context, byte status) {
        // Update error status
        errorIndication.setL2(status);
        // Set User Interface Response
        uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
        uird1.setStatus(StatusConstant.NOT_READY);
        statusUtil.setUIRD1();
        statusUtil.setErrorIndication();
        // Update outcome parameters
        statusUtil.setOPSByte5(8);
        ops.setStatus(StatusConstant.ENDAPPLICATION);
        ops.setStart(StatusConstant.OPS_NA);
        statusUtil.setOPS();
        // Trigger the output signal for status update
        statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data, TagConstants.UIRD1);
    }

    /**
     * Handles an error scenario that requires ending the application process.
     * This method sets error-related statuses, updates UI messages, and ensures the system correctly signals the end of the application.
     * <p>
     * Sets 'Message ID' in UIRD1 to ERROR_OTHER_CARD.
     * Sets 'Status' in UIRD1 to NOT_READY.
     * Includes 'Hold Time' in UIRD1 (retrieved via TLV parsing).
     * Ends the application process.
     *
     * @param status The status byte representing the error condition.
     */
    public void endApplication(C8Kernel context, byte status) {
        // Update error status
        errorIndication.setL2(status);
        statusUtil.setErrorIndication();
        // Set outcome parameters to indicate application termination
        ops.setStatus(StatusConstant.ENDAPPLICATION);
        ops.setStart(StatusConstant.OPS_NA);
        statusUtil.setOPSByte5(8);
        // Update User Interface Response
        uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
        uird1.setStatus(StatusConstant.NOT_READY);
        uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
        // Apply updates and trigger output signal
        statusUtil.setOPS();
        statusUtil.setUIRD1();
    }
}