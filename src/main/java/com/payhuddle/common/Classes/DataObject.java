/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 * Author : Rekha Nagarajan
 *
 */
package com.payhuddle.common.Classes;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.entryPoint.Context.EntryPoint;
import com.payhuddle.entryPoint.Utils.CommonUtil;
import com.payhuddle.entryPoint.constant.StatusConstant;
import com.payhuddle.entryPoint.constant.TagConstant;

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

    public byte[] getcVMResult() {
        return cVMResult;
    }

    public void setcVMResult(byte[] cVMResult) {
        this.cVMResult = cVMResult;
    }

    public boolean isDataStorageEnabledFlag() {
        return dataStorageEnabledFlag;
    }

    public void setDataStorageEnabledFlag(boolean dataStorageEnabledFlag) {
        this.dataStorageEnabledFlag = dataStorageEnabledFlag;
    }

    public boolean isExtendedLoggingEnabledFlag() {
        return extendedLoggingEnabledFlag;
    }

    public void setExtendedLoggingEnabledFlag(boolean extendedLoggingEnabledFlag) {
        this.extendedLoggingEnabledFlag = extendedLoggingEnabledFlag;
    }

    public boolean isTearingRecoveryEnabledFlag() {
        return tearingRecoveryEnabledFlag;
    }

    public void setTearingRecoveryEnabledFlag(boolean tearingRecoveryEnabledFlag) {
        this.tearingRecoveryEnabledFlag = tearingRecoveryEnabledFlag;
    }

    private boolean dataStorageEnabledFlag;
    private boolean extendedLoggingEnabledFlag;
    private boolean tearingRecoveryEnabledFlag;
    // Standard Java getter and setter methods (replacing Lombok @Data)

    public byte[] getCVMResult() { return cVMResult; }
    public void setCVMResult(byte[] cVMResult) { this.cVMResult = cVMResult; }

    public byte getKernelDecision() { return kernelDecision; }
    public void setKernelDecision(byte kernelDecision) { this.kernelDecision = kernelDecision; }

    public byte[] getTVResult() { return TVResult; }
    public void setTVResult(byte[] TVResult) { this.TVResult = TVResult; }

    public byte[] getEDAStatus() { return EDAStatus; }
    public void setEDAStatus(byte[] EDAStatus) { this.EDAStatus = EDAStatus; }

    public byte[] getTC() { return TC; }
    public void setTC(byte[] TC) { this.TC = TC; }

    public int getRRPCounter() { return RRPCounter; }
    public void setRRPCounter(int RRPCounter) { this.RRPCounter = RRPCounter; }

    public byte[] getRelayResistanceTimeExcess() { return relayResistanceTimeExcess; }
    public void setRelayResistanceTimeExcess(byte[] relayResistanceTimeExcess) { this.relayResistanceTimeExcess = relayResistanceTimeExcess; }

    public byte[] getKQ() { return KQ; }
    public void setKQ(byte[] KQ) { this.KQ = KQ; }

    public byte[] getUN() { return UN; }
    public void setUN(byte[] UN) { this.UN = UN; }

    public byte getCryptoReadDataCounter() { return cryptoReadDataCounter; }
    public void setCryptoReadDataCounter(byte cryptoReadDataCounter) { this.cryptoReadDataCounter = cryptoReadDataCounter; }

    public byte getCryptoReadRecordCounter() { return cryptoReadRecordCounter; }
    public void setCryptoReadRecordCounter(byte cryptoReadRecordCounter) { this.cryptoReadRecordCounter = cryptoReadRecordCounter; }

    public byte[] getExtendedSDATagList() { return extendedSDATagList; }
    public void setExtendedSDATagList(byte[] extendedSDATagList) { this.extendedSDATagList = extendedSDATagList; }

    public List<byte[]> getActiveAFL() { return activeAFL; }
    public void setActiveAFL(List<byte[]> activeAFL) { this.activeAFL = activeAFL; }

    public boolean isSignedFlag() { return signedFlag; }
    public void setSignedFlag(boolean signedFlag) { this.signedFlag = signedFlag; }

    public byte getNextCmd() { return nextCmd; }
    public void setNextCmd(byte nextCmd) { this.nextCmd = nextCmd; }

    public byte getACType() { return ACType; }
    public void setACType(byte ACType) { this.ACType = ACType; }

    public byte[] getStaticData() { return staticData; }
    public void setStaticData(byte[] staticData) { this.staticData = staticData; }

    public byte[] getTerminalEntropy() { return terminalEntropy; }
    public void setTerminalEntropy(byte[] terminalEntropy) { this.terminalEntropy = terminalEntropy; }

    public byte[] getLastERRDResponse() { return lastERRDResponse; }
    public void setLastERRDResponse(byte[] lastERRDResponse) { this.lastERRDResponse = lastERRDResponse; }

    public byte getRecords() { return records; }
    public void setRecords(byte records) { this.records = records; }

    public byte[] getInputValue() { return inputValue; }
    public void setInputValue(byte[] inputValue) { this.inputValue = inputValue; }

    public boolean isAflFlag() { return aflFlag; }
    public void setAflFlag(boolean aflFlag) { this.aflFlag = aflFlag; }

    public byte[] getCurrentAFL() { return currentAFL; }
    public void setCurrentAFL(byte[] currentAFL) { this.currentAFL = currentAFL; }

    public byte getCurrentAFLRecord() { return currentAFLRecord; }
    public void setCurrentAFLRecord(byte currentAFLRecord) { this.currentAFLRecord = currentAFLRecord; }

    public TLVParser getTlvParser() { return tlvParser; }
    public void setTlvParser(TLVParser tlvParser) { this.tlvParser = tlvParser; }

    /*
     * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
     * Author : Rekha Nagarajan
     *
     */


               // TLV parser used for parsing and setting tags

        private int staticDatasize;
        private boolean resumeTransaction;
        private int usageControlChecksSkipped = 0;
        private boolean gPOPresent;
        private boolean dataGPOPresent;

        private byte getDataP1;
        private byte getDataP2;
        private List<byte[]> directoryEntryList;
        private boolean oDARecordPresent;
        private byte oDARecordSize;
        private int readRecordCount;
        private byte[] dSDHash;
        private List<String> issuerScriptCommands;
        private byte[] writeDSResult;
        private byte[] mac;


        public int getStaticDatasize() {
            return staticDatasize;
        }

        public void setStaticDatasize(int staticDatasize) {
            this.staticDatasize = staticDatasize;
        }

        public boolean isResumeTransaction() {
            return resumeTransaction;
        }

        public void setResumeTransaction(boolean resumeTransaction) {
            this.resumeTransaction = resumeTransaction;
        }

        public int getUsageControlChecksSkipped() {
            return usageControlChecksSkipped;
        }

        public void setUsageControlChecksSkipped(int usageControlChecksSkipped) {
            this.usageControlChecksSkipped = usageControlChecksSkipped;
        }

        public boolean isgPOPresent() {
            return gPOPresent;
        }

        public void setgPOPresent(boolean gPOPresent) {
            this.gPOPresent = gPOPresent;
        }

        public boolean isDataGPOPresent() {
            return dataGPOPresent;
        }

        public void setDataGPOPresent(boolean dataGPOPresent) {
            this.dataGPOPresent = dataGPOPresent;
        }



        public byte getGetDataP1() {
            return getDataP1;
        }

        public void setGetDataP1(byte getDataP1) {
            this.getDataP1 = getDataP1;
        }

        public byte getGetDataP2() {
            return getDataP2;
        }

        public void setGetDataP2(byte getDataP2) {
            this.getDataP2 = getDataP2;
        }

        public List<byte[]> getDirectoryEntryList() {
            return directoryEntryList;
        }

        public void setDirectoryEntryList(List<byte[]> directoryEntryList) {
            this.directoryEntryList = directoryEntryList;
        }

        public boolean isoDARecordPresent() {
            return oDARecordPresent;
        }

        public void setoDARecordPresent(boolean oDARecordPresent) {
            this.oDARecordPresent = oDARecordPresent;
        }

        public byte getoDARecordSize() {
            return oDARecordSize;
        }

        public void setoDARecordSize(byte oDARecordSize) {
            this.oDARecordSize = oDARecordSize;
        }

        public int getReadRecordCount() {
            return readRecordCount;
        }

        public void setReadRecordCount(int readRecordCount) {
            this.readRecordCount = readRecordCount;
        }

        public byte[] getdSDHash() {
            return dSDHash;
        }

        public void setdSDHash(byte[] dSDHash) {
            this.dSDHash = dSDHash;
        }

        public List<String> getIssuerScriptCommands() {
            return issuerScriptCommands;
        }

        public void setIssuerScriptCommands(List<String> issuerScriptCommands) {
            this.issuerScriptCommands = issuerScriptCommands;
        }

        public byte[] getWriteDSResult() {
            return writeDSResult;
        }

        public void setWriteDSResult(byte[] writeDSResult) {
            this.writeDSResult = writeDSResult;
        }

        public byte[] getMac() {
            return mac;
        }

        public void setMac(byte[] mac) {
            this.mac = mac;
        }

        /**
         * Initializes the DataObject with default values.
         * This method is called during the kernel processing to set up necessary fields and tags.
         *
         * @param context the kernel context which holds the TLV parser instance
         */
        public void initialiseDataObject(EntryPoint context) {
            tlvParser = context.getTlvParser();

            // Initialize default values for various data elements
            setcVMResult(new byte[]{0x00, 0x00, 0x00});
            setKernelDecision(StatusConstant.ACCEPT);
            setTVResult(new byte[]{0x00, 0x00, 0x00, 0x00, (byte) 0x80});
            tlvParser.setTag(TagConstant.TVR, getTVResult());
            setEDAStatus(new byte[]{0x00});
            setTC(new byte[]{tlvParser.getTag(TagConstant.CARD_DATA_INPUT_CAPABILITY)[0], 0x00, tlvParser.getTag(TagConstant.SECURITY_CAPABILITY)[0]});
            tlvParser.setTag(TagConstant.TERMINAL_CAPABILITIES, getTC());
            setRRPCounter(0);
            setRelayResistanceTimeExcess(new byte[]{0x00, 0x00});
            tlvParser.setTag(TagConstant.Relay_Resistance_Time_Excess, getRelayResistanceTimeExcess());
            setKQ(new byte[]{0x02, (byte) 0x80, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00});
            tlvParser.setTag(TagConstant.Kernel_Qualifier, getKQ());
            byte[] unpredictableNumber = CommonUtil.generateUN();
            setUN(unpredictableNumber);
            setCryptoReadDataCounter((byte) 0x00);
            setCryptoReadRecordCounter((byte) 0x00);
        }
    }
