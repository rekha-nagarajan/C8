/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added command-response pair tracking for GENAC command
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.common.Parser.DOLParser;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;


public class GenACCommand extends KernelHandler {

    private TLVParser tlvParser;
    private DataObject dataObject;


    /**
     * To generate GenAC command and send it
     *
     * @param context
     * @return
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[GenACCommand] Starting Generate AC command execution", LogType.INFO);
        
        this.tlvParser = context.getTlvParser();
        this.dataObject = context.getDataObject();

        // Start command-response pair tracking
        context.startCommandResponsePair("GENAC");

        DOLParser dolParser = new DOLParser(tlvParser);
        byte[] cdolRequest = tlvParser.getTag(TagConstants.CDOL_1);
        //context.logData("[GenACCommand] CDOL1: " + CommonUtil.bytesToHex(cdolRequest), LogType.DEBUG);
        System.out.println("CDOL1 : "+ CommonUtil.bytesToHex(cdolRequest));
        
        byte[] cdolRelatedData = dolParser.formatDOL(cdolRequest);
        context.logData("[GenACCommand] CDOL Related Data: " + CommonUtil.bytesToHex(cdolRelatedData), LogType.DEBUG);
        System.out.println("cdolRelatedData : "+ CommonUtil.bytesToHex(cdolRelatedData));
        
        dataObject.setKernelDecision(StatusUtil.getKernelDecision());
        dataObject.setACType(StatusUtil.getKernelDecision());
        context.logData("[GenACCommand] AC Type set to: " + String.format("0x%02X", dataObject.getACType()), LogType.INFO);
        
        context.logData("[GenACCommand] Constructing GENERATE AC command", LogType.INFO);
        byte[] cmdData = new byte[cdolRelatedData.length + 5];
        cmdData[0] = (byte) 0x80;//CLA
        cmdData[1] = (byte) 0xAE;//INS
        cmdData[2] = dataObject.getACType();//P1
        cmdData[3] = 0x00;//P2
        cmdData[4] = (byte) cdolRelatedData.length;//LC
        System.arraycopy(cdolRelatedData, 0, cmdData, 5, cdolRelatedData.length);//Data
      //  cmdData[cdolRelatedData.length + 1] = 0x00;//LE

        //send Cmd Data to APDUProcess
        try {
            context.logData("[GenACCommand] Sending GENERATE AC command to card", LogType.INFO);
            context.logData("[GenACCommand] "+CommonUtil.bytesToHex(cmdData));
            context.sendCommand(cmdData);
            context.logData("[GenACCommand] GENERATE AC command sent successfully", LogType.SUCCESS);
        } catch (Exception e) {
            context.logData("[GenACCommand] Error sending command: " + e.getMessage(), LogType.ERROR);
            context.endCommandResponsePair("GENAC");
            return 1;
        }

        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[GenACCommand] Proceeding to next handler", LogType.INFO);
            nextHandler.execute(context);
        }
        
        // Note: Command-response pair will be ended by GenACResponse
        context.logData("[GenACCommand] Command execution completed", LogType.INFO);
        return 0;
    }
}
