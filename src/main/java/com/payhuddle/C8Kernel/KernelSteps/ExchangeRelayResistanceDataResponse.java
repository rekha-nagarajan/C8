/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair ending for EXCHANGE RRD
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.APDU.Response;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.Logging.LogType;

/**
 * Handles the response for the Exchange Relay Resistance Data command.
 */
public class ExchangeRelayResistanceDataResponse extends KernelHandler {

    private TLVParser tlvParser;
    private ErrorUtil errorUtil;
    private DataObject dataObject;
    private ErrorIndication errorIndication;


    /**
     * Gets response from APDU and parses it.
     *
     * @param context the kernel context containing the necessary configurations
     * @return the result status of the command execution
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[ExchangeRRDResponse] Starting Exchange Relay Resistance Data Response processing", LogType.INFO);
        
        tlvParser = context.getTlvParser();
        errorUtil = context.getErrorUtil();
        dataObject = context.getDataObject();
        errorIndication = context.getErrorIndication();
        byte result = 0;
        // Compute Time taken
        long timeTaken = CommonUtil.stopTimer();
        context.logData("[ExchangeRRDResponse] Measured time taken: " + timeTaken + " ms", LogType.DEBUG);

        byte[] responseApdu = Response.getResponses().get(Response.getResponses().size() - 1);
        context.logData("[ExchangeRRDResponse] Retrieved APDU response, length: " + responseApdu.length, LogType.DEBUG);

        context.logData("[ExchangeRRDResponse] "+ CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);
        byte[] response = new byte[responseApdu.length - 2];
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
        }

        // If SW=9000
        if (responseApdu[responseApdu.length - 2] == (byte) 0x90 && responseApdu[responseApdu.length - 1] == (byte) 0x00) {
            context.logData("[ExchangeRRDResponse] Status word 9000 - Success", LogType.SUCCESS);
            // Length of Response Message Data Field > 11 && Response Message Data Field[0] = '80' && Response Message Data Field[1] = '0A'
            if (responseApdu.length > 11 && response[0] == (byte) 0x80 && response[1] == (byte) 0x0A) {
                context.logData("[ExchangeRRDResponse] Valid response format detected", LogType.DEBUG);
                boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);
                if (!parsingResult) {
                    context.logData("[ExchangeRRDResponse] Response parsing failed", LogType.ERROR);
                    return StatusConstant.PARSINGERROR;
                }
                context.logData("[ExchangeRRDResponse] Response parsed successfully", LogType.SUCCESS);

                // To get Response Format1 value
                byte[] responseFormat1 = tlvParser.getTag(TagConstants.RESPONSE_FORMAT_1);

                // To set Last ERRD Response
                dataObject.setLastERRDResponse(responseFormat1);

                EMVBitsUtil TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));

                byte[] deviceRREntropy = new byte[4];
                byte[] minTimeProcessingRRAPDU = new byte[2];
                byte[] maxTimeProcessingRRAPDU = new byte[2];
                byte[] deviceEstimatedTransmissionTimeForRRRAPDU = new byte[2];

                System.arraycopy(responseFormat1, 0, deviceRREntropy, 0, 4);
                System.arraycopy(responseFormat1, 4, minTimeProcessingRRAPDU, 0, 2);
                System.arraycopy(responseFormat1, 6, maxTimeProcessingRRAPDU, 0, 2);
                System.arraycopy(responseFormat1, 8, deviceEstimatedTransmissionTimeForRRRAPDU, 0, 2);

                long terminalExpectedTransmissionTimeForRRCAPDU = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Terminal_Expected_Transmission_Time_For_RR_CAPDU));
                long terminalExpectedTransmissionTimeForRRRAPDU = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Terminal_Expected_Transmission_Time_For_RR_RAPDU));
                long deviceEstimatedTransmissionTimeForRelayResistanceRAPDU = CommonUtil.byteArrayToLong(deviceEstimatedTransmissionTimeForRRRAPDU);
                long maxTimeForProcessingRelayResistanceAPDU = CommonUtil.byteArrayToLong(maxTimeProcessingRRAPDU);
                long min = Math.min(deviceEstimatedTransmissionTimeForRelayResistanceRAPDU, maxTimeForProcessingRelayResistanceAPDU);
                long minTimeForProcessingRelayResistanceAPDU = CommonUtil.byteArrayToLong(minTimeProcessingRRAPDU);

                long measuredRRProcessingTime = Math.max(0, (timeTaken / 100) - terminalExpectedTransmissionTimeForRRCAPDU - min);
                long relayResistanceTimeExcess = Math.max(0, measuredRRProcessingTime - terminalExpectedTransmissionTimeForRRRAPDU);
                long minRelayResistanceGracePeriod = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Minimum_Relay_Resistance_Grace_Period));
                long maxRelayResistanceGracePeriod = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Maximum_Relay_Resistance_Grace_Period));
                long relayResistanceTimeTransmissionMismatchThreshold = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Relay_Resistance_Transmission_Time_Mismatch_Threshold));
                long relayResistanceAccuracyThreshold = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Relay_Resistance_Accuracy_Threshold));

                context.logData("[ExchangeRRDResponse] Measured RR processing time: " + measuredRRProcessingTime, LogType.DEBUG);

                // Measured Relay Resistance Processing Time < MAX (0,(Min Time For Processing Relay Resistance APDU -Minimum Relay Resistance Grace Period))
                if (measuredRRProcessingTime < Math.max(0, (minTimeForProcessingRelayResistanceAPDU - minRelayResistanceGracePeriod))) {
                    context.logData("[ExchangeRRDResponse] RR processing time too short - card data error", LogType.ERROR);
                    // Set Error s202122232425E
                    errorUtil.s202122232425E(context, StatusConstant.CARDDATAERROR);
                }
                // If RRPCounter < 2 and measured time exceeds max time + grace period
                else if ((dataObject.getRRPCounter() < 0x02) && (measuredRRProcessingTime > maxTimeForProcessingRelayResistanceAPDU + maxRelayResistanceGracePeriod)) {
                    context.logData("[ExchangeRRDResponse] RR time exceeded, incrementing RRP counter", LogType.WARNING);
                    dataObject.setRRPCounter(dataObject.getRRPCounter() + 1);
                    context.setKeyword(KeywordConstant.RRP);
                }
                // If measured time exceeds max time + grace period
                else if (measuredRRProcessingTime > maxTimeForProcessingRelayResistanceAPDU + maxRelayResistanceGracePeriod) {
                    context.logData("[ExchangeRRDResponse] RR time exceeded maximum threshold, setting TVR bit", LogType.WARNING);
                    TVR.setBit(TagConstants.TVR, 5, 3);
                }
                // If accuracy threshold exceeded
                else if ((deviceEstimatedTransmissionTimeForRelayResistanceRAPDU != 0) && (terminalExpectedTransmissionTimeForRRRAPDU != 0) &&
                        ((((deviceEstimatedTransmissionTimeForRelayResistanceRAPDU * 100) / terminalExpectedTransmissionTimeForRRRAPDU) < relayResistanceTimeTransmissionMismatchThreshold) ||
                                (((terminalExpectedTransmissionTimeForRRRAPDU * 100) / deviceEstimatedTransmissionTimeForRelayResistanceRAPDU) < relayResistanceTimeTransmissionMismatchThreshold) ||
                                (Math.max(0, (measuredRRProcessingTime - minTimeForProcessingRelayResistanceAPDU)) > relayResistanceAccuracyThreshold))) {
                    context.logData("[ExchangeRRDResponse] RR accuracy threshold exceeded, setting TVR bit", LogType.WARNING);
                    TVR.setBit(TagConstants.TVR, 5, 4);
                } else {
                    context.logData("[ExchangeRRDResponse] RR verification successful", LogType.SUCCESS);
                    TVR.setBit(TagConstants.TVR, 5, 2);
                    TVR.resetBit(TagConstants.TVR, 5, 1);
                }
            } else {
                context.logData("[ExchangeRRDResponse] Invalid response format", LogType.ERROR);
                errorUtil.s202122232425E(context, StatusConstant.PARSINGERROR);
            }
        } else {
            context.logData("[ExchangeRRDResponse] Status word is not 9000 - Error response", LogType.ERROR);
            // Handle status bytes error
            errorIndication.setSW(new byte[]{response[response.length - 2], response[response.length - 1]});
            errorUtil.s202122232425E(context, StatusConstant.STATUSBYTES);
        }

        // End command-response pair tracking
        context.endCommandResponsePair("EXCHANGE_RRD");

        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[ExchangeRRDResponse] Proceeding to next handler", LogType.INFO);
            result = nextHandler.execute(context);
        }
        
        context.logData("[ExchangeRRDResponse] Response processing completed", LogType.INFO);
        return result; // Return the result status
    }
}
