/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 30, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps.CommonProcess;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Signals.Signal;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

/**
 * Class CommonProcessS2021222324 extends KernelHandler to process various
 * operations based on the current status of the system.
 */
public class CommonProcessS2021222324 extends KernelHandler {
    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private ErrorIndication errorIndication;
    private OPS ops;

    //S2021222324-A
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[CommonProcessS2021222324] Starting Common Process S2021222324 Execution", LogType.INFO);

        tlvParser = context.getTlvParser();
        statusUtil = context.getStatusUtil();
        errorIndication = context.getErrorIndication();
        ops = context.getOps();

        if (context.getDataStorage().isEnabled) {
            context.logData("[CommonProcessS2021222324] Data storage enabled - handling data storage commands", LogType.INFO);
            handleDataStorageEnabled(context);
        } else {
            context.logData("[CommonProcessS2021222324] Data storage not enabled - checking next command", LogType.DEBUG);
            if (context.getDataObject().getNextCmd() == StatusConstant.NONE) {
                context.logData("[CommonProcessS2021222324] Next command is NONE - proceeding with S2021222324D", LogType.INFO);
                s2021222324D(context);
            } else if (context.getDataObject().getNextCmd() == StatusConstant.READRECORD) {
                context.logData("[CommonProcessS2021222324] Next command is READ RECORD", LogType.INFO);
                //ReadRecord
                context.setKeyword(KeywordConstant.RR);

            }
        }

        context.logData("[CommonProcessS2021222324] Common Process S2021222324 Completed", LogType.INFO);
        return nextHandler.execute(context);
    }

    /**
     * Processes commands when data storage is enabled.
     *
     * @param context Kernel execution context
     */
    private void handleDataStorageEnabled(C8Kernel context) {
        switch (context.getDataObject().getNextCmd()) {
            case StatusConstant.READDATA -> {
                context.logData("[CommonProcessS2021222324] Setting keyword to READ DATA", LogType.DEBUG);
                context.setKeyword(KeywordConstant.RD);
            }
            case StatusConstant.READRECORD -> {
                context.logData("[CommonProcessS2021222324] Processing READ RECORD", LogType.INFO);
                processReadRecord(context);
            }
            case StatusConstant.NONE -> {
                context.logData("[CommonProcessS2021222324] Processing NONE command", LogType.INFO);
                processNone(context);
            }
        }
    }

    /**
     * Handles the "READRECORD" status command by transferring known data
     * from "tagsToReadYet" to "dataToSend" and updating the context.
     *
     * @param context Kernel execution context
     */
    private void processReadRecord(C8Kernel context) {
        context.logData("[CommonProcessS2021222324] Adding known data from Tags To Read Yet to Data To Send", LogType.INFO);
        //Add known data listed in Tags To Read Yet to Data To Send
        for (byte[] b : context.getDataStorage().tagsToReadYet) {
            byte[] tagValue = tlvParser.getTag(CommonUtil.bytesToHex(b));
            if (tagValue != null) {
                byte[] value = tlvParser.getTLV(CommonUtil.bytesToHex(b));
                ListHandlingUtil.addToList(value, context.getDataStorage().dataToSend);
                context.getDataStorage().tagsToReadYet.remove(b);
            }
        }

        //IsNotEmptyList(Data To Send) AND IsEmptyList(Tags To ReadYet) ?
        if (!context.getDataStorage().dataToSend.isEmpty() && context.getDataStorage().tagsToReadYet.isEmpty()) {
            context.logData("[CommonProcessS2021222324] Data To Send not empty and Tags To Read Yet is empty - sending DEK signal", LogType.INFO);
            //DEK Signal
            byte[] dataToSend = tlvParser.getTag(TagConstants.Data_To_Send);

            //DEK(Data To Send)
            Signal.DEKSignal(dataToSend);

            //Initialise(Data To Send)
            ListHandlingUtil.initialise(context.getDataStorage().dataToSend);
        }
        //ReadRecord
        context.setKeyword(KeywordConstant.RR);
    }

    /**
     * Handles the "NONE" status command by checking specific conditions
     * and transitioning to the appropriate state.
     *
     * @param context Kernel execution context
     */
    private void processNone(C8Kernel context) {
        context.logData("[CommonProcessS2021222324] Processing NONE - checking Proceed To First Write Flag", LogType.INFO);
        byte[] proceedToFirstWriteFlag = tlvParser.getTag(TagConstants.Proceed_To_First_Write_Flag);
        if (proceedToFirstWriteFlag == null) {
            context.logData("[CommonProcessS2021222324] Proceed To First Write Flag is null - adding to Data Needed", LogType.DEBUG);
            byte[] proceedToWriteFlagTagBytes = CommonUtil.hexToByteArray(TagConstants.Proceed_To_First_Write_Flag);

            //AddToList(TagOf(Proceed To First Write Flag), Data Needed)
            ListHandlingUtil.addToList(proceedToWriteFlagTagBytes, context.getDataStorage().dataNeeded);
            s2021222324B(context);
        } else {
            context.logData("[CommonProcessS2021222324] Proceed To First Write Flag present - proceeding with S2021222324C", LogType.DEBUG);
            s2021222324C(context);
        }
    }

    /**
     * Handles conditions when transitioning based on the presence of specific
     * tag values related to transaction data.
     *
     * @param context Kernel execution context
     */
    private void s2021222324D(C8Kernel context) {
        context.logData("[CommonProcessS2021222324] S2021222324D - Checking transaction data", LogType.INFO);

        byte[] amtAuthorised = tlvParser.getTag(TagConstants.AMOUNT_AUTH_NUMERIC);
        byte[] transDate = tlvParser.getTag(TagConstants.TRANSACTION_DATE);
        //IsNotEmptyList(TagOf(Amount, Authorised (Numeric))) AND IsNotEmpty(TagOf(Transaction Date))
        if (amtAuthorised == null && transDate == null) {
            context.logData("[CommonProcessS2021222324] Transaction data missing - ending application", LogType.ERROR);
            ops.setStatus(StatusConstant.ENDAPPLICATION);
            errorIndication.setL3(StatusConstant.TRANSACTION_DATA_MISSING);
            errorIndication.setMsgOnError(StatusConstant.EI_NA);
            statusUtil.setOPS();
            statusUtil.setErrorIndication();

            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);
        } else {
            context.logData("[CommonProcessS2021222324] Transaction data present - proceeding with S202122232425", LogType.INFO);
            context.setKeyword(KeywordConstant.S202122232425);
        }

    }

    /**
     * Handles processing when the first write flag is present and valid.
     *
     * @param context Kernel execution context
     */
    private void s2021222324C(C8Kernel context) {
        context.logData("[CommonProcessS2021222324] S2021222324C - Checking Proceed To First Write Flag value", LogType.INFO);
        byte[] proceedToFirstWriteFlag = tlvParser.getTag(TagConstants.Proceed_To_First_Write_Flag);
        if (tlvParser.isTagPresent(TagConstants.Proceed_To_First_Write_Flag) && proceedToFirstWriteFlag[0] == 0x00) {
            context.logData("[CommonProcessS2021222324] Proceed To First Write Flag is 0x00 - proceeding with S2021222324B", LogType.DEBUG);
            s2021222324B(context);
        } else {
            context.logData("[CommonProcessS2021222324] Proceed To First Write Flag is not 0x00 - proceeding with S2021222324D", LogType.DEBUG);
            s2021222324D(context);
        }
    }

    /**
     * Transitions the system to the state for the first write operation,
     * updating lists and setting context as needed.
     *
     * @param context Kernel execution context
     */
    private void s2021222324B(C8Kernel context) {
        context.logData("[CommonProcessS2021222324] S2021222324B - Preparing for first write operation", LogType.INFO);
        //Add known data listed in Tags To Read Yet to Data To Send
        for (byte[] b : context.getDataStorage().tagsToReadYet) {
            byte[] tagValue = tlvParser.getTag(CommonUtil.bytesToHex(b));
            if (tagValue != null) {
                byte[] value = tlvParser.getTLV(CommonUtil.bytesToHex(b));
                ListHandlingUtil.addToList(value, context.getDataStorage().dataToSend);
                context.getDataStorage().tagsToReadYet.remove(b);
            }
        }
        if (!context.getDataStorage().dataNeeded.isEmpty() || context.getDataStorage().dataToSend.isEmpty() && context.getDataStorage().tagsToReadYet.isEmpty()) {
            context.logData("[CommonProcessS2021222324] Sending DEK signal with Data To Send and Data Needed", LogType.INFO);

            //DEK(Data To Send, Data Needed)

            byte[] dataToSend = tlvParser.getTag(TagConstants.Data_To_Send);
            byte[] dataNeeded = tlvParser.getTag(TagConstants.Data_Needed);

            byte[] tempData = new byte[dataToSend.length + dataNeeded.length];
            System.arraycopy(dataToSend, 0, tempData, 0, dataToSend.length);
            System.arraycopy(dataNeeded, 0, tempData, dataToSend.length, dataNeeded.length);

            Signal.DEKSignal(tempData);

            //Initialise(Data To Send)
            //Initialise(Data Needed)
            ListHandlingUtil.initialise(context.getDataStorage().dataToSend);
            ListHandlingUtil.initialise(context.getDataStorage().dataNeeded);
            //start timer(Time Out Value)
            context.logData("[CommonProcessS2021222324] Starting timer and setting First Write Flag", LogType.DEBUG);
            CommonUtil.startTimer();
            //First Write Flag
            context.setKeyword(KeywordConstant.FirstWriteFlag);
        }
    }
}