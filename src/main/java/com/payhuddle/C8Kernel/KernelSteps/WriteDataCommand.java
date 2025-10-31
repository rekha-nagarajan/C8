/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair tracking for WRITE DATA commands
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;
import org.springframework.core.log.LogAccessor;

import java.util.List;

public class WriteDataCommand extends KernelHandler {

    private TLVParser tlvParser;


    @Override
    public byte execute(C8Kernel context) {
        context.logData("[WriteDataCommand] Starting Write Data Command execution", LogType.INFO);
        
        tlvParser = context.getTlvParser();
        //Convert Byte Array to List Data Envelope 1-10 9F8111 to 9F811A
        List<byte[]> dataEnvelopeList = CommonUtil.byteArrayToList(tlvParser, tlvParser.getTag(TagConstants.Data_Envelope_1_10));
        
        context.logData("[WriteDataCommand] Processing " + dataEnvelopeList.size() + " data envelopes", LogType.INFO);
        
        // Start command-response pair tracking
        context.startCommandResponsePair("WRITE_DATA");
        
        int envelopeIndex = 1;
        for (byte[] dataEnvelope : dataEnvelopeList) {
            context.logData("[WriteDataCommand] Processing envelope " + envelopeIndex + " of " + dataEnvelopeList.size(), LogType.DEBUG);

            byte[] cmdData = new byte[9];
            cmdData[0] = (byte) 0x84;
            cmdData[1] = (byte) 0x34;
            cmdData[2] = 0x00;
            cmdData[3] = 0x00;
            cmdData[4] = 0x03;

            //copy data envelope to cmdData
            System.arraycopy(dataEnvelope, 0, cmdData, 5, 3);
            cmdData[8] = 0x00;

            // Send cmdData to APDU Process
            try {
                context.logData("[WriteDataCommand] Sending WRITE DATA command for envelope " + envelopeIndex, LogType.INFO);
                context.logData("[WriteDataCommand]"+ CommonUtil.bytesToHex(cmdData), LogType.APDU_COMMAND);
                context.sendCommand(cmdData);
                context.logData("[WriteDataCommand] WRITE DATA command sent successfully for envelope " + envelopeIndex, LogType.SUCCESS);
            } catch (Exception e) {
                context.logData("[WriteDataCommand] Error sending command: " + e.getMessage(), LogType.ERROR);
                context.endCommandResponsePair("WRITE_DATA");
                return 1;
            }
            envelopeIndex++;
        }
        
        context.logData("[WriteDataCommand] All WRITE DATA commands sent successfully", LogType.SUCCESS);
        
        if (nextHandler != null) {
            context.logData("[WriteDataCommand] Proceeding to next handler", LogType.INFO);
            nextHandler.execute(context);
        }
        
        // Note: Command-response pair will be ended by WriteDataResponse
        context.logData("[WriteDataCommand] Command execution completed", LogType.INFO);
        return 0;
    }
}
