/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.common.Classes;



import java.util.List;
import java.util.Map;

/**
 * This class holds terminal configuration details including application ID,
 * account type, acquirer information, kernel configuration, and various parameters
 * related to the terminal configuration.
 */

public class TerminalConfiguration {
    private CAKey caKey;
    /**
     * Application Identifier (AID) for the terminal
     */
    private List<AID> applicationID;
    private List<DataStorage> dataStorage;
    private List<ExtendedLogging> extendedLogging;
    private KernelSettings kernelSettings;

    public boolean isStatusCheckRequested() {
        return statusCheckRequested;
    }

    public void setStatusCheckRequested(boolean statusCheckRequested) {
        this.statusCheckRequested = statusCheckRequested;
    }

    public boolean statusCheckRequested;
    /**
     * Acquirer Identifier (Tag-9F01)
     */
    private byte[] acquirerIdentifier;
    /**
     * Additional Terminal Capabilities (Tag-9F40)
     */
    private byte[] additionalTerminalCapabilites;

    /**
     * Application Version Number (Reader) (Tag-9F09)
     */
    private byte[] readerApplicationVersionNumber;
    /**
     * Card Data Input Capability (Tag-9F8206)
     */
    private byte[] cardDataInputCapability;
    /**
     * CVM Capability – CVM Required (Tag-9F8207)
     */
    private byte[] cvmCapabilityCVMrequired;
    /**
     * CVM Capability – No CVM Required (Tag-9F8208)
     */
    private byte[] cvmCapabilityNoCVMrequired;
    /**
     * Data Envelopes To Write (Tag-BF8104)
     */
    private byte[] dataEnvelopesToWrite;
    /**
     * Default CDOL1 (Tag-9F8220)
     */
    private byte[] defaultCDOL1;
    /**
     * Default IAD MAC Offset (Tag-9F821E)
     */
    private byte[] defaultIADMACOffset;
    /**
     * Discretionary Data Tag List (Tag-9F821F)
     */
    private byte[] discretionaryDataTagList;
    /**
     * Hold Time Value (Tag-9F8212)
     */
    private byte[] holdTimeValue;
    /**
     * Interface Device Serial Number (Tag-9F1E)
     */
    private byte[] interfaceDeviceSerialNumber;
    /**
     * Kernel SetConfiguration (Tag-9F8209)
     */
    private byte[] kernelConfiguration;
    /**
     * Kernel Reserved TVR Mask (Tag-9F821A)
     */
    private byte[] kernelReservedTVRMask ;
    /**
     * Maximum Relay Resistance Grace Period (Tag-9F8214)
     */
    private byte[] maximumRelayResistanceGracePeriod ;
    /**
     * Merchant Category Code (Tag-9F15)
     */
    private byte[] merchantCategoryCode;
    /**
     * Merchant Identifier (Tag-9F16)
     */
    private byte[] merchantId ;
    /**
     * Merchant Name and Location (Tag-9F4E)
     */
    private byte[] merchantNameAndLocation;
    /**
     * Message Hold Time (Tag-9F8211)
     */
    private byte[] msgHoldTime ;
    /**
     * Message Identifiers On Restart (Tag-9F821D)
     */
    private byte[] msgIdOnRestart;
    /**
     * Minimum Relay Resistance Grace Period (Tag-9F8213)
     */
    private byte[] minRelayResistanceGracePeriod;
    /**
     * Proceed To First Write Flag (Tag-9F8202)
     */
    private byte[] proceedToFirstWriteFlag;
    /**
     * Reader Contactless Floor Limit (Tag-9F820D)
     */
    private byte[] readerCTLFloorLimit;
    /**
     * Reader CVM Required Limit (Tag-9F820E)
     */
    private byte[] readerCVMRequiredLimit;
    /**
     * Relay Resistance Accuracy Threshold (Tag-9F8217)
     */
    private byte[] relayResistanceAccuracyThreshold;
    /**
     * Relay Resistance Transmission Time Mismatch Threshold (Tag-9F8218)
     */
    private byte[] relayResistanceTransmissionTimeMismatchThreshold;
    /**
     * Security Capability (Tag-9F820A)
     */
    private byte[] securityCapability;
    /**
     * Tag Mapping List (Tag-9F8221)
     */
    private Map<String, byte[]> tagMappingList;
    /**
     * Tags To Read (Tag-9F8203)
     */
    private byte[] tagsToRead;
    /**
     * Terminal Action Code – Denial (Tag-9F820B)
     */
    private byte[] tACDenial ;
    /**
     * Terminal Action Code – Online (Tag-9F820C)
     */
    private byte[] tACOnline;
    /**
     * Terminal Expected Transmission Time For Relay Resistance C-CallBackFunction (Tag-9F8215)
     */
    private byte[] terminalExpectedTransmissionTimeForRelayResistanceCAPDU ;
    /**
     * Terminal Expected Transmission Time For Relay Resistance R-CallBackFunction (Tag-9F8216)
     */
    private byte[] terminalExpectedTransmissionTimeForRelayResistanceRAPDU;
    /**
     * Terminal Identification (Tag-9F1C)
     */
    private byte[] terminalIdentification;
    /**
     * Terminal Risk Management Data (Tag-9F1D)
     */
    private byte[] terminalRiskManagementData ;
    /**
     * Timeout Value (Tag-9F820F)
     */
    private byte[] timeoutValue;

    private byte[] dataEnvelope110;
    //Terminal Type
    private byte[] terminalType;
    // Terminal Country Code (Tag-9F1A)
    private byte[] terminalCountryCode;

    public byte[] TTQ;

    public byte[] TerminalFloorLimit;
    public byte[] TerminalCapabilities;
    private boolean zeroAmountAllowedFlag;
    private boolean zeroAmountAllowedOfflineFlag;
    private int statusCheckSupportFlag;
    private boolean deferredAuthorizationEnabled;
    private byte[] terminalApplicationVersionNumber;
    private boolean dataStorageEnabled;
    private boolean tearingRecoveryEnabled;
    private boolean extendedLoggingEnabled;
    // Standard Java getter and setter methods (replacing Lombok @Data)

    public CAKey getCaKey() { return caKey; }
    public void setCaKey(CAKey caKey) { this.caKey = caKey; }

    public List<AID> getApplicationID() { return applicationID; }
    public void setApplicationID(List<AID> applicationID) { this.applicationID = applicationID; }

    public List<DataStorage> getDataStorage() { return dataStorage; }
    public void setDataStorage(List<DataStorage> dataStorage) { this.dataStorage = dataStorage; }

    public List<ExtendedLogging> getExtendedLogging() { return extendedLogging; }
    public void setExtendedLogging(List<ExtendedLogging> extendedLogging) { this.extendedLogging = extendedLogging; }

    public byte[] getAcquirerIdentifier() { return acquirerIdentifier; }
    public void setAcquirerIdentifier(byte[] acquirerIdentifier) { this.acquirerIdentifier = acquirerIdentifier; }

    public byte[] getAdditionalTerminalCapabilites() { return additionalTerminalCapabilites; }
    public void setAdditionalTerminalCapabilites(byte[] additionalTerminalCapabilites) { this.additionalTerminalCapabilites = additionalTerminalCapabilites; }

    public byte[] getReaderApplicationVersionNumber() { return readerApplicationVersionNumber; }
    public void setReaderApplicationVersionNumber(byte[] readerApplicationVersionNumber) { this.readerApplicationVersionNumber = readerApplicationVersionNumber; }

    public byte[] getCardDataInputCapability() { return cardDataInputCapability; }
    public void setCardDataInputCapability(byte[] cardDataInputCapability) { this.cardDataInputCapability = cardDataInputCapability; }

    public byte[] getCvmCapabilityCVMrequired() { return cvmCapabilityCVMrequired; }
    public void setCvmCapabilityCVMrequired(byte[] cvmCapabilityCVMrequired) { this.cvmCapabilityCVMrequired = cvmCapabilityCVMrequired; }

    public byte[] getCvmCapabilityNoCVMrequired() { return cvmCapabilityNoCVMrequired; }
    public void setCvmCapabilityNoCVMrequired(byte[] cvmCapabilityNoCVMrequired) { this.cvmCapabilityNoCVMrequired = cvmCapabilityNoCVMrequired; }

    public byte[] getDataEnvelopesToWrite() { return dataEnvelopesToWrite; }
    public void setDataEnvelopesToWrite(byte[] dataEnvelopesToWrite) { this.dataEnvelopesToWrite = dataEnvelopesToWrite; }

    public byte[] getDefaultCDOL1() { return defaultCDOL1; }
    public void setDefaultCDOL1(byte[] defaultCDOL1) { this.defaultCDOL1 = defaultCDOL1; }

    public byte[] getDefaultIADMACOffset() { return defaultIADMACOffset; }
    public void setDefaultIADMACOffset(byte[] defaultIADMACOffset) { this.defaultIADMACOffset = defaultIADMACOffset; }

    public byte[] getDiscretionaryDataTagList() { return discretionaryDataTagList; }
    public void setDiscretionaryDataTagList(byte[] discretionaryDataTagList) { this.discretionaryDataTagList = discretionaryDataTagList; }

    public byte[] getHoldTimeValue() { return holdTimeValue; }
    public void setHoldTimeValue(byte[] holdTimeValue) { this.holdTimeValue = holdTimeValue; }

    public byte[] getInterfaceDeviceSerialNumber() { return interfaceDeviceSerialNumber; }
    public void setInterfaceDeviceSerialNumber(byte[] interfaceDeviceSerialNumber) { this.interfaceDeviceSerialNumber = interfaceDeviceSerialNumber; }

    public byte[] getKernelConfiguration() { return kernelConfiguration; }
    public void setKernelConfiguration(byte[] kernelConfiguration) { this.kernelConfiguration = kernelConfiguration; }

    public byte[] getKernelReservedTVRMask() { return kernelReservedTVRMask; }
    public void setKernelReservedTVRMask(byte[] kernelReservedTVRMask) { this.kernelReservedTVRMask = kernelReservedTVRMask; }

    public byte[] getMaximumRelayResistanceGracePeriod() { return maximumRelayResistanceGracePeriod; }
    public void setMaximumRelayResistanceGracePeriod(byte[] maximumRelayResistanceGracePeriod) { this.maximumRelayResistanceGracePeriod = maximumRelayResistanceGracePeriod; }

    public byte[] getMerchantCategoryCode() { return merchantCategoryCode; }
    public void setMerchantCategoryCode(byte[] merchantCategoryCode) { this.merchantCategoryCode = merchantCategoryCode; }

    public byte[] getMerchantId() { return merchantId; }
    public void setMerchantId(byte[] merchantId) { this.merchantId = merchantId; }

    public byte[] getMerchantNameAndLocation() { return merchantNameAndLocation; }
    public void setMerchantNameAndLocation(byte[] merchantNameAndLocation) { this.merchantNameAndLocation = merchantNameAndLocation; }

    public byte[] getMsgHoldTime() { return msgHoldTime; }
    public void setMsgHoldTime(byte[] msgHoldTime) { this.msgHoldTime = msgHoldTime; }

    public byte[] getMsgIdOnRestart() { return msgIdOnRestart; }
    public void setMsgIdOnRestart(byte[] msgIdOnRestart) { this.msgIdOnRestart = msgIdOnRestart; }

    public byte[] getMinRelayResistanceGracePeriod() { return minRelayResistanceGracePeriod; }
    public void setMinRelayResistanceGracePeriod(byte[] minRelayResistanceGracePeriod) { this.minRelayResistanceGracePeriod = minRelayResistanceGracePeriod; }

    public byte[] getProceedToFirstWriteFlag() { return proceedToFirstWriteFlag; }
    public void setProceedToFirstWriteFlag(byte[] proceedToFirstWriteFlag) { this.proceedToFirstWriteFlag = proceedToFirstWriteFlag; }

    public byte[] getReaderCTLFloorLimit() { return readerCTLFloorLimit; }
    public void setReaderCTLFloorLimit(byte[] readerCTLFloorLimit) { this.readerCTLFloorLimit = readerCTLFloorLimit; }

    public byte[] getReaderCVMRequiredLimit() { return readerCVMRequiredLimit; }
    public void setReaderCVMRequiredLimit(byte[] readerCVMRequiredLimit) { this.readerCVMRequiredLimit = readerCVMRequiredLimit; }

    public byte[] getRelayResistanceAccuracyThreshold() { return relayResistanceAccuracyThreshold; }
    public void setRelayResistanceAccuracyThreshold(byte[] relayResistanceAccuracyThreshold) { this.relayResistanceAccuracyThreshold = relayResistanceAccuracyThreshold; }

    public byte[] getRelayResistanceTransmissionTimeMismatchThreshold() { return relayResistanceTransmissionTimeMismatchThreshold; }
    public void setRelayResistanceTransmissionTimeMismatchThreshold(byte[] relayResistanceTransmissionTimeMismatchThreshold) { this.relayResistanceTransmissionTimeMismatchThreshold = relayResistanceTransmissionTimeMismatchThreshold; }

    public byte[] getSecurityCapability() { return securityCapability; }
    public void setSecurityCapability(byte[] securityCapability) { this.securityCapability = securityCapability; }

    public Map<String, byte[]> getTagMappingList() { return tagMappingList; }
    public void setTagMappingList(Map<String, byte[]> tagMappingList) { this.tagMappingList = tagMappingList; }

    public byte[] getTagsToRead() { return tagsToRead; }
    public void setTagsToRead(byte[] tagsToRead) { this.tagsToRead = tagsToRead; }

    public byte[] getTACDenial() { return tACDenial; }
    public void setTACDenial(byte[] tACDenial) { this.tACDenial = tACDenial; }

    public byte[] getTACOnline() { return tACOnline; }
    public void setTACOnline(byte[] tACOnline) { this.tACOnline = tACOnline; }

    public byte[] getTerminalExpectedTransmissionTimeForRelayResistanceCAPDU() { return terminalExpectedTransmissionTimeForRelayResistanceCAPDU; }
    public void setTerminalExpectedTransmissionTimeForRelayResistanceCAPDU(byte[] terminalExpectedTransmissionTimeForRelayResistanceCAPDU) { this.terminalExpectedTransmissionTimeForRelayResistanceCAPDU = terminalExpectedTransmissionTimeForRelayResistanceCAPDU; }

    public byte[] getTerminalExpectedTransmissionTimeForRelayResistanceRAPDU() { return terminalExpectedTransmissionTimeForRelayResistanceRAPDU; }
    public void setTerminalExpectedTransmissionTimeForRelayResistanceRAPDU(byte[] terminalExpectedTransmissionTimeForRelayResistanceRAPDU) { this.terminalExpectedTransmissionTimeForRelayResistanceRAPDU = terminalExpectedTransmissionTimeForRelayResistanceRAPDU; }

    public byte[] getTerminalIdentification() { return terminalIdentification; }
    public void setTerminalIdentification(byte[] terminalIdentification) { this.terminalIdentification = terminalIdentification; }

    public byte[] getTerminalRiskManagementData() { return terminalRiskManagementData; }
    public void setTerminalRiskManagementData(byte[] terminalRiskManagementData) { this.terminalRiskManagementData = terminalRiskManagementData; }

    public byte[] getTimeoutValue() { return timeoutValue; }
    public void setTimeoutValue(byte[] timeoutValue) { this.timeoutValue = timeoutValue; }

    public byte[] getDataEnvelope110() { return dataEnvelope110; }
    public void setDataEnvelope110(byte[] dataEnvelope110) { this.dataEnvelope110 = dataEnvelope110; }

    public byte[] getTerminalType() { return terminalType; }
    public void setTerminalType(byte[] terminalType) { this.terminalType = terminalType; }

    public byte[] getTerminalCountryCode() { return terminalCountryCode; }
    public void setTerminalCountryCode(byte[] terminalCountryCode) { this.terminalCountryCode = terminalCountryCode; }

    public boolean isZeroAmountAllowedFlag() { return zeroAmountAllowedFlag; }
    public void setZeroAmountAllowedFlag(boolean zeroAmountAllowedFlag) { this.zeroAmountAllowedFlag = zeroAmountAllowedFlag; }

    public boolean isZeroAmountAllowedOfflineFlag() { return zeroAmountAllowedOfflineFlag; }
    public void setZeroAmountAllowedOfflineFlag(boolean zeroAmountAllowedOfflineFlag) { this.zeroAmountAllowedOfflineFlag = zeroAmountAllowedOfflineFlag; }

    public int getStatusCheckSupportFlag() { return statusCheckSupportFlag; }
    public void setStatusCheckSupportFlag(int statusCheckSupportFlag) { this.statusCheckSupportFlag = statusCheckSupportFlag; }

    public boolean isDeferredAuthorizationEnabled() { return deferredAuthorizationEnabled; }
    public void setDeferredAuthorizationEnabled(boolean deferredAuthorizationEnabled) { this.deferredAuthorizationEnabled = deferredAuthorizationEnabled; }

    public byte[] getTerminalApplicationVersionNumber() { return terminalApplicationVersionNumber; }
    public void setTerminalApplicationVersionNumber(byte[] terminalApplicationVersionNumber) { this.terminalApplicationVersionNumber = terminalApplicationVersionNumber; }

    public KernelSettings getKernelSettings() {
        return kernelSettings;
    }

    public void setKernelSettings(KernelSettings kernelSettings) {
        this.kernelSettings = kernelSettings;
    }

    public byte[] gettACDenial() {
        return tACDenial;
    }

    public void settACDenial(byte[] tACDenial) {
        this.tACDenial = tACDenial;
    }

    public byte[] gettACOnline() {
        return tACOnline;
    }

    public void settACOnline(byte[] tACOnline) {
        this.tACOnline = tACOnline;
    }

    public byte[] getTTQ() {
        return TTQ;
    }

    public void setTTQ(byte[] TTQ) {
        this.TTQ = TTQ;
    }

    public byte[] getTerminalFloorLimit() {
        return TerminalFloorLimit;
    }

    public void setTerminalFloorLimit(byte[] terminalFloorLimit) {
        TerminalFloorLimit = terminalFloorLimit;
    }

    public byte[] getTerminalCapabilities() {
        return TerminalCapabilities;
    }

    public void setTerminalCapabilities(byte[] terminalCapabilities) {
        TerminalCapabilities = terminalCapabilities;
    }

    public boolean isDataStorageEnabled() {
        return dataStorageEnabled;
    }

    public void setDataStorageEnabled(boolean dataStorageEnabled) {
        this.dataStorageEnabled = dataStorageEnabled;
    }

    public boolean isTearingRecoveryEnabled() {
        return tearingRecoveryEnabled;
    }

    public void setTearingRecoveryEnabled(boolean tearingRecoveryEnabled) {
        this.tearingRecoveryEnabled = tearingRecoveryEnabled;
    }

    public boolean isExtendedLoggingEnabled() {
        return extendedLoggingEnabled;
    }

    public void setExtendedLoggingEnabled(boolean extendedLoggingEnabled) {
        this.extendedLoggingEnabled = extendedLoggingEnabled;
    }
}
