/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair ending for WRITE DATA
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.APDU.Response;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataStorage;
import com.payhuddle.C8Kernel.Classes.UIRD1;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.EncryptMessage;
import com.payhuddle.C8Kernel.CrytpographicProcess.ValidateMessage;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

public class WriteDataResponse extends KernelHandler {

    private CryptoResponse cryptoResponse;
    private EncryptMessage encryptMessage;
    private DataStorage dataStorage;
    private StatusUtil statusUtil;
    private UIRD1 uird1;
    private TLVParser tlvParser;
    private C8Kernel context;
    private ValidateMessage validateMessage;

    private void s30D() {
        if (dataStorage.getReadDataTagsToValidateYet().isEmpty()) {
            dataStorage.setWriteDataStatus((byte) 0x80);

            status();
        } else {
            byte[] msgToValidate = ListHandlingUtil.getAndRemovesFromList(dataStorage.getDataEnvelopesToWriteYet());
            // cloudResponse = apiWrapper.encryptMessageWrapper(requestMap);
            cryptoResponse = encryptMessage.execute(msgToValidate);

        }
    }

    private void status() {
        uird1.setStatus(StatusConstant.CLEAR_DISPLAY);
        uird1.setStatus(StatusConstant.CARD_READ_SUCCESSFULLY);
        uird1.setHoldTime(new byte[]{0x00, 0x00, 0x00});
        statusUtil.setUIRD1();
        //Msg Signal(UIRD1);
        statusUtil.msgSignal(TagConstants.UIRD1);
    }

    @Override
    public byte execute(C8Kernel context) {
        context.logData("[WriteDataResponse] Starting Write Data Response processing", LogType.INFO);
        
        encryptMessage = new EncryptMessage(context);
        validateMessage= new ValidateMessage(context);
        this.context = context;
        this.cryptoResponse = context.getCryptoResponse();
        this.statusUtil = context.getStatusUtil();
        this.dataStorage = context.getDataStorage();
        this.uird1 = context.getUird1();
        this.tlvParser = context.getTlvParser();

        byte result = 0;
        // Get the last APDU response
        byte[] responseApdu = Response.getResponses().get(Response.getResponses().size() - 1);
        
        context.logData("[WriteDataResponse] Retrieved APDU response, length: " + responseApdu.length, LogType.DEBUG);
        context.logData("[WriteDataResponse] "+ CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);
        byte[] response = new byte[responseApdu.length - 2];
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
            boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);

            if (!parsingResult) {
                context.logData("[WriteDataResponse] Parsing failed", LogType.ERROR);
                return StatusConstant.PARSINGERROR;
            }
        }

        //S30- B
        // Check if SW=9000
        if (responseApdu[responseApdu.length - 2] == (byte) 0x90 && responseApdu[responseApdu.length - 1] == (byte) 0x00) {
            context.logData("[WriteDataResponse] Status word 9000 - Success, validating message", LogType.SUCCESS);

            //  cloudResponse = apiWrapper.validateMessageWrapper(requestMap);
            cryptoResponse = validateMessage.execute( StatusConstant.WRITE,response);
        } else {
            context.logData("[WriteDataResponse] Status word is not 9000, proceeding with status update", LogType.WARNING);
            //S30- C
            status();

            // s2930
            // CommonProcessS2930
            context.setKeyword(KeywordConstant.s2930);
        }
        
        // End command-response pair tracking
        context.endCommandResponsePair("WRITE_DATA");
        
        //If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[WriteDataResponse] Proceeding to next handler", LogType.INFO);
            result = nextHandler.execute(context);
            return result;
        }

        context.logData("[WriteDataResponse] Response processing completed", LogType.INFO);
        return result;
    }
}
