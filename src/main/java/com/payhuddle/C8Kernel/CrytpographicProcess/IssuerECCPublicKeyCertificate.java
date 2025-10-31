/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.CrytpographicProcess;

import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.PublicKey;
import com.payhuddle.Logging.LogType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IssuerECCPublicKeyCertificate {
    private C8Kernel context;
    private CryptoResponse cryptoResponse;


    // Constructor initializing context and cloud response
    public IssuerECCPublicKeyCertificate(C8Kernel context) {
        this.context = context;
        this.cryptoResponse = context.getCryptoResponse();
    }

    /**
     * Process the Issuer ECC Public Key Certificate
     *
     * @param caKeys The Certification Authority Public Key
     * @param list   The byte array containing certificate data
     * @return CryptoResponse with the processing result
     */
    public CryptoResponse processIssuerECCCertificate(PublicKey caKeys, List<byte[]> list) {
        context.logData("[Issuer ECC Public Key Certificate] Processing Issuer ECC Certificate", LogType.INFO);

        ECSDSASignature ecdsa = new ECSDSASignature(context);
        boolean result = true;

        // Extract certificate fields from the list
        byte[] sissPKCert = list.get(0);
        byte[] pan = list.get(1);
        byte[] caPKIndex = list.get(2);
        byte[] dfName = list.get(3);
        byte[] currDate = list.get(4);
        // Check if Issuer Public Key Certificate is missing or empty
        if (sissPKCert == null || sissPKCert.length == 0) {
            result = false;
            context.logData("[Issuer ECC Public Key Certificate] Issuer Public Key Certificate is missing or empty.", LogType.ERROR);
            cryptoResponse.setISSCertResult(result);
            return cryptoResponse; // Return failure status if certificate is missing
        }

        context.logData("[Issuer ECC Public Key Certificate] Decrypting Certificate", LogType.INFO);
        Map<String, byte[]> requestMap = new HashMap<>();
        requestMap.put("Key", caKeys.getCAPKKey());
        requestMap.put("Data", sissPKCert);
        // Decrypt or process the ICC certificate here
        context.crypto("ECCDecrypt", requestMap);
        byte[] issPKCert = (byte[]) context.getCryptoRequest();

        context.logData("[Issuer ECC Public Key Certificate] Validating Certificate Fields", LogType.INFO);
        // Check if Issuer Certificate length is valid
        if (issPKCert.length > 21) {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate length check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate length check: Failed", LogType.ERROR);
            result = false;
        }
        // Verify Issuer Certificate Format (should be '12')
        if (issPKCert[0] == 0x12) {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate Format check (12): Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate Format check (12): Failed", LogType.ERROR);
            result = false;
        }
        // Verify Issuer Certificate Encoding (should be '00')
        if (issPKCert[1] == 0x00) {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate Encoding check (00): Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate Encoding check (00): Failed", LogType.ERROR);
            result = false;
        }
        // Validate Issuer Identifier against the Application PAN
        if (validateIssuerIdentifier(issPKCert, pan)) {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Identifier check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Identifier check: Failed", LogType.ERROR);
            result = false;
        }
        // Verify Issuer Public Key Algorithm Suite Indicator (should be '10')
        if (issPKCert[7] == 0x10) {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Public Key Algorithm Suite Indicator check (10): Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Public Key Algorithm Suite Indicator check (10): Failed", LogType.ERROR);
            result = false;
        }
        // Verify Certificate Expiration Date
        byte[] expiryDate = new byte[3];
        System.arraycopy(issPKCert, 9, expiryDate, 0, 3);
        if (validateCertExpirationDate(expiryDate, currDate)) {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate Expiry Date check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Issuer Certificate Expiry Date check: Failed", LogType.ERROR);
            result = false;
        }
        // Verify that the RID matches the first 5 bytes of the AID
        byte[] rid = new byte[5];
        System.arraycopy(issPKCert, 15, rid, 0, 5);
        if (verifyRID(rid, dfName)) {
            context.logData("[Issuer ECC Public Key Certificate] RID matches the first 5 bytes of AID check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] RID matches the first 5 bytes of AID check: Failed", LogType.ERROR);
            result = false;
        }
        // Verify Certification Authority Public Key Index
        if (issPKCert[20] == caPKIndex[0]) {
            context.logData("[Issuer ECC Public Key Certificate] Certification Authority Public Key Index check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Certification Authority Public Key Index check: Failed", LogType.ERROR);
            result = false;
        }

        context.logData("[Issuer ECC Public Key Certificate] Extracting Issuer Public Key", LogType.INFO);
        // Extract Issuer Public Key and update CryptoResponse
        byte[] issuerPublicKey = new byte[32];
        System.arraycopy(issPKCert, 21, issuerPublicKey, 0, 32);
        caKeys.setKeyModulus(issuerPublicKey);
        cryptoResponse.setIssuerCertificate(caKeys);

        context.logData("[Issuer ECC Public Key Certificate] Verifying Signature", LogType.INFO);
        // Extract and verify Issuer Public Key Certificate Signature
        byte[] issuerPKSCertSignature = new byte[64];
        System.arraycopy(issPKCert, 53, issuerPKSCertSignature, 0, 64);
        byte[] tempValue = new byte[issPKCert.length - issuerPKSCertSignature.length];
        System.arraycopy(issPKCert, 0, tempValue, 0, tempValue.length);
        // Validate the ECC signature using ECSDSA
        if (ecdsa.validECCSignature(issuerPKSCertSignature, tempValue)) {
            context.logData("[Issuer ECC Public Key Certificate] Signature Verification : Passed", LogType.SUCCESS);
        } else {
            context.logData("[Issuer ECC Public Key Certificate] Signature Verification : Failed", LogType.ERROR);
            result = false;
        }
        // Set result status in CryptoResponse and return
        cryptoResponse.setISSCertResult(result);
        context.logData("[Issuer ECC Public Key Certificate] Issuer ECC Certificate Processing Completed with result: " + result, LogType.INFO);
        return cryptoResponse;
    }

    /**
     * Validate Issuer Identifier against Application PAN
     *
     * @param issPKCert The Issuer Public Key Certificate
     * @param pan       The Application PAN
     * @return True if the Issuer Identifier matches the PAN, false otherwise
     */
    private boolean validateIssuerIdentifier(byte[] issPKCert, byte[] pan) {
        if (pan == null || pan.length == 0) {
            return false;
        }
        // Check the first byte of PAN against the certificate
        if (pan[0] != issPKCert[1]) {
            return false;
        }
        // Validate subsequent PAN digits
        for (int i = 0; i < 4; i++) {
            byte certByte = issPKCert[i + 2];
            byte panByte = pan[i];
            byte upperNibble = (byte) (certByte >> 4);
            byte lowerNibble = (byte) (certByte & 0x0F);
            // Check for end of PAN digits in the certificate (upperNibble = 0xF)
            if (upperNibble == (byte) 0x0F) {
                break;
            }
            // Adjust for cases where lowerNibble is 0xF
            if (lowerNibble == (byte) 0x0F) {
                byte certByteAdjusted = (byte) Math.abs(certByte);
                byte panDataAdjusted = (byte) (panByte | (byte) 0x0F);
                if (panDataAdjusted != certByteAdjusted) {
                    return false;
                }
                break;
            }
            // Direct comparison for other cases
            if (panByte != certByte) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validate the Certificate Expiration Date
     *
     * @param expiryDate The expiration date from the certificate (3 bytes)
     * @param currDate   The current date for comparison (3 bytes)
     * @return True if the expiration date is valid, false otherwise
     */
    private boolean validateCertExpirationDate(byte[] expiryDate, byte[] currDate) {
        // Compare the year, month, and day to check if the certificate is expired
        return !(currDate[0] > expiryDate[0] ||
                (currDate[0] == expiryDate[0] && currDate[1] > expiryDate[1]) ||
                (currDate[0] == expiryDate[0] && currDate[1] == expiryDate[1] && currDate[2] > expiryDate[2]));
    }

    /**
     * Verify that the RID matches the first 5 bytes of the AID
     *
     * @param rid    The RID of the certificate
     * @param dfName The AID to compare against
     * @return True if the RID matches, false otherwise
     */
    private boolean verifyRID(byte[] rid, byte[] dfName) {
        byte[] tempValue = new byte[5];
        System.arraycopy(dfName, 0, tempValue, 0, 5);
        return CommonUtil.byteArrayEquals(tempValue, rid);
    }
}