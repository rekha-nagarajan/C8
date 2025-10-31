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
import com.payhuddle.C8Kernel.Classes.DataStorage;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.common.Parser.DOLParser;
import com.payhuddle.C8Kernel.Signals.Signal;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

import java.util.Iterator;

/**
 * The GPOCommand class initiates a transaction by generating and sending the GPO command to the card.
 */
public class GPOCommand extends KernelHandler {
    private TLVParser tlvParser;
    private ListHandlingUtil listHandling;
    private DataStorage dataStorage;


    /**
     * Executes the GPO command. It generates the command data based on PDOL (Processing Data Object List)
     * and sends it to the card. If DE/DS (Data Exchange/Data Storage) is enabled, it processes additional
     * tags after sending the command.
     *
     * @param context the C8Kernel containing the transaction context
     * @return the result status of the command execution
     */
    @Override
    public byte execute(C8Kernel context) {
        // Start command-response pair tracking
        context.startCommandResponsePair("GPO");
        
        this.tlvParser = context.getTlvParser();
        this.listHandling = context.getListHandling();
        this.dataStorage = context.getDataStorage();

        byte result = StatusConstant.SUCCESS;

        // Retrieve PDOL request value
        byte[] pdolRequest = tlvParser.getTag(TagConstants.PDOL);
        byte[] generateUN = CommonUtil.generateUN();
        tlvParser.setTag(TagConstants.UN, generateUN);
        byte[] pdolValues;
        byte[] pdolRelatedValues;

//        byte[] ttq= new byte[]{0x21, (byte) 0x80,0x00,0x00};
//        tlvParser.setTag(TagConstants.TTQ,ttq);
        if (pdolRequest != null && pdolRequest.length > 0) {
            DOLParser dolParser = new DOLParser(tlvParser);
            pdolValues = dolParser.formatDOL(pdolRequest);
            context.logData("[GPO Command] PDOL Values: " + CommonUtil.bytesToHex(pdolValues), LogType.DEBUG);

            // Construct PDOL-related values
            pdolRelatedValues = new byte[pdolValues.length + 2];
            pdolRelatedValues[0] = (byte) 0x83;
            pdolRelatedValues[1] = (byte) pdolValues.length;
            System.arraycopy(pdolValues, 0, pdolRelatedValues, 2, pdolValues.length);
        } else {
            pdolRelatedValues = new byte[]{(byte) 0x83, 0x00}; // Default if PDOL is absent
        }

        // Prepare GPO command data
        byte[] cmdData = new byte[pdolRelatedValues.length + 6];
        cmdData[0] = (byte) 0x80; // CLA
        cmdData[1] = (byte) 0xA8; // INS
        cmdData[2] = 0x00; // P1
        cmdData[3] = 0x00; // P2
        cmdData[4] = (byte) pdolRelatedValues.length; // LC
        System.arraycopy(pdolRelatedValues, 0, cmdData, 5, pdolRelatedValues.length);
        // cmdData[pdolRelatedValues.length+5]=0x00;
        // Send the command to the server using the callBackFunction object
        try {
            context.logData("[GPO Command]"+CommonUtil.bytesToHex(cmdData),LogType.APDU_COMMAND);
            context.sendCommand(cmdData);
        } catch (Exception e) {
            // Handle any exceptions that might occur while sending the command
            System.err.println("Error sending command: " + e.getMessage());
            // Optionally, set an error result
            result = 1;  // Error status code
            context.endCommandResponsePair("GPO");
            return result;
        }

        // DE/DS implementation
        if (dataStorage.isEnabled()) {
            Iterator<byte[]> it = dataStorage.getTagsToReadYet().iterator();
            while (it.hasNext()) {
                byte[] tag = it.next();
                byte[] tagValue = tlvParser.getTag(CommonUtil.bytesToHex(tag));
                if (tagValue != null) {
                    byte[] tlv = tlvParser.getTLV(CommonUtil.bytesToHex(tag));
                    ListHandlingUtil.addToList(tlv, dataStorage.getDataToSend());
                    it.remove();
                }
            }
            // Process DEK Signal if necessary
            if (!dataStorage.getDataToSend().isEmpty() || !dataStorage.getDataNeeded().isEmpty()) {
                byte[] dataToSend = tlvParser.getTag(TagConstants.Data_To_Send);
                byte[] dataNeeded = tlvParser.getTag(TagConstants.Data_Needed);
                if (dataToSend != null && dataNeeded != null) {
                    byte[] tempData = new byte[dataToSend.length + dataNeeded.length];
                    System.arraycopy(dataToSend, 0, tempData, 0, dataToSend.length);
                    System.arraycopy(dataNeeded, 0, tempData, dataToSend.length, dataNeeded.length);
                    Signal.DEKSignal(tempData);
                }
                ListHandlingUtil.initialise(dataStorage.getDataNeeded());
                ListHandlingUtil.initialise(dataStorage.getDataToSend());
            }
        }
        // Process DET Signal if enabled
        if (dataStorage.isEnabled()) {
            byte[] syncData = Signal.getDETSignal();
            if (syncData != null) {
                listHandling.updateWithDetData(syncData);
            }
        }
        // Execute next handler if present
        if (nextHandler != null) {
            result = nextHandler.execute(context);
        }
        
        // Note: Command-response pair will be ended by GPOResponse
        return result;
    }
}
