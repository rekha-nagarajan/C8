/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 30, 2025
 *  Changes: Added comprehensive logging throughout the class
 *           Updated all logData calls to include LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.CrytpographicProcess;

import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.Logging.LogType;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.PublicKey;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ICCECCPublicKeyCertificate {
    private C8Kernel context;
    private CryptoResponse cryptoResponse;

    private ICCECCPublicKeyCertificate icceccPublicKeyCertificate;


    public ICCECCPublicKeyCertificate(C8Kernel context) {
        this.context = context;
        this.cryptoResponse = context.getCryptoResponse();
        context.logData("[ICC ECC Public Key Certificate] Instance created successfully", LogType.INFO);
    }

    /**
     * Processes the ICC Public Key Certificate.
     *
     * @param caKeys The certification authority's public key.
     * @param list   Array of byte arrays containing the ICC certificate data and related information.
     * @return Updated CryptoResponse object with the result of the certificate processing.
     */
    public CryptoResponse processICCCertificate(PublicKey caKeys, List<byte[]> list) {
        context.logData("[ICC ECC Public Key Certificate] Starting ICC certificate processing", LogType.INFO);

        boolean result = true;
        ECSDSASignature ecdsa = new ECSDSASignature(context);

        byte[] siccPKCert = list.get(0);
        byte[] pan = list.get(1);
        byte[] caPKIndex = list.get(2);
        byte[] dfName = list.get(3);
        byte[] currDate = list.get(4);

        context.logData("[ICC ECC Public Key Certificate] Certificate data: " + CommonUtil.bytesToHex(siccPKCert), LogType.DEBUG);
        context.logData("[ICC ECC Public Key Certificate] PAN: " + CommonUtil.bytesToHex(pan), LogType.DEBUG);
        context.logData("[ICC ECC Public Key Certificate] CA PK Index: " + CommonUtil.bytesToHex(caPKIndex), LogType.DEBUG);
        context.logData("[ICC ECC Public Key Certificate] DF Name: " + CommonUtil.bytesToHex(dfName), LogType.DEBUG);
        context.logData("[ICC ECC Public Key Certificate] Current Date: " + CommonUtil.bytesToHex(currDate), LogType.DEBUG);

        // Check if ICC Public Key Certificate is missing or empty.
        if (siccPKCert == null || siccPKCert.length == 0) {
            context.logData("[ICC ECC Public Key Certificate] ICC Public Key Certificate is missing or empty", LogType.ERROR);
            result = false;
            cryptoResponse.setICCCertResult(result);
            return cryptoResponse;
        }

        context.logData("[ICC ECC Public Key Certificate] Decrypting ICC certificate using ECC", LogType.DEBUG);
        Map<String, byte[]> requestMap = new HashMap<>();
        requestMap.put("key", cryptoResponse.getIssuerCertificate().getCAPKKey());
        requestMap.put("Data", siccPKCert);

        // Decrypt or process the ICC certificate here
        context.crypto("ECCDecrypt", requestMap);
        byte[] iccPKCert = (byte[]) context.getCryptoRequest();

        context.logData("[ICC ECC Public Key Certificate] Decrypted certificate: " + CommonUtil.bytesToHex(iccPKCert), LogType.DEBUG);
        context.logData("[ICC ECC Public Key Certificate] Certificate length: " + iccPKCert.length, LogType.DEBUG);

        // Validate the length of the ICC certificate.
        if (iccPKCert.length > 27) {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate length check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate length check: Failed (length=" + iccPKCert.length + ")", LogType.ERROR);
            result = false;
        }

        // Check if the ICC Certificate Format is '14'.
        if (iccPKCert[0] == 0x14) {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Format check (14): Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Format check (14): Failed (format=" + String.format("%02X", iccPKCert[0]) + ")", LogType.ERROR);
            result = false;
        }

        // Check if the ICC Certificate Encoding is '00'.
        if (iccPKCert[1] == 0x00) {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Encoding check (00): Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Encoding check (00): Failed (encoding=" + String.format("%02X", iccPKCert[1]) + ")", LogType.ERROR);
            result = false;
        }

        // Check if the ICC Public Key Algorithm Suite Indicator is '10'.
        if (iccPKCert[2] == 0x10) {
            context.logData("[ICC ECC Public Key Certificate] ICC Public Key Algorithm Suite Indicator check (10): Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICC Public Key Algorithm Suite Indicator check (10): Failed (indicator=" + String.format("%02X", iccPKCert[2]) + ")", LogType.ERROR);
            result = false;
        }

        // Validate the Certificate Expiration Date.
        byte[] expiryDate = new byte[4];
        System.arraycopy(iccPKCert, 3, expiryDate, 0, 4);
        context.logData("[ICC ECC Public Key Certificate] Expiry Date: " + CommonUtil.bytesToHex(expiryDate), LogType.DEBUG);

        if (validateCertExpirationDate(expiryDate, currDate)) {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Expiry Date check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Expiry Date check: Failed", LogType.ERROR);
            result = false;
        }

        // Validate the Certificate Expiration Time.
        byte[] expiryTime = new byte[2];
        System.arraycopy(iccPKCert, 7, expiryTime, 0, 2);
        context.logData("[ICC ECC Public Key Certificate] Expiry Time: " + CommonUtil.bytesToHex(expiryTime), LogType.DEBUG);

        if (validCertExpirationTime(expiryTime)) {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Expiration Time check: Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICC Certificate Expiration Time check: Failed", LogType.ERROR);
            result = false;
        }

        // Check if the ICCD Hash Encoding is '01'.
        if (iccPKCert[15] == 0x01) {
            context.logData("[ICC ECC Public Key Certificate] ICCD Hash Encoding check (01): Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICCD Hash Encoding check (01): Failed (encoding=" + String.format("%02X", iccPKCert[15]) + ")", LogType.ERROR);
            result = false;
        }

        // Check if the ICCD Hash Algorithm Indicator is '02'.
        if (iccPKCert[16] == 0x02) {
            context.logData("[ICC ECC Public Key Certificate] ICCD Hash Algorithm Indicator check (02): Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICCD Hash Algorithm Indicator check (02): Failed (indicator=" + String.format("%02X", iccPKCert[16]) + ")", LogType.ERROR);
            result = false;
        }

        // Extract ICCD Hash and ICC Public Key from the certificate.
        byte[] iccdHash = new byte[32];
        System.arraycopy(iccPKCert, 17, iccdHash, 0, 32);
        context.logData("[ICC ECC Public Key Certificate] ICCD Hash: " + CommonUtil.bytesToHex(iccdHash), LogType.DEBUG);

        byte[] iccPK = new byte[32];
        System.arraycopy(iccPKCert, 49, iccPK, 0, 32);
        context.logData("[ICC ECC Public Key Certificate] ICC Public Key: " + CommonUtil.bytesToHex(iccPK), LogType.DEBUG);

        // Verify ICC Public Key Certificate Signature using ECSDSA.
        byte[] iccPKCertSignature = new byte[64];
        System.arraycopy(iccPKCert, 81, iccPKCertSignature, 0, 64);
        context.logData("[ICC ECC Public Key Certificate] Certificate Signature: " + CommonUtil.bytesToHex(iccPKCertSignature), LogType.DEBUG);

        byte[] tempValue = new byte[iccPKCert.length - iccPKCertSignature.length];
        System.arraycopy(iccPKCert, 0, tempValue, 0, tempValue.length);
        context.logData("[ICC ECC Public Key Certificate] Data to verify: " + CommonUtil.bytesToHex(tempValue), LogType.DEBUG);

        context.logData("[ICC ECC Public Key Certificate] Verifying ECC signature", LogType.DEBUG);
        if (ecdsa.validECCSignature(iccPKCertSignature, tempValue)) {
            context.logData("[ICC ECC Public Key Certificate] Signature Verification: Passed", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] Signature Verification: Failed", LogType.ERROR);
            result = false;
        }

        cryptoResponse.setICCCertResult(result);

        if (result) {
            context.logData("[ICC ECC Public Key Certificate] ICC certificate processing: SUCCESSFUL", LogType.SUCCESS);
        } else {
            context.logData("[ICC ECC Public Key Certificate] ICC certificate processing: FAILED", LogType.ERROR);
        }

        context.logData("[ICC ECC Public Key Certificate] Certificate processing completed", LogType.INFO);
        return cryptoResponse;
    }

    /**
     * Validate the Certificate Expiration Date.
     *
     * @param expiryDate The expiration date from the certificate (4 bytes: YYYYMMDD).
     * @param currDate   The current date for comparison (4 bytes: YYYYMMDD).
     * @return True if the expiration date is valid, false otherwise.
     */
    private boolean validateCertExpirationDate(byte[] expiryDate, byte[] currDate) {
        context.logData("[ICC ECC Public Key Certificate] Validating certificate expiration date", LogType.DEBUG);
        context.logData("[ICC ECC Public Key Certificate] Expiry: " + CommonUtil.bytesToHex(expiryDate) + ", Current: " + CommonUtil.bytesToHex(currDate), LogType.DEBUG);

        // Compare year
        if (currDate[0] > expiryDate[0]) {
            context.logData("[ICC ECC Public Key Certificate] Year check failed: Certificate expired", LogType.DEBUG);
            return false;
        } else if (currDate[0] == expiryDate[0]) {
            // Compare month
            if (currDate[1] > expiryDate[1]) {
                context.logData("[ICC ECC Public Key Certificate] Month check failed: Certificate expired", LogType.DEBUG);
                return false;
            } else if (currDate[1] == expiryDate[1]) {
                // Compare day
                boolean valid = currDate[2] <= expiryDate[2];
                if (!valid) {
                    context.logData("[ICC ECC Public Key Certificate] Day check failed: Certificate expired", LogType.DEBUG);
                }
                return valid;
            }
        }

        context.logData("[ICC ECC Public Key Certificate] Expiration date validation: Valid", LogType.DEBUG);
        return true;
    }

    /**
     * Validate the Certificate Expiration Time.
     *
     * @param time The expiration time from the certificate (2 bytes: HHMM).
     * @return True if the expiration time is valid, false otherwise.
     */
    private boolean validCertExpirationTime(byte[] time) {
        context.logData("[ICC ECC Public Key Certificate] Validating certificate expiration time", LogType.DEBUG);

        String hour = CommonUtil.byteToHex(time[0]);
        String minute = CommonUtil.byteToHex(time[1]);
        context.logData("[ICC ECC Public Key Certificate] Certificate time: " + hour + ":" + minute, LogType.DEBUG);

        SimpleDateFormat dateFormat = new SimpleDateFormat("HHmm");
        Date now = new Date();
        String nowString = dateFormat.format(now);
        context.logData("[ICC ECC Public Key Certificate] Current time: " + nowString, LogType.DEBUG);

        try {
            Date certTime = dateFormat.parse(hour + minute);
            boolean valid = certTime.after(dateFormat.parse(nowString));

            if (valid) {
                context.logData("[ICC ECC Public Key Certificate] Expiration time validation: Valid", LogType.DEBUG);
            } else {
                context.logData("[ICC ECC Public Key Certificate] Expiration time validation: Expired", LogType.DEBUG);
            }

            return valid;
        } catch (ParseException e) {
            context.logData("[ICC ECC Public Key Certificate] Time parsing error: " + e.getMessage(), LogType.ERROR);
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify that the RID matches the first 5 bytes of the AID.
     *
     * @param rid    The RID from the certificate.
     * @param dfName The AID to compare against.
     * @return True if the RID matches, false otherwise.
     */
    private boolean verifyRID(byte[] rid, byte[] dfName) {
        context.logData("[ICC ECC Public Key Certificate] Verifying RID against AID", LogType.DEBUG);
        context.logData("[ICC ECC Public Key Certificate] RID: " + CommonUtil.bytesToHex(rid), LogType.DEBUG);
        //context.logData("[ICC ECC Public Key Certificate] AID (first 5 bytes): " + CommonUtil.bytesToHex(dfName).substring(0, 10), LogType.DEBUG);

        byte[] tempValue = new byte[5];
        System.arraycopy(dfName, 0, tempValue, 0, 5);
        boolean result = CommonUtil.byteArrayEquals(tempValue, rid);

        if (result) {
            context.logData("[ICC ECC Public Key Certificate] RID verification: Passed", LogType.DEBUG);
        } else {
            context.logData("[ICC ECC Public Key Certificate] RID verification: Failed", LogType.DEBUG);
        }

        return result;
    }
}