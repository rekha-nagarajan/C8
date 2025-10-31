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


import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;


public class EncryptMessage {
    private C8Kernel context;

    private ProcessCData processCData;
    private CryptoResponse cryptoResponse;

    /**
     * Constructs an EncryptMessage instance using the provided CloudContext.
     * Initializes the necessary components for encryption.
     *
     * @param context The CloudContext object containing required data and utilities.
     */
    public EncryptMessage(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();
        this.cryptoResponse = context.getCryptoResponse();
        context.logData("[EncryptMessage] Instance created successfully", LogType.INFO);
    }

    /**
     * Encrypts the given message using AES in CTR mode with the session key and KMC.
     * Updates the CryptoResponse object with the result of the encryption process.
     *
     * @param msg The message to be encrypted.
     * @return The updated CryptoResponse object containing the result of the encryption process.
     */
    public CryptoResponse execute(byte[] msg) {
        context.logData("[EncryptMessage] Starting message encryption", LogType.INFO);
        context.logData("[EncryptMessage] Message to encrypt: " + CommonUtil.bytesToHex(msg), LogType.DEBUG);

        boolean result = false;

        if (processCData.isSessionKeysRecovered()) {
            context.logData("[EncryptMessage] Session keys recovered, proceeding with encryption", LogType.DEBUG);

            byte[] kmc = processCData.getKmc();
            byte[] thresholdValue = new byte[]{0x7F, (byte) 0xFF};
            byte[] skc = processCData.getsKC();

            context.logData("[EncryptMessage] KMC: " + CommonUtil.bytesToHex(kmc), LogType.DEBUG);
            context.logData("[EncryptMessage] SKC: " + CommonUtil.bytesToHex(skc), LogType.DEBUG);
            context.logData("[EncryptMessage] Threshold value: " + CommonUtil.bytesToHex(thresholdValue), LogType.DEBUG);

            // Compare KMC with threshold value
            int comparisonResult = Arrays.compare(kmc, thresholdValue);
            context.logData("[EncryptMessage] KMC comparison result: " + comparisonResult, LogType.DEBUG);

            if (comparisonResult < 0) {
                context.logData("[EncryptMessage] KMC is below threshold, encryption can proceed", LogType.DEBUG);

                try {
                    // Encrypt the message using AES-CTR mode
                    Map<String, byte[]> requestMap = new HashMap<>();
                    requestMap.put("SKC", skc);
                    requestMap.put("KMC", kmc);
                    requestMap.put("msg", msg);

                    context.logData("[EncryptMessage] Encrypting message using AES-CTR", LogType.DEBUG);
                    context.crypto("AESCTREncrypt", requestMap);
                    byte[] encryptedData = (byte[]) context.getCryptoRequest();

                    context.logData("[EncryptMessage] Encrypted data: " + CommonUtil.bytesToHex(encryptedData), LogType.DEBUG);

                    // Increment KMC value
                    byte[] newKMC = incrementKMC(kmc);
                    context.logData("[EncryptMessage] KMC incremented from " + CommonUtil.bytesToHex(kmc) + " to " + CommonUtil.bytesToHex(newKMC), LogType.DEBUG);

                    // Update ProcessCData with new KMC value
                    processCData.setKmc(newKMC);

                    // Set encryption success status
                    cryptoResponse.setEncryptMSGResult(true);
                    result = true;

                    context.logData("[EncryptMessage] Message encryption: SUCCESSFUL", LogType.SUCCESS);
                } catch (Exception e) {
                    // Handle encryption exceptions
                    context.logData("[EncryptMessage] Encryption failed: " + e.getMessage(), LogType.ERROR);
                    throw new RuntimeException("Encryption failed", e);
                }
            } else {
                context.logData("[EncryptMessage] KMC threshold exceeded, encryption cannot proceed", LogType.WARNING);
            }
        } else {
            context.logData("[EncryptMessage] Session keys NOT recovered, encryption cannot proceed", LogType.ERROR);
        }

        if (!result) {
            // Encryption failed
            context.logData("[EncryptMessage] Message encryption: FAILED", LogType.ERROR);
            cryptoResponse.setEncryptMSGResult(false);
        }

        context.logData("[EncryptMessage] Encryption process completed", LogType.INFO);
        return cryptoResponse;
    }

    /**
     * Increments the KMC value.
     *
     * @param kmc The KMC byte array to be incremented.
     * @return The incremented KMC byte array.
     */
    private byte[] incrementKMC(byte[] kmc) {
        context.logData("[EncryptMessage] Incrementing KMC", LogType.DEBUG);
        // Increment the last byte of KMC
        kmc[1] += 1;
        return kmc;
    }
}