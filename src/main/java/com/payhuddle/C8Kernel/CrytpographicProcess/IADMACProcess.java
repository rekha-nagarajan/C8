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

import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.Logging.LogType;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.ProcessCData;

import java.util.HashMap;
import java.util.Map;


public class IADMACProcess {
    private C8Kernel context;
    private ProcessCData processCData;
    private CryptoResponse cryptoResponse;

    /**
     * Constructs an IADMACProcess instance using the provided CloudContext.
     * Initializes the necessary components for processing IAD MAC.
     *
     * @param context The CloudContext object containing required data and utilities.
     */
    public IADMACProcess(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();
        this.cryptoResponse = context.getCryptoResponse();
        context.logData("[IAD MAC Process] Instance created successfully", LogType.INFO);
    }

    /**
     * Processes the given input data to generate and validate the IAD MAC (Message Authentication Code).
     * It uses the session key from the ProcessCData object to generate and decrypt the MAC.
     * Updates the CryptoResponse with the result of the MAC processing.
     *
     * @param inputData The data to be processed for generating the MAC.
     * @return The updated CryptoResponse object containing the result of the MAC processing.
     */
    public CryptoResponse processIADMAC(byte[] inputData) {
        context.logData("[IAD MAC Process] Starting IAD MAC processing", LogType.INFO);
        context.logData("[IAD MAC Process] Input data: " + CommonUtil.bytesToHex(inputData), LogType.DEBUG);

        // Retrieve the session key from ProcessCData.
        byte[] ski = processCData.getsKI();
        context.logData("[IAD MAC Process] SKI retrieved: " + CommonUtil.bytesToHex(ski), LogType.DEBUG);

        // Variable to hold the generated MAC.
        byte[] macData;

        if (processCData.isSessionKeysRecovered()) {
            context.logData("[IAD MAC Process] Session keys recovered, proceeding with MAC generation", LogType.DEBUG);

            Map<String, byte[]> requestMap = new HashMap<>();
            requestMap.put("SKI", ski);
            requestMap.put("value", inputData);

            // Generate MAC using AES-CMAC.
            context.logData("[IAD MAC Process] Generating MAC using AES-CMAC", LogType.DEBUG);
            context.crypto("AESCMAC", requestMap);
            macData = (byte[]) context.getCryptoRequest();

            context.logData("[IAD MAC Process] Generated MAC: " + CommonUtil.bytesToHex(macData), LogType.DEBUG);

            requestMap = new HashMap<>();
            requestMap.put("SKI", ski);
            requestMap.put("value", macData);

            // Decrypt the generated MAC using AES-CBC.
            context.logData("[IAD MAC Process] Decrypting MAC using AES-CBC", LogType.DEBUG);
            context.crypto("AESCBCDecrypt", requestMap);
            byte[] decryptedData = (byte[]) context.getCryptoRequest();

            context.logData("[IAD MAC Process] Decrypted data: " + CommonUtil.bytesToHex(decryptedData), LogType.DEBUG);

            byte[] iadMAC = new byte[8];
            System.arraycopy(decryptedData, 0, iadMAC, 0, 8);

            // Log the decrypted MAC data for debugging purposes.
            context.logData("[IAD MAC Process] IAD MAC (8 bytes): " + CommonUtil.bytesToHex(iadMAC), LogType.DEBUG);

            // Set the decrypted MAC in CryptoResponse and mark processing as successful.
            cryptoResponse.setIADMAC(iadMAC);
            cryptoResponse.setIADMACOK(true);

            context.logData("[IAD MAC Process] IAD MAC processing: SUCCESSFUL", LogType.SUCCESS);
        } else {
            // If session keys are not recovered, indicate MAC processing failure.
            context.logData("[IAD MAC Process] Session keys NOT recovered, MAC processing cannot proceed", LogType.ERROR);
            cryptoResponse.setIADMACOK(false);
            context.logData("[IAD MAC Process] IAD MAC processing: FAILED", LogType.ERROR);
        }

        context.logData("[IAD MAC Process] IAD MAC processing completed", LogType.INFO);
        return cryptoResponse;
    }
}