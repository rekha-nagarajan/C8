/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Added correlation tracking for command-response pairs
 *           Integrated with WebSocket streaming infrastructure
 *           Added correlation ID reset for new transactions
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.Logging.LogType;

/**
 * Handles the SELECT command for the Proximity Payment System Environment (PPSE).
 * This command selects the PPSE application on the card for further processing.
 */
public class PPSECommand extends KernelHandler {


    /**
     * Executes the PPSE SELECT command by sending it to the card and handling the response.
     *
     * @param context The kernel context containing configurations and server connection.
     * @return The execution result status.
     */
    @Override
    public byte execute(C8Kernel context) {
        // Reset correlation ID for new transaction
        context.resetCorrelationIdForNewTransaction();
        
        // Start command-response pair tracking
       // context.startCommandResponsePair("PPSE");
        
        context.logData("[PPSE Command] Starting PPSE SELECT command execution", LogType.INFO);

        byte result = 0;
        // PPSE AID: "2PAY.SYS.DDF01" (Application Identifier for contactless payments)
        byte[] ppseAid = new byte[]{
                (byte) 0x32, (byte) 0x50, (byte) 0x41, (byte) 0x59,
                (byte) 0x2E, (byte) 0x53, (byte) 0x59, (byte) 0x53,
                (byte) 0x2E, (byte) 0x44, (byte) 0x44, (byte) 0x46,
                (byte) 0x30, (byte) 0x31
        };

        context.logData("[PPSE Command] PPSE AID constructed: 2PAY.SYS.DDF01", LogType.DEBUG);

        // Constructing PPSE SELECT command APDU
        byte[] cmdData = new byte[ppseAid.length + 6];
        cmdData[0] = 0x00;         // CLA: Class byte
        cmdData[1] = (byte) 0xA4;  // INS: Instruction byte for SELECT
        cmdData[2] = 0x04;         // P1: Parameter 1
        cmdData[3] = 0x00;         // P2: Parameter 2
        cmdData[4] = (byte) 0x0E;  // LC: Length of the command data
        System.arraycopy(ppseAid, 0, cmdData, 5, ppseAid.length); // Copy AID
        cmdData[cmdData.length - 1] = 0x00; // LE: Expected length of the response

        // Send the command to the server using the callBackFunction object
        try {
            context.logData("[PPSE Command] Sending PPSE SELECT command to card", LogType.INFO);
            context.logData("[PPSE Command]"+ CommonUtil.bytesToHex(cmdData),LogType.APDU_COMMAND);
            context.sendCommand(cmdData);
            context.logData("[PPSE Command] PPSE SELECT command sent successfully", LogType.SUCCESS);

        } catch (Exception e) {
            // Handle any exceptions that might occur while sending the command
            context.logData("[PPSE Command] Error sending command: " + e.getMessage(), LogType.ERROR);
            System.err.println("Error sending command: " + e.getMessage());
            // Optionally, set an error result
            result = 1;  // Error status code
            
            // End command-response pair on error
            context.endCommandResponsePair("PPSE");
            return result;
        }

        // If execution was not successful, return the error status
        if (result != StatusConstant.SUCCESS) {
            context.logData("[PPSE Command] Command execution failed with result: " + result, LogType.ERROR);
            context.endCommandResponsePair("PPSE");
            return result;
        }

        context.logData("[PPSE Command] Command executed successfully, proceeding to next handler", LogType.INFO);

        // Proceed with the next handler if available
        if (nextHandler != null) {
            result = nextHandler.execute(context);
        }

        // Note: Command-response pair will be ended by PPSEResponse
        return result;
    }
}
