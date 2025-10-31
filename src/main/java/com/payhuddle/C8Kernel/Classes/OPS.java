/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Classes;



/**
 * The OPS class represents the Outcome Parameter Set used in the kernel.
 * It holds parameters related to the kernel's outcome of operations,
 * including status, verification methods, and response data.
 */

public class OPS {
    public byte getStatus() {
        return status;
    }

    public void setStatus(byte status) {
        this.status = status;
    }

    public byte getStart() {
        return start;
    }

    public void setStart(byte start) {
        this.start = start;
    }

    public byte getOnlineResponseData() {
        return onlineResponseData;
    }

    public void setOnlineResponseData(byte onlineResponseData) {
        this.onlineResponseData = onlineResponseData;
    }

    public byte getCVM() {
        return CVM;
    }

    public void setCVM(byte CVM) {
        this.CVM = CVM;
    }

    public byte getDataPresent() {
        return dataPresent;
    }

    public void setDataPresent(byte dataPresent) {
        this.dataPresent = dataPresent;
    }

    public byte getAlterInterfacePreference() {
        return alterInterfacePreference;
    }

    public void setAlterInterfacePreference(byte alterInterfacePreference) {
        this.alterInterfacePreference = alterInterfacePreference;
    }

    public byte getFieldOffRequest() {
        return fieldOffRequest;
    }

    public void setFieldOffRequest(byte fieldOffRequest) {
        this.fieldOffRequest = fieldOffRequest;
    }

    public byte getRemovalTimeOut() {
        return removalTimeOut;
    }

    public void setRemovalTimeOut(byte removalTimeOut) {
        this.removalTimeOut = removalTimeOut;
    }

    public byte status;  // Status byte
    public byte start;  // Start byte
    public byte onlineResponseData;  // Online response data byte
    public byte CVM;  // Cardholder Verification Method (CVM) byte
    public byte dataPresent;  // Data presence byte
    public byte alterInterfacePreference;  // Alter interface preference byte
    public byte fieldOffRequest;  // Field off request byte
    public byte removalTimeOut;  // Removal timeout byte
}
