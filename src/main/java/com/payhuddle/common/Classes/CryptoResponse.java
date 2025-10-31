/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Classes;

/**
 * CryptoResponse class represents the response data for cryptographic operations.
 * <p>
 * This includes fields for storing results from various cryptographic processes like encryption,
 * decryption, certification, and privacy-related checks. These fields include both success flags and
 * related data such as certificates, keys, and cryptographic parameters.
 */
public class CryptoResponse {

    private byte[] iADMAC;            // iADMAC (Integrity and Authenticity MAC)
    private byte[] recordDecrypted;    // Decrypted record data
    private boolean recordDecryptedResult;  // Result of decryption
    private byte[] decryptRDResponse;  // Decryption response
    private boolean messageOK;        // Indicates if message is OK
    private boolean encryptMSGResult; // Result of encryption
    private boolean iADMACOK;         // Indicates if iADMAC check passed
    private boolean iSSCertResult;    // Issuer certificate validation result
    private boolean iCCCertResult;    // ICC certificate validation result
    private boolean blindingFactorResult; // Blinding factor check result
    private boolean eDAMACResult;     // eDAMAC check result
    private boolean initProcessResult; // Initialization process result
    private boolean gpoPrivacyResult; // GPO privacy check result
    private byte sCASI;               // CASI (Cryptographic Algorithm Selector Index)
    private byte[] cASIList;          // List of ASI values
    private byte[] kernelPublicKey;   // Kernel public key
    private boolean validateResult;   // Overall validation result
    private PublicKey issuerCertificate; // Issuer certificate data
    private byte issPKExponent;       // Exponent for issuer public key
    private byte[] iccECCPK;          // ICC ECC public key
    private byte[] dk;                // DK (Derived Key) data
    private PublicKey iccCertificate; // ICC certificate data
    
    // Standard Java getter and setter methods (replacing Lombok @Data)
    
    public byte[] getIADMAC() { return iADMAC; }
    public void setIADMAC(byte[] iADMAC) { this.iADMAC = iADMAC; }
    
    public byte[] getRecordDecrypted() { return recordDecrypted; }
    public void setRecordDecrypted(byte[] recordDecrypted) { this.recordDecrypted = recordDecrypted; }
    
    public boolean isRecordDecryptedResult() { return recordDecryptedResult; }
    public void setRecordDecryptedResult(boolean recordDecryptedResult) { this.recordDecryptedResult = recordDecryptedResult; }
    
    public byte[] getDecryptRDResponse() { return decryptRDResponse; }
    public void setDecryptRDResponse(byte[] decryptRDResponse) { this.decryptRDResponse = decryptRDResponse; }
    
    public boolean isMessageOK() { return messageOK; }
    public void setMessageOK(boolean messageOK) { this.messageOK = messageOK; }
    
    public boolean isEncryptMSGResult() { return encryptMSGResult; }
    public void setEncryptMSGResult(boolean encryptMSGResult) { this.encryptMSGResult = encryptMSGResult; }
    
    public boolean isIADMACOK() { return iADMACOK; }
    public void setIADMACOK(boolean iADMACOK) { this.iADMACOK = iADMACOK; }
    
    public boolean isISSCertResult() { return iSSCertResult; }
    public void setISSCertResult(boolean iSSCertResult) { this.iSSCertResult = iSSCertResult; }
    
    public boolean isICCCertResult() { return iCCCertResult; }
    public void setICCCertResult(boolean iCCCertResult) { this.iCCCertResult = iCCCertResult; }
    
    public boolean isBlindingFactorResult() { return blindingFactorResult; }
    public void setBlindingFactorResult(boolean blindingFactorResult) { this.blindingFactorResult = blindingFactorResult; }
    
    public boolean isEDAMACResult() { return eDAMACResult; }
    public void setEDAMACResult(boolean eDAMACResult) { this.eDAMACResult = eDAMACResult; }
    
    public boolean isInitProcessResult() { return initProcessResult; }
    public void setInitProcessResult(boolean initProcessResult) { this.initProcessResult = initProcessResult; }
    
    public boolean isGpoPrivacyResult() { return gpoPrivacyResult; }
    public void setGpoPrivacyResult(boolean gpoPrivacyResult) { this.gpoPrivacyResult = gpoPrivacyResult; }
    
    public byte getSCASI() { return sCASI; }
    public void setSCASI(byte sCASI) { this.sCASI = sCASI; }
    
    public byte[] getCASIList() { return cASIList; }
    public void setCASIList(byte[] cASIList) { this.cASIList = cASIList; }
    
    public byte[] getKernelPublicKey() { return kernelPublicKey; }
    public void setKernelPublicKey(byte[] kernelPublicKey) { this.kernelPublicKey = kernelPublicKey; }
    
    public boolean isValidateResult() { return validateResult; }
    public void setValidateResult(boolean validateResult) { this.validateResult = validateResult; }
    
    public PublicKey getIssuerCertificate() { return issuerCertificate; }
    public void setIssuerCertificate(PublicKey issuerCertificate) { this.issuerCertificate = issuerCertificate; }
    
    public byte getIssPKExponent() { return issPKExponent; }
    public void setIssPKExponent(byte issPKExponent) { this.issPKExponent = issPKExponent; }
    
    public byte[] getIccECCPK() { return iccECCPK; }
    public void setIccECCPK(byte[] iccECCPK) { this.iccECCPK = iccECCPK; }
    
    public byte[] getDk() { return dk; }
    public void setDk(byte[] dk) { this.dk = dk; }
    
    public PublicKey getIccCertificate() { return iccCertificate; }
    public void setIccCertificate(PublicKey iccCertificate) { this.iccCertificate = iccCertificate; }
}