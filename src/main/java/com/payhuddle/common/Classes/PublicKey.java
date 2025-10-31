/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Classes;
;

/**
 * The PublicKey class represents a public key used in the kernel.
 * It stores key-related information such as modulus, exponent, and checksum,
 * and is used for cryptographic operations.
 */

public class PublicKey {
    private byte[] RID;  // Registered Application Provider Identifier (RID)
    private int keySize;  // Size of the key in bytes
    private byte[] keyExponent = new byte[3];  // Exponent for the key
    private byte[] keyModulus = new byte[248];  // Modulus for the key
    private byte keyIndex;  // Index of the key
    private byte[] checkSum = new byte[20];  // Checksum for the key
    private byte[] cAPKKey;  // CAPK key byte array
    private byte[] asi;  // Application Selection Indicator (ASI)
private byte[] arithIndex;
private byte index;

    // Standard Java getter and setter methods (replacing Lombok @Data)

    public byte[] getRID() { return RID; }
    public void setRID(byte[] RID) { this.RID = RID; }

    public int getKeySize() { return keySize; }
    public void setKeySize(int keySize) { this.keySize = keySize; }

    public byte[] getKeyExponent() { return keyExponent; }
    public void setKeyExponent(byte[] keyExponent) { this.keyExponent = keyExponent; }

    public byte[] getKeyModulus() { return keyModulus; }
    public void setKeyModulus(byte[] keyModulus) { this.keyModulus = keyModulus; }

    public byte getKeyIndex() { return keyIndex; }
    public void setKeyIndex(byte keyIndex) { this.keyIndex = keyIndex; }

    public byte[] getCheckSum() { return checkSum; }
    public void setCheckSum(byte[] checkSum) { this.checkSum = checkSum; }

    public byte[] getCAPKKey() { return cAPKKey; }
    public void setCAPKKey(byte[] cAPKKey) { this.cAPKKey = cAPKKey; }

    public byte[] getAsi() { return asi; }
    public void setAsi(byte[] asi) { this.asi = asi; }

    public byte[] getArithIndex() { return arithIndex; }
    public void setArithIndex(byte[] arithIndex) { this.arithIndex = arithIndex; }

    public byte getIndex() { return index; }
    public void setIndex(byte index) { this.index = index; }

    public byte[] getcAPKKey() {
        return cAPKKey;
    }

    public void setcAPKKey(byte[] cAPKKey) {
        this.cAPKKey = cAPKKey;
    }
}