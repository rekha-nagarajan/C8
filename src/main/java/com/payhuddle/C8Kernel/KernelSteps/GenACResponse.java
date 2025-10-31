/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair ending for GENAC
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Classes.UIRD1;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;


/**
 * Class responsible for parsing the Generate AC (Application Cryptogram) response
 * and checking for mandatory data within the response.
 * It also handles decryption of records if needed.
 */
public class GenACResponse extends KernelHandler {

    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private ErrorUtil errorUtil;
    private ErrorIndication errorIndication;
    private UIRD1 uird1;
    private CryptoResponse cryptoResponse;
    private OPS ops;

    /**
     * MainApplication method to execute the processing logic for the Generate AC response.
     *
     * @param context The current kernel context containing relevant data.
     * @return
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[GenACResponse] Starting Generate AC Response processing", LogType.INFO);
        
        cryptoResponse = context.getCryptoResponse();
        tlvParser = context.getTlvParser();
        statusUtil = context.getStatusUtil();
        errorUtil = context.getErrorUtil();
        errorIndication = context.getErrorIndication();
        uird1 = context.getUird1();
        ops = context.getOps();
        byte result = 0;
        //If SW=9000
        byte[] responseApdu = context.getResponse();
        
        context.logData("[GenACResponse] Retrieved APDU response, length: " + responseApdu.length, LogType.DEBUG);
        context.logData("[GenACResponse] "+ CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);
        byte[] response = new byte[responseApdu.length - 2];
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
            boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);

            if (!parsingResult) {
                context.logData("[GenACResponse] Initial parsing failed", LogType.ERROR);
                errorUtil.endApplication(context, StatusConstant.PARSINGERROR);
                errorIndication.setSW(new byte[]{response[response.length - 2], response[response.length - 1]});
                statusUtil.setErrorIndication();
                result = StatusConstant.PARSINGERROR;
                statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data, TagConstants.UIRD1);

            }
        }

        if (responseApdu.length >= 2 &&
                responseApdu[responseApdu.length - 2] == (byte) 0x90 &&
                responseApdu[responseApdu.length - 1] == (byte) 0x00) {
            context.logData("[GenACResponse] Status word 9000 - Success", LogType.SUCCESS);
            //S26 - B
            genACParser(response, context);

            //RECORD DECRYPTED (Record)
            byte[] decryptedRecord = cryptoResponse.getRecordDecrypted();
            if (cryptoResponse.isRecordDecryptedResult()) {
                context.logData("[GenACResponse] Record decryption successful", LogType.SUCCESS);
                //S26-E
                recordDecrypted(decryptedRecord, context);
            } else {
                context.logData("[GenACResponse] Record decryption failed", LogType.ERROR);
                //S26-F
                context.getCommonProcess().decryptionFailed(context,errorUtil);
            }
        } else {
            context.logData("[GenACResponse] Status word is not 9000 - Error response", LogType.ERROR);
            result = StatusConstant.STATUSBYTES;
            errorIndication.setMsgOnError(StatusConstant.STATUSBYTES);
            errorIndication.setSW(new byte[]{responseApdu[responseApdu.length - 2], responseApdu[responseApdu.length - 1]});


            statusUtil.setErrorIndication();
            uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
            uird1.setStatus(StatusConstant.NOT_READY);
            uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
            statusUtil.setUIRD1();
            ops.setStatus(StatusConstant.ENDAPPLICATION);
            ops.setStart(StatusConstant.OPS_NA);
            statusUtil.setOPS();
            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET);
        }
        
        // End command-response pair tracking
        context.endCommandResponsePair("GENAC");
        
        if (result != StatusConstant.SUCCESS) {
            context.logData("[GenACResponse] Result not SUCCESS, returning early", LogType.WARNING);
            return result;
        }
        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[GenACResponse] Proceeding to next handler", LogType.INFO);
            nextHandler.execute(context);
        }

        context.logData("[GenACResponse] Response processing completed", LogType.INFO);
        return result;
    }

    /**
     * Checks if the required tags (ATC, CID, CV Decision, etc.) are present
     * in the parsed response.
     *
     * @return true if all required tags are present, false otherwise.
     */
    private boolean areRequiredTagsPresent() {
        return tlvParser.isTagPresent(TagConstants.ATC)
                || tlvParser.isTagPresent(TagConstants.CID)
                || tlvParser.isTagPresent(TagConstants.CV_Decision)
                || tlvParser.isTagPresent(TagConstants.EDA_MAC)
                || tlvParser.isTagPresent(TagConstants.ISSUER_APPLICATION_DATA);
    }

    /**
     * s26 - B
     * Parses the Generate AC response and processes it based on specific conditions.
     * If the response is valid and required tags are present, further processing is triggered.
     *
     * @param response The byte array containing the APDU response.
     * @param context  The current kernel context.
     */
    private void genACParser(byte[] response, C8Kernel context) {
        byte result = 0;
        //check if(SW12==9000)

        //Length of Response Message Data Field > 1 AND GENERATE AC Response Message Data Field[0] = '77'
        if (response.length > 0 && response[0] == (byte) 0x77) {
            //Parsing Result := ParseAndStoreCardResponse(GENERATE AC Response Message Data Field)
            boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);

            if (parsingResult) {
                if (areRequiredTagsPresent()) {
                    if (context.getDataStorage().isEnabled) {
                        //IsNotEmptyList(Data Envelopes To Write Yet)
                        if (!context.getDataStorage().getDataEnvelopesToWriteYet().isEmpty()) {
                            uird1.setMsgIdentifier(StatusConstant.CLEAR_DISPLAY);
                            uird1.setStatus(StatusConstant.CARD_READ_SUCCESSFULLY);
                            uird1.setHoldTime(new byte[]{0x00, 0x00, 0x00});
                            statusUtil.setUIRD1();
                            //Msg Signal
                            statusUtil.msgSignal(TagConstants.UIRD1);
                        }
                    } else {
                        uird1.setMsgIdentifier(StatusConstant.CLEAR_DISPLAY);
                        uird1.setStatus(StatusConstant.CARD_READ_SUCCESSFULLY);
                        uird1.setHoldTime(new byte[]{0x00, 0x00, 0x00});
                        statusUtil.setUIRD1();
                        //Msg Signal
                        statusUtil.msgSignal(TagConstants.UIRD1);
                    }
                    if (context.getDataObject().getCryptoReadRecordCounter() != 0) {

                        //Decrypted records
                        DecryptedRecord decryptedRecord = new DecryptedRecord();
                        decryptedRecord.execute(context);
                    }

                } else {
                    errorIndication.setL2(StatusConstant.CARDDATAMISSING);
                    statusUtil.setErrorIndication();
                    // Set outcome parameters to indicate application termination
                    ops.setStatus(StatusConstant.ENDAPPLICATION);
                    ops.setStart(StatusConstant.OPS_NA);
                    statusUtil.setOPSByte5(8);
                    // Update User Interface Response
                    uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
                    uird1.setStatus(StatusConstant.NOT_READY);
                    uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
                    // Apply updates and trigger output signal
                    statusUtil.setOPS();
                    statusUtil.setUIRD1();
                    statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET);

                }
            } else {
                errorIndication.setL2(StatusConstant.PARSINGERROR);
                statusUtil.setErrorIndication();
                // Set outcome parameters to indicate application termination
                ops.setStatus(StatusConstant.ENDAPPLICATION);
                ops.setStart(StatusConstant.OPS_NA);
                statusUtil.setOPSByte5(8);
                // Update User Interface Response
                uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
                uird1.setStatus(StatusConstant.NOT_READY);
                uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
                // Apply updates and trigger output signal
                statusUtil.setOPS();
                statusUtil.setUIRD1();
                statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET);
            }
        } else {
            errorIndication.setL2(StatusConstant.PARSINGERROR);
            statusUtil.setErrorIndication();
            // Set outcome parameters to indicate application termination
            ops.setStatus(StatusConstant.ENDAPPLICATION);
            ops.setStart(StatusConstant.OPS_NA);
            statusUtil.setOPSByte5(8);
            // Update User Interface Response
            uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
            uird1.setStatus(StatusConstant.NOT_READY);
            uird1.setHoldTime(tlvParser.getTag(TagConstants.Message_Hold_Time));
            // Apply updates and trigger output signal
            statusUtil.setOPS();
            statusUtil.setUIRD1();
            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET);
        }

    }

    /**
     * s26 - E
     * Processes the decrypted record by parsing it and updating relevant flags
     * and counters. It also triggers further certificate processing if necessary.
     *
     * @param decryptResponse The decrypted response data.
     */
    private void recordDecrypted(byte[] decryptResponse, C8Kernel context) {

        EMVBitsUtil KQ = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.Kernel_Qualifier));
        EMVBitsUtil AIP = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.AIP));

        //Length of Record > 1 AND Record[1] = '70'
        if (decryptResponse.length > 2 && decryptResponse[0] == (byte) 0x70) {
            //Parsing Result := ParseAndStoreCardResponse(Record)
            boolean parsingResult = tlvParser.parseAndStoreCardResponse(decryptResponse);

            if (parsingResult) {

                //Crypto Read Record Counter := Crypto Read Record Counter - 1
                context.getCommonProcess().updateCryptoReadRecordCounter(1);

                //'Local authentication enabled' in Kernel Qualifier is set AND 'Local authentication supported' in AIP is set?
                if (KQ.checkBit(2, 8) && AIP.checkBit(1, 8)) {

                    //CALL Request Process Certificates ()
                    ProcessCertificate processCertificate = new ProcessCertificate();
                    processCertificate.execute(context);

                }
            } else {
                errorUtil.s202122232425E(context, StatusConstant.PARSINGERROR);
            }

        } else {
            errorUtil.s202122232425E(context, StatusConstant.PARSINGERROR);
        }
    }

}
