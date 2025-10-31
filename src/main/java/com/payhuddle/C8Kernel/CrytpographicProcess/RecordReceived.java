/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.CrytpographicProcess;


import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.Logging.LogType;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.ProcessCData;
import com.payhuddle.common.Parser.TLVParser;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * RecordReceived class processes a received record by decrypting it
 * and performing necessary cryptographic checks.
 * <p>
 * Reference: C-8 Kernel_8 book (V1.1) Section 7.2.4 & EMV Book E (V1.0)
 */

public class RecordReceived {
    private TLVParser tlvParser;
    private C8Kernel context;
    private ProcessCData processCData;  // Data specific to the current cryptographic process
    private CryptoResponse cryptoResponse; // Stores the result of the record processing


    /**
     * Constructor to initialize RecordReceived with CloudContext.
     * This also initializes ProcessCData, CryptoResponse, and AESUtils.
     *
     * @param context The CloudContext object for the current session.
     */
    public RecordReceived(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();
        this.cryptoResponse = context.getCryptoResponse();
        this.tlvParser = context.getTlvParser();
    }

    /**
     * Executes the decryption and processing of a received record.
     *
     * @param recordData The byte array representing the data of the received record.
     * @param signedFlag A flag indicating whether the data is signed.
     *                   This flag affects how the decrypted data is handled.
     * @return CryptoResponse object containing the decrypted record or an error status if processing fails.
     */
    public CryptoResponse execute(byte[] recordData, boolean signedFlag) {
        context.logData("[RecordReceived] Processing Received Record", LogType.INFO);

        byte[] inputTempData = new byte[recordData.length - 2];  // Temporary buffer for input data minus first 4 bytes
        byte[] tempData = new byte[0];  // Holds the decrypted and processed data
        // Check if the record starts with the specific byte 0xDA (indicating a valid record format)
        if (recordData[0] == (byte) 0xDA) {
            boolean sessionKeyRecovered = processCData.isSessionKeysRecovered();
            context.logData("[RecordReceived] Session Key  Recovered : " + sessionKeyRecovered, LogType.DEBUG);
            // Ensure that session keys have been successfully recovered
            if (processCData.isSessionKeysRecovered()) {
                context.logData("[RecordReceived] Session Keys Recovered - Proceeding with Decryption", LogType.INFO);
                // Initialize CMC (Cryptogram Message Code) and fetch the session key
                byte[] cmc = processCData.getCmc();

                byte[] skc = processCData.getsKC();  // Session key for decryption
                byte[] value = new byte[]{(byte) 0xFF, (byte) 0xFF};  // Threshold value for CMC comparison
                // Copy the relevant data from recordData, excluding the first two and last two bytes
                System.arraycopy(recordData, 2, inputTempData, 0, recordData.length - 2);
                // Compare CMC with a pre-defined value, ensuring it is less than 0xFFFF
                int result = Arrays.compare(cmc, value);
                if (result < 0) {
                    try {
                        System.out.print("Response Input : " + CommonUtil.bytesToHex(inputTempData));
                        context.logData("[RecordReceived] Decrypting Record Data using AES-CTR", LogType.INFO);
                        // Decrypt the record data using AES-CTR (Counter Mode) decryption
                        Map<String, byte[]> requestMap = new HashMap<>();
                        requestMap.put("SKC", skc);
                        requestMap.put("CMC", cmc);
                        requestMap.put("msg", inputTempData);
                        context.crypto("AESCTRDecrypt", requestMap);
                        byte[] decryptData = (byte[]) context.getCryptoRequest();
                        // Prepare the final data with a header byte (0x70) and length of decrypted data
                        tempData = new byte[decryptData.length + 2];
                        tempData[0] = (byte) 0x70;  // Header byte
                        tempData[1] = (byte) decryptData.length;  // Length of decrypted data
                        // Copy decrypted data into the final tempData array
                        System.arraycopy(decryptData, 0, tempData, 2, decryptData.length);
                        context.logData("[RecordReceived] Decrypted Data : " + CommonUtil.bytesToHex(decryptData), LogType.DEBUG);
                        cmc[1] += 1;
                        processCData.setCmc(cmc);

                        context.logData("[RecordReceived] Parsing Decrypted Card Response", LogType.INFO);
                        if (tlvParser.parseAndStoreCardResponse(tempData)) {
                            context.logData("[RecordReceived] Record Decryption Successful", LogType.SUCCESS);
                            cryptoResponse.setRecordDecrypted(tempData);
                            cryptoResponse.setRecordDecryptedResult(true);
                            return cryptoResponse;
                        } else {
                            context.logData("[RecordReceived] Failed to Parse Card Response", LogType.ERROR);
                            cryptoResponse.setRecordDecryptedResult(false);
                            return cryptoResponse;
                        }

                    } catch (Exception e) {
                        context.logData("[RecordReceived] Exception during decryption: " + e.getMessage(), LogType.ERROR);
                        throw new RuntimeException(e);  // Handle any decryption failures
                    }
                } else {
                    context.logData("[RecordReceived] CMC comparison failed", LogType.ERROR);
                    // If CMC comparison fails, mark the process as unsuccessful
                    cryptoResponse.setRecordDecryptedResult(false);
                    return cryptoResponse;
                }
            } else {
                context.logData("[RecordReceived] Session keys not recovered", LogType.ERROR);
                // If session keys are not recovered, mark the process as unsuccessful
                cryptoResponse.setRecordDecryptedResult(false);
                return cryptoResponse;
            }
        }
        // If the signedFlag is true, append the value field of tempData to Signed Records
        if (signedFlag) {
            context.logData("[RecordReceived] Processing Signed Record", LogType.INFO);
            // Extract only the decrypted data (excluding the tag '70' and length)
            byte[] signedRecords = new byte[tempData.length - 2];
            System.arraycopy(tempData, 2, signedRecords, 0, tempData.length - 2);
            // Update CryptoResponse with the extracted signed records
            cryptoResponse.setRecordDecrypted(signedRecords);
        }
        // Return the final CryptoResponse with the decrypted record or failure status
        context.logData("[RecordReceived] Record Processing Completed", LogType.INFO);
        return cryptoResponse;
    }
}