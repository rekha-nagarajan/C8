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
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.Logging.LogType;

import java.util.List;
/**
 * The READ RECORD command reads a file record in a linear file. The response of the Card consists of returning the record.
 */
public class ReadRecordCommand extends KernelHandler {
    private DataObject dataObject;

    /**
     * Executes the read record command.
     * @param context The context containing dataObject and callBackFunction.
     * @return The result status of the operation.
     */
    @Override
    public byte execute(C8Kernel context) {
        // Start command-response pair tracking
        //context.startCommandResponsePair("READ_RECORD");
        
        // Retrieve necessary objects from the context
        this.dataObject = context.getDataObject();

        byte result = StatusConstant.SUCCESS; // Default to success
        // Retrieve the Active AFL (Application File Locator) tag (Tag:94)
        List<byte[]> afl = dataObject.getActiveAFL();
        // Initializing record variables
        byte records = 0;
        // If AFL flag is true and AFL list is not empty, set the records
        if (dataObject.isAflFlag() && !afl.isEmpty()) {

            dataObject.setRecords(afl.get(0)[1]); // Set the number of records
            records = dataObject.getRecords();
            System.out.println("Records Command : " + records);
        }else{
            records = dataObject.getRecords();
           System.out.println("Else Records Command : " + records);
        }
        // Process the AFL if not empty
        if (!afl.isEmpty()) {
            for (byte[] b : afl) {
                // Calculate SFI (File Identifier)
                /**
                 * Extract the upper 5 bits from b[0], set the 3rd bit (0x04), and store the result in p2.
                 * For Example: b[0]=08 -> 0000 1000 => 01000 + 100 = 01100 => 0x0C
                 */
                byte p2 = (byte) ((b[0] & 0xF8) | 0x04);
                dataObject.setCurrentAFL(b);
                /**
                 * The fourth byte indicates the number of records involved in ODA.
                 * If the fourth byte is greater than 0, then set the signed flag to true.
                 */
                dataObject.setSignedFlag(b[3] > 0);
                // Loop through the records to process each record in the AFL
                for (int record = records; record <= b[2]; record++) {
                    context.logData("Processing Record : " + record, LogType.DEBUG);
                    dataObject.setRecords((byte) record); // Update record count
                    dataObject.setCurrentAFLRecord((byte) record); // Set current AFL record
                    // Prepare the command data for the Read Record command
                    byte[] cmdData = new byte[5];
                    cmdData[0] = (byte) 0x00; // CLA (Class byte)
                    cmdData[1] = (byte) 0xB2; // INS (Instruction byte)
                    cmdData[2] = (byte) record; // P1 (Record number)
                    cmdData[3] = p2; // P2 (SFI)
                    cmdData[4] = (byte) 0x00; // LE (Expected length of the response)
                    // Send the command to the server
                    System.out.println("Read Record Command : "+ CommonUtil.bytesToHex(cmdData));
                    context.logData("[ReadRecordCommand]"+CommonUtil.bytesToHex(cmdData),LogType.APDU_COMMAND);
                    context.sendCommand(cmdData);
                    // Check the result of the server command
                    if (result != StatusConstant.SUCCESS) {
                        context.endCommandResponsePair("READ_RECORD");
                        return result; // If the command failed, return the failure result
                    }
                    // If there is a next handler, pass control to it
                    if (nextHandler != null) {
                        result = nextHandler.execute(context);
                        return result;
                    }
                }
            }
        } else {
            // If no AFL records are available, set the next command to NONE
            dataObject.setNextCmd(StatusConstant.NONE);
        }

        // If there was an issue with the result, return the failure result
        if (result != StatusConstant.SUCCESS) {
            context.endCommandResponsePair("READ_RECORD");
            return result;
        }
        // If there is a next handler, execute it
        if (nextHandler != null) {
            result = nextHandler.execute(context);
            return result;
        }
        
        // Note: Command-response pair will be ended by ReadRecordResponse
        return result;
    }
}
