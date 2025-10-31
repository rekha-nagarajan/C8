/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added logging for decryption operations and decision points
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps;


import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcess;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcessS2021222324;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

/**
 * DecryptedData handles the decryption of a record and related data within the kernel process.
 */
public class DecryptedData extends KernelHandler {

    private CryptoResponse cryptoResponse;
    private CommonProcess commonProcess;
    private TLVParser tlvParser;
    private ErrorUtil errorUtil;

    /**
     * The main execution method for handling decrypted data and further processes based on conditions.
     *
     * @param context The context for the current kernel process, containing various utilities and states.
     * @return A status byte (0 indicates success).
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[DecryptedData] Starting decrypted data processing", LogType.INFO);
        
        cryptoResponse = context.getCryptoResponse();
        commonProcess = context.getCommonProcess();
        errorUtil = context.getErrorUtil();
        tlvParser = context.getTlvParser();
        
        // Retrieve the decrypted record from the cloud response.
        byte[] decryptedRecord = cryptoResponse.getRecordDecrypted();
        
        // Check if the record decryption was successful.
        if (cryptoResponse.isRecordDecryptedResult()) {
            context.logData("[DecryptedData] Record decryption successful", LogType.SUCCESS);
            // Process the decrypted record (S25-A).
            recordDecrypted(decryptedRecord, context);
        } else {
            context.logData("[DecryptedData] Record decryption failed", LogType.ERROR);
            // Handle decryption failure (S23-B).
            commonProcess.decryptionFailed(context,errorUtil);
        }
        
        // Check if data storage is enabled in the context.
        if (context.getDataStorage().isEnabled) {
            context.logData("[DecryptedData] Data storage is enabled", LogType.DEBUG);
            // Retrieve the decrypted read data response.
            byte[] decryptedRDResponse = cryptoResponse.getDecryptRDResponse();
            // Check if the message (decrypted read data response) is valid.
            if (cryptoResponse.isMessageOK()) {
                context.logData("[DecryptedData] Read data response decryption successful", LogType.SUCCESS);
                // Process the decrypted read data response (S23-C).
                commonProcess.readDataResponseDecrypted(decryptedRDResponse);
            } else {
                context.logData("[DecryptedData] Read data response decryption failed", LogType.ERROR);
                // Handle failure in the message (S23-D).
                commonProcess.messageFailed();
            }
        } else {
            context.logData("[DecryptedData] Data storage is not enabled", LogType.DEBUG);
        }
        
        // If there is a next handler in the chain, call its execute method.
        if (nextHandler != null) {
           // context.logData("[DecryptedData] Proceeding to next handler", LogType.INFO);
            nextHandler.execute(context);
        }
        
        //context.logData("[DecryptedData] Processing completed", LogType.INFO);
        // Return success status.
        return 0;
    }

    /**
     * Handles the processing of a successfully decrypted record.
     *
     * @param decryptedRecord The decrypted record in byte array format.
     */
    private void recordDecrypted(byte[] decryptedRecord, C8Kernel context) {
        context.logData("[DecryptedData] Processing decrypted record, length: " + decryptedRecord.length, LogType.DEBUG);
        
        // Update the crypto read record counter by incrementing it.
        commonProcess.updateCryptoReadRecordCounter(1);
        context.logData("[DecryptedData] Updated crypto read record counter", LogType.DEBUG);
        
        // Check if the decrypted record has a length greater than 1 and starts with the byte '70' (ASCII 'F').
        if (decryptedRecord.length > 1 && decryptedRecord[0] == 70) {
            context.logData("[DecryptedData] Valid record format (0x70) detected", LogType.SUCCESS);
            // Parse the record and store the result.
            boolean parsingResult = tlvParser.parseAndStoreCardResponse(decryptedRecord);
            // If parsing succeeds, execute the next processing steps.
            if (parsingResult) {
                context.logData("[DecryptedData] Record parsed successfully, executing CommonProcessS2021222324", LogType.SUCCESS);
                CommonProcessS2021222324 processingS2021222324 = new CommonProcessS2021222324();
                processingS2021222324.execute(context);
            } else {
                context.logData("[DecryptedData] Record parsing failed", LogType.ERROR);
                // If parsing fails, raise a parsing error (S202122232425-E).
                errorUtil.s202122232425E(context,StatusConstant.PARSINGERROR);
            }
        } else {
            context.logData("[DecryptedData] Invalid record format", LogType.ERROR);
        }
    }
}
