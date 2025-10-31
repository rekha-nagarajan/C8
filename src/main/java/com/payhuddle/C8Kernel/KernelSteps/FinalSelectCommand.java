/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author: Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Added correlation tracking for command-response pairs
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.common.Classes.CandidateApp;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.Logging.LogType;

import java.util.Comparator;
import java.util.List;

/**
 * The FinalSelectCommand class is responsible for sorting candidate applications
 * based on priority and selecting the final AID (Application Identifier).
 */
public class FinalSelectCommand extends KernelHandler {
    private CandidateApp candidateApp;
    private StatusUtil statusUtil;
    private TLVParser tlvParser;
    private OPS ops;

    private C8Kernel context;

    /**
     * Sorts the given list of candidate applications based on priority.
     * If an application has a priority of 0, it is assigned a default value of 20.
     *
     * @param candidateApps List of candidate applications.
     * @return The candidate application with the highest priority.
     */
    private CandidateApp sortAndFinalAID(List<CandidateApp> candidateApps, C8Kernel context) {
        context.logData("[Final Select Command] Starting application sorting and selection process", LogType.INFO);

        if (candidateApps == null || candidateApps.isEmpty()) {
            context.logData("[Final Select Command] Error: No candidate applications provided", LogType.ERROR);
            return null; // Return null if there are no candidates.
        }

        context.logData("[Final Select Command] Processing " + candidateApps.size() + " candidate applications", LogType.INFO);

        // Log initial priorities
        for (int i = 0; i < candidateApps.size(); i++) {
            CandidateApp app = candidateApps.get(i);
            context.logData("[Final Select Command] App " + (i + 1) + " initial priority: " + app.getPriority() +
                    ", AID length: " + app.getAidLength(), LogType.DEBUG);
        }

        // Assign a default priority of 20 to applications with priority 0.
        int defaultPriorityCount = 0;
        for (CandidateApp app : candidateApps) {
            if (app.getPriority() == 0) {
                app.setPriority(20);
                defaultPriorityCount++;

            }
        }

        if (defaultPriorityCount > 0) {
            context.logData("[Final Select Command] Total applications assigned default priority: " + defaultPriorityCount, LogType.DEBUG);
        }

        // Sort candidate applications based on priority in ascending order.
        context.logData("[Final Select Command] Sorting applications by priority (ascending order)", LogType.INFO);
        candidateApps.sort(Comparator.comparingInt(CandidateApp::getPriority));

        // Log final sorted priorities
        context.logData("[Final Select Command] Applications after sorting:", LogType.DEBUG);
        for (int i = 0; i < candidateApps.size(); i++) {
            CandidateApp app = candidateApps.get(i);
            context.logData("[Final Select Command] Position " + (i + 1) + " priority: " + app.getPriority() +
                    ", AID length: " + app.getAidLength(), LogType.DEBUG);
        }

        // Return the application with the highest priority (first after sorting).
        CandidateApp selectedApp = candidateApps.get(0);
        context.logData("[Final Select Command] Selected application with priority: " + selectedApp.getPriority(), LogType.INFO);
        context.logData("[Final Select Command] Selected AID length: " + selectedApp.getAidLength(), LogType.DEBUG);

        // Store the selected AID in TLV parser
        tlvParser.setTag(TagConstants.AID, selectedApp.getAid());

        return selectedApp;
    }

    /**
     * Executes the final select command by sending an APDU (Application Protocol Data Unit) to the card.
     *
     * @param context C8Kernel containing the necessary configurations.
     * @return Status of command execution.
     */
    @Override
    public byte execute(C8Kernel context) {
        this.context = context;
        
        // Start command-response pair tracking
        context.startCommandResponsePair("FINAL_SELECT");
        
        context.logData("[Final Select Command] Starting Final Select command execution", LogType.INFO);

        byte result = 0;
        this.candidateApp = context.getCandidateApp();
        statusUtil = context.getStatusUtil();
        ops = context.getOps();
        tlvParser = context.getTlvParser();

        CandidateApp app = null;
        List<CandidateApp> candidateAppList = candidateApp.getCandidateAppList();

        context.logData("[Final Select Command] Retrieved candidate application list with " +
                (candidateAppList != null ? candidateAppList.size() : 0) + " applications", LogType.INFO);

        // Sort and select the final AID if at least one candidate application exists.
        if (candidateAppList != null && !candidateAppList.isEmpty()) {
            context.logData("[Final Select Command] Processing candidate applications for final selection", LogType.INFO);

            app = sortAndFinalAID(candidateAppList, context);
            if (app == null) {
                context.logData("[Final Select Command] Error: Application sorting returned null", LogType.ERROR);
                ops.setStatus(StatusConstant.SELECTNEXT);
                ops.setStart(StatusConstant.STARTC);
                ops.setFieldOffRequest(StatusConstant.OPS_NA);
                statusUtil.setOPS();
                statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);
                context.endCommandResponsePair("FINAL_SELECT");
                return StatusConstant.TRY_ANOTHER_INTERFACE;
            }
        } else {
            context.logData("[Final Select Command] Error: No candidate applications available", LogType.ERROR);
            ops.setStatus(StatusConstant.SELECTNEXT);
            ops.setStart(StatusConstant.STARTC);
            ops.setFieldOffRequest(StatusConstant.OPS_NA);
            statusUtil.setOPS();
            statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.Discretionary_Data);
            context.endCommandResponsePair("FINAL_SELECT");
            return StatusConstant.TRY_ANOTHER_INTERFACE;
        }

        // Construct the final select APDU command.
        context.logData("[Final Select Command] Constructing SELECT APDU command", LogType.INFO);
        byte[] cmdData = new byte[app.getAidLength() + 6];
        cmdData[0] = 0x00;             // CLA (Class Byte)
        cmdData[1] = (byte) 0xA4;      // INS (Instruction Byte)
        cmdData[2] = 0x04;             // P1 (Parameter 1)
        cmdData[3] = 0x00;             // P2 (Parameter 2)
        cmdData[4] = (byte) app.getAidLength(); // LC (Length of AID)
        // Copy AID data into the command.
        System.arraycopy(app.getAid(), 0, cmdData, 5, app.getAidLength());
        cmdData[cmdData.length - 1] = 0x00; // LE (Expected length of response)

        // Log the AID bytes
        StringBuilder aidHex = new StringBuilder();
        for (int i = 0; i < app.getAidLength(); i++) {
            aidHex.append(String.format("%02X ", app.getAid()[i]));
        }
        context.logData("[Final Select Command] AID data: " + aidHex.toString().trim(), LogType.DEBUG);

        // Send the command to the server using the callBackFunction object
        context.logData("[Final Select Command] Sending SELECT command to card", LogType.INFO);
        try {
            context.logData("[Final Select Command] "+ CommonUtil.bytesToHex(cmdData));
            context.sendCommand(cmdData);
            context.logData("[Final Select Command] SELECT command sent successfully", LogType.SUCCESS);
        } catch (Exception e) {
            // Handle any exceptions that might occur while sending the command
            context.logData("[Final Select Command] Error sending command: " + e.getMessage(), LogType.ERROR);
            context.logData("[Final Select Command] Exception type: " + e.getClass().getSimpleName(), LogType.DEBUG);
            System.err.println("Error sending command: " + e.getMessage());
            // Optionally, set an error result
            result = 1;  // Error status code
            context.endCommandResponsePair("FINAL_SELECT");
            return result;
        }

        // If command execution is not successful, return the result.
        if (result != StatusConstant.SUCCESS) {
            context.logData("[Final Select Command] Command execution failed with result: " + result, LogType.ERROR);
            context.endCommandResponsePair("FINAL_SELECT");
            return result;
        }

        context.logData("[Final Select Command] Command execution completed successfully", LogType.SUCCESS);

        // Proceed to the next handler if available.
        if (nextHandler != null) {
            result = nextHandler.execute(context);
        }

        return result;
    }
}