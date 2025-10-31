/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Classes;



/**
 * The ProcessCData class manages the internal data store related to Process C.
 * It holds various cryptographic and session data elements required for kernel operations.
 */

public class ProcessCData {
    private boolean sessionKeysRecovered;
    private byte[] blindedPK;  // Blinded public key
    private byte[] cmc;        // CMC (Cardholder Message Counter) data
    private byte[] cASIList;   // ASI (Application Selection Indicator) list
    private byte[] iccECCPk;   // ECC public key for ICC (Integrated Circuit Card)
    private boolean iCCECCPKRecovered;
    private boolean issuerECCPK;  // Issuer's ECC public key
    private byte[] issuerRSAPK;  // Issuer's RSA public key
    private byte[] kmc;  // Key Management Context
    private byte[] kernelECCPrivateKey;  // Kernel ECC private key
    private byte[] kernelECCPK;  // Kernel ECC public key
    private byte[] keyType;  // Key type identifier
    private byte[] mAC;  // Message Authentication Code
    private byte[] staticDataToBeAuthenticated;  // Static data for authentication
    private byte[] signedRecords;  // Signed records
    private boolean rsaCertificatesEnabled;  // Flag for RSA certificate usage
    private byte[] sdaHash;  // SDA (Static Data Authentication) hash
    private byte[] sCASI;  // SCASI data
    private byte[] sCASIList;  // SCASI list
    private byte[] sKC;  // Shared Key Context
    private byte[] sKI;  // Session Key Integrity
    private byte[] recoveredBlindingFactor;  // Recovered blinding factor
    private byte[] encryptR;
    private byte[] decryptR;

    // Standard Java getter and setter methods (replacing Lombok @Data)

    public boolean isSessionKeysRecovered() { return sessionKeysRecovered; }
    public void setSessionKeysRecovered(boolean sessionKeysRecovered) { this.sessionKeysRecovered = sessionKeysRecovered; }

    public byte[] getBlindedPK() { return blindedPK; }
    public void setBlindedPK(byte[] blindedPK) { this.blindedPK = blindedPK; }

    public byte[] getCmc() { return cmc; }
    public void setCmc(byte[] cmc) { this.cmc = cmc; }

    public byte[] getCASIList() { return cASIList; }
    public void setCASIList(byte[] cASIList) { this.cASIList = cASIList; }

    public byte[] getIccECCPk() { return iccECCPk; }
    public void setIccECCPk(byte[] iccECCPk) { this.iccECCPk = iccECCPk; }

    public boolean isICCECCPKRecovered() { return iCCECCPKRecovered; }
    public void setICCECCPKRecovered(boolean iCCECCPKRecovered) { this.iCCECCPKRecovered = iCCECCPKRecovered; }

    public boolean isIssuerECCPK() { return issuerECCPK; }
    public void setIssuerECCPK(boolean issuerECCPK) { this.issuerECCPK = issuerECCPK; }

    public byte[] getIssuerRSAPK() { return issuerRSAPK; }
    public void setIssuerRSAPK(byte[] issuerRSAPK) { this.issuerRSAPK = issuerRSAPK; }

    public byte[] getKmc() { return kmc; }
    public void setKmc(byte[] kmc) { this.kmc = kmc; }

    public byte[] getKernelECCPrivateKey() { return kernelECCPrivateKey; }
    public void setKernelECCPrivateKey(byte[] kernelECCPrivateKey) { this.kernelECCPrivateKey = kernelECCPrivateKey; }

    public byte[] getKernelECCPK() { return kernelECCPK; }
    public void setKernelECCPK(byte[] kernelECCPK) { this.kernelECCPK = kernelECCPK; }

    public byte[] getKeyType() { return keyType; }
    public void setKeyType(byte[] keyType) { this.keyType = keyType; }

    public byte[] getMAC() { return mAC; }
    public void setMAC(byte[] mAC) { this.mAC = mAC; }

    public byte[] getStaticDataToBeAuthenticated() { return staticDataToBeAuthenticated; }
    public void setStaticDataToBeAuthenticated(byte[] staticDataToBeAuthenticated) { this.staticDataToBeAuthenticated = staticDataToBeAuthenticated; }

    public byte[] getSignedRecords() { return signedRecords; }
    public void setSignedRecords(byte[] signedRecords) { this.signedRecords = signedRecords; }

    public boolean isRsaCertificatesEnabled() { return rsaCertificatesEnabled; }
    public void setRsaCertificatesEnabled(boolean rsaCertificatesEnabled) { this.rsaCertificatesEnabled = rsaCertificatesEnabled; }

    public byte[] getSdaHash() { return sdaHash; }
    public void setSdaHash(byte[] sdaHash) { this.sdaHash = sdaHash; }

    public byte[] getSCASI() { return sCASI; }
    public void setSCASI(byte[] sCASI) { this.sCASI = sCASI; }

    public byte[] getSCASIList() { return sCASIList; }
    public void setSCASIList(byte[] sCASIList) { this.sCASIList = sCASIList; }

    public byte[] getSKC() { return sKC; }
    public void setSKC(byte[] sKC) { this.sKC = sKC; }

    public byte[] getSKI() { return sKI; }
    public void setSKI(byte[] sKI) { this.sKI = sKI; }

    public byte[] getRecoveredBlindingFactor() { return recoveredBlindingFactor; }
    public void setRecoveredBlindingFactor(byte[] recoveredBlindingFactor) { this.recoveredBlindingFactor = recoveredBlindingFactor; }

    public byte[] getEncryptR() { return encryptR; }
    public void setEncryptR(byte[] encryptR) { this.encryptR = encryptR; }

    public byte[] getDecryptR() { return decryptR; }
    public void setDecryptR(byte[] decryptR) { this.decryptR = decryptR; }

    public byte[] getcASIList() {
        return cASIList;
    }

    public void setcASIList(byte[] cASIList) {
        this.cASIList = cASIList;
    }

    public boolean isiCCECCPKRecovered() {
        return iCCECCPKRecovered;
    }

    public void setiCCECCPKRecovered(boolean iCCECCPKRecovered) {
        this.iCCECCPKRecovered = iCCECCPKRecovered;
    }

    public byte[] getmAC() {
        return mAC;
    }

    public void setmAC(byte[] mAC) {
        this.mAC = mAC;
    }

    public byte[] getsCASI() {
        return sCASI;
    }

    public void setsCASI(byte[] sCASI) {
        this.sCASI = sCASI;
    }

    public byte[] getsCASIList() {
        return sCASIList;
    }

    public void setsCASIList(byte[] sCASIList) {
        this.sCASIList = sCASIList;
    }

    public byte[] getsKC() {
        return sKC;
    }

    public void setsKC(byte[] sKC) {
        this.sKC = sKC;
    }

    public byte[] getsKI() {
        return sKI;
    }

    public void setsKI(byte[] sKI) {
        this.sKI = sKI;
    }
}

