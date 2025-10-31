/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Added correlation tracking for command-response pairs
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.common.Classes.CryptoResponse; import com.payhuddle.C8Kernel.Classes.*;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.SecureChannel;
import com.payhuddle.C8Kernel.Signals.Signal;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

/**
 * To Parse Final Select Response and Checks Mandatory Data
 */
public class FinalSelectResponse extends KernelHandler {
    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private DataObject dataObject;
    private DataStorage dataStorage;
    private ErrorIndication errorIndication;
    private OPS ops;
    private UIRD1 uird1;
    private UIRD2 uird2;
    private CryptoResponse cryptoResponse;
    private C8Kernel context;


    /**
     * Gets response from APDU and parses it.
     * Ref : Book C-8 Kernel 8 Specification V1.1, Pg no: 89
     *
     * @return the result status of the command execution
     */
    @Override
    public byte execute(C8Kernel context) {
        this.context= context;
        context.logData("[Final Select Response] Starting Final Select response processing", LogType.INFO);

        SecureChannel secureChannel = new SecureChannel(context);
        cryptoResponse = context.getCryptoResponse();
        tlvParser = context.getTlvParser();
        statusUtil = context.getStatusUtil();
        dataObject = context.getDataObject();
        dataStorage = context.getDataStorage();
        errorIndication = context.getErrorIndication();
        ops = context.getOps();
        uird1 = context.getUird1();
        uird2 = context.getUird2();
        byte result = 0;

        byte[] responseApdu = context.getResponse();
        context.logData("[Final Select Response] Received APDU response length: " + responseApdu.length, LogType.DEBUG);

        context.logData("[Final Select Response] "+ CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);
        byte[] response = new byte[responseApdu.length - 2];
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
            context.logData("[Final Select Response] Extracted response data length: " + response.length, LogType.DEBUG);
        }

        // Check status word
        byte sw1 = responseApdu[responseApdu.length - 2];
        byte sw2 = responseApdu[responseApdu.length - 1];
        context.logData("[Final Select Response] Status Word: " + String.format("%02X%02X", sw1, sw2), LogType.INFO);

        // If SW=9000
        if (sw1 == (byte) 0x90 && sw2 == (byte) 0x00) {
            context.logData("[Final Select Response] Success status word (9000) received", LogType.SUCCESS);

            boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);

            // To get Data from ACT Signal
            Signal signal = new Signal();
            byte[] syncData = signal.getACTSignal();


            // Check if 6F tag is present
            if (response.length > 0 && response[0] == (byte) 0x6F) {
                context.logData("[Final Select Response] FCI Template (6F) tag found at response start", LogType.INFO);

                if (parsingResult) {
                    context.logData("[Final Select Response] TLV parsing successful, processing mandatory data", LogType.SUCCESS);

                    byte[] cardQualifier = tlvParser.getTag(TagConstants.CARD_QUALIFIER);
                    byte[] kc = tlvParser.getTag(TagConstants.KERNEL_CONFIGURATION);

                    context.logData("[Final Select Response] Card Qualifier present: " + (cardQualifier != null), LogType.DEBUG);
                    context.logData("[Final Select Response] Kernel Configuration present: " + (kc != null), LogType.DEBUG);

                    if (cardQualifier != null) {
                        context.logData("[Final Select Response] Card Qualifier length: " + cardQualifier.length, LogType.DEBUG);
                        if (cardQualifier.length > 0) {
                            context.logData("[Final Select Response] Card Qualifier first byte: " + String.format("%02X", cardQualifier[0]), LogType.DEBUG);
                        }
                    }

                    EMVBitsUtil KC = new EMVBitsUtil(tlvParser, kc);

                    // Check if DF Name and Card Qualifier are present and valid
                    byte[] dfName = tlvParser.getTag(TagConstants.DF_NAME);
                    context.logData("[Final Select Response] DF Name present: " + (dfName != null), LogType.DEBUG);

                    if (dfName != null && (cardQualifier != null && cardQualifier[0] != 0x00)) {
                        context.logData("[Final Select Response] DF Name and Card Qualifier validation passed", LogType.SUCCESS);
                        context.logData("[Final Select Response] DF Name length: " + dfName.length, LogType.DEBUG);

                        // Initialise Process C
                        context.logData("[Final Select Response] Initializing cryptographic process (Process C)", LogType.INFO);
                        //it goes secure channel cryptographic process
                        cryptoResponse = secureChannel.execute(cardQualifier, KC);
                        context.logData("[Final Select Response] Cryptographic process completed", LogType.SUCCESS);

                        // Check for Language Preference tag (5F2D)
                        if (tlvParser.isTagPresent(TagConstants.LANGUAGE_PREFERENCE)) {
                            context.logData("[Final Select Response] Language Preference (5F2D) tag found", LogType.INFO);

                            byte[] languagePreferenceValue = tlvParser.getTag(TagConstants.LANGUAGE_PREFERENCE);
                            context.logData("[Final Select Response] Language Preference length: " + languagePreferenceValue.length, LogType.DEBUG);

                            // Ensure the language preference value is 8 bytes long by adding trailing zeros
                            byte[] paddedLanguagePreference = new byte[8];
                            System.arraycopy(languagePreferenceValue, 0, paddedLanguagePreference, 0, languagePreferenceValue.length);
                            context.logData("[Final Select Response] Language Preference padded to 8 bytes", LogType.DEBUG);

                            // Set Language Preference in User Interface Request Data 1 and 2
                            uird1.setLangPreference(paddedLanguagePreference);
                            uird2.setLangPreference(paddedLanguagePreference);
                            statusUtil.setUIRD1();
                            statusUtil.setUIRD2();
                            context.logData("[Final Select Response] Language Preference set in UIRD1 and UIRD2", LogType.INFO);
                        } else {
                            context.logData("[Final Select Response] Language Preference tag not found", LogType.DEBUG);
                        }

                        // Check if 'Support for field off detection' in Card Qualifier is set
                        if (cardQualifier.length > 4 && cardQualifier[4] == 0x10) {
                            context.logData("[Final Select Response] Field off detection support found in Card Qualifier", LogType.INFO);

                            // Set 'Field Off Request' in Outcome Parameter Set
                            byte[] holdTimeValue = tlvParser.getTag(TagConstants.HOLD_TIME_VALUE);
                            if (holdTimeValue != null && holdTimeValue.length > 0) {
                                ops.setFieldOffRequest(holdTimeValue[0]);
                                statusUtil.setOPS();
                                context.logData("[Final Select Response] Field Off Request set with hold time: " +
                                        String.format("%02X", holdTimeValue[0]), LogType.INFO);
                            } else {
                                context.logData("[Final Select Response] Warning: Hold Time Value not found or empty", LogType.WARNING);
                            }
                        } else {
                            context.logData("[Final Select Response] Field off detection not supported or Card Qualifier too short", LogType.DEBUG);
                        }

                        // Initialise data objects in TLV and Kernel global working variables
                        context.logData("[Final Select Response] Initializing data objects", LogType.INFO);
                        dataObject.initialiseDataObject(context);
                        context.logData("[Final Select Response] Data objects initialized", LogType.SUCCESS);

                        // If DS/DE Options is implemented
                        if (dataStorage.isEnabled) {
                            context.logData("[Final Select Response] Data Storage is enabled, initializing", LogType.INFO);
                            dataStorage.initialiseDataStorage(context);
                            context.logData("[Final Select Response] Data Storage initialized", LogType.SUCCESS);
                        } else {
                            context.logData("[Final Select Response] Data Storage is disabled", LogType.DEBUG);
                        }

                        if (cardQualifier != null && kc != null) {
                            context.logData("[Final Select Response] Processing cryptographic initialization results", LogType.INFO);

                            // S2 – Waiting for Process C Initialisation
                            if (cryptoResponse.isInitProcessResult()) {
                                context.logData("[Final Select Response] Process C initialization successful", LogType.SUCCESS);

                                byte[] kq = tlvParser.getTag(TagConstants.Kernel_Qualifier);
                                if (kq != null && kq.length > 3) {
                                    kq[2] = cryptoResponse.getSCASI();
                                    System.arraycopy(cryptoResponse.getCASIList(), 0, kq, 3, cryptoResponse.getCASIList().length);
                                    tlvParser.setTag(TagConstants.Kernel_Qualifier, kq);
                                    context.logData("[Final Select Response] Kernel Qualifier updated with SCASI and CASI list", LogType.DEBUG);
                                } else {
                                    context.logData("[Final Select Response] Warning: Kernel Qualifier not found or insufficient length", LogType.WARNING);
                                }

                                byte[] kernelPublicKey = cryptoResponse.getKernelPublicKey();
                                if (kernelPublicKey != null) {
                                    tlvParser.setTag(TagConstants.KERNEL_KEY_DATA, kernelPublicKey);
                                    context.logData("[Final Select Response] Kernel Public Key data set, length: " + kernelPublicKey.length, LogType.DEBUG);
                                } else {
                                    context.logData("[Final Select Response] Warning: Kernel Public Key is null", LogType.WARNING);
                                }
                            } else {
                                context.logData("[Final Select Response] Error: Process C initialization failed", LogType.ERROR);

                                // Handle card data error
                                errorIndication.setL2(StatusConstant.CARDDATAERROR);
                                uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
                                uird1.setStatus(StatusConstant.NOT_READY);

                                statusUtil.setOPSByte5(8);
                                statusUtil.setUIRD1();
                                statusUtil.setErrorIndication();
                                ops.setStatus(StatusConstant.ENDAPPLICATION);
                                ops.setStart(StatusConstant.OPS_NA);
                                statusUtil.setOPS();

                                // Send OUT signal
                                statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data, TagConstants.UIRD1);
                                context.logData("[Final Select Response] Error signal sent due to crypto initialization failure", LogType.ERROR);
                            }
                        }
                    } else {
                        context.logData("[Final Select Response] Error: DF Name or Card Qualifier validation failed", LogType.ERROR);

                        // Handle missing card data
                        errorIndication.setL2(StatusConstant.CARDDATAMISSING);
                        errorIndication.setMsgOnError(StatusConstant.UIRD_NA);
                        statusUtil.setErrorIndication();

                        ops.setStatus(StatusConstant.SELECTNEXT);
                        ops.setStart(StatusConstant.STARTC);
                        statusUtil.setOPS();

                        // Send OUT signal
                        statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);
                        context.logData("[Final Select Response] Error signal sent due to missing card data", LogType.ERROR);
                    }
                } else {
                    context.logData("[Final Select Response] Error: TLV parsing failed", LogType.ERROR);

                    // Handle parsing error
                    errorIndication.setL2(StatusConstant.PARSINGERROR);
                    errorIndication.setMsgOnError(StatusConstant.UIRD_NA);
                    statusUtil.setErrorIndication();
                    ops.setStatus(StatusConstant.SELECTNEXT);
                    ops.setStart(StatusConstant.STARTC);
                    statusUtil.setOPS();

                    // Send OUT signal
                    context.logData("[Final Select Response] Error signal sent due to parsing failure", LogType.ERROR);
                    statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);

                }
            } else {
                context.logData("[Final Select Response] Error: FCI Template (6F) tag not found at response start", LogType.ERROR);
                context.logData("[Final Select Response] Response first byte: " +
                        (response.length > 0 ? String.format("%02X", response[0]) : "No data"), LogType.DEBUG);
            }
        } else {
            context.logData("[Final Select Response] Error: Invalid status word received", LogType.ERROR);

            errorIndication.setL2(StatusConstant.STATUSBYTES);
            errorIndication.setMsgOnError(StatusConstant.EI_NA);
            errorIndication.setSW(new byte[]{sw1, sw2});
            statusUtil.setErrorIndication();
            ops.setStatus(StatusConstant.SELECTNEXT);
            ops.setStart(StatusConstant.STARTC);
            ops.setFieldOffRequest(StatusConstant.OPS_NA);
            statusUtil.setOPS();
            context.logData("[Final Select Response] Error signal sent due to invalid status word", LogType.ERROR);
            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);

        }
        
        // End command-response pair tracking
        context.endCommandResponsePair("FINAL_SELECT");

        if (result != StatusConstant.SUCCESS) {
            context.logData("[Final Select Response] Execution failed with result: " + result, LogType.ERROR);
            return result;
        }

        context.logData("[Final Select Response] Processing completed successfully", LogType.SUCCESS);

        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            result = nextHandler.execute(context);
        }

        return result;
    }
}
