/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.KernelSteps;


import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Classes.UIRD1;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.common.Classes.*;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.EncryptMessage;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

import java.util.HashMap;
import java.util.Map;

public class EDAResults extends KernelHandler {
    /**
     * Performs additional EDA processing based on the current status and checks
     * for the completion of the EDA process. It also validates the CID and updates the TVR.
     *
     * @param context The current kernel context.
     */

    public C8Kernel context;
    private DataObject dataObject;

    private TLVParser tlvParser;

    private CryptoResponse cryptoResponse;
    private ErrorUtil errorUtil;
    private StatusUtil statusUtil;
    private ErrorIndication errorIndication;
    private OPS ops;
    private UIRD1 uird1;
    private EncryptMessage encryptMessage;



    /**
     * Calculates the Terminal Verification Results (TVR) by combining the terminal's TVR,
     * the card's TVR, and the kernel's reserved TVR mask.
     *
     * @return byte[] representing the final Terminal Verification Results.
     */
    public byte[] calculateTerminalVerificationResults() {

        /*
          Terminal Verification Results := (Terminal Verification Results AND Kernel Reserved TVR
          Mask) OR (Card TVR AND NOT(Kernel Reserved TVR Mask))
         */
        byte[] terminalTVR = tlvParser.getTag(TagConstants.TVR);
        byte[] cardTVR = tlvParser.getTag(TagConstants.CARD_TVR);
        byte[] kernelReservedTVRMask = tlvParser.getTag(TagConstants.Kernel_Reserved_TVR_Mask);

        byte[] maskedTerminalTVR = CommonUtil.bitwiseAND(terminalTVR, kernelReservedTVRMask);
        byte[] notKernelReservedTVRMask = CommonUtil.bitwiseNOT(kernelReservedTVRMask);
        byte[] maskedCardTVR = CommonUtil.bitwiseAND(cardTVR, notKernelReservedTVRMask);
        return CommonUtil.bitwiseOR(maskedTerminalTVR, maskedCardTVR);
    }

    /**
     * The main execution method for the EDAResults class. It checks various cloud results
     * (e.g., ISS cert, ICC cert, blinding factor, and EDA MAC), processes them, and updates
     * the Terminal Verification Results (TVR) and status accordingly.
     *
     * @param context The current kernel context.
     * @return execution result status byte
     */
    @Override
    public byte execute(C8Kernel context) {
        this.context = context;
        this.tlvParser = context.getTlvParser();

        this.cryptoResponse = context.getCryptoResponse();
        this.errorUtil = context.getErrorUtil();
        this.statusUtil = context.getStatusUtil();
        this.errorIndication = context.getErrorIndication();
        this.ops = context.getOps();
        this.uird1 = context.getUird1();
        encryptMessage = new EncryptMessage(context);
        EMVBitsUtil TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));

        if (!processCloudResults(cryptoResponse, context, TVR)) {
            setLocalAuthenticationFailed(TVR);
        }

        if (!processCryptoResults(cryptoResponse, context, TVR)) {
            setLocalAuthenticationFailed(TVR);
        }
        // If there is a next handler, call its execute method
        if (nextHandler != null) {
            nextHandler.execute(context);
        }

        return 0;
    }

    /**
     * Processes the cloud results for ISS cert, ICC cert, Blinding factor, and EDA MAC.
     *
     * @param cryptoResponse The response from the cloud.
     * @param context        The current kernel context.
     * @param TVR            The Terminal Verification Results bits.
     * @return true if all processes were successful, false otherwise.
     */
    private boolean processCloudResults(CryptoResponse cryptoResponse, C8Kernel context, EMVBitsUtil TVR) {
        boolean result = true;
        cryptoResponse.setICCCertResult(true);
        cryptoResponse.setISSCertResult(true);
        cryptoResponse.setBlindingFactorResult(true);
        cryptoResponse.setEDAMACResult(true);
        result &= processCert(cryptoResponse.isISSCertResult(), () -> processIssuerCert(context), TVR);
        result &= processCert(cryptoResponse.isICCCertResult(), () -> processIccCert(context), TVR);
        result &= processCert(cryptoResponse.isBlindingFactorResult(), () -> processBlindingFactor(context), TVR);


        if (cryptoResponse.isEDAMACResult()) {
            processEDAMAC(context);
        } else {
            handleEDAMACFailure();
            result = false;
        }

        edaProcess(context);

        return result;
    }

    /**
     * Processes the cloud results for ISS cert, ICC cert, Blinding factor, and EDA MAC.
     *
     * @param cryptoResponse The response from the cryptoRequest.
     * @param context        The current kernel context.
     * @param TVR            The Terminal Verification Results bits.
     * @return true if all processes were successful, false otherwise.
     */
    private boolean processCryptoResults(CryptoResponse cryptoResponse, C8Kernel context, EMVBitsUtil TVR) {
        boolean result = true;
        cryptoResponse.setICCCertResult(true);
        cryptoResponse.setISSCertResult(true);
        cryptoResponse.setBlindingFactorResult(true);
        cryptoResponse.setEDAMACResult(true);
        result &= processCert(cryptoResponse.isISSCertResult(), () -> processIssuerCert(context), TVR);
        result &= processCert(cryptoResponse.isICCCertResult(), () -> processIccCert(context), TVR);
        result &= processCert(cryptoResponse.isBlindingFactorResult(), () -> processBlindingFactor(context), TVR);


        if (cryptoResponse.isEDAMACResult()) {
            processEDAMAC(context);
        } else {
            handleEDAMACFailure();
            result = false;
        }

        edaProcess(context);

        return result;
    }


    /**
     * Processes a certificate (Issuer, ICC, Blinding Factor).
     *
     * @param isCertResult  Boolean indicating if the certificate process was successful.
     * @param processMethod Method reference to the specific processing method.
     * @param TVR           The Terminal Verification Results bits.
     * @return true if the process was successful, false otherwise.
     */
    private boolean processCert(boolean isCertResult, Runnable processMethod, EMVBitsUtil TVR) {
        if (isCertResult) {
            processMethod.run();
            return true;
        } else {
            setLocalAuthenticationFailed(TVR);
            processMethod.run();
            return false;
        }
    }

    /**
     * Processes the Issuer Certificate by setting the corresponding status bit
     * and executing further EDA processing.
     *
     * @param context The current kernel context.
     */
    private byte processIssuerCert(C8Kernel context) {
        //Set 'Issuer Certificate Processed' in EDA Status
        updateEDAStatusAndProcess(4, context);

        return 0;
    }

    /**
     * Processes the ICC Certificate by setting the corresponding status bit
     * and executing further EDA processing.
     *
     * @param context The current kernel context.
     */
    private byte processIccCert(C8Kernel context) {
        //Set 'ICC Certificate Processed' in EDA Status
        updateEDAStatusAndProcess(3, context);

        return 0;
    }

    /**
     * Processes the Blinding Factor by setting the corresponding status bit
     * and executing further EDA processing.
     *
     * @param context The current kernel context.
     */
    private byte processBlindingFactor(C8Kernel context) {
        //Set 'Blinding Factor Processed' in EDA Status
        updateEDAStatusAndProcess(1, context);

        return 0;
    }

    /**
     * Processes the EDA MAC by setting the corresponding status bit
     * and executing further EDA processing.
     *
     * @param context The current kernel context.
     */

    private byte processEDAMAC(C8Kernel context) {
        //Set 'EDA MAC Processed' in EDA Status
        updateEDAStatusAndProcess(2, context);

        return 0;
    }

    /**
     * Updates the EDA status and executes further processing.
     *
     * @param bitPosition The bit position to set in the EDA status.
     * @param context     The current kernel context.
     */
    private void updateEDAStatusAndProcess(int bitPosition, C8Kernel context) {
        statusUtil.setEDAStatus(bitPosition, context);

    }

    private byte  edaProcess(C8Kernel context) {
        dataObject = context.getDataObject();

        EMVBitsUtil AIP = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.AIP));

        EMVBitsUtil KQ = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.Kernel_Qualifier));

        EMVBitsUtil TVR = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TVR));

        EMVBitsUtil EDAStatus = new EMVBitsUtil(tlvParser, dataObject.getEDAStatus());

        byte[] cid = tlvParser.getTag(TagConstants.CID);
        byte[] cvDecision = tlvParser.getTag(TagConstants.CV_Decision);
        EMVBitsUtil TRMD = new EMVBitsUtil(tlvParser, tlvParser.getTag(TagConstants.TERMINAL_RISK_MANAGEMENT_DATA));

        //To Check Local Authentication is Enabled or not using KQ, AIP, TVR

        if (isLocalAuthenticationEnabled(KQ, AIP, TVR)) {
            //TO Check EDA Status
            if (!isEDAProcessingComplete(EDAStatus)) {
                execute(context); // Re-execute
            }
        } else if (!EDAStatus.checkBit(1, 2)) {
            execute(context); // Re-execute
        }
        //To Check CID is Valid or Not
        if (isCIDValid(cid)) {

            //if card TVR is Present then Update TVR
            updateTVRIfCardTVRPresent();
            cVDecision(cvDecision, TRMD, TVR);
           // new TerminalActionAnalysis().execute(context);
            if (context.getDataStorage().isEnabled && !context.getDataStorage().getDataEnvelopesToWriteYet().isEmpty()) {
                /* 'Local authentication was not performed' in TVR is set OR
                    'Local authentication failed' in TVR is set*/
                if (TVR.checkBit(1, 8) || TVR.checkBit(1, 3)) {
                    /*
                      Message ID' in UIRD1 := CLEAR DISPLAY
                      'Status' in UIRD1 := CARD READ SUCCESSFULLY
                      'Hold Time' in UIRD1 := '000000'
                     */
                    uird1.setMsgIdentifier(StatusConstant.CLEAR_DISPLAY);
                    uird1.setStatus(StatusConstant.CARD_READ_SUCCESSFULLY);
                    uird1.setHoldTime(new byte[]{0x00, 0x00, 0x00});
                    statusUtil.setUIRD1();

                    //Msg Signal
                    statusUtil.msgSignal(TagConstants.UIRD1);


                } else {
                    //S29-H
                    byte[] msgToValidate = context.getListHandling().getAndRemovesFromList(context.getDataStorage().getDataEnvelopesToWriteYet());

                   Map<String, byte[]> requestMap = new HashMap<>();
                    requestMap.put("msgToValidate", msgToValidate);
                    // cloudResponse = apiWrapper.encryptMessageWrapper(requestMap);
                    cryptoResponse = encryptMessage.execute(msgToValidate);
                    context.setKeyword(KeywordConstant.WRITE_DATA_COMMAND);
                    return 0;
                }
            }
            context.setKeyword(KeywordConstant.s2930);
        } else {
            //'L2' in Error Indication := CARD DATA ERROR
            //S2930 - H
            errorIndication.setL2(StatusConstant.CARDDATAERROR);
            statusUtil.setErrorIndication();
        }
return 0;
    }

    /**
     * Sets the 'Local authentication failed' bit in the TVR.
     *
     * @param TVR The EMVBitsUtil instance representing the TVR.
     */
    private void setLocalAuthenticationFailed(EMVBitsUtil TVR) {
        TVR.setBit(TagConstants.TVR, 1, 8);  // Set 'Local authentication failed' in TVR
    }

    /**
     * Handles the case where the EDA MAC process fails by setting the error indication
     * and invoking additional processing.
     */
    private byte handleEDAMACFailure() {

        errorUtil.endApplication(context,StatusConstant.EDA_MAC_FAILED);
        return 0;
    }

    /**
     * Determines whether local authentication is enabled based on the Kernel Qualifier (KQ),
     * AIP, and TVR values.
     *
     * @param KQ  The Kernel Qualifier bits.
     * @param AIP The Application Interchange Profile bits.
     * @param TVR The Terminal Verification Results bits.
     * @return true if local authentication is enabled, false otherwise.
     */
    private boolean isLocalAuthenticationEnabled(EMVBitsUtil KQ, EMVBitsUtil AIP, EMVBitsUtil TVR) {
        return KQ.checkBit(2, 8) && AIP.checkBit(1, 1) && !TVR.checkBit(1, 8);
    }

    /**
     * Checks if all EDA processing steps are complete based on the EDA status bits.
     *
     * @param EDAStatus The EDA status bits.
     * @return true if all EDA steps are complete, false otherwise.
     */
    private boolean isEDAProcessingComplete(EMVBitsUtil EDAStatus) {
        return EDAStatus.checkBit(1, 2) &&
                EDAStatus.checkBit(1, 4) &&
                EDAStatus.checkBit(1, 3) &&
                EDAStatus.checkBit(1, 1);
    }

    /**
     * Validates the Cryptogram Information Data (CID) against the expected AC type.
     *
     * @param cid The CID byte array.
     * @return true if the CID is valid, false otherwise.
     */
    private boolean isCIDValid(byte[] cid) {

        byte acType = dataObject.getACType();
        context.logData("AC Type : " + String.format("%02X", acType), LogType.DEBUG);
        context.logData("CID : " + String.format("%02X", cid[0]), LogType.DEBUG);
        return (cid[0] == (byte) 0x40 && acType == (byte) 0x40) ||
                (cid[0] == (byte) 0x80 && (acType == (byte) 0x40 || acType == (byte) 0x80)) ||
                (cid[0] == (byte) 0x00);
    }

    /**
     * Updates the Terminal Verification Results (TVR) if the Card TVR is present.
     * This method checks if the Card TVR tag exists and if so, recalculates the TVR and updates it.
     */
    private void updateTVRIfCardTVRPresent() {
        //UpdateTVR
        if (tlvParser.getTag(TagConstants.CARD_TVR) != null) {
            byte[] tvr = calculateTerminalVerificationResults();
            // Update the TVR in the TLV data with the newly calculated TVR
            tlvParser.setTag(TagConstants.TVR, tvr);
        }
    }

    /**
     * Makes the Cardholder Verification (CV) decision based on the provided cvDecision byte.
     * The method checks various conditions and updates the CVM outcome accordingly.
     *
     * @param cvDecision The decision byte indicating the CVM to be used.
     * @param TRMD       Terminal Risk Management Data.
     * @param TVR        Terminal Verification Results.
     */
    private void cVDecision(byte[] cvDecision, EMVBitsUtil TRMD, EMVBitsUtil TVR) {
        byte cvDecisionByte = cvDecision[0];
        byte[] cvmResult;
        // Case 1: CV Failed
        if (cvDecisionByte == (byte) 0xFF) {
            cvmResult = new byte[]{(byte) 0x3F, 0x00, (byte) 0x01};
            updateCVMOutcome(cvmResult, StatusConstant.OPS_NA, TVR, 3, 8);
        }
        // Case 2: No CVM Required
        else if (cvDecisionByte == 0x00 && TRMD.checkBit(1, 4)) {
            cvmResult = new byte[]{(byte) 0x1F, 0x00, (byte) 0x02};
            updateCVMOutcome(cvmResult, StatusConstant.NOCVM);
        }
        // Case 3: Signature Required
        else if (cvDecisionByte == (byte) 0x01 && TRMD.checkBit(1, 6)) {
            cvmResult = new byte[]{(byte) 0x1E, 0x00, 0x00};
            updateCVMOutcome(cvmResult, StatusConstant.OBTAINSIGNATURE);
        }
        // Case 4: Consumer Device CVM (CDCVM) Verified
        else if (cvDecisionByte == (byte) 0x03 && TRMD.checkBit(1, 3)) {
            cvmResult = new byte[]{(byte) 0x01, 0x00, (byte) 0x02};
            updateCVMOutcome(cvmResult, StatusConstant.CONFIRMATIONCODEVERIFIED);
        }
        // Case 5: Not Applicable (N/A)
        else if (cvDecisionByte == (byte) 0x0F) {
            cvmResult = new byte[]{(byte) 0x3F, 0x00, 0x00};
            updateCVMOutcome(cvmResult, StatusConstant.OPS_NA);
        }
        // Case 6: Online PIN Required
        else if (cvDecisionByte == (byte) 0x02 && TRMD.checkBit(1, 7)) {
            Map<String, byte[]> requestMap = new HashMap<>();
            context.pinEntry("PIN", requestMap);
            byte[] pinValue = (byte[]) context.getPinEntry();

            if (pinValue != null) {
                cvmResult = new byte[]{(byte) 0x02, 0x00, 0x00};
                updateCVMOutcome(cvmResult, StatusConstant.ONLINEPIN, TVR, 3, 3);
            }
        }
        // Default Case: CV Failed
        else {
            cvmResult = new byte[]{(byte) 0x3F, 0x00, (byte) 0x01};
            updateCVMOutcome(cvmResult, StatusConstant.OPS_NA, TVR, 3, 8);
        }
    }

    /**
     * Sets the Cardholder Verification Method (CVM) outcome in the OPS and updates the CVM Result tag.
     *
     * @param cvmResult The result of the CVM process.
     * @param status    The status to be set in the OPS.
     */
    private void updateCVMOutcome(byte[] cvmResult, byte status) {
        // Set the CVM status in OPS
        ops.setCVM(status);
        // Update the OPS status
        statusUtil.setOPS();
        // Set the CVM Results tag in the TLV data
        tlvParser.setTag(TagConstants.CVM_RESULTS, cvmResult);
    }

    /**
     * Updates the CVM outcome and modifies the TVR by setting a specific bit.
     * This method is used when additional TVR bits need to be set based on the CVM outcome.
     *
     * @param cvmResult The result of the CVM process.
     * @param status    The status to be set in the OPS.
     * @param TVR       The TVR bits to be updated.
     * @param byteIndex The byte index in the TVR to be modified.
     * @param bitIndex  The bit index within the byte to be set.
     */
    private void updateCVMOutcome(byte[] cvmResult, byte status, EMVBitsUtil TVR, int byteIndex, int bitIndex) {
        // Update the CVM outcome as in the basic updateCVMOutcome method
        updateCVMOutcome(cvmResult, status);
        // Set the specified bit in the TVR
        TVR.setBit(TagConstants.TVR, byteIndex, bitIndex);
    }
}
