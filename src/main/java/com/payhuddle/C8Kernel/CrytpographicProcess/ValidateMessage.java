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

import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.ProcessCData;
import com.payhuddle.C8Kernel.Constants.C8CloudConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.Logging.LogType;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Class for validating messages in a secure channel protocol.
 * Reference: C-8 Kernel_8 book (V1.1) Section 7.2.9 & EMV Book E (V1.0)
 */

public class ValidateMessage {
    // Holds the session context
    private ProcessCData processCData;    // Data used during the cryptographic process
    private CryptoResponse cryptoResponse;  // Stores the result of message validation
    private C8Kernel context;

    /**
     * Constructor to initialize ValidateMessage with CloudContext.
     *
     * @param context The CloudContext object for the current session.
     */
    public ValidateMessage(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();    // Fetch ProcessCData from context
        this.cryptoResponse = context.getCryptoResponse();  // Fetch CryptoResponse from context
    }

    /**
     * Validates a message based on its type and content.
     * The validation process involves checking the session keys, validating the MAC,
     * and decrypting the message if necessary.
     *
     * @param msgType              The type of the message (e.g., READ/WRITE).
     * @param messageToBeValidated The message data that needs to be validated.
     * @return CryptoResponse        The response object containing the result of validation.
     */
    public CryptoResponse execute(byte msgType, byte[] messageToBeValidated) {
        context.logData("[Validate Message] Validating Message", LogType.INFO);

        boolean result = true;   // Result of the validation process
        byte[] mac = new byte[8]; // MAC extracted from the message
        byte[] tempData = new byte[0]; // Temporary buffer for processing message data
        // Ensure that session keys have been successfully recovered before proceeding
        if (processCData.isSessionKeysRecovered()) {
            context.logData("[Validate Message] Session Keys Recovered - Proceeding with Validation", LogType.INFO);
            // Step 1: Validate the MAC (Message Authentication Code)
            if (messageToBeValidated.length < 8) {
                context.logData("[Validate Message] Invalid message length - less than 8 bytes", LogType.ERROR);
                result = false; // Invalid message if length is less than expected MAC size
            } else {
                context.logData("[Validate Message] Extracting MAC and Message Data", LogType.INFO);
                // Extract the last 8 bytes as the MAC and the rest as the message
                System.arraycopy(messageToBeValidated, messageToBeValidated.length - 8, mac, 0, 8);
                tempData = Arrays.copyOf(messageToBeValidated, messageToBeValidated.length - 8);
                byte[] cmc = processCData.getCmc(); // Fetch the CMC (Cryptogram Message Counter)
                byte[] skc = processCData.getsKC(); // Fetch the session key
                byte[] value = new byte[]{(byte) 0xFF, (byte) 0xFF}; // Threshold for CMC comparison
                // Compare CMC with threshold value to ensure valid state
                int resultValue = Arrays.compare(cmc, value);
                if (resultValue < 0) {
                    try {
                        context.logData("[Validate Message] Generating CMAC for Validation", LogType.INFO);
                        // Step 2: Concatenate the CMC and the message data
                        byte[] concatValue = new byte[cmc.length + tempData.length];
                        System.arraycopy(cmc, 0, concatValue, 0, cmc.length);
                        System.arraycopy(tempData, 0, concatValue, cmc.length, tempData.length);
                        // Step 3: Generate CMAC from the session key and concatenated value
                        Map<String, byte[]> requestMap = new HashMap<>();
                        requestMap.put("SKC", skc);
                        requestMap.put("value", concatValue);

                        context.crypto("AESCMAC", requestMap);
                        tempData = (byte[]) context.getCryptoRequest();
                        // Step 4: Validate the CMAC and process the message accordingly
                        if (tempData[0] == 0x70) {
                            context.logData("[Validate Message] CMAC Validation Successful", LogType.SUCCESS);
                            // CMAC validation successful
                            result = true;
                            // Check message type and proceed with decryption if needed
                            if (msgType == C8CloudConstant.READ) {
                                context.logData("[Validate Message] Message Type: READ - Decrypting Message", LogType.INFO);
                                // Decrypt the message using AES-CTR (Counter Mode)
                                requestMap = new HashMap<>();
                                requestMap.put("tempData", tempData);
                                requestMap.put("cmc", cmc);
                                requestMap.put("SKC", skc);
                                context.crypto("AESCTRDecrypt", requestMap);
                                tempData = (byte[])context.getCryptoRequest();
                                // Increment CMC after successful decryption
                                cmc[1] += 1;
                                processCData.setCmc(cmc);
                                context.logData("[Validate Message] Message Decrypted - CMC Incremented", LogType.DEBUG);
                                result = false; // Set false as this path expects further processing
                            } else {
                                context.logData("[Validate Message] Message Type: Non-READ - Incrementing CMC", LogType.INFO);
                                // For non-READ types, increment CMC but skip decryption
                                cmc[1] += 1;
                                processCData.setCmc(cmc);
                                result = false; // Set false as this path expects further processing
                            }
                        } else {
                            context.logData("[Validate Message] CMAC Validation Failed", LogType.ERROR);
                            // CMAC validation failed
                            result = false;
                        }
                    } catch (Exception e) {
                        context.logData("[Validate Message] Exception during validation: " + e.getMessage(), LogType.ERROR);
                        throw new RuntimeException(e); // Handle decryption failures or unexpected errors
                    }
                } else {
                    context.logData("[Validate Message] CMC comparison failed - exceeds threshold", LogType.ERROR);
                }
            }
        } else {
            context.logData("[Validate Message] Session Keys Not Recovered - Cannot Validate", LogType.ERROR);
        }
        // Step 5: Set the result of the validation in CryptoResponse
        cryptoResponse.setValidateResult(result);
        context.logData("[Validate Message] Message Validation Completed with result: " + result, LogType.INFO);
        return cryptoResponse;
    }
}