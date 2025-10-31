/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 * Author : Rekha Nagarajan
 *
 */
package com.payhuddle.C8Kernel.Classes;

import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.common.Parser.TLVParser;

import com.payhuddle.C8Kernel.Utils.CommonUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * The DataObject class represents the data used in kernel processing and initializes various
 * transaction-related data elements such as CVM results, TV results, terminal capabilities, relay
 * resistance, cryptographic counters, and others.
 * <p>
 * This class is used to manage and update the transaction data during the kernel processing cycle.
 */

public class DataObject {

    public byte[] getCVMResult() {
        return cVMResult;
    }

    public void setCVMResult(byte[] cVMResult) {
        this.cVMResult = cVMResult;
    }

    public byte getKernelDecision() {
        return kernelDecision;
    }

    public void setKernelDecision(byte kernelDecision) {
        this.kernelDecision = kernelDecision;
    }

    public byte[] getTVResult() {
        return TVResult;
    }

    public void setTVResult(byte[] TVResult) {
        this.TVResult = TVResult;
    }

    public byte[] getEDAStatus() {
        return EDAStatus;
    }

    public void setEDAStatus(byte[] EDAStatus) {
        this.EDAStatus = EDAStatus;
    }

    public byte[] getTC() {
        return TC;
    }

    public void setTC(byte[] TC) {
        this.TC = TC;
    }

    public int getRRPCounter() {
        return RRPCounter;
    }

    public void setRRPCounter(int RRPCounter) {
        this.RRPCounter = RRPCounter;
    }

    public byte[] getRelayResistanceTimeExcess() {
        return relayResistanceTimeExcess;
    }

    public void setRelayResistanceTimeExcess(byte[] relayResistanceTimeExcess) {
        this.relayResistanceTimeExcess = relayResistanceTimeExcess;
    }

    public byte[] getKQ() {
        return KQ;
    }

    public void setKQ(byte[] KQ) {
        this.KQ = KQ;
    }

    public byte[] getUN() {
        return UN;
    }

    public void setUN(byte[] UN) {
        this.UN = UN;
    }

    public byte getCryptoReadDataCounter() {
        return cryptoReadDataCounter;
    }

    public void setCryptoReadDataCounter(byte cryptoReadDataCounter) {
        this.cryptoReadDataCounter = cryptoReadDataCounter;
    }

    public byte getCryptoReadRecordCounter() {
        return cryptoReadRecordCounter;
    }

    public void setCryptoReadRecordCounter(byte cryptoReadRecordCounter) {
        this.cryptoReadRecordCounter = cryptoReadRecordCounter;
    }

    public byte[] getExtendedSDATagList() {
        return extendedSDATagList;
    }

    public void setExtendedSDATagList(byte[] extendedSDATagList) {
        this.extendedSDATagList = extendedSDATagList;
    }

    public List<byte[]> getActiveAFL() {
        return activeAFL;
    }

    public void setActiveAFL(List<byte[]> activeAFL) {
        this.activeAFL = activeAFL;
    }

    public boolean isSignedFlag() {
        return signedFlag;
    }

    public void setSignedFlag(boolean signedFlag) {
        this.signedFlag = signedFlag;
    }

    public byte getNextCmd() {
        return nextCmd;
    }

    public void setNextCmd(byte nextCmd) {
        this.nextCmd = nextCmd;
    }

    public byte getACType() {
        return ACType;
    }

    public void setACType(byte ACType) {
        this.ACType = ACType;
    }

    public byte[] getStaticData() {
        return staticData;
    }

    public void setStaticData(byte[] staticData) {
        this.staticData = staticData;
    }

    public byte[] getTerminalEntropy() {
        return terminalEntropy;
    }

    public void setTerminalEntropy(byte[] terminalEntropy) {
        this.terminalEntropy = terminalEntropy;
    }

    public byte[] getLastERRDResponse() {
        return lastERRDResponse;
    }

    public void setLastERRDResponse(byte[] lastERRDResponse) {
        this.lastERRDResponse = lastERRDResponse;
    }

    public byte getRecords() {
        return records;
    }

    public void setRecords(byte records) {
        this.records = records;
    }

    public byte[] getInputValue() {
        return inputValue;
    }

    public void setInputValue(byte[] inputValue) {
        this.inputValue = inputValue;
    }

    public boolean isAflFlag() {
        return aflFlag;
    }

    public void setAflFlag(boolean aflFlag) {
        this.aflFlag = aflFlag;
    }

    public byte[] getCurrentAFL() {
        return currentAFL;
    }

    public void setCurrentAFL(byte[] currentAFL) {
        this.currentAFL = currentAFL;
    }

    public byte getCurrentAFLRecord() {
        return currentAFLRecord;
    }

    public void setCurrentAFLRecord(byte currentAFLRecord) {
        this.currentAFLRecord = currentAFLRecord;
    }

    public TLVParser getTlvParser() {
        return tlvParser;
    }

    public void setTlvParser(TLVParser tlvParser) {
        this.tlvParser = tlvParser;
    }

    private byte[] cVMResult = new byte[3];   // CVM result, default to '000000'
    private byte kernelDecision;               // Kernel decision, default is ACCEPT
    private byte[] TVResult = new byte[5];     // Terminal Verification Results (TVR)
    private byte[] EDAStatus = new byte[1];    // EDA status (default '00')
    private byte[] TC = new byte[3];           // Terminal Capabilities
    private int RRPCounter;                    // RRP counter
    private byte[] relayResistanceTimeExcess = new byte[2]; // Relay Resistance Time Excess
    private byte[] KQ = new byte[8];           // Kernel Qualifier
    private byte[] UN = new byte[4];           // Unpredictable Number (generated per transaction)
    private byte cryptoReadDataCounter;        // Crypto Read Data Counter
    private byte cryptoReadRecordCounter;      // Crypto Read Record Counter
    private byte[] extendedSDATagList = new byte[256]; // Extended SDA Tag List Data
    private List<byte[]> activeAFL = new ArrayList<>(); // Active Application File Locator (AFL)
    private boolean signedFlag;                // Flag indicating if signed
    private byte nextCmd;                      // Next command byte
    private byte ACType;                       // AC type (Authentication Code type)
    private byte[] staticData;                 // Static data
    private byte[] terminalEntropy;            // Terminal entropy data
    private byte[] lastERRDResponse;           // Last ERRD response
    private byte records;                      // Record counter
    private byte[] inputValue;                 // Input value from the transaction
    private boolean aflFlag;                   // Flag indicating AFL status
    private byte[] currentAFL;                 // Current AFL
    private byte currentAFLRecord;             // Current AFL record number
    private TLVParser tlvParser;               // TLV parser used for parsing and setting tags

    /**
     * Initializes the DataObject with default values.
     * This method is called during the kernel processing to set up necessary fields and tags.
     *
     * @param context the kernel context which holds the TLV parser instance
     */
    public void initialiseDataObject(C8Kernel context) {
        tlvParser = context.getTlvParser();

        // Initialize default values for various data elements
        setCVMResult(new byte[]{0x00, 0x00, 0x00});
        setKernelDecision(StatusConstant.ACCEPT);
        setTVResult(new byte[]{0x00, 0x00, 0x00, 0x00, (byte) 0x80});
        tlvParser.setTag(TagConstants.TVR, getTVResult());
        setEDAStatus(new byte[]{0x00});
        setTC(new byte[]{tlvParser.getTag(TagConstants.CARD_DATA_INPUT_CAPABILITY)[0], 0x00, tlvParser.getTag(TagConstants.SECURITY_CAPABILITY)[0]});
        tlvParser.setTag(TagConstants.TERMINAL_CAPABILITIES, getTC());
        setRRPCounter(0);
        setRelayResistanceTimeExcess(new byte[]{0x00, 0x00});
        tlvParser.setTag(TagConstants.Relay_Resistance_Time_Excess, getRelayResistanceTimeExcess());
        setKQ(new byte[]{0x02, (byte) 0x80, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00});
        tlvParser.setTag(TagConstants.Kernel_Qualifier, getKQ());
        byte[] unpredictableNumber = CommonUtil.generateUN();
        setUN(unpredictableNumber);
        setCryptoReadDataCounter((byte) 0x00);
        setCryptoReadRecordCounter((byte) 0x00);
    }
}