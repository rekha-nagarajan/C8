/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.common.Classes;

import com.payhuddle.DPASConnectCTL.Utils.CommonUtils;

import java.util.Arrays;
import java.util.List;

/**
 * The CAKey class represents Certificate Authority keys used in the kernel.
 * It contains the public keys, as well as the CAPK key byte array and methods to retrieve the public key.
 */

public class CAKey {
    // Number of public keys associated with the Certificate Authority
    public int publicKeysCount;
    // List of public keys associated with the Certificate Authority
    public List<PublicKey> publicKeys;
    // CAPK key byte array
    public byte[] cAPKKey;

    /**
     * Gets the public key corresponding to the provided RID and CAPK index.
     *
     * @param rid       the RID (Registered Application Provider Identifier)
     * @param capkIndex the CAPK (Certificate Authority Public Key) index
     * @return the public key if found, otherwise null
     */
    public PublicKey getPublicKey(byte[] rid, byte capkIndex) {
        for (PublicKey pub : publicKeys) {
            System.out.println("RID : " + CommonUtils.bytesToHex(pub.getRID()));
            if (Arrays.equals(pub.getRID(), rid) && pub.getKeyIndex() == capkIndex) {

                return pub;
            }
        }
        return null; // Return null if no matching public key is found
    }

    // Standard Java getter and setter methods (replacing Lombok @Data)

    public int getPublicKeysCount() {
        return publicKeysCount;
    }

    public void setPublicKeysCount(int publicKeysCount) {
        this.publicKeysCount = publicKeysCount;
    }

    public List<PublicKey> getPublicKeys() {
        return publicKeys;
    }

    public void setPublicKeys(List<PublicKey> publicKeys) {
        this.publicKeys = publicKeys;
    }

    public byte[] getCAPKKey() {
        return cAPKKey;
    }

    public void setCAPKKey(byte[] cAPKKey) {
        this.cAPKKey = cAPKKey;
    }

    public byte[] getcAPKKey() {
        return cAPKKey;
    }

    public void setcAPKKey(byte[] cAPKKey) {
        this.cAPKKey = cAPKKey;
    }
}