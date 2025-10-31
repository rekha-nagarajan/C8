/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Classes;

public class KernelSettings {
    public int setStatusCheckFlag;
    private boolean dataStorageEnabled;
    private boolean extendedLoggingEnabled;
    private boolean tearingRecoveryEnabled;
    private int statusCheckFlag;
    private byte terminalType;
    private byte[] ttq;
    private boolean statusCheck;
    private byte[] copyofTTQ;
    private byte[] terminalCapabilities;
    private byte[] additionalTerminalCapabilities = new byte[5];

    // Standard Java getter and setter methods (replacing Lombok @Data)

    public boolean isDataStorageEnabled() { return dataStorageEnabled; }
    public void setDataStorageEnabled(boolean dataStorageEnabled) { this.dataStorageEnabled = dataStorageEnabled; }

    public boolean isExtendedLoggingEnabled() { return extendedLoggingEnabled; }
    public void setExtendedLoggingEnabled(boolean extendedLoggingEnabled) { this.extendedLoggingEnabled = extendedLoggingEnabled; }

    public boolean isTearingRecoveryEnabled() { return tearingRecoveryEnabled; }
    public void setTearingRecoveryEnabled(boolean tearingRecoveryEnabled) { this.tearingRecoveryEnabled = tearingRecoveryEnabled; }

    public int getStatusCheckFlag() { return statusCheckFlag; }
    public void setStatusCheckFlag(int statusCheckFlag) { this.statusCheckFlag = statusCheckFlag; }

    public byte getTerminalType() { return terminalType; }
    public void setTerminalType(byte terminalType) { this.terminalType = terminalType; }

    public byte[] getTtq() { return ttq; }
    public void setTtq(byte[] ttq) { this.ttq = ttq; }

    public boolean isStatusCheck() { return statusCheck; }
    public void setStatusCheck(boolean statusCheck) { this.statusCheck = statusCheck; }

    public byte[] getCopyofTTQ() { return copyofTTQ; }
    public void setCopyofTTQ(byte[] copyofTTQ) { this.copyofTTQ = copyofTTQ; }

    public byte[] getTerminalCapabilities() { return terminalCapabilities; }
    public void setTerminalCapabilities(byte[] terminalCapabilities) { this.terminalCapabilities = terminalCapabilities; }

    public byte[] getAdditionalTerminalCapabilities() { return additionalTerminalCapabilities; }
    public void setAdditionalTerminalCapabilities(byte[] additionalTerminalCapabilities) { this.additionalTerminalCapabilities = additionalTerminalCapabilities; }

    // ========================================
    // ADDITIONAL METHODS FOR COMPILATION SUPPORT
    // ========================================

    public boolean isTearingRecoverySupported() {
        return tearingRecoveryEnabled;
    }

    public boolean isExtendedLoggingSupported() {
        return extendedLoggingEnabled;
    }

    public boolean isDataStorageSupported() {
        return dataStorageEnabled;
    }

    public int getSetStatusCheckFlag() {
        return setStatusCheckFlag;
    }

    public void setSetStatusCheckFlag(int setStatusCheckFlag) {
        this.setStatusCheckFlag = setStatusCheckFlag;
    }

    public boolean isMerchantForcedOnline() {
        return MerchantForcedOnline;
    }

    public void setMerchantForcedOnline(boolean merchantForcedOnline) {
        MerchantForcedOnline = merchantForcedOnline;
    }

    private boolean MerchantForcedOnline;

}