/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair tracking for EXCHANGE RRD command
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.Logging.LogType;

/**
 * Handles the Exchange Relay Resistance Data command.
 * This command generates a relay resistance entropy value and sends it to the server.
 */
public class ExchangeRelayResistanceDataCommand extends KernelHandler {
    long startTime = CommonUtil.startTimer();
    private DataObject dataObject;


    /**
     * Generates the ERRD command with terminal relay resistance entropy and sends it to the server.
     *
     * @param context the kernel context containing the necessary configurations
     * @return the result status of the command execution
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[ExchangeRRDCommand] Starting Exchange Relay Resistance Data command execution", LogType.INFO);

        byte result = 0;
        // Initialize required objects from context
        dataObject = context.getDataObject();

        // Start command-response pair tracking
        context.startCommandResponsePair("EXCHANGE_RRD");

        // Generate terminal relay resistance entropy (UN)
        byte[] terminalRelayResistanceEntropy = CommonUtil.generateUN();
        context.logData("[ExchangeRRDCommand] Generated terminal entropy: " + CommonUtil.bytesToHex(terminalRelayResistanceEntropy), LogType.DEBUG);
        
        dataObject.setTerminalEntropy(terminalRelayResistanceEntropy); // Save entropy to dataObject
        context.logData("[ExchangeRRDCommand] Terminal entropy saved to data object", LogType.DEBUG);
        
        // Prepare the command data array (10 bytes)
        context.logData("[ExchangeRRDCommand] Constructing EXCHANGE RRD command", LogType.INFO);
        byte[] cmdData = new byte[10];
        cmdData[0] = (byte) 0x80;
        ;  // CLA
        cmdData[1] = (byte) 0xEA;  // INS
        cmdData[2] = (byte) 0x00;   // P1
        cmdData[3] = (byte) 0x00;   // P2
        cmdData[4] = (byte) 0x04;   // LC
        System.arraycopy(terminalRelayResistanceEntropy, 0, cmdData, 5, 4); // Copy entropy to command data
        cmdData[9] = (byte) 0x00;   // LE

        // Send the command to the server using the callBackFunction object
        try {
            context.logData("[ExchangeRRDCommand] Sending EXCHANGE RRD command to card", LogType.INFO);
            context.logData("[ExchangeRRDCommand] "+CommonUtil.bytesToHex(cmdData));
            context.sendCommand(cmdData);
            context.logData("[ExchangeRRDCommand] EXCHANGE RRD command sent successfully", LogType.SUCCESS);
        } catch (Exception e) {
            // Handle any exceptions that might occur while sending the command
            context.logData("[ExchangeRRDCommand] Error sending command: " + e.getMessage(), LogType.ERROR);
            System.err.println("Error sending command: " + e.getMessage());
            // Optionally, set an error result
            result = 1;  // Error status code
            context.endCommandResponsePair("EXCHANGE_RRD");
            return result;
        }
        // If there is a next handler, call its execute method
        if (nextHandler != null) {
          //  context.logData("[ExchangeRRDCommand] Proceeding to next handler", LogType.INFO);
            result = nextHandler.execute(context);
        }
        
        // Note: Command-response pair will be ended by ExchangeRelayResistanceDataResponse
        context.logData("[ExchangeRRDCommand] Command execution completed", LogType.INFO);
        return result; // Return the result status
    }
}