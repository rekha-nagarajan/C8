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

package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.EDAMAC;
import com.payhuddle.C8Kernel.CrytpographicProcess.IADMACProcess;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

/**
 * Class responsible for processing IADMACProcess (Issuer Application Data MAC) in the transaction.
 */
public class IADMAC extends KernelHandler {
    // Pre-initialize required EMV bits and tags
    EMVBitsUtil AIP;
    EMVBitsUtil KQ;
    EMVBitsUtil TVR;
    byte[] defaultIADMACOffset;
    byte[] iadMacOffset;
    byte[] cq;
    byte[] edaMAC;
    byte[] ac;
    byte[] iad;
    byte[] iadMAC;


    private CryptoResponse cryptoResponse;
    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private ErrorUtil errorUtil;
    private IADMACProcess iadmac;
    private EDAMAC edamac;
    private C8Kernel context;

    /**
     * Processes the IADMACProcess based on the current AIP and Kernel Qualifier settings.
     *
     * @param iadmac The Issuer Application Data MAC to be processed.
     */
    public void iadMacProcess(byte[] iadmac, C8Kernel context) {
        context.logData("[IADMAC] Starting IAD MAC Processing", LogType.INFO);

        // Check AIP for 'Copy IAD MAC in IAD' flags and copy the MAC if conditions are met
        //('Copy IAD MAC in IAD' in AIP = 01b) OR ('Copy IAD MAC in IAD' in AIP = 10b)

        if ((!AIP.checkBit(2, 3) && AIP.checkBit(2, 2))
                || (AIP.checkBit(2, 3) && !AIP.checkBit(2, 2))) {
            context.logData("[IADMAC] Copy IAD MAC in IAD flag detected", LogType.DEBUG);

            if (isIADMACOffsetValid()) {
                context.logData("[IADMAC] IAD MAC Offset is valid - copying MAC to IAD", LogType.INFO);
                //S28.6
                // Copy Issuer Application Data MAC in Issuer Application Data
                //'Copy IAD MAC in IAD' in AIP = 01b
                if (!AIP.checkBit(2, 3) && AIP.checkBit(2, 2)) {
                    context.logData("[IADMAC] Using Default IAD MAC Offset", LogType.DEBUG);
                    //IAD [Default IAD MAC Offset+1 : Default IAD MAC Offset+8] := IAD MAC
                    System.arraycopy(iadmac, 0, iad, 13, 8);
                }
                //'Copy IAD MAC in IAD' in AIP = 10b
                else if (AIP.checkBit(2, 3) && !AIP.checkBit(2, 2)) {
                    context.logData("[IADMAC] Using Custom IAD MAC Offset", LogType.DEBUG);
                    //IAD [IAD MAC Offset+1 : IAD MAC Offset+8] := IAD MAC
                    System.arraycopy(iadmac, 0, iad, iadMacOffset[0] + 1, iadMacOffset[0] + 8);
                }
                context.logData("[IADMAC] IAD MAC successfully copied to IAD", LogType.SUCCESS);
            } else {
                context.logData("[IADMAC] IAD MAC Offset validation failed - Card Data Error", LogType.ERROR);
                //'L2' in Error Indication := CARD DATA ERROR
                //'Message ID' in UIRD1 :- ERROR – OTHER CARD
                //'Status' in UIRD1 := NOT READY
                //'Hold Time' in UIRD1 := Message Hold Time
                // OUT (END APPLICATION,Start: N/A)
                errorUtil.endApplication(context, StatusConstant.CARDDATAERROR);
            }
        } else {
            context.logData("[IADMAC] Copy IAD MAC in IAD not required", LogType.DEBUG);
        }

        // Process local authentication if enabled in Kernel Qualifier and AIP
        //S28-A
        //'Local authentication enabled' in Kernel Qualifier is set AND 'Local authentication supported' in AIP is set?
        if (KQ.checkBit(2, 8) && AIP.checkBit(1, 8)) {
            context.logData("[IADMAC] Local authentication enabled - processing certificates", LogType.INFO);
            ProcessCertificate processCertificate = new ProcessCertificate();
            byte processCertificateResult = processCertificate.execute(context);
            //process certificate result

            if (processCertificateResult == StatusConstant.CARDDATAMISSING) {
                context.logData("[IADMAC] Certificate processing failed - Card Data Missing", LogType.ERROR);
                errorUtil.endApplication(context, StatusConstant.CARDDATAERROR);
                return;
            } else if (processCertificateResult == StatusConstant.CAPKMISSING) {
                context.logData("[IADMAC] CA Public Key missing - Setting Local authentication failed in TVR", LogType.WARNING);
                // SET 'Local authentication failed' in TVR
                TVR.setBit(TagConstants.TVR, 1, 8);
            } else {
                context.logData("[IADMAC] Certificate processing completed successfully", LogType.SUCCESS);
            }
        } else {
            context.logData("[IADMAC] Local authentication not required", LogType.DEBUG);
        }

        context.logData("[IADMAC] Preparing data for EDA MAC processing", LogType.INFO);
        byte[] data;
        // Process EDA MAC based on the Card Qualifier value
        if (cq[0] == 0x01) {
            context.logData("[IADMAC] Card Qualifier = 0x01 - Sending EDA MAC with AC and IAD", LogType.DEBUG);
            // Scenario 1: Send EDA MAC along with AC and IAD
            data = new byte[edaMAC.length + ac.length + iad.length];
            System.arraycopy(edaMAC, 0, data, 0, edaMAC.length);
            System.arraycopy(ac, 0, data, edaMAC.length, ac.length);
            System.arraycopy(iad, 0, data, edaMAC.length + ac.length, iad.length);


        } else {
            context.logData("[IADMAC] Card Qualifier != 0x01 - Sending EDA MAC with AC and IAD MAC", LogType.DEBUG);
            // Scenario 2: Send EDA MAC along with AC and IADMACProcess
            data = new byte[ac.length + iadmac.length];

            System.arraycopy(ac, 0, data, 0, ac.length);
            System.arraycopy(iadmac, 0, data, ac.length, iadmac.length);
        }
        System.out.println("Data " + CommonUtil.bytesToHex(data));

        context.logData("[IADMAC] Sending data for EDA MAC validation", LogType.INFO);
        // cloudResponse = apiWrapper.edaMACWrapper(requestMap);
        cryptoResponse = edamac.sendMAC(data, edaMAC);

        // Update EDA status to indicate that EDA MAC processing has been requested
        context.logData("[IADMAC] Setting EDA Status - EDA MAC Processing Requested", LogType.DEBUG);
        statusUtil.setEDAStatus(6, context);

    }

    /**
     * Checks if the IADMACProcess offset is valid for copying the IADMACProcess into the IAD.
     *
     * @return true if the offset is valid; false otherwise.
     */
    public boolean isIADMACOffsetValid() {
        context.logData("[IADMAC] Validating IAD MAC Offset", LogType.DEBUG);

        //Get Length Issuer Application Data
        int iadLength = tlvParser.getTag(TagConstants.ISSUER_APPLICATION_DATA).length;
        context.logData("[IADMAC] IAD Length: " + iadLength, LogType.DEBUG);

        // Condition 1: 'Copy IAD MAC in IAD' in AIP = 01b and default offset is valid
        boolean copyIADMAC01 = !AIP.checkBit(2, 3) && AIP.checkBit(2, 2);
        // Condition 2: 'Copy IAD MAC in IAD' in AIP = 10b, IADMACProcess offset is not null, and offset is valid
        boolean copyIADMAC10 = AIP.checkBit(2, 3) && !AIP.checkBit(2, 2);

        if (copyIADMAC01) {
            boolean isValid = defaultIADMACOffset[0] + 8 <= iadLength;
            context.logData("[IADMAC] Default offset validation result: " + isValid, LogType.DEBUG);
            return isValid;
        } else if (copyIADMAC10 && iadMacOffset != null) {
            boolean isValid = iadMacOffset[0] + 8 <= iadLength;
            context.logData("[IADMAC] Custom offset validation result: " + isValid, LogType.DEBUG);
            return isValid;
        }
        context.logData("[IADMAC] Offset validation failed - conditions not met", LogType.WARNING);
        return false;
    }

    /**
     * Executes the IADMACProcess processing for the given kernel context.
     *
     * @param context The current kernel context.
     * @return
     */
    @Override
    public byte execute(C8Kernel context) {
        this.context= context;
        context.logData("[IADMAC] Starting IAD MAC Execution", LogType.INFO);

        iadmac = new IADMACProcess(context);
        edamac = new EDAMAC(context);
        this.cryptoResponse = context.getCryptoResponse();
        this.tlvParser = context.getTlvParser();
        this.errorUtil = context.getErrorUtil();
        this.statusUtil = context.getStatusUtil();


        context.logData("[IADMAC] Initializing EMV bits and tags", LogType.DEBUG);
        AIP = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.AIP));
        KQ = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.Kernel_Qualifier));
        TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));
        defaultIADMACOffset = tlvParser.getTag(TagConstants.Default_IADMAC_Offset);
        cq = tlvParser.getTag(TagConstants.CARD_QUALIFIER);
        iadMacOffset = tlvParser.getTag(TagConstants.IADMAC_Offset);
        edaMAC = tlvParser.getTag(TagConstants.EDA_MAC);
        ac = tlvParser.getTag(TagConstants.APPLICATION_CRYPTOGRAM);
        iad = tlvParser.getTag(TagConstants.ISSUER_APPLICATION_DATA);
        iadMAC = tlvParser.getTag(TagConstants.IADMAC);

        byte[] inputValue = context.getDataObject().getInputValue();
        System.out.println("IAD MAC input value : " + CommonUtil.bytesToHex(inputValue));

        context.logData("[IADMAC] Processing IAD MAC with input value", LogType.INFO);
        //cloudResponse = apiWrapper.iadMACWrapper(requestMap);
        cryptoResponse = iadmac.processIADMAC(inputValue);

        byte[] iadmac = cryptoResponse.getIADMAC();
        System.out.println("IAD MAC :" + CommonUtil.bytesToHex(iadmac));

        if (cryptoResponse.isIADMACOK()) {
            context.logData("[IADMAC] IAD MAC validation successful", LogType.SUCCESS);
            // If IADMACProcess is valid, process it
            iadMacProcess(iadmac, context);
            context.logData("[IADMAC] IAD MAC is Completed", LogType.SUCCESS);
        } else {
            context.logData("[IADMAC] IAD MAC validation failed", LogType.ERROR);
            // If IADMACProcess is invalid, terminate the transaction with an IAD MAC FAILED error
            //'L2' in Error Indication :=IAD MAC FAILED
            errorUtil.endApplication(context, StatusConstant.IAD_MAC_FAILED);
        }

        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            context.logData("[IADMAC] Proceeding to next handler", LogType.DEBUG);
            nextHandler.execute(context);
        }

        context.logData("[IADMAC] IAD MAC Execution Completed", LogType.INFO);
        return 0;
    }
}