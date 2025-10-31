/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Classes;
import com.payhuddle.DPASConnectCTL.Classes.PublicKey;

import java.util.ArrayList;
import java.util.List;

public class Application {
    byte transactionCurrencyExponent;
    private AID applicationID;
    private byte[] RID = new byte[5];
    private byte[] acquirerIdentifier = new byte[6];
    private byte[] applicationVersionNumber = new byte[2];
    private int publicKeysCount;
    private List<PublicKey> publicKeys = new ArrayList<>(10);
    private int defaultDDOLSize;
    private byte[] defaultDDOL = new byte[64];
    private int defaultTDOLSize;
    private byte[] defaultTDOL = new byte[64];
    private int maxTargetForBiasedRandomSelection;
    private byte[] merchantCategoryCode = new byte[2];
    private byte[] merchantIdentifier = new byte[16];
    private byte[] merchantNameAndLocation = new byte[96];
    private int targetForRandomSelection;
    private byte[] terminalActionCodeDefault = new byte[5];
    private byte[] terminalActionCodeDenial = new byte[5];
    private byte[] terminalActionCodeOnline = new byte[5];
    private byte[] terminalFloorLimit = new byte[4];
    private byte[] terminalContactlessFloorLimit = new byte[6];
    private byte[] terminalIdentification = new byte[9];
    private int terminalRiskManagementDataSize;
    private byte[] terminalRiskManagementData = new byte[8];
    private byte[] thresholdValueForRandomSelection = new byte[4];
    private byte[] transactionReferenceCurrency = new byte[2];
    private byte[] transactionReferenceCurrencyConv = new byte[4];
    private byte[] transactionReferenceCurrencyExponent;
    private byte[] transactionCurrencyCode = new byte[2];
    private byte[] terminalCountryCode = new byte[2];
    private byte[] terminalCVMLimit = new byte[2];

    // Standard Java getter and setter methods (replacing Lombok @Data)

    public byte getTransactionCurrencyExponent() { return transactionCurrencyExponent; }
    public void setTransactionCurrencyExponent(byte transactionCurrencyExponent) { this.transactionCurrencyExponent = transactionCurrencyExponent; }

    public AID getApplicationID() { return applicationID; }
    public void setApplicationID(AID applicationID) { this.applicationID = applicationID; }

    public byte[] getRID() { return RID; }
    public void setRID(byte[] RID) { this.RID = RID; }

    public byte[] getAcquirerIdentifier() { return acquirerIdentifier; }
    public void setAcquirerIdentifier(byte[] acquirerIdentifier) { this.acquirerIdentifier = acquirerIdentifier; }

    public byte[] getApplicationVersionNumber() { return applicationVersionNumber; }
    public void setApplicationVersionNumber(byte[] applicationVersionNumber) { this.applicationVersionNumber = applicationVersionNumber; }

    public int getPublicKeysCount() { return publicKeysCount; }
    public void setPublicKeysCount(int publicKeysCount) { this.publicKeysCount = publicKeysCount; }

    public List<PublicKey> getPublicKeys() { return publicKeys; }
    public void setPublicKeys(List<PublicKey> publicKeys) { this.publicKeys = publicKeys; }

    public int getDefaultDDOLSize() { return defaultDDOLSize; }
    public void setDefaultDDOLSize(int defaultDDOLSize) { this.defaultDDOLSize = defaultDDOLSize; }

    public byte[] getDefaultDDOL() { return defaultDDOL; }
    public void setDefaultDDOL(byte[] defaultDDOL) { this.defaultDDOL = defaultDDOL; }

    public int getDefaultTDOLSize() { return defaultTDOLSize; }
    public void setDefaultTDOLSize(int defaultTDOLSize) { this.defaultTDOLSize = defaultTDOLSize; }

    public byte[] getDefaultTDOL() { return defaultTDOL; }
    public void setDefaultTDOL(byte[] defaultTDOL) { this.defaultTDOL = defaultTDOL; }

    public int getMaxTargetForBiasedRandomSelection() { return maxTargetForBiasedRandomSelection; }
    public void setMaxTargetForBiasedRandomSelection(int maxTargetForBiasedRandomSelection) { this.maxTargetForBiasedRandomSelection = maxTargetForBiasedRandomSelection; }

    public byte[] getMerchantCategoryCode() { return merchantCategoryCode; }
    public void setMerchantCategoryCode(byte[] merchantCategoryCode) { this.merchantCategoryCode = merchantCategoryCode; }

    public byte[] getMerchantIdentifier() { return merchantIdentifier; }
    public void setMerchantIdentifier(byte[] merchantIdentifier) { this.merchantIdentifier = merchantIdentifier; }

    public byte[] getMerchantNameAndLocation() { return merchantNameAndLocation; }
    public void setMerchantNameAndLocation(byte[] merchantNameAndLocation) { this.merchantNameAndLocation = merchantNameAndLocation; }

    public int getTargetForRandomSelection() { return targetForRandomSelection; }
    public void setTargetForRandomSelection(int targetForRandomSelection) { this.targetForRandomSelection = targetForRandomSelection; }

    public byte[] getTerminalActionCodeDefault() { return terminalActionCodeDefault; }
    public void setTerminalActionCodeDefault(byte[] terminalActionCodeDefault) { this.terminalActionCodeDefault = terminalActionCodeDefault; }

    public byte[] getTerminalActionCodeDenial() { return terminalActionCodeDenial; }
    public void setTerminalActionCodeDenial(byte[] terminalActionCodeDenial) { this.terminalActionCodeDenial = terminalActionCodeDenial; }

    public byte[] getTerminalActionCodeOnline() { return terminalActionCodeOnline; }
    public void setTerminalActionCodeOnline(byte[] terminalActionCodeOnline) { this.terminalActionCodeOnline = terminalActionCodeOnline; }

    public byte[] getTerminalFloorLimit() { return terminalFloorLimit; }
    public void setTerminalFloorLimit(byte[] terminalFloorLimit) { this.terminalFloorLimit = terminalFloorLimit; }

    public byte[] getTerminalContactlessFloorLimit() { return terminalContactlessFloorLimit; }
    public void setTerminalContactlessFloorLimit(byte[] terminalContactlessFloorLimit) { this.terminalContactlessFloorLimit = terminalContactlessFloorLimit; }

    public byte[] getTerminalIdentification() { return terminalIdentification; }
    public void setTerminalIdentification(byte[] terminalIdentification) { this.terminalIdentification = terminalIdentification; }

    public int getTerminalRiskManagementDataSize() { return terminalRiskManagementDataSize; }
    public void setTerminalRiskManagementDataSize(int terminalRiskManagementDataSize) { this.terminalRiskManagementDataSize = terminalRiskManagementDataSize; }

    public byte[] getTerminalRiskManagementData() { return terminalRiskManagementData; }
    public void setTerminalRiskManagementData(byte[] terminalRiskManagementData) { this.terminalRiskManagementData = terminalRiskManagementData; }

    public byte[] getThresholdValueForRandomSelection() { return thresholdValueForRandomSelection; }
    public void setThresholdValueForRandomSelection(byte[] thresholdValueForRandomSelection) { this.thresholdValueForRandomSelection = thresholdValueForRandomSelection; }

    public byte[] getTransactionReferenceCurrency() { return transactionReferenceCurrency; }
    public void setTransactionReferenceCurrency(byte[] transactionReferenceCurrency) { this.transactionReferenceCurrency = transactionReferenceCurrency; }

    public byte[] getTransactionReferenceCurrencyConv() { return transactionReferenceCurrencyConv; }
    public void setTransactionReferenceCurrencyConv(byte[] transactionReferenceCurrencyConv) { this.transactionReferenceCurrencyConv = transactionReferenceCurrencyConv; }

    public byte[] getTransactionReferenceCurrencyExponent() { return transactionReferenceCurrencyExponent; }
    public void setTransactionReferenceCurrencyExponent(byte[] transactionReferenceCurrencyExponent) { this.transactionReferenceCurrencyExponent = transactionReferenceCurrencyExponent; }

    public byte[] getTransactionCurrencyCode() { return transactionCurrencyCode; }
    public void setTransactionCurrencyCode(byte[] transactionCurrencyCode) { this.transactionCurrencyCode = transactionCurrencyCode; }

    public byte[] getTerminalCountryCode() { return terminalCountryCode; }
    public void setTerminalCountryCode(byte[] terminalCountryCode) { this.terminalCountryCode = terminalCountryCode; }

    public byte[] getTerminalCVMLimit() { return terminalCVMLimit; }
    public void setTerminalCVMLimit(byte[] terminalCVMLimit) { this.terminalCVMLimit = terminalCVMLimit; }
}




