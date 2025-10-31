/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Added comprehensive logging with LogType parameter
 *           Added logging for terminal action analysis decision points
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

/*
 * Terminal Action Analysis
 * Ref: Contactless Book C-8 Kernel 8 Specification v1.1
 * 6.4.2 -> Terminal Action Analysis
 */
public class TerminalActionAnalysis extends KernelHandler {
    private TLVParser tlvParser;


    /*
     * To perform Terminal Action Analysis
     * @param context
     */
    @Override
    public byte execute(C8Kernel context) {
        context.logData("[TerminalActionAnalysis] Starting Terminal Action Analysis", LogType.INFO);
        
        tlvParser = context.getTlvParser();

        byte[] tvr = tlvParser.getTag(TagConstants.TVR);
        byte[] tacDenial = tlvParser.getTag(TagConstants.TAC_Denial);
        byte[] tacOnline = tlvParser.getTag(TagConstants.TAC_Online);
        byte[] terminatType = tlvParser.getTag(TagConstants.TERMINAL_TYPE);
        byte[] aip = tlvParser.getTag(TagConstants.AIP);
        EMVBitsUtil AIP = new EMVBitsUtil(tlvParser, aip);

        context.logData("[TerminalActionAnalysis] Retrieved terminal configuration", LogType.DEBUG);

        // Check TAC Denial
        for (int i = 0; i < 5; i++) {

            if ((tvr[i] & tacDenial[i]) != 0) {
                context.logData("[TerminalActionAnalysis] TAC Denial check failed - DECLINE", LogType.ERROR);
                System.out.println("Decline");
                StatusUtil.setKernelDecision((byte) 0x00); // DECLINE
                return 0;
            }
        }

        context.logData("[TerminalActionAnalysis] TAC Denial check passed", LogType.SUCCESS);

        // Check Terminal Type and Card Capabilities
        boolean isOnlineOnlyTerminal = isOnlineOnlyTerminal(terminatType[0]);
        boolean isOfflineOnlyTerminal = isOfflineOnlyTerminal(terminatType[0]);

        //To Check  AIP  Byte 2 Bit 4 is set or not
        boolean isOnlineOnlyCard = AIP.checkBit(2, 4);

        context.logData("[TerminalActionAnalysis] Terminal type analysis - Online only: " + isOnlineOnlyTerminal + 
                        ", Offline only: " + isOfflineOnlyTerminal + ", Card online only: " + isOnlineOnlyCard, LogType.DEBUG);

        //To Check Online Only Terminal
        if (isOnlineOnlyTerminal) {
            context.logData("[TerminalActionAnalysis] Online only terminal detected - ONLINE", LogType.INFO);
            System.out.println("Online");
            StatusUtil.setKernelDecision((byte) 0x80); // ONLINE
        }

        //To Check Offline Only Terminal
        else if (isOfflineOnlyTerminal) {
            context.logData("[TerminalActionAnalysis] Offline only terminal detected", LogType.INFO);
            System.out.println("offline");
            StatusUtil.setKernelDecision((byte) 0x40); // ACCEPT
            //To Check Online Only card
            if (isOnlineOnlyCard) {
                context.logData("[TerminalActionAnalysis] Offline terminal with online only card - DECLINE", LogType.WARNING);
                System.out.println("Decline -offline");
                StatusUtil.setKernelDecision((byte) 0x00); // DECLINE
            } else {
                context.logData("[TerminalActionAnalysis] Offline terminal processing - ACCEPT", LogType.SUCCESS);
            }
        }

        //To Check Online Only card
        else if (isOnlineOnlyCard) {
            context.logData("[TerminalActionAnalysis] Online only card detected - ONLINE", LogType.INFO);
            System.out.println("Online");
            StatusUtil.setKernelDecision((byte) 0x80); // ONLINE
        } else {
            context.logData("[TerminalActionAnalysis] Standard processing path", LogType.INFO);
        }

        context.logData("[TerminalActionAnalysis] Terminal Action Analysis completed", LogType.INFO);
        return 0;
    }

    /**
     * To Check is Online Only Terminal
     *
     * @param terminalType
     * @return
     */
    private boolean isOnlineOnlyTerminal(byte terminalType) {
        return terminalType == 0x11 || terminalType == 0x21 || terminalType == 0x14 ||
                terminalType == 0x24 || terminalType == 0x34;
    }

    /*
     * To Check is Offline Only Terminal
     * @param terminalType
     * @return
     */
    private boolean isOfflineOnlyTerminal(byte terminalType) {
        return terminalType == 0x23 || terminalType == 0x26 || terminalType == 0x36 ||
                terminalType == 0x13 || terminalType == 0x16;
    }
}
