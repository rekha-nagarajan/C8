/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 30, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps.CommonProcess;


import com.payhuddle.C8Kernel.APDU.Response;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.*;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;

import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.*;
import com.payhuddle.common.Parser.DOLParser;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;


import java.util.HashMap;
import java.util.Map;


/**
 * Handles processing steps S2627 for transaction data processing.
 */
public class CommonProcessS2627 extends KernelHandler {

    private TLVParser tlvParser;
    private ErrorUtil errorUtil;
    private DataStorage dataStorage;
    private DataObject dataObject;
    private ListHandlingUtil listHandling;
    private StatusUtil statusUtil;
    private ErrorIndication errorIndication;
    private UIRD1 uird1;
    private EMVBitsUtil TVR;
    private OPS ops;
    private C8Kernel context;

    @Override
    public byte execute(C8Kernel context) {
        this.context = context;
        context.logData("[CommonProcessS2627] Starting Common Process S2627 Execution", LogType.INFO);

        this.tlvParser = context.getTlvParser();
        this.errorUtil = context.getErrorUtil();
        this.dataObject = context.getDataObject();
        this.dataStorage = context.getDataStorage();
        this.listHandling = context.getListHandling();
        this.errorIndication = context.getErrorIndication();
        this.uird1 = context.getUird1();
        this.ops = context.getOps();
        this.statusUtil = context.getStatusUtil();
        TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));
        s2627(context);
        if (nextHandler != null) {
            context.logData("[CommonProcessS2627] Proceeding to next handler", LogType.DEBUG);
            nextHandler.execute(context);
        }

        context.logData("[CommonProcessS2627] Common Process S2627 Completed", LogType.INFO);
        return 0;
    }

    /**
     * MainApplication processing logic for step S2627.
     */
    private void s2627(C8Kernel context) {
        context.logData("[CommonProcessS2627] Processing S2627 Logic", LogType.INFO);

        byte[] responseApdu = Response.getResponses().get(Response.getResponses().size() - 1);
        byte[] response = new byte[responseApdu.length - 2];

        // Extract actual response excluding the status word (SW12)
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
        }
        byte[] pan = tlvParser.getTag(TagConstants.PAN);

        if (pan == null) {
            context.logData("[CommonProcessS2627] PAN is missing - Card Data Missing Error", LogType.ERROR);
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

        initializeDataStorage();

        //S2627 B
        context.logData("[CommonProcessS2627] Creating Extended SDA Tag List Related Data", LogType.INFO);
        byte[] extendedSDATagListRelatedData = createExtendedSDATagListRelatedData();

        context.logData("[CommonProcessS2627] Preparing Modified GenAC Response", LogType.INFO);
        byte[] modifiedGenACResponse = prepareModifiedGenACResponse(response);

        context.logData("[CommonProcessS2627] Preparing Input Value for MAC", LogType.INFO);
        byte[] inputValue = prepareInputValue(context, modifiedGenACResponse, extendedSDATagListRelatedData);
        System.out.println("Input Value for MAC : " + CommonUtil.bytesToHex(inputValue));
        context.logData("[CommonProcessS2627] Input Value for MAC prepared", LogType.DEBUG);

        dataObject.setInputValue(inputValue);

        // Handle the result as necessary

    }

    /**
     * Initializes data storage if enabled.
     */
    private void initializeDataStorage() {
        if (dataStorage.isEnabled) {
            context.logData("[CommonProcessS2627] Data storage enabled - initializing", LogType.DEBUG);
            byte[] dataToSend = tlvParser.getTag(TagConstants.Data_To_Send);
            if (dataToSend != null) {
                ListHandlingUtil.initialise(dataStorage.dataToSend);
            }
        }
    }

    /**
     * Creates Extended SDA Tag List Related Data.
     *
     * @return byte array of Extended SDA Tag List Related Data.
     */
    private byte[] createExtendedSDATagListRelatedData() {
        byte[] extendedSDATagList = tlvParser.getTag(TagConstants.Extended_SDA_Tag_List);

        if (extendedSDATagList == null) {
            context.logData("[CommonProcessS2627] Extended SDA Tag List is null - returning empty array", LogType.DEBUG);
            return new byte[0];
        }
        int index = 0;
        byte[] result = new byte[0];
        while (index < extendedSDATagList.length) {
            String tag = tlvParser.parseTag(extendedSDATagList, index);
            index += (tag.length() == 2) ? 1 : 2;
            if (tag.length() == 6) {
                index += 1;
            }
            byte[] tlv = tlvParser.getTLV(tag);
            System.out.println("CP2627 : GetTLV " + CommonUtil.bytesToHex(tlv));
            result = CommonUtil.appendTagData(result, tlv);
        }
        System.out.println("CP2627 : Extended SDA Tag List related Data " + CommonUtil.bytesToHex(result));
        return result;
    }

    /**
     * Prepares the modified Generate AC response.
     *
     * @param response the original CallBackFunction response.
     * @return byte array of modified Generate AC response.
     */
    private byte[] prepareModifiedGenACResponse(byte[] response) {
        context.logData("[CommonProcessS2627] Modifying GenAC Response", LogType.DEBUG);
        String stringResponse = CommonUtil.bytesToHex(response).substring(4);
        stringResponse = removeDataElements(stringResponse);
        byte[] cq = tlvParser.getTag(TagConstants.CARD_QUALIFIER);
        byte[] iad = tlvParser.getTag(TagConstants.ISSUER_APPLICATION_DATA);
        if (cq[0] == 0x01) {
            stringResponse = removeIssuerApplicationData(stringResponse, iad);
        }
        return CommonUtil.hexToByteArray(stringResponse);
    }

    /**
     * Removes specific data elements from the response string.
     *
     * @param stringResponse the response string to modify.
     */
    private String removeDataElements(String stringResponse) {
        stringResponse = stringResponse.replace("9f2608", ""); // Application Cryptogram
        stringResponse = stringResponse.replace(CommonUtil.bytesToHex(tlvParser.getTag(TagConstants.APPLICATION_CRYPTOGRAM)), "");
        stringResponse = stringResponse.replace("9f810508", ""); // EDA MAC
        stringResponse = stringResponse.replace(CommonUtil.bytesToHex(tlvParser.getTag(TagConstants.EDA_MAC)), "");
        return stringResponse;
    }

    /**
     * Removes Issuer Application Data if version in Card Qualifier is 1.
     *
     * @param stringResponse the response string to modify.
     * @param iad            Issuer Application Data.
     */
    private String removeIssuerApplicationData(String stringResponse, byte[] iad) {
        stringResponse = stringResponse.replace("9f10" + CommonUtil.byteToHex((byte) iad.length), "");
        stringResponse = stringResponse.replace(CommonUtil.bytesToHex(iad), "");
        return stringResponse;
    }

    /**
     * Computes the hash of Static Data to be Authenticated.
     *
     * @param extendedSDATagListRelatedData Extended SDA Tag List Related Data.
     * @return SHA-256 hash of Static Data to be Authenticated.
     */
    private byte[] computeSDAHash(C8Kernel context, byte[] extendedSDATagListRelatedData) {
        context.logData("[CommonProcessS2627] Computing SDA Hash", LogType.INFO);
        byte[] sd = dataObject.getStaticData();
        byte[] aipValue = tlvParser.getTag(TagConstants.AIP);
        byte[] sda = new byte[sd.length + extendedSDATagListRelatedData.length + aipValue.length];
        System.arraycopy(sd, 0, sda, 0, sd.length);
        System.arraycopy(extendedSDATagListRelatedData, 0, sda, sd.length, extendedSDATagListRelatedData.length);
        System.arraycopy(aipValue, 0, sda, sd.length + extendedSDATagListRelatedData.length, aipValue.length);

        Map<String, byte[]> requestMap = new HashMap<>();
        requestMap.put("algorithm", CommonUtil.hexToInt("02"));
        requestMap.put("value", sda);
        context.crypto("Hash", requestMap);
        byte[] hashValue = (byte[]) context.getCryptoRequest();
        System.out.println("SDA Hash : " + CommonUtil.bytesToHex(hashValue));
        context.logData("[CommonProcessS2627] SDA Hash computed successfully", LogType.SUCCESS);
        return hashValue;
    }

    /**
     * Prepares the input value for MAC processing.
     *
     * @param modifiedGenACResponse         modified Generate AC response.
     * @param extendedSDATagListRelatedData Extended SDA Tag List Related Data.
     * @return byte array representing the input value.
     */
    private byte[] prepareInputValue(C8Kernel context, byte[] modifiedGenACResponse, byte[] extendedSDATagListRelatedData) {
        DOLParser dolParser = new DOLParser(tlvParser);
        byte[] pdolValues = dolParser.formatDOL(tlvParser.getTag(TagConstants.PDOL));
        byte[] cdolValues = dolParser.formatDOL(tlvParser.getTag(TagConstants.CDOL_1));
        byte[] sdaHash = computeSDAHash(context, extendedSDATagListRelatedData);
        byte[] zeroValue = new byte[]{0x00, 0x00};
        EMVBitsUtil TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));
        if (TVR.checkBit(5, 2) && !TVR.checkBit(5, 1)) {
            context.logData("[CommonProcessS2627] Including Terminal Entropy and Last ERRD Response", LogType.DEBUG);
            byte[] terminalEntropy = dataObject.getTerminalEntropy();
            byte[] lastERRDResponse = dataObject.getLastERRDResponse();
            return CommonUtil.concatenateArrays(zeroValue, pdolValues, cdolValues, terminalEntropy, lastERRDResponse, modifiedGenACResponse, sdaHash);
        } else {
            return CommonUtil.concatenateArrays(zeroValue, pdolValues, cdolValues, modifiedGenACResponse, sdaHash);
        }
    }

}