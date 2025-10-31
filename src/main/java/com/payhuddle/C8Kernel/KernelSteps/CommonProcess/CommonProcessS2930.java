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
import com.payhuddle.C8Kernel.Classes.*;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

public class CommonProcessS2930 extends KernelHandler {
    boolean restartMessageAllowed = false;
    byte[] restartIndicator;
    EMVBitsUtil RI;
    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private ErrorUtil errorUtil;
    private DataObject dataObject;
    private ListHandlingUtil listHandling;
    private ErrorIndication errorIndication;
    private OPS ops;
    private UIRD2 uird2;
    private UIRD1 uird1;
    private C8Kernel context;

    @Override
    public byte execute(C8Kernel context) {
        context.logData("[CommonProcessS2930] Starting Common Process S2930 Execution", LogType.INFO);

        this.context=context;
        tlvParser = context.getTlvParser();
        statusUtil = context.getStatusUtil();
        errorUtil = context.getErrorUtil();
        dataObject = context.getDataObject();
        listHandling = context.getListHandling();
        errorIndication = context.getErrorIndication();
        ops = context.getOps();
        uird1 = context.getUird1();
        uird2 = context.getUird2();

        restartIndicator = tlvParser.getTag(TagConstants.Restart_Indicator);
        RI = new EMVBitsUtil(tlvParser, restartIndicator);
        EMVBitsUtil KC = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.KERNEL_CONFIGURATION));
        EMVBitsUtil TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));

        if (KC.checkBit(1, 4)) {
            context.logData("[CommonProcessS2930] Resetting TVR bit 1,3", LogType.DEBUG);
            TVR.resetBit(TagConstants.TVR, 1, 3);
        }
        //Build Data Record and Discretionary Data
        /* SET 'Data Record Present' in Outcome Parameter Set
        'Msg On Error' in Error Indication := N/A
        CreateDataRecord ()
        CreateDiscretionaryData ()*/
        context.logData("[CommonProcessS2930] Building Data Record and Discretionary Data", LogType.INFO);
        errorIndication.setMsgOnError(StatusConstant.EI_NA);
        statusUtil.setErrorIndication();
        //Create Data Record and Discretionary Data
        listHandling.createDataRecord(context);
        listHandling.createDiscretionaryData(context);        //IsNotEmpty(TagOf(Restart Indicator)) AND('Restart Requested' in Restart Indicator = RESTART) ?
        if (restartIndicator != null && !(RI.checkBit(1, 6) && !RI.checkBit(1, 5))) {
            context.logData("[CommonProcessS2930] Restart Indicator present - proceeding with S2930C", LogType.INFO);
            //s2930C
            s2930C(context);
        } else {
            context.logData("[CommonProcessS2930] No restart requested - setting up UIRD", LogType.INFO);
            uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
            uird2.setHoldTime(new byte[]{0x00, 0x00, 0x00});
            uird1.setStatus(StatusConstant.NOT_READY);
            uird2.setStatus(StatusConstant.READY_TO_READ);

            //'Message ID' in Restart Indicator â‰  '00
            if (restartIndicator[1] != 0x00 && checkMsgID(restartIndicator[1])) {
                context.logData("[CommonProcessS2930] Valid Message ID found in Restart Indicator", LogType.DEBUG);
                uird1.setMsgIdentifier(restartIndicator[1]);
                uird2.setMsgIdentifier(restartIndicator[1]);
            } else {
                context.logData("[CommonProcessS2930] Invalid Message ID - using TRYAGAIN", LogType.DEBUG);
                uird1.setMsgIdentifier(StatusConstant.TRYAGAIN);
                uird2.setMsgIdentifier(StatusConstant.TRYAGAIN);
            }
            statusUtil.setUIRD1();
            statusUtil.setUIRD2();
            //s2930B()
            s2930B();
        }

        context.logData("[CommonProcessS2930] Common Process S2930 Completed", LogType.INFO);
        return 0;
    }

    /**
     * End Application and Update the OPS
     * Send OUT Signal
     */
    private void s2930B() {
        context.logData("[CommonProcessS2930] S2930B - End Application", LogType.INFO);
        ops.setStatus(StatusConstant.ENDAPPLICATION);
        ops.setStart(StatusConstant.STARTB);
        statusUtil.setOPSByte5(8);
        statusUtil.setOPSByte5(7);
        statusUtil.setOPSByte5(5);
        statusUtil.setOPS();

        //Send OUT
        statusUtil.outSignalWithDiscretionaryData(TagConstants.OUTCOME_PARAM_SET, TagConstants.Data_Record, TagConstants.Discretionary_Data, TagConstants.UIRD1, TagConstants.UIRD2);

    }

    /**
     * Not Ready and Update The UIRD1, OPS
     */
    private void s2930C(C8Kernel context) {
        context.logData("[CommonProcessS2930] S2930C - Processing Restart Request", LogType.INFO);
        uird1.setStatus(StatusConstant.NOT_READY);
        ops.setDataPresent((byte) 0x80);
        statusUtil.setOPS();
        statusUtil.setUIRD1();

        byte[] cid = tlvParser.getTag(TagConstants.CID);
        byte kernelDecision = dataObject.getKernelDecision();
        if (cid[0] == (byte) 0x40 && kernelDecision == StatusConstant.ACCEPT) {
            context.logData("[CommonProcessS2930] CID=40 and Decision=ACCEPT - Approving", LogType.INFO);
            //s2930D
            approve();
        } else {
            context.logData("[CommonProcessS2930] Proceeding with S2930E", LogType.DEBUG);
            s2930E(context);
        }

    }

    /**
     * Approves the transaction and updates statuses
     * s2930D
     */
    private void approve() {
        context.logData("[CommonProcessS2930] S2930D - Transaction Approved", LogType.SUCCESS);
        ops.setStatus(StatusConstant.APPROVED);
        uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
        if (ops.getCVM() == StatusConstant.OBTAINSIGNATURE) {
            context.logData("[CommonProcessS2930] CVM requires signature", LogType.DEBUG);
            uird1.setMsgIdentifier(StatusConstant.APPROVED_SIGN);
        } else {
            uird1.setMsgIdentifier(StatusConstant.UIRD_APPROVED);
        }
        statusUtil.setOPS();
        statusUtil.setUIRD1();
        s2930G();
    }

    /**
     * Handles transaction approval or online request
     * s2930E
     */
    private void s2930E(C8Kernel context) {
        context.logData("[CommonProcessS2930] S2930E - Evaluating Transaction Status", LogType.INFO);
        byte[] cid = tlvParser.getTag(TagConstants.CID);
        byte kernelDecision = dataObject.getKernelDecision();
        boolean isCidValid = (cid[0] == (byte) 0x80 && kernelDecision != (byte) 0x00) || (cid[0] != (byte) 0x00 && kernelDecision == (byte) 0x80);
        if (isCidValid) {
            context.logData("[CommonProcessS2930] CID valid for online request", LogType.INFO);
            setOnlineRequest();
        } else {
            context.logData("[CommonProcessS2930] Handling transaction type", LogType.DEBUG);
            handleTransactionType();
        }
    }

    /**
     * Declines the transaction and updates statuses
     * S2930F
     */
    private void declineTransaction() {
        context.logData("[CommonProcessS2930] S2930F - Transaction Declined", LogType.WARNING);
        ops.setStatus(StatusConstant.DECLINED);
        uird1.setHoldTime(new byte[]{0x00, 0x00, 0x00});
        uird1.setMsgIdentifier(StatusConstant.UIRD_DECLINED);
        statusUtil.setOPS();
        statusUtil.setUIRD1();
        s2930G();
    }

    /**
     * s2930G
     */
    private void s2930G() {
        context.logData("[CommonProcessS2930] S2930G - Finalizing and Sending Output Signal", LogType.INFO);
        ops.setStart(StatusConstant.OPS_NA);
        statusUtil.setOPS();
        statusUtil.outSignalWithDiscretionaryData(TagConstants.OUTCOME_PARAM_SET, TagConstants.Data_Record,
                TagConstants.Discretionary_Data, TagConstants.UIRD1);
    }

    /**
     * Checks if the transaction type is valid
     *
     * @param trxType
     * @return
     */
    private boolean isTransactionTypeValid(byte trxType) {
        return trxType == (byte) 0x01 || trxType == (byte) 0x17 || trxType == (byte) 0x00 || trxType == (byte) 0x09;
    }

    /**
     * Handles different transaction types
     */
    private void handleTransactionType() {
        context.logData("[CommonProcessS2930] Handling Transaction Type", LogType.INFO);
        byte[] trxType = tlvParser.getTag(TagConstants.TRANSACTION_TYPE);
        if (isTransactionTypeValid(trxType[0])) {
            context.logData("[CommonProcessS2930] Transaction type is valid", LogType.DEBUG);
            byte[] restartIndicator = tlvParser.getTag(TagConstants.Restart_Indicator);
            if (restartIndicator != null) {
                context.logData("[CommonProcessS2930] Restart Indicator present - proceeding with S2930I", LogType.DEBUG);
                s2930I();
            } else {
                context.logData("[CommonProcessS2930] No Restart Indicator - declining transaction", LogType.INFO);
                declineTransaction();
            }
        } else {
            context.logData("[CommonProcessS2930] Invalid transaction type - ending application", LogType.WARNING);
            endApplication();
        }
    }

    /**
     * Ends the application and updates statuses
     */
    private void endApplication() {
        context.logData("[CommonProcessS2930] Ending Application", LogType.INFO);
        ops.setStatus(StatusConstant.ENDAPPLICATION);
        uird1.setHoldTime(new byte[]{0x00, 0x00, 0x00});
        uird1.setMsgIdentifier(StatusConstant.CLEAR_DISPLAY);
        statusUtil.setOPS();
        statusUtil.setUIRD1();
        s2930G();
    }

    /**
     * Handles Restart Indicator and interfaces
     */
    private void s2930I() {
        context.logData("[CommonProcessS2930] S2930I - Checking Restart Indicator Bits", LogType.INFO);
        if (RI.checkBit(1, 6) && RI.checkBit(1, 5)) {
            context.logData("[CommonProcessS2930] Try another interface requested", LogType.INFO);
            tryAnotherInterface();
        } else {
            context.logData("[CommonProcessS2930] Proceeding with S2930J", LogType.DEBUG);
            s2930J();
        }
    }

    /**
     * Try another interface and updates statuses
     */
    private void tryAnotherInterface() {
        context.logData("[CommonProcessS2930] Setting Try Another Interface Status", LogType.INFO);
        ops.setStatus(StatusConstant.TRYANOTHERINTERFACE);
        statusUtil.setOPS();
        if (RI.checkBit(1, 1) || RI.checkBit(1, 2)) {
            context.logData("[CommonProcessS2930] Setting alternate interface preference", LogType.DEBUG);
            ops.setAlterInterfacePreference(restartIndicator[1]);
        }
        if (restartIndicator[1] != 0x00 && checkMsgID(restartIndicator[1])) {
            uird1.setMsgIdentifier(restartIndicator[1]);
        } else {
            uird1.setMsgIdentifier(StatusConstant.TRYANOTHERINTERFACE);
        }
        uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
        statusUtil.setUIRD1();
        s2930G();
    }

    private void s2930J() {
        context.logData("[CommonProcessS2930] S2930J - Setting Declined Status", LogType.INFO);
        ops.setStatus(StatusConstant.DECLINED);
        statusUtil.setOPS();
        if (restartIndicator[1] != 0x00 && checkMsgID(restartIndicator[1])) {
            uird1.setMsgIdentifier(restartIndicator[1]);
        } else {
            uird1.setMsgIdentifier(StatusConstant.DECLINED);
        }
        uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
        statusUtil.setUIRD1();
        s2930G();
    }

    private boolean checkMsgID(byte restartIndicator) {
        //0x21-Try Again
        //0x18-Try Another Interface
        //0x20-See phone
        byte[] allowedMsgIDs = {0x21, 0x18, 0x20};
        for (byte msgID : allowedMsgIDs) {
            if (msgID == restartIndicator) {
                restartMessageAllowed = true;
                break;
            }
        }
        return restartMessageAllowed;
    }

    private void s2930H(byte status) {
        errorUtil.endApplication(context,status);

    }

    /**
     * Sets online request status and updates UIRD1
     */
    private void setOnlineRequest() {
        context.logData("[CommonProcessS2930] Setting Online Request Status", LogType.INFO);
        ops.setStatus(StatusConstant.ONLINEREQUEST);
        uird1.setHoldTime(new byte[]{0x00, 0x00, 0x00});
        uird1.setMsgIdentifier(StatusConstant.AUTHORISING_PLEASE_WAIT);
        statusUtil.setOPS();
        statusUtil.setUIRD1();
        s2930G();
    }

}