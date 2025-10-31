/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair tracking for READ DATA commands
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

import java.util.List;

/*
 * READ DATA command is used to retrieve one of the Data Envelope x data objects from the Card.
 * The READ DATA command is implemented for the DE/DS Implementation Option.
 * This class sends the command to retrieve the data based on the parsed envelope.
 */
public class ReadDataCommand extends KernelHandler {
    private TLVParser tlvParser;


    /**
     * Executes the Read Data Command by retrieving data from the card.
     * This method processes the Data Envelopes and sends the corresponding command to the APDU process.
     *
     * @param context C8Kernel that contains necessary information like the TLVParser and ServerConnection.
     * @return A byte (currently always 0, could be modified if required).
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[ReadDataCommand] Starting Read Data Command execution", LogType.INFO);
        
        byte result = 0;
        // Initialize the TLVParser and ServerConnection from context
        this.tlvParser = context.getTlvParser();

        // Convert Byte Array to List (Data Envelope 1-10, tags 9F8111 to 9F811A)
        List<byte[]> dataEnvelopeList = CommonUtil.byteArrayToList(tlvParser, tlvParser.getTag(TagConstants.Data_Envelope_1_10));
        
        context.logData("[ReadDataCommand] Processing " + dataEnvelopeList.size() + " data envelopes", LogType.INFO);
        
        // Start command-response pair tracking
        context.startCommandResponsePair("READ_DATA");
        
        // Iterate through each Data Envelope and send the corresponding Read Data Command
        int envelopeIndex = 1;
        for (byte[] dataEnvelope : dataEnvelopeList) {
            context.logData("[ReadDataCommand] Processing envelope " + envelopeIndex + " of " + dataEnvelopeList.size(), LogType.DEBUG);
            // Initialize command data array (fixed size of 9 bytes)
            byte[] cmdData = new byte[9];
            cmdData[0] = (byte) 0x84; // Command Byte 1: Read Data Command
            cmdData[1] = (byte) 0x32; // Command Byte 2: Sub Command or Additional Info
            cmdData[2] = 0x00;        // Placeholder or reserved byte
            cmdData[3] = 0x00;        // Placeholder or reserved byte
            cmdData[4] = (byte) 0x03; // Fixed byte for Read Data operation
            // Copy the relevant Data Envelope part into the command data
            System.arraycopy(dataEnvelope, 0, cmdData, 5, 3); // Copy 3 bytes from dataEnvelope to cmdData
            cmdData[8] = 0x00; // Final byte (could be a checksum or reserved byte)

            // Send the command to the server using the callBackFunction object
            try {
                context.logData("[ReadDataCommand] Sending READ DATA command for envelope " + envelopeIndex, LogType.INFO);
                context.logData("[ReadDataCommand]"+CommonUtil.bytesToHex(cmdData),LogType.APDU_COMMAND);
                context.sendCommand(cmdData);
                context.logData("[ReadDataCommand] READ DATA command sent successfully for envelope " + envelopeIndex, LogType.SUCCESS);
            } catch (Exception e) {
                // Handle any exceptions that might occur while sending the command
                context.logData("[ReadDataCommand] Error sending command: " + e.getMessage(), LogType.ERROR);
                System.err.println("Error sending command: " + e.getMessage());
                // Optionally, set an error result
                result = 1;  // Error status code
                context.endCommandResponsePair("READ_DATA");
                return result;
            }
            envelopeIndex++;
        }
        
        context.logData("[ReadDataCommand] All READ DATA commands sent successfully", LogType.SUCCESS);
        
        // If there is a next handler in the chain, invoke its execute method
        if (nextHandler != null) {
            context.logData("[ReadDataCommand] Proceeding to next handler", LogType.INFO);
            result = nextHandler.execute(context);
        }
        
        // Note: Command-response pair will be ended by ReadDataResponse
        context.logData("[ReadDataCommand] Command execution completed", LogType.INFO);
        // Return 0 (could be updated based on the result of the command execution)
        return result;
    }
}