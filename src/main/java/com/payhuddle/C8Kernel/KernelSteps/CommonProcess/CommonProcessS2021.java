/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added logging for relay resistance data exchange processing
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps.CommonProcess;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Classes.DataStorage;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;

import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.Logging.LogType;

import java.util.List;
import java.util.Objects;

/***
 * Common Processing for Exchange Relay Resistance Data
 */
public class CommonProcessS2021 extends KernelHandler {
    private DataObject dataObject;
    private ListHandlingUtil listHandling;
    private DataStorage dataStorage;
    /**
     * Executes the common processing logic for handling relay resistance data exchange.
     *
     * @param context the current C8Kernel containing the state and data for processing
     * @return
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[CommonProcessS2021] Starting common process S2021 execution", LogType.INFO);
        
        dataObject=context.getDataObject();
        dataStorage=context.getDataStorage();
        // Retrieve the Active AFL (Application File Locator) list from DataObject
        List<byte[]> activeAFL = dataObject.getActiveAFL();
        
        //S2021A
        if (dataStorage.isEnabled) {
            context.logData("[CommonProcessS2021] Data storage enabled, checking for active tags", LogType.DEBUG);
            //Active Tag := GetNextReadDataTagFromList(Tags to Read Yet)
            byte[] activeTag = ListHandlingUtil.getNextReadDataTagFromList(dataStorage.tagsToReadYet);
            if (Objects.requireNonNull(activeTag).length > 0) {
                context.logData("[CommonProcessS2021] Active tag found, setting next command to READ DATA", LogType.INFO);
                //Prepare READ DATA command
                //'Next Cmd' in Next Cmd := READ DATA
                dataObject.setNextCmd(StatusConstant.READDATA);
                context.setKeyword(KeywordConstant.RD);
            } else {
                context.logData("[CommonProcessS2021] No active tag found", LogType.DEBUG);
            }
        } else {
            context.logData("[CommonProcessS2021] Data storage not enabled", LogType.DEBUG);
            //S2021B
            if (activeAFL.isEmpty()) {
                context.logData("[CommonProcessS2021] Active AFL is empty, setting next command to NONE", LogType.INFO);
                // Set the next command to None here
                dataObject.setNextCmd(StatusConstant.NONE);
                // context.setState(new CommonProcessS2021222324());
                context.setKeyword(KeywordConstant.S2021222324);

            } else {
                context.logData("[CommonProcessS2021] Active AFL not empty, setting next command to READ RECORD", LogType.INFO);
                // Set the next command to Read Record
                dataObject.setNextCmd(StatusConstant.READRECORD);
                context.setKeyword(KeywordConstant.RR);

            }
        }
        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[CommonProcessS2021] Proceeding to next handler", LogType.DEBUG);
            nextHandler.execute(context);
        }
        
        context.logData("[CommonProcessS2021] Common process S2021 completed", LogType.INFO);
        return 0;
    }

}