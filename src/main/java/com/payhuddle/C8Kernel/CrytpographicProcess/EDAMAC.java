/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 30, 2025
 *  Changes: Added comprehensive logging throughout the class
 *           Updated all logData calls to include LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.CrytpographicProcess;


import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.ProcessCData;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.Logging.LogType;


import java.util.HashMap;
import java.util.Map;


public class EDAMAC {

    private final ProcessCData processCData;
    private final CryptoResponse cryptoResponse;
    private C8Kernel context;

    /**
     * Constructs an EDAMAC instance with the provided CloudContext.
     *
     * @param context The CloudContext object containing necessary data and utilities.
     */
    public EDAMAC(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();
        this.cryptoResponse = context.getCryptoResponse();
        context.logData("[EDAMAC] Instance created successfully", LogType.INFO);
    }

    /**
     * Validates the provided EDA MAC (Message Authentication Code) against the calculated MAC.
     *
     * @param value  The data to be included in the MAC validation.
     * @param edaMAC The MAC to be validated.
     * @return The updated CryptoResponse object with the result of the MAC validation.
     */
    public CryptoResponse sendMAC(byte[] value, byte[] edaMAC) {
        context.logData("[EDAMAC] Starting EDA MAC validation", LogType.INFO);
        context.logData("[EDAMAC] Input value: " + CommonUtil.bytesToHex(value), LogType.DEBUG);
        context.logData("[EDAMAC] EDA MAC: " + CommonUtil.bytesToHex(edaMAC), LogType.DEBUG);

        // Create the enhanced data message to be validated by prepending a fixed byte array.
        byte[] temp = {0x00, 0x00};
        byte[] enhancedDataMessageToBeValidated = new byte[value.length + temp.length];

        System.arraycopy(temp, 0, enhancedDataMessageToBeValidated, 0, temp.length);
        System.arraycopy(value, 0, enhancedDataMessageToBeValidated, temp.length, value.length);

        context.logData("[EDAMAC] EDA MAC Input: " + CommonUtil.bytesToHex(enhancedDataMessageToBeValidated), LogType.DEBUG);

        boolean result;
        if (!processCData.isSessionKeysRecovered()) {
            // Session keys are not recovered, MAC validation cannot be performed.
            context.logData("[EDAMAC] Session keys NOT recovered, MAC validation cannot proceed", LogType.ERROR);
            result = false;
        } else {
            context.logData("[EDAMAC] Session keys recovered, proceeding with MAC validation", LogType.DEBUG);
            // Validate the MAC using the enhanced data message.
            result = validateMAC(enhancedDataMessageToBeValidated, edaMAC);
        }

        // Set the result of the MAC validation in the CryptoResponse object.
        cryptoResponse.setEDAMACResult(result);

        if (result) {
            context.logData("[EDAMAC] EDA MAC validation: PASSED", LogType.SUCCESS);
        } else {
            context.logData("[EDAMAC] EDA MAC validation: FAILED", LogType.ERROR);
        }

        context.logData("[EDAMAC] Validation completed", LogType.INFO);
        return cryptoResponse;
    }

    /**
     * Validates the MAC of the enhanced data message.
     *
     * @param enhancedDataMessageToBeValidated The data message including fixed prefix to validate.
     * @param edaMAC                           The MAC to be compared against the calculated MAC.
     * @return true if the provided MAC matches the calculated MAC, false otherwise.
     */
    public boolean validateMAC(byte[] enhancedDataMessageToBeValidated, byte[] edaMAC) {
        context.logData("[EDAMAC] Calculating MAC using AES-CMAC", LogType.DEBUG);

        // Calculate the MAC using AES-CMAC with the session key.
        byte[] ski = processCData.getsKI();
        context.logData("[EDAMAC] SKI: " + CommonUtil.bytesToHex(ski), LogType.DEBUG);

        Map<String, byte[]> requestMap = new HashMap<>();
        requestMap.put("SKI", ski);
        requestMap.put("value", enhancedDataMessageToBeValidated);

        context.crypto("AESCMAC", requestMap);
        byte[] calculatedMAC = (byte[]) context.getCryptoRequest();

        context.logData("[EDAMAC] Calculated MAC: " + CommonUtil.bytesToHex(calculatedMAC), LogType.DEBUG);
        context.logData("[EDAMAC] Expected MAC: " + CommonUtil.bytesToHex(edaMAC), LogType.DEBUG);

        // Compare the provided MAC with the calculated MAC.
        boolean result = CommonUtil.byteArrayEquals(edaMAC, calculatedMAC);

        if (result) {
            context.logData("[EDAMAC] MAC comparison: MATCH", LogType.SUCCESS);
        } else {
            context.logData("[EDAMAC] MAC comparison: MISMATCH", LogType.ERROR);
        }

        return result;
    }
}