/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 30, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 *           Added comprehensive class name prefixed logging
 */
package com.payhuddle.C8Kernel.KernelSteps.CommonProcess;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;

import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.KernelSteps.ProcessCertificate;
import com.payhuddle.C8Kernel.KernelSteps.TerminalActionAnalysis;
import com.payhuddle.common.Classes.TerminalConfiguration;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;


public class CommonProcessS202122232425 extends KernelHandler {
    byte[] trm;
    byte[] tc;
    EMVBitsUtil TRM;
    EMVBitsUtil TVR;
    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private TerminalConfiguration terminalConfiguration;

    @Override
    public byte execute(C8Kernel context) {
        context.logData("[CommonProcessS202122232425] Starting Common Process S202122232425 Execution", LogType.INFO);

        tlvParser = context.getTlvParser();
        tc = tlvParser.getTag(TagConstants.TERMINAL_CAPABILITIES);
        trm = tlvParser.getTag(TagConstants.TERMINAL_RISK_MANAGEMENT_DATA);
        statusUtil = context.getStatusUtil();
        terminalConfiguration=context.getTerminalConfiguration();

        TRM = new EMVBitsUtil(tlvParser, trm);
        // Initialize necessary EMV bits and data
        context.logData("[CommonProcessS202122232425] Initializing EMV bits and terminal data", LogType.DEBUG);
        EMVBitsUtil KQ = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.Kernel_Qualifier));
        EMVBitsUtil AIP = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.AIP));
        TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));


        long amtAuthorised = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.AMOUNT_AUTH_NUMERIC));
        long cvmRequiredLimit = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Reader_CVM_Required_Limit));
        long ctlFloorLimit = CommonUtil.byteArrayToLong(tlvParser.getTag(TagConstants.Reader_CTL_Floor_Limit));

        context.logData("[CommonProcessS202122232425] Amount Authorised: " + amtAuthorised + ", CVM Limit: " + cvmRequiredLimit + ", Floor Limit: " + ctlFloorLimit, LogType.DEBUG);

        // Check if the crypto read data counter is zero
        if (context.getDataObject().getCryptoReadDataCounter() == 0) {
            context.logData("[CommonProcessS202122232425] Crypto Read Data Counter is 0 - Processing transaction limits", LogType.INFO);

            // Check if the authorized amount exceeds the CVM required limit
            if (amtAuthorised > cvmRequiredLimit) {
                context.logData("[CommonProcessS202122232425] Amount exceeds CVM Required Limit - Setting CVM capabilities", LogType.INFO);
                statusUtil.setOPSByte5(4);
                statusUtil.setOPS();
                tlvParser.setTag(TagConstants.TERMINAL_CAPABILITIES,
                        new byte[]{tc[0], terminalConfiguration.getCvmCapabilityCVMrequired()[0], tc[2]});
                TRM.setBit(TagConstants.TERMINAL_RISK_MANAGEMENT_DATA, 2, 8); // Set 'CVM Limit exceeded'
                context.logData("[CommonProcessS202122232425] CVM Limit exceeded bit set in TRM", LogType.DEBUG);
            } else {
                context.logData("[CommonProcessS202122232425] Amount within CVM Limit - Setting No CVM capabilities", LogType.DEBUG);
                tlvParser.setTag(TagConstants.TERMINAL_CAPABILITIES,
                        new byte[]{tc[0], terminalConfiguration.getCvmCapabilityNoCVMrequired()[0], tc[2]});
            }

            // Set terminal risk management data bits
            context.logData("[CommonProcessS202122232425] Setting Terminal Risk Management Data Bits", LogType.DEBUG);
            setTerminalRiskManagementDataBits(trm, tc);

            // Check if the authorized amount exceeds the contactless floor limit
            if (amtAuthorised > ctlFloorLimit) {
                context.logData("[CommonProcessS202122232425] Amount exceeds Contactless Floor Limit", LogType.WARNING);
                TVR.setBit(TagConstants.TVR, 2, 8); // Set 'Transaction exceeds floor limit'
            }

            // Check if AID matches DF Name
            context.logData("[CommonProcessS202122232425] Validating AID against DF Name", LogType.DEBUG);
            if (!CommonUtil.byteArrayEquals(tlvParser.getTag(TagConstants.Application_Identifier),
                    tlvParser.getTag(TagConstants.DF_NAME))) {
                context.logData("[CommonProcessS202122232425] AID mismatch detected", LogType.WARNING);
                TVR.setBit(TagConstants.TVR, 5, 7); // Set 'AID mismatch between card and terminal'
            } else {
                context.logData("[CommonProcessS202122232425] AID matches DF Name", LogType.SUCCESS);
            }

            // Check if local authentication is required but not performed
            context.logData("[CommonProcessS202122232425] Checking local authentication requirements", LogType.DEBUG);
            if (!KQ.checkBit(2, 8) && !AIP.checkBit(1, 8)) {
                context.logData("[CommonProcessS202122232425] Local authentication not performed", LogType.WARNING);
                TVR.setBit(TagConstants.TVR, 1, 8); // Set 'Local authentication was not performed'
            } else {
                context.logData("[CommonProcessS202122232425] Processing Certificates", LogType.INFO);
                // Call ProcessCertificates
                ProcessCertificate processCertificate = new ProcessCertificate();
                byte result = processCertificate.execute(context);
                if (result == StatusConstant.SUCCESS) {
                    context.logData("[CommonProcessS202122232425] Process Certificate is Completed.", LogType.SUCCESS);
                } else {
                    TVR.setBit(TagConstants.TVR, 1, 3);
                    context.logData("[CommonProcessS202122232425] Process Certificate is Failed", LogType.ERROR);
                }
            }

            // Call Terminal Action Analysis (TAA)
            context.logData("[CommonProcessS202122232425] Starting Terminal Action Analysis", LogType.INFO);
            TerminalActionAnalysis terminalActionAnalysis = new TerminalActionAnalysis();
            terminalActionAnalysis.execute(context);
            context.logData("[CommonProcessS202122232425] TAA is Completed", LogType.SUCCESS);

        } else {
            context.logData("[CommonProcessS202122232425] Crypto Read Data Counter is not 0 - Setting DecryptedData keyword", LogType.INFO);
            // Implement DecryptedData logic
            //S25
            context.setKeyword("DecryptedData");
        }
        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[CommonProcessS202122232425] Proceeding to next handler", LogType.DEBUG);
            context.setKeyword("00");
            nextHandler.execute(context);
        }

        context.logData("[CommonProcessS202122232425] Common Process S202122232425 Completed", LogType.INFO);
        return 0;
    }

    /*
     * To set Terminal Risk Management Data Bits
     * @param trm
     * @param tc
     */
    private void setTerminalRiskManagementDataBits(byte[] trm, byte[] tc) {
        TRM.setBit(TagConstants.TERMINAL_RISK_MANAGEMENT_DATA, trm, 1, 7, tc, 2, 7);
        TRM.setBit(TagConstants.TERMINAL_RISK_MANAGEMENT_DATA, trm, 1, 6, tc, 2, 6);
        TRM.setBit(TagConstants.TERMINAL_RISK_MANAGEMENT_DATA, trm, 1, 4, tc, 2, 4);
        TRM.setBit(TagConstants.TERMINAL_RISK_MANAGEMENT_DATA, trm, 1, 3, tc, 2, 3);
    }
}