/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair ending for READ DATA
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.APDU.Response;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.common.Classes.CryptoResponse; import com.payhuddle.C8Kernel.Classes.*;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.ValidateMessage;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcess;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcessS2021222324;
import com.payhuddle.C8Kernel.Signals.Signal;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.Logging.LogType;

import java.util.List;

/**
 * This class handles the parsing of the Read Data Response and checks for mandatory data.
 * It extends KernelHandler and implements the execute method to process the response.
 */
public class ReadDataResponse extends KernelHandler {
    private CryptoResponse cryptoResponse;
    private ListHandlingUtil listHandling;
    private CommonProcess commonProcess;
    private DataStorage dataStorage;
    private DataObject dataObject;
    private ErrorUtil errorUtil;
    private ValidateMessage validateMessage;
    private StatusUtil statusUtil;
    private ErrorIndication errorIndication;
    private OPS ops;
    /**
     * It processes the APDU response, checks the status word (SW),
     * and delegates tasks to various helper methods for further processing.
     *
     * @param context the C8Kernel which holds the processing state.
     * @return byte result indicating the outcome of the execution.
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[ReadDataResponse] Starting Read Data Response processing", LogType.INFO);
        
        byte result = 0;
        // Initialize necessary objects
        validateMessage = new ValidateMessage(context);
        commonProcess = context.getCommonProcess();
        cryptoResponse = context.getCryptoResponse();
        listHandling = context.getListHandling();
        dataStorage = context.getDataStorage();
        dataObject = context.getDataObject();
        errorUtil = context.getErrorUtil();
        statusUtil = context.getStatusUtil();

        errorIndication = context.getErrorIndication();

        ops = context.getOps();
        // Get the last response from the APDU responses
        // Retrieve the last APDU response received
        List<byte[]> responses = Response.getResponses();
        byte[] responseApdu = responses.get(responses.size() - 1);
        
        context.logData("[ReadDataResponse] Retrieved APDU response, length: " + responseApdu.length, LogType.DEBUG);
        context.logData("[ReadDataResponse] "+ CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);
        byte[] response = new byte[responseApdu.length - 2];
        // Safely copy the response data (excluding SW)
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
        }
        // Check if the status word (SW) indicates success (9000)
        if (responseApdu[responseApdu.length - 2] == (byte) 0x90 && responseApdu[responseApdu.length - 1] == (byte) 0x00) {
            context.logData("[ReadDataResponse] Status word 9000 - Success", LogType.SUCCESS);
            // Parse the response data if successful
            readDataParser(response, context);
        }else{
            context.logData("[ReadDataResponse] Status word is not 9000 - Error response", LogType.ERROR);
            errorIndication.setL2(StatusConstant.TRY_ANOTHER_INTERFACE);
            ops.setStatus(StatusConstant.SELECTNEXT);
            ops.setStart(StatusConstant.STARTC);
            statusUtil.setErrorIndication();
            statusUtil.setOPS();
            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);

        }
        // Process DET Signal and update listHandling
        context.logData("[ReadDataResponse] Processing DET signal", LogType.DEBUG);
        byte[] syncData = Signal.getDETSignal();
        listHandling.updateWithDetData(syncData);
        
        // Process Decrypted Record
        byte[] decryptedRecord = cryptoResponse.getRecordDecrypted();
        if (cryptoResponse.isRecordDecryptedResult()) {
            context.logData("[ReadDataResponse] Record decryption successful", LogType.SUCCESS);
            commonProcess.recordDecrypted(decryptedRecord, context); // Record decryption success
        } else {
            context.logData("[ReadDataResponse] Record decryption failed", LogType.ERROR);
            commonProcess.decryptionFailed(context,errorUtil); // Handle decryption failure
        }
        
        // Process Decrypted Read Data Response
        byte[] decryptedRDResponse = cryptoResponse.getDecryptRDResponse();
        if (cryptoResponse.isMessageOK()) {
            context.logData("[ReadDataResponse] Read Data response decrypted successfully", LogType.SUCCESS);
            commonProcess.readDataResponseDecrypted(decryptedRDResponse); // Successfully decrypted
        } else {
            context.logData("[ReadDataResponse] Read Data response decryption failed", LogType.ERROR);
            commonProcess.messageFailed(); // Message decryption failed
        }
        
        // End command-response pair tracking
        context.endCommandResponsePair("READ_DATA");
        
        // If there is a next handler, delegate to it
        if (nextHandler != null) {
            context.logData("[ReadDataResponse] Proceeding to next handler", LogType.INFO);
            result = nextHandler.execute(context);
        }
        
        context.logData("[ReadDataResponse] Response processing completed", LogType.INFO);
        return result;
    }

    /**
     * Parses the Read Data Response and determines the next steps based on the data received.
     * This includes handling Active AFL, tags, and determining the next command.
     *
     * @param response the byte array response from the APDU command.
     * @param context  the C8Kernel which holds the processing state.
     */
    private void readDataParser(byte[] response, C8Kernel context) {
        context.logData("[ReadDataResponse] Parsing Read Data response", LogType.DEBUG);
        
        // To get Active AFL (Application File Locator)
        List<byte[]> activeAFL = dataObject.getActiveAFL();
        // Get the next active tag from the list of tags to be read
        byte[] activeTag = ListHandlingUtil.getNextReadDataTagFromList(dataStorage.tagsToReadYet);
        
        // Set the next command based on whether there is an active tag or AFL
        if (activeTag != null) {
            context.logData("[ReadDataResponse] Active tag found, next command: READ DATA", LogType.INFO);
            context.setKeyword(KeywordConstant.RD); // Next command: Read Data
            dataObject.setNextCmd(StatusConstant.READDATA);
        } else if (!activeAFL.isEmpty()) {
            context.logData("[ReadDataResponse] No active tag, but AFL not empty, next command: READ RECORD", LogType.INFO);
            context.setKeyword(KeywordConstant.RR); // Next command: Read Record
            dataObject.setNextCmd(StatusConstant.READRECORD);
        } else {
            context.logData("[ReadDataResponse] No active tag and AFL empty, next command: NONE", LogType.INFO);
            // No active tag or AFL, set next command to None
            dataObject.setNextCmd(StatusConstant.NONE);
        }
        
        // Check if the response status word (SW) is 9000 (success)
        if (response[response.length - 2] == (byte) 0x90 && response[response.length - 1] == (byte) 0x00) {
            context.logData("[ReadDataResponse] Inner SW check: 9000, incrementing crypto read record counter", LogType.DEBUG);
            // Increment the Crypto Read Record Counter
            dataObject.setCryptoReadRecordCounter((byte) (dataObject.getCryptoReadRecordCounter() + 1));
            // Validate the message and handle the response
            cryptoResponse = validateMessage.execute(StatusConstant.READ, response);
            context.logData("[ReadDataResponse] Message validation completed", LogType.DEBUG);
        } else {
            context.logData("[ReadDataResponse] Inner SW check failed, clearing Read Data Status", LogType.WARNING);
            // Clear the 'Completed' status in Read Data Status
            dataStorage.setReadDataStatus((byte) 0x00);
        }
        
        // Execute additional common process steps
        context.logData("[ReadDataResponse] Executing common process S2021222324", LogType.DEBUG);
        CommonProcessS2021222324 processing = new CommonProcessS2021222324();
        processing.execute(context);
    }
}