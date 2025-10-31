/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.common.Classes;

/**
 * The AID class represents an Application Identifier used in the kernel.
 * It holds the application selection indicator, the length of the AID, and the AID itself.
 */
public class AID {
    // Indicates whether the application selection indicator is set (true/false)
    public boolean applicationSelectionIndicator;
    // Length of the Application Identifier in bytes
    private int aidLength;
    // Byte array representing the Application Identifier
    private byte[] aid;
    
    // Standard Java getter and setter methods (replacing Lombok @Data)
    
    public boolean isApplicationSelectionIndicator() { return applicationSelectionIndicator; }
    public void setApplicationSelectionIndicator(boolean applicationSelectionIndicator) { this.applicationSelectionIndicator = applicationSelectionIndicator; }
    
    public int getAidLength() { return aidLength; }
    public void setAidLength(int aidLength) { this.aidLength = aidLength; }
    
    public byte[] getAid() { return aid; }
    public void setAid(byte[] aid) { this.aid = aid; }
}