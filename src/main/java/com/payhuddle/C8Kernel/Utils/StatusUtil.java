/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Utils;

import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Classes.UIRD1;
import com.payhuddle.C8Kernel.Classes.UIRD2;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;

import com.payhuddle.C8Kernel.SignalR.ServerConnection;
import com.payhuddle.C8Kernel.Signals.Signal;
import com.payhuddle.common.Parser.TLVParser;

import java.util.ArrayList;
import java.util.List;

/**
 * The StatusUtil class provides utility methods for handling status updates in the kernel.
 * It interacts with TLV structures, manages kernel decisions, and sends signals.
 */
public class StatusUtil {
    // Static byte arrays for storing various status values
    private static final byte[] errorIndicationValue = new byte[6];
    private static final byte[] opsValue = new byte[8];
    private static final byte[] uird1Value = new byte[22];
    private static final byte[] uird2Value = new byte[22];
    // Kernel decision byte
    private static byte kernelDecision;
    // Instance variables for TLV parsing and status objects
    private final TLVParser tlvParser;
    private final ErrorIndication errorIndication;
    private final OPS ops;
    private UIRD1 uird1;
    private UIRD2 uird2;
    private ServerConnection serverConnection;
    private C8Kernel context;

    /**
     * Constructor to initialize StatusUtil with required components.
     *
     * @param tlvParser       TLV parser for handling TLV data
     * @param errorIndication ErrorIndication instance representing error states
     * @param ops             Outcome Parameter Set (OPS) instance for transaction status
     * @param uird1           User Interface Request Data 1 (UIRD1) instance
     * @param uird2           User Interface Request Data 2 (UIRD2) instance
     */
    public StatusUtil(C8Kernel context, TLVParser tlvParser, ErrorIndication errorIndication, OPS ops, UIRD1 uird1, UIRD2 uird2) {
        this.context = context;
        this.tlvParser = tlvParser;
        this.errorIndication = errorIndication;
        this.ops = ops;
        this.uird1 = uird1;
        this.uird2 = uird2;

    }

    /**
     * Retrieves the kernel decision byte.
     *
     * @return kernel decision byte
     */
    public static byte getKernelDecision() {
        return kernelDecision;
    }

    /**
     * Updates the kernel decision byte.
     *
     * @param kernelDecision the new kernel decision value
     */
    public static void setKernelDecision(byte kernelDecision) {
        StatusUtil.kernelDecision = kernelDecision;
    }

    /**
     * Sets the Error Indication tag in the TLV parser.
     * Tag: '9F8204' (Length: 6)
     */
    public void setErrorIndication() {
        errorIndicationValue[0] = errorIndication.getL1();
        errorIndicationValue[1] = errorIndication.getL2();
        errorIndicationValue[2] = errorIndication.getL3();
        System.arraycopy(errorIndication.getSW(), 0, errorIndicationValue, 3, 2);
        errorIndicationValue[5] = errorIndication.getMsgOnError();
        tlvParser.setTag(TagConstants.ERROR_INDICATION, errorIndicationValue);
    }

    /**
     * Sets the Outcome Parameter Set (OPS) tag in the TLV parser.
     * Tag: '9F8210' (Length: 8)
     */
    public void setOPS() {
        opsValue[0] = ops.getStatus();
        opsValue[1] = ops.getStart();
        opsValue[2] = ops.getOnlineResponseData();
        opsValue[3] = ops.getCVM();
        opsValue[4] = ops.getDataPresent();
        opsValue[5] = ops.getAlterInterfacePreference();
        opsValue[6] = ops.getFieldOffRequest();
        opsValue[7] = ops.getRemovalTimeOut();
        tlvParser.setTag(TagConstants.OUTCOME_PARAM_SET, opsValue);
    }

    /**
     * Sets the User Interface Request Data 1 (UIRD1) tag in the TLV parser.
     */
    public void setUIRD1() {
        uird1Value[0] = uird1.getMsgIdentifier();
        uird1Value[1] = uird1.getStatus();
        System.arraycopy(uird1.getHoldTime(), 0, uird1Value, 2, 3);
        System.arraycopy(uird1.getLangPreference(), 0, uird1Value, 5, 8);
        uird1Value[13] = uird1.getValueQualifier();
        System.arraycopy(uird1.getValue(), 0, uird1Value, 14, 6);
        System.arraycopy(uird1.getCurrencyCode(), 0, uird1Value, 20, 2);
        tlvParser.setTag(TagConstants.UIRD1, uird1Value);
    }

    /**
     * Sets the User Interface Request Data 2 (UIRD2) tag in the TLV parser.
     */
    public void setUIRD2() {
        uird2Value[0] = uird2.getMsgIdentifier();
        uird2Value[1] = uird2.getStatus();
        System.arraycopy(uird2.getHoldTime(), 0, uird2Value, 2, 3);
        System.arraycopy(uird2.getLangPreference(), 0, uird2Value, 5, 8);
        uird2Value[13] = uird2.getValueQualifier();
        System.arraycopy(uird2.getValue(), 0, uird2Value, 14, 6);
        System.arraycopy(uird1.getCurrencyCode(), 0, uird2Value, 20, 2);
        tlvParser.setTag(TagConstants.UIRD2, uird2Value);
    }

    /**
     * Sets a specific bit in OPS Byte 5 to indicate the presence of data.
     *
     * @param bitIndex the bit index (0-7) to set
     */
    public void setOPSByte5(int bitIndex) {
        bitIndex= bitIndex-1;
        if (bitIndex < 0 || bitIndex > 7) {
            throw new IllegalArgumentException("Bit index must be between 0 and 7.");
        }
        opsValue[4] |= (1 << bitIndex);
        ops.setDataPresent(opsValue[4]);
        setOPS();
    }

    /**
     * Sends a concatenated TLV signal to the OUT signal.
     *
     * @param tag Tags to be included in the signal
     */
    public void outSignal(C8Kernel context, String... tag) {
        List<byte[]> tlvList = new ArrayList<>();
        int totalLength = 0;
        for (String t : tag) {
            byte[] tempTLV = tlvParser.getTLV(t);
            if (tempTLV != null) {
                tlvList.add(tempTLV);
                totalLength += tempTLV.length;
            }
        }
        byte[] tempData = new byte[totalLength];
        int index = 0;
        for (byte[] tlv : tlvList) {
            System.arraycopy(tlv, 0, tempData, index, tlv.length);
            index += tlv.length;
        }
        Signal.sendOUT(context, tempData);
    }

    /**
     * Sends data to the OUT signal including discretionary data.
     *
     * @param tag the tags to include in the signal
     */
    public void outSignalWithDiscretionaryData(String... tag) {
        List<byte[]> tlvList = new ArrayList<>();
        int totalLength = 0;
        for (String t : tag) {
            byte[] tempTLV = tlvParser.getTLV(t);
            if (tempTLV != null) {
                tlvList.add(tempTLV);
                totalLength += tempTLV.length;
            }
        }
        byte[] tempData = new byte[totalLength];
        int index = 0;
        for (byte[] tlv : tlvList) {
            System.arraycopy(tlv, 0, tempData, index, tlv.length);
            index += tlv.length;
        }
        Signal.sendOUT(context, tempData);
    }

    /**
     * Sets a specific bit in the EDA Status byte within C8Kernel.
     *
     * @param bitposition the bit position to set (1-8)
     * @param context     C8Kernel instance
     */
    public void setEDAStatus(int bitposition, C8Kernel context) {
        byte[] edaStatus = context.getDataObject().getEDAStatus();
        edaStatus[0] |= (1 << (bitposition - 1));
        context.getDataObject().setEDAStatus(edaStatus);
    }

    /**
     * Sends a message signal containing TLV data.
     *
     * @param tag Tag to include in the message signal
     */
    public void msgSignal(String tag) {
        byte[] tempData = tlvParser.getTLV(tag);
        Signal.sendMSG(tempData);
    }
}

