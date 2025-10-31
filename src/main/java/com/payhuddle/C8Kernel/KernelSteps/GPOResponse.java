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
import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.ProcessCData;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.GPOPrivacy;
import com.payhuddle.C8Kernel.Utils.*;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

import java.util.ArrayList;
import java.util.List;

/**
 * GPOResponse class processes the response from the GPO command.
 * It validates the response, extracts required data, and determines the next steps.
 */
public class GPOResponse extends KernelHandler {
    private TLVParser tlvParser;
    private ListHandlingUtil listHandling;
    private ErrorUtil errorUtil;
    private StatusUtil statusUtil;

    private CryptoResponse cryptoResponse;
    private ErrorIndication errorIndication;
    private OPS ops;
    private ProcessCData processCData;

    /**
     * Parses and processes the GPO response.
     * If successful, it extracts AFL, AIP, CDOL, and other necessary data.
     * If an error occurs, appropriate handling is performed.
     *
     * @param context The transaction context containing required utilities and data.
     * @return The status of the command execution.
     */
    @Override
    public byte execute(C8Kernel context) {

        // Initialize required utilities from context
        GPOPrivacy gpoPrivacy = new GPOPrivacy(context);

        cryptoResponse = context.getCryptoResponse();
        tlvParser = context.getTlvParser();
        listHandling = context.getListHandling();
        errorUtil = context.getErrorUtil();
        statusUtil = context.getStatusUtil();
        errorIndication = context.getErrorIndication();
        ops = context.getOps();
        processCData= context.getProcessCData();

        byte result = 0;
        byte[] responseApdu = context.getResponse();
        byte[] response = new byte[responseApdu.length - 2];

        // Extract actual response excluding the status word (SW12)
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
        }
        context.logData("[GPO Response] Retrieved APDU response, length: " + responseApdu.length, LogType.DEBUG);
        context.logData("[GPO Response] "+ CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);
        // Handle DET (Data Exchange Terminal) sync if enabled
        if (context.getDataStorage().isEnabled) {
            byte[] syncData = new byte[0];
            listHandling.updateWithDetData(syncData);
        }
        // Check if APDU response is successful (SW12 = 9000)
        if (responseApdu.length >= 2 &&
                responseApdu[responseApdu.length - 2] == (byte) 0x90 &&
                responseApdu[responseApdu.length - 1] == (byte) 0x00) {
            boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);
            // Verify if response contains expected data
            if (response.length > 4 && response[0] == (byte) 0x77) {
                if (parsingResult) {
                    // Extract key EMV tags
                    EMVBitsUtil AIP = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.AIP));
                    EMVBitsUtil TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));
                    System.out.println("GPO Resp: "+CommonUtil.bytesToHex(tlvParser.getTag(TagConstants.TVR)));
                    EMVBitsUtil KC = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.KERNEL_CONFIGURATION));
                    List<byte[]> activeAFL = new ArrayList<>();
                    byte[] afl = tlvParser.getTag(TagConstants.AFL);
                    byte[] aip = tlvParser.getTag(TagConstants.AIP);
                    byte[] cdol1 = tlvParser.getTag(TagConstants.CDOL_1);
                    byte[] cardKeyData = tlvParser.getTag(TagConstants.CARD_KEY_DATA);
                    byte[] cardkey=new byte[32];
                    System.arraycopy(cardKeyData,0,cardkey,0,32);
                    byte[] encryptR= new byte[32];
                    System.arraycopy(cardKeyData,32,encryptR,0,32);
                    processCData.setEncryptR(encryptR);


                    System.out.println("card key Data : "+CommonUtil.bytesToHex(cardkey));
                    byte[] defaultCDOL1 = tlvParser.getTag(TagConstants.DEFAULT_CDOL1);
                    // Validate essential card data
                    if (afl != null && aip != null && cardKeyData != null && (cdol1 != null || defaultCDOL1 != null)) {
                        byte[] blindedcardKey = new byte[32];
                        System.arraycopy(cardKeyData, 32, blindedcardKey, 0, 32);
                        if (cdol1 == null) {
                            cdol1 = defaultCDOL1;
                        } else {
                            // Perform cryptographic processing with GPO privacy
                            cryptoResponse = gpoPrivacy.execute(cardkey);
                        }
                        // Process AFL (Application File Locator) records
                        int length = afl.length / 4;
                        for (int i = 0; i < length; i++) {
                            int offset = i * 4;
                            byte recordByte = afl[offset];
                            // Validate AFL record
                            if ((recordByte & 0xF0) >> 4 <= 10) {
                                byte[] record = new byte[4];
                                System.arraycopy(afl, offset, record, 0, 4);
                                activeAFL.add(record);
                                context.getDataObject().setActiveAFL(activeAFL);
                                context.getDataObject().setAflFlag(true);
                            }
                        }
                        // Relay Resistance Protocol (RRP) check based on AIP and Kernel Configuration
                        if (AIP.checkBit(2, 1) && KC.checkBit(1, 5)) {
                            context.setKeyword(KeywordConstant.RRP);
                        } else {

                            TVR.setBit(TagConstants.TVR, 5, 1);
                            TVR.resetBit(TagConstants.TVR,5,2);
                            System.out.println("TVR IN GPO Resp : "+ CommonUtil.bytesToHex(tlvParser.getTag(TagConstants.TVR)));
                            context.setKeyword(context.getDataStorage().isEnabled ? KeywordConstant.RD : KeywordConstant.RR);
                       System.out.println("TVR IN GPO Resp : "+ CommonUtil.bytesToHex(tlvParser.getTag(TagConstants.TVR)));
                        }
                    } else {
                        // Card data missing error
                        errorUtil.s202122232425E(context,StatusConstant.CARDDATAMISSING);
                    }
                } else {
                    // Parsing error
                    errorUtil.s202122232425E(context,StatusConstant.PARSINGERROR);
                }
            } else {
                // Invalid response format error
                errorUtil.s202122232425E(context,StatusConstant.PARSINGERROR);
            }
        } else {
            // Handle unsuccessful APDU response
            context.logData("GPO Response: " + CommonUtil.bytesToHex(responseApdu), LogType.DEBUG);
            errorIndication.setL2(StatusConstant.STATUSBYTES);
            errorIndication.setMsgOnError(StatusConstant.EI_NA);
            errorIndication.setSW(new byte[]{responseApdu[responseApdu.length - 2], responseApdu[responseApdu.length - 1]});
            statusUtil.setErrorIndication();
            ops.setStatus(StatusConstant.SELECTNEXT);
            ops.setStart(StatusConstant.STARTC);
            ops.setFieldOffRequest(StatusConstant.OPS_NA);
            statusUtil.setOPS();
            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);
        }
        
        // End command-response pair after completing GPO response processing
        context.endCommandResponsePair("GPO");
        
        // Return early if an error was detected
        if (result != StatusConstant.SUCCESS) {
            return result;
        }
        // Call the next handler in the chain if applicable
        if (nextHandler != null) {
            return nextHandler.execute(context);
        }
        return result;
    }
}
