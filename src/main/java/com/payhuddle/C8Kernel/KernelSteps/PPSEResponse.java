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
import com.payhuddle.C8Kernel.Classes.*;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.common.Classes.AID;
import com.payhuddle.common.Classes.CandidateApp;
import com.payhuddle.common.Classes.TerminalConfiguration;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

import java.util.ArrayList;
import java.util.List;

/**
 * Processes the PPSE response, parses the FCI data, and extracts valid candidate applications.
 */
public class PPSEResponse extends KernelHandler {
    private StatusUtil statusUtil;
    private TLVParser tlvParser;
    private ErrorIndication errorIndication;
    private OPS ops;
    private CandidateApp candidateApp;
    private TerminalConfiguration terminalConfiguration;
private C8Kernel context;

    /**
     * Filters valid candidate applications from the provided list.
     *
     * @param candidateApplications The list of candidate applications.
     * @return The filtered list of valid candidate applications.
     */
    private List<CandidateApp> filterValidCandidates(List<CandidateApp> candidateApplications) {
        context.logData("[PPSE Response] Starting candidate application filtering process", LogType.INFO);
        context.logData("[PPSE Response] Total candidate applications to filter: " + candidateApplications.size(), LogType.DEBUG);

        List<CandidateApp> validCandidates = checkAppInCandidateList(candidateApplications);

        context.logData("[PPSE Response] Filtering completed. Valid candidates found: " + validCandidates.size(), LogType.INFO);
        return validCandidates;
    }

    /**
     * Checks if the given candidate application is present in the stored candidate list.
     *
     * @param candidateApp The candidate application to be checked.
     * @return 1 if the application is found, otherwise 0.
     */
    private  List<CandidateApp> checkAppInCandidateList(List<CandidateApp> candidateApp) {
        context.logData("[PPSE Response] Checking candidate applications against terminal configuration", LogType.INFO);

        List<CandidateApp> validCandidates = new ArrayList<>();
        List<AID> application = this.terminalConfiguration.getApplicationID();

        context.logData("[PPSE Response] Terminal has " + application.size() + " configured AIDs", LogType.DEBUG);
        context.logData("[PPSE Response] Received " + candidateApp.size() + " candidate applications from card", LogType.DEBUG);

        int i;
        boolean isMatch = false;

        for (int k = 0; k < application.size(); k++) {
            context.logData("[PPSE Response] Checking terminal AID #" + (k+1) + " with length: " + application.get(k).getAidLength(), LogType.DEBUG);

            for(CandidateApp candidate : candidateApp) {
                context.logData("[PPSE Response] Comparing with candidate AID length: " + candidate.aidLength, LogType.DEBUG);

                int smallSize;
                isMatch = true;
                // Detect the smaller size between AID (from Terminal) or DF name (from ICC)
                smallSize = application.get(k).getAidLength();
                if (smallSize > candidate.aidLength) {
                    smallSize = candidate.aidLength;
                }

                context.logData("[PPSE Response] Comparing " + smallSize + " bytes for AID matching", LogType.DEBUG);

                // Check if candidate aid is not equal to AID
                for (i = 0; i < smallSize; i++) {
                    if (candidate.aid[i] != application.get(k).getAid()[i]) {
                        isMatch = false;
                        context.logData("[PPSE Response] AID mismatch at byte position: " + i, LogType.DEBUG);
                        break;
                    }
                }

                // Check exact match
                if (isMatch) {
                    context.logData("[PPSE Response] AID match found! Adding to valid candidates list", LogType.INFO);
                    validCandidates.add(candidate);
                } else {
                    context.logData("[PPSE Response] AID does not match terminal configuration", LogType.DEBUG);
                }

//                // Check ASI (Application Selection Indicator)
//                if (application.get(k).isApplicationSelectionIndicator() == true && application.get(k).getAidLength() < candidate.aidLength) {
//                    return false;
//                }

            }
        }

        context.logData("[PPSE Response] Final valid candidates count: " + validCandidates.size(), LogType.INFO);
        return validCandidates;
    }


    /**
     * Executes the PPSE response processing.
     *
     * @param context the kernel context containing the necessary configurations
     * @return the result status of the command execution
     */
    @Override
    public byte execute(C8Kernel context) {

        this.context= context;
        statusUtil = context.getStatusUtil();
        tlvParser = context.getTlvParser();
        errorIndication = context.getErrorIndication();
        this.terminalConfiguration=context.getTerminalConfiguration();
        ops = context.getOps();
        candidateApp = context.getCandidateApp();
        byte result = 0;

        byte[] responseApdu = context.getResponse();
        context.logData("[PPSE Response] Starting PPSE response processing", LogType.INFO);
        context.logData("[PPSE Response] Received APDU response length: " + responseApdu.length, LogType.DEBUG);

        if(responseApdu.length>2) {
            byte[] response = new byte[responseApdu.length - 2];
            if (responseApdu.length > 2) {
                System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);
            }

            context.logData("[PPSE Response]" + CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);
            boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);
            context.logData("[PPSE Response] TLV parsing result: " + parsingResult, LogType.DEBUG);

            // Check status word
            byte sw1 = responseApdu[responseApdu.length - 2];
            byte sw2 = responseApdu[responseApdu.length - 1];
            context.logData("[PPSE Response] Status Word: " + String.format("%02X%02X", sw1, sw2), LogType.DEBUG);

            // If Sw=9000
            if (sw1 == (byte) 0x90 && sw2 == (byte) 0x00 && parsingResult) {
                context.logData("[PPSE Response] Success status word (9000) received and parsing successful", LogType.SUCCESS);

                // Check if 6F tag is present
                if (tlvParser.isTagPresent(TagConstants.FCI_TEMPLATE) && tlvParser.getTag(TagConstants.FCI_TEMPLATE) != null && tlvParser.getTag(TagConstants.FCI_TEMPLATE).length != 0) {
                    context.logData("[PPSE Response] FCI Template (6F) tag found and valid", LogType.INFO);

                    List<CandidateApp> candidateApplications = parseFCI(context);
                    context.logData("[PPSE Response] Parsed " + candidateApplications.size() + " applications from FCI", LogType.INFO);

                    candidateApplications = filterValidCandidates(candidateApplications);
                    candidateApp.setCandidateAppList(candidateApplications);

                    if (candidateApplications.isEmpty()) {
                        context.logData("[PPSE Response] Warning: No valid candidate applications found after filtering", LogType.WARNING);
                    } else {
                        context.logData("[PPSE Response] Successfully set " + candidateApplications.size() + " valid candidate applications", LogType.SUCCESS);
                    }
                } else {
                    context.logData("[PPSE Response] Error: FCI Template (6F) tag missing or invalid", LogType.ERROR);
                    // Handle parsing error
                    errorIndication.setL2(StatusConstant.PARSINGERROR);
                    errorIndication.setMsgOnError(StatusConstant.UIRD_NA);
                    ops.setStatus(StatusConstant.SELECTNEXT);
                    ops.setStart(StatusConstant.STARTC);
                    statusUtil.setErrorIndication();
                    statusUtil.setOPS();
                    statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);

                }
            } else {
                context.logData("[PPSE Response] Error: Invalid status word or parsing failed", LogType.ERROR);
                // Handle parsing error
                errorIndication.setL2(StatusConstant.TRY_ANOTHER_INTERFACE);
                ops.setStatus(StatusConstant.SELECTNEXT);
                ops.setStart(StatusConstant.STARTC);
                statusUtil.setErrorIndication();
                statusUtil.setOPS();
                statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);

            }
        }else{
            context.logData("[PPSE Response] Error: Response APDU too short (length <= 2)", LogType.ERROR);
            result=StatusConstant.NULL_VALUE;
            errorIndication.setL2(StatusConstant.TRY_ANOTHER_INTERFACE);
            ops.setStatus(StatusConstant.SELECTNEXT);
            ops.setStart(StatusConstant.STARTC);
            statusUtil.setErrorIndication();
            statusUtil.setOPS();
            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);

        }


        if (result != StatusConstant.SUCCESS) {
            context.logData("[PPSE Response] Execution failed with result: " + result, LogType.ERROR);
            return result;
        }

        context.logData("[PPSE Response] Processing completed successfully", LogType.SUCCESS);

        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            result = nextHandler.execute(context);
        }
        return result;
    }

    /**
     * Parses the FCI template value (6F) and saves AIDs (4F), Priority Indicator (87), and Kernel ID (9F2A) in the candidate application list.
     *
     * @param context the kernel context
     * @return the list of candidate applications
     */
    private List<CandidateApp> parseFCI(C8Kernel context) {
        context.logData("[PPSE Response] Starting FCI template parsing", LogType.INFO);

        // Get value from A5
        List<CandidateApp> candidateApplications = new ArrayList<>();
        byte[] fciPropTemplate = tlvParser.getTag(TagConstants.FCI_PROP_TEMPLATE);

        if (fciPropTemplate != null && fciPropTemplate.length != 0) {
            context.logData("[PPSE Response] FCI Proprietary Template (A5) found, length: " + fciPropTemplate.length, LogType.DEBUG);

            byte[] issuerDiscretionaryData = tlvParser.getTag(TagConstants.FCI_ISSUER_DISCR_DATA);
            if (issuerDiscretionaryData != null && issuerDiscretionaryData.length != 0) {
                context.logData("[PPSE Response] Issuer Discretionary Data found, length: " + issuerDiscretionaryData.length, LogType.DEBUG);

                int index = 0;
                int appCount = 0;

                while (index < issuerDiscretionaryData.length) {
                    if (CommonUtil.byteToHex(issuerDiscretionaryData[index]).equals(TagConstants.APPLICATION_TEMPLATE)) {
                        appCount++;
                        context.logData("[PPSE Response] Found Application Template #" + appCount + " at index: " + index, LogType.DEBUG);

                        index++;
                        int appTemplateLength = issuerDiscretionaryData[index];
                        context.logData("[PPSE Response] Application Template length: " + appTemplateLength, LogType.DEBUG);

                        index++;
                        int endIndex = index + appTemplateLength;
                        CandidateApp currentApp = null;

                        while (index < endIndex) {
                            switch (issuerDiscretionaryData[index]) {
                            case 0x4F: // AID
                                context.logData("[PPSE Response] Parsing AID (4F) tag", LogType.DEBUG);
                                currentApp = new CandidateApp();
                                currentApp.setAidLength(issuerDiscretionaryData[index + 1]);
                                byte[] aid = new byte[currentApp.getAidLength()];
                                System.arraycopy(issuerDiscretionaryData, index + 2, aid, 0, currentApp.getAidLength());
                                currentApp.setAid(aid);
                                context.logData("[PPSE Response] AID extracted, length: " + currentApp.getAidLength(), LogType.DEBUG);
                                index += 2 + currentApp.getAidLength();
                                break;
                            case 0x50: // Application Label
                                context.logData("[PPSE Response] Parsing Application Label (50) tag", LogType.DEBUG);
                                if (currentApp != null) {
                                    int appLabelLength = issuerDiscretionaryData[index + 1];
                                    byte[] appLabel = new byte[appLabelLength];
                                    System.arraycopy(issuerDiscretionaryData, index + 2, appLabel, 0, appLabelLength);
                                    context.logData("[PPSE Response] Application Label extracted, length: " + appLabelLength, LogType.DEBUG);
                                    index += 2 + appLabelLength;
                                } else {
                                    context.logData("[PPSE Response] Warning: Application Label found but no current app context", LogType.WARNING);
                                    index++;
                                }
                                break;
                            case (byte) 0x87: // Application Priority Indicator
                                context.logData("[PPSE Response] Parsing Priority Indicator (87) tag", LogType.DEBUG);
                                if (currentApp != null) {
                                    byte priorityValue = (byte) (issuerDiscretionaryData[index + 2] & 0x0F);
                                    currentApp.setPriority(priorityValue);
                                    context.logData("[PPSE Response] Priority set to: " + priorityValue, LogType.DEBUG);
                                    index += 3;
                                } else {
                                    context.logData("[PPSE Response] Warning: Priority Indicator found but no current app context", LogType.WARNING);
                                    index++;
                                }
                                break;
                            case (byte) 0x9F:
                                if (currentApp != null && issuerDiscretionaryData[index + 1] == 0x2A) { // Kernel ID
                                    context.logData("[PPSE Response] Parsing Kernel ID (9F2A) tag", LogType.DEBUG);
                                    byte[] kernelID = tlvParser.getTag(TagConstants.KERNEL_ID);
                                    if (kernelID != null) {
                                        currentApp.setKernelID(kernelID);
                                        context.logData("[PPSE Response] Kernel ID set, length: " + kernelID.length, LogType.DEBUG);
                                        index += 2 + kernelID.length;
                                    } else {
                                        context.logData("[PPSE Response] Warning: Kernel ID tag reference but data not found", LogType.WARNING);
                                        index += 2;
                                    }
                                } else {
                                    context.logData("[PPSE Response] Skipping unrecognized 9F tag or no app context", LogType.DEBUG);
                                    index++;
                                }
                                break;
                            default:
                                context.logData("[PPSE Response] Skipping unrecognized tag: " + String.format("%02X", issuerDiscretionaryData[index]), LogType.DEBUG);
                                index++;
                                break;
                            }
                        }

                        if (currentApp != null) {
                            candidateApplications.add(currentApp);
                            context.logData("[PPSE Response] Added candidate application to list. Total count: " + candidateApplications.size(), LogType.INFO);
                        } else {
                            context.logData("[PPSE Response] Warning: Application template processed but no app created", LogType.WARNING);
                        }
                    } else {
                        index++;
                    }
                }
            } else {
                context.logData("[PPSE Response] Warning: FCI Proprietary Template found but no Issuer Discretionary Data", LogType.WARNING);
            }
        } else {
            context.logData("[PPSE Response] Warning: FCI Proprietary Template (A5) not found or empty", LogType.WARNING);
        }

        context.logData("[PPSE Response] FCI parsing completed. Total applications parsed: " + candidateApplications.size(), LogType.INFO);
        
        // End command-response pair after completing PPSE response processing
        context.endCommandResponsePair("PPSE");
        
        return candidateApplications;
    }
}