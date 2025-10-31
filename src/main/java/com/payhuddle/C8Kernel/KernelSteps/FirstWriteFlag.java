/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added logging for write flag operations and decision points
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps;


import com.payhuddle.C8Kernel.APDU.Response;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Classes.DataStorage;

import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcess;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcessS2021222324;
import com.payhuddle.C8Kernel.Signals.Signal;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;


/**
 * The FirstWriteFlag class handles the first write flag process in the kernel steps.
 */
public class FirstWriteFlag extends KernelHandler {

    private C8Kernel context;

    private CommonProcess commonProcess;
    private DataObject dataObject;
    private DataStorage dataStorage;
    private ListHandlingUtil listHandling;
    private TLVParser tlvParser;
    private ErrorUtil errorUtil;
    private CryptoResponse cryptoResponse;



    /**
     * Executes the first write flag process.
     *
     * @param context the kernel context containing the necessary configurations
     * @return the result status of the command execution
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[FirstWriteFlag] Starting First Write Flag processing", LogType.INFO);
        
        this.context = context;
        cryptoResponse= context.getCryptoResponse();
        tlvParser = context.getTlvParser();
        commonProcess = context.getCommonProcess();
        listHandling = context.getListHandling();
        dataStorage = context.getDataStorage();
        errorUtil = context.getErrorUtil();
        byte[] responseApdu = Response.getResponses().get(Response.getResponses().size()-1);

        // DET Signal
        byte[] syncData = Signal.getDETSignal();
        context.logData("[FirstWriteFlag] Processing DET signal", LogType.DEBUG);
        // S24C
        firstWriteFlagParser(syncData);

        // RECORD DECRYPTED (Record)
        byte[] decryptedRecord = cryptoResponse.getRecordDecrypted();

        if (cryptoResponse.isRecordDecryptedResult()) {
            context.logData("[FirstWriteFlag] Record decryption successful", LogType.SUCCESS);
            // S23-D
            recordDecrypted(decryptedRecord);
        } else {
            context.logData("[FirstWriteFlag] Record decryption failed", LogType.ERROR);
            // S23-E
            context.getCommonProcess().decryptionFailed(context,errorUtil);
        }

        // MESSAGE OK (Decrypted Read Data Response)
        byte[] decryptedRDResponse = cryptoResponse.getDecryptRDResponse();
        if (cryptoResponse.isMessageOK()) {
            context.logData("[FirstWriteFlag] Read data response decryption successful", LogType.SUCCESS);
            // S23-F
            readDataResponseDecrypted(decryptedRDResponse);
        } else {
            context.logData("[FirstWriteFlag] Read data response decryption failed", LogType.ERROR);
            // S23-G
            context.getCommonProcess().messageFailed();
        }

        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[FirstWriteFlag] Proceeding to next handler", LogType.INFO);
            nextHandler.execute(context);
        }
        
        context.logData("[FirstWriteFlag] Processing completed", LogType.INFO);
        return 0;
    }

    /**
     * Parses the first write flag data.
     *
     * @param data the data to parse
     */
    private void firstWriteFlagParser(byte[] data) {
        context.logData("[FirstWriteFlag] Parsing first write flag data", LogType.DEBUG);
        
        // S24-C
        listHandling.updateWithDetData(data);
        // Stop Timer
        CommonUtil.stopTimer();

        // Active Tag is not null
        // To get activeTag from get Next Read Data Tag From List
        byte[] activeTag = ListHandlingUtil.getNextReadDataTagFromList(dataStorage.tagsToReadYet);

        // if activeTag is not null then go to Read Data Command
        if (activeTag != null) {
            context.logData("[FirstWriteFlag] Active tag found, setting next command to READ DATA", LogType.INFO);
            context.setKeyword(KeywordConstant.RD);
            // set next command to read data
            dataObject.setNextCmd(StatusConstant.READDATA);
        } else {
            context.logData("[FirstWriteFlag] No active tag, setting next command to NONE", LogType.INFO);
            // set next command to None
            dataObject.setNextCmd(StatusConstant.NONE);
        }
        // S2021222324-A
        context.logData("[FirstWriteFlag] Executing CommonProcessS2021222324", LogType.DEBUG);
        CommonProcessS2021222324 processingS2021222324 = new CommonProcessS2021222324();
        processingS2021222324.execute(context);
    }

    /**
     * Handles the decrypted record.
     *
     * @param decryptResponse the decrypted response data
     */
    private void recordDecrypted(byte[] decryptResponse) {
        context.logData("[FirstWriteFlag] Processing decrypted record, length: " + decryptResponse.length, LogType.DEBUG);
        
        // Length of Record > 1 AND response[0] = '70'
        if (decryptResponse.length > 1 && decryptResponse[0] == 70) {
            context.logData("[FirstWriteFlag] Valid record format (0x70) detected", LogType.SUCCESS);
            // Crypto Read Record Counter := Crypto Read Record Counter - 1
            commonProcess.updateCryptoReadRecordCounter(1);
            // Add Known Data Listed in Tags To Read Yet To Data To Send
            byte[] dataToSend = tlvParser.getTag(TagConstants.Data_To_Send);
            if (!dataToSend.equals(null)) {
                context.logData("[FirstWriteFlag] Data to send present, processing DEK signal", LogType.DEBUG);
                // DEK(Data TO Send)
                // DEK Signal
                Signal.DEKSignal(dataToSend);
                // Initialise Data to send
                ListHandlingUtil.initialise(dataStorage.dataToSend);
            }
        } else {
            context.logData("[FirstWriteFlag] Invalid record format, ending with parsing error", LogType.ERROR);
            errorUtil.s202122232425E(context,StatusConstant.PARSINGERROR);
        }
    }

    /**
     * Handles the decrypted read data response.
     *
     * @param decryptResponse the decrypted response data
     */
    private void readDataResponseDecrypted(byte[] decryptResponse) {
        context.logData("[FirstWriteFlag] Processing decrypted read data response", LogType.DEBUG);
        commonProcess.readDataResponseDecrypted(decryptResponse);
        // DEK(Data TO Send)
        // Initialise Data to send
        // DEK Signal
        byte[] dataToSend = tlvParser.getTag(TagConstants.Data_To_Send);
        Signal.DEKSignal(dataToSend);
        ListHandlingUtil.initialise(dataStorage.dataToSend);
    }
}
