/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.Classes;



/**
 * The UIRD1 class represents User Interface Request Data 1 used in the kernel.
 * It contains data related to the user interface request such as message identifiers,
 * status, hold time, language preferences, and currency information.
 */

public class UIRD1 {
    public byte getMsgIdentifier() {
        return msgIdentifier;
    }

    public void setMsgIdentifier(byte msgIdentifier) {
        this.msgIdentifier = msgIdentifier;
    }

    public byte getStatus() {
        return status;
    }

    public void setStatus(byte status) {
        this.status = status;
    }

    public byte[] getHoldTime() {
        return holdTime;
    }

    public void setHoldTime(byte[] holdTime) {
        this.holdTime = holdTime;
    }

    public byte[] getLangPreference() {
        return langPreference;
    }

    public void setLangPreference(byte[] langPreference) {
        this.langPreference = langPreference;
    }

    public byte getValueQualifier() {
        return valueQualifier;
    }

    public void setValueQualifier(byte valueQualifier) {
        this.valueQualifier = valueQualifier;
    }

    public byte[] getValue() {
        return value;
    }

    public void setValue(byte[] value) {
        this.value = value;
    }

    public byte[] getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(byte[] currencyCode) {
        this.currencyCode = currencyCode;
    }

    // Message identifier for the request
    public byte msgIdentifier;
    // Status byte indicating the status of the request
    public byte status;
    // Hold time in bytes
    public byte[] holdTime = new byte[3];
    // Language preference for the user interface
    public byte[] langPreference = new byte[8];
    // Value qualifier for the request
    public byte valueQualifier;
    // The value related to the request
    public byte[] value = new byte[6];
    // Currency code for the transaction
    public byte[] currencyCode = new byte[2];
}
