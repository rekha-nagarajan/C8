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
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcess;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcessS2627;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.Logging.LogType;

/**
 * DecryptedRecord handles the decryption of records and the subsequent processes
 * based on the decryption result and context.
 */
public class DecryptedRecord extends KernelHandler {

    private CommonProcess commonProcess;
    private DataObject dataObject;
    private ErrorUtil errorUtil;
    private CryptoResponse cryptoResponse;

    /**
     * The main execution method for handling decrypted records.
     *
     * @param context The context for the current kernel process, containing various utilities and states.
     * @return A status byte (0 indicates success).
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[DecryptedRecord] Starting decrypted record processing", LogType.INFO);
        
        // Create an instance of CryptoResponse to handle cloud-based decryption results.
        cryptoResponse = context.getCryptoResponse();
        commonProcess = context.getCommonProcess();
        dataObject = context.getDataObject();
        errorUtil = context.getErrorUtil();
        
       // context.logData("[DecryptedRecord] Executing common process", LogType.DEBUG);
        commonProcess.execute(context);
        
        // Retrieve the decrypted record from the cloud response.
        byte[] decryptedRecord = cryptoResponse.getRecordDecrypted();
        
        // Check if the record decryption was successful.
        if (cryptoResponse.isRecordDecryptedResult()) {
            context.logData("[DecryptedRecord] Record decryption successful, processing decrypted record", LogType.SUCCESS);
            // Process the decrypted record (S22-E).
            recordDecrypted(decryptedRecord, context);
        } else {
            context.logData("[DecryptedRecord] Record decryption failed", LogType.ERROR);
            // Handle decryption failure (S22-F).
            context.getCommonProcess().decryptionFailed(context,errorUtil);
        }
        
        // If there is a next handler in the chain, call its execute method.
        if (nextHandler != null) {
         //   context.logData("[DecryptedRecord] Proceeding to next handler", LogType.INFO);
            nextHandler.execute(context);
        }
        
       // context.logData("[DecryptedRecord] Processing completed", LogType.INFO);
        // Return success status.
        return 0;
    }

    /**
     * Handles the processing of a successfully decrypted record.
     *
     * @param decryptResponse The decrypted record in byte array format.
     */
    private void recordDecrypted(byte[] decryptResponse, C8Kernel context) {
       // context.logData("[DecryptedRecord] Processing decrypted record, length: " + decryptResponse.length, LogType.DEBUG);
        
        // Increment the crypto read record counter.
        commonProcess.updateCryptoReadRecordCounter(1);
        context.logData("[DecryptedRecord] Updated crypto read record counter", LogType.INFO);
        
        // Check if the first byte of the record is '70' (indicating a valid response) and the record length is greater than 1.
        if (decryptResponse[0] == (byte) 0x70 && decryptResponse.length > 1) {
            context.logData("[DecryptedRecord] Valid record format (0x70) detected", LogType.SUCCESS);
            
            // Check if the crypto read record counter has reached zero.
            if (dataObject.getCryptoReadRecordCounter() == 0) {
                context.logData("[DecryptedRecord] Crypto read record counter is 0, executing CommonProcessS2627", LogType.INFO);
                // Perform common processing steps S26-S27 (processing logic not implemented here).
                CommonProcessS2627 CommonProcessS2627 = new CommonProcessS2627();
                CommonProcessS2627.execute(context);
            } else {
                context.logData("[DecryptedRecord] More records expected, counter: " + dataObject.getCryptoReadRecordCounter(), LogType.DEBUG);
                // If more records are expected, recursively wait for decrypted records.
                // Call the execute method again to handle further records.
                execute(context);
            }
        } else {
            context.logData("[DecryptedRecord] Invalid record format, ending application with parsing error", LogType.ERROR);
            // If the record does not pass validation, end the application with a PARSING ERROR.
            errorUtil.endApplication(context, StatusConstant.PARSINGERROR);
        }
    }
}



