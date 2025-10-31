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
import com.payhuddle.Logging.LogType;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.PublicKey;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ICCRSAPublicKeyCertificate {
    // Issuer's public key used to verify the ICC certificate
    private PublicKey issuerPublicKey;
    // Context containing cloud-related data and response mechanisms

    // CryptoResponse to store the result of the certificate processing
    private CryptoResponse cryptoResponse;
    private C8Kernel context;

    // Constructor to initialize the certificate with the given context
    public ICCRSAPublicKeyCertificate(C8Kernel context) {
        this.context = context;
        this.cryptoResponse = context.getCryptoResponse();
    }

    /**
     * Processes the ICC RSA certificate by verifying the ICC's public key and its signature.
     *
     * @param issuerPublicKey The public key of the issuer.
     * @param list            Variable-length byte array containing certificate, expiration data, etc.
     * @return CryptoResponse containing the result of the validation.
     */
    public CryptoResponse processICCRSACertificate(PublicKey issuerPublicKey, List<byte[]> list) {
        context.logData("[ICC RSA Public Key Certificate] Processing ICC RSA Certificate", LogType.INFO);

        boolean result = false;

        byte[] siccPKCert = list.get(0);
        byte[] siccExp = list.get(1);
        byte[] staticData = list.get(2);
        byte[] pan = list.get(3);
        byte[] aip = list.get(4);
        //byte[] aip = new byte[]{0x01, 0x00};
        byte[] dfName = list.get(5);
        byte[] eSDATagListRelatedData = list.size() > 6 ? list.get(6) : new byte[0];
        byte[] siccRem = list.size() > 7 ? list.get(7) : new byte[0];
        // Extract the first 5 bytes of dfName as the RID (Registered Application Provider Identifier)
        byte[] rid = new byte[5];
        System.arraycopy(dfName, 0, rid, 0, 5);
        // Check if issuer's public key is available
        if (issuerPublicKey == null) {
            context.logData("[ICC RSA Public Key Certificate] Issuer Public Key is not present", LogType.ERROR);
            result = false;
        }
        // Get the length of the Issuer Public Key Modulus
        int issPKModSize = issuerPublicKey.getKeyModulus().length;
        byte[] iccPKCert;
        int iccPKCertSize;
        // Verify if the length of the ICC Certificate Signature matches the Issuer Public Key modulus
        if (issPKModSize == siccPKCert.length) {
            context.logData("[ICC RSA Public Key Certificate] Decrypting ICC Certificate", LogType.INFO);
            // Decrypt the ICC Certificate Signature to obtain the plaintext
            Map<String, byte[]> requestMap = new HashMap<>();
            requestMap.put("Modulus", issuerPublicKey.getKeyModulus());
            requestMap.put("Exponent", issuerPublicKey.getKeyExponent());
            requestMap.put("Data", siccPKCert);
            context.crypto("RSADecrypt", requestMap);
            iccPKCert = (byte[]) context.getCryptoRequest();
            context.logData("[ICC RSA Public Key Certificate] ICC PK Cert : " + CommonUtil.bytesToHex(iccPKCert), LogType.DEBUG);
            iccPKCertSize = iccPKCert.length;

            context.logData("[ICC RSA Public Key Certificate] Validating ICC Certificate Fields", LogType.INFO);
            // Validation checks on the decrypted ICC Certificate
            // Check if the ICC Certificate Format is '04'
            if (iccPKCert[1] == 0x04) {
                context.logData("[ICC RSA Public Key Certificate] ICC Certificate Format is '04': Passed", LogType.SUCCESS);
            } else {
                context.logData("[ICC RSA Public Key Certificate] ICC Certificate Format is '04': Failed", LogType.ERROR);
                result = false;
            }
            // Validate if the Application PAN from the ICC Certificate matches the PAN from the card
            if (recoverPAN(iccPKCert, pan)) {
                context.logData("[ICC RSA Public Key Certificate] PAN check: Passed", LogType.SUCCESS);
            } else {
                context.logData("[ICC RSA Public Key Certificate] PAN check: Failed", LogType.ERROR);
                result = false;
            }
            // Validate that the ICC Certificate Expiration Date is not earlier than the current date
            byte[] expiryDate = new byte[2];
            System.arraycopy(iccPKCert, 12, expiryDate, 0, 2);

            if (validExpiryDate(expiryDate)) {
                context.logData("[ICC RSA Public Key Certificate] ICC Certificate Expiration Date check: Passed", LogType.SUCCESS);
            } else {
                context.logData("[ICC RSA Public Key Certificate] ICC Certificate Expiration Date check: Failed", LogType.ERROR);

            }
            // Check if the ICC Hash Algorithm Indicator is '01'
            if (iccPKCert[17] == 0x01) {
                context.logData("[ICC RSA Public Key Certificate] ICC Hash Algorithm Indicator is '01': Passed", LogType.SUCCESS);
            } else {
                context.logData("[ICC RSA Public Key Certificate] ICC Hash Algorithm Indicator is '01': Failed", LogType.ERROR);

            }
            // Check if the ICC Public Key Algorithm Indicator is '01'
            if (iccPKCert[18] == 0x01) {
                context.logData("[ICC RSA Public Key Certificate] ICC Public Key Algorithm Indicator is '01': Passed", LogType.SUCCESS);
            } else {
                context.logData("[ICC RSA Public Key Certificate] ICC Public Key Algorithm Indicator is '01': Failed", LogType.ERROR);

            }
            int iccPKCertificate_19 = Math.abs(iccPKCert[19]);
            int iccPKSize = iccPKCertificate_19;
            byte[] iccPKModulus = new byte[iccPKSize];

            context.logData("[ICC RSA Public Key Certificate] Extracting ICC Public Key Modulus", LogType.INFO);
            // Extract the length of the ICC Public Key modulus
            if (iccPKCertificate_19 <= iccPKCertSize - 42) {
                System.arraycopy(iccPKCert, 21, iccPKModulus, 0, iccPKCertificate_19);
                System.out.println("Length of ICC public key modulus is less than the Issuer public key Modulus length - 42\n");
            } else {
                System.arraycopy(iccPKCert, 21, iccPKModulus, 0, iccPKCertSize - 42);
                //*IccPKSize += IccPKCertSize - 42;
                System.arraycopy(siccRem, 0, iccPKModulus, (iccPKCertSize - 42), siccRem.length);
                System.out.println("Length of ICC public key modulus is greater than the Issuer public key Modulus length - 42\n");
            }

            // staticData= CommonUtil.hexToByteArray("8C2C9F02069F03069F1A0295055F2A029A039C019F37049F35019F34039F21069B02DF1502DF2208DF2308DF453B8D079A039F35015A095A096074841230000000205F34010157136074841230000020D49126204560000000000F8E0C0000000000000000000200009F0E0500000000009F0F0500000000009F0D0500000000009F080200025F25031401015F24034912319F420203565F28020356DF3B02003C");

            // Combine remaining data, expiration date, and static data for signature validation
            byte[] m2 = new byte[siccRem.length + siccExp.length + staticData.length + eSDATagListRelatedData.length + aip.length];

            System.arraycopy(siccRem, 0, m2, 0, siccRem.length);
            System.arraycopy(siccExp, 0, m2, siccRem.length, siccExp.length);
            System.arraycopy(staticData, 0, m2, siccRem.length + siccExp.length, staticData.length);
            System.arraycopy(eSDATagListRelatedData, 0, m2, siccRem.length + siccExp.length + staticData.length, eSDATagListRelatedData.length);
            System.arraycopy(aip, 0, m2, siccRem.length + siccExp.length + staticData.length + eSDATagListRelatedData.length, aip.length);

            context.logData("[ICC RSA Public Key Certificate] Validating RSA Signature", LogType.INFO);
            result = validRSASignature(iccPKCert, m2, issuerPublicKey);

            issuerPublicKey.setKeyModulus(iccPKModulus);
            issuerPublicKey.setKeySize(iccPKModulus.length);
            cryptoResponse.setIccCertificate(issuerPublicKey);


        }

        // Set the result in the cloud response and return it
        cryptoResponse.setICCCertResult(result);
        context.logData("[ICC RSA Public Key Certificate] ICC RSA Certificate Processing Completed with result: " + result, LogType.INFO);

        return cryptoResponse;
    }

    /**
     * Validates the RSA signature of the ICC certificate.
     *
     * @param signature Signature to be verified.
     * @param msg2      Additional message data for verification.
     * @param caKeys    Issuer's public key for verification.
     * @return True if the signature is valid, false otherwise.
     */
    public boolean validRSASignature(byte[] signature, byte[] msg2, PublicKey caKeys) {


        Map<String, byte[]> requestMap = new HashMap<>();

        byte[] msg1 = new byte[signature.length - 22];
        System.arraycopy(signature, 1, msg1, 0, msg1.length);
        context.logData("[ICC RSA Public Key Certificate] MSg1 : " + CommonUtil.bytesToHex(msg1), LogType.DEBUG);
        byte[] H = new byte[20];
        System.arraycopy(signature, msg1.length + 1, H, 0, 20);
        context.logData("[ICC RSA Public Key Certificate] H : " + CommonUtil.bytesToHex(H), LogType.DEBUG);

        // Concatenate M1 and M2 (if M2 is present)
        byte[] msg = new byte[msg1.length + (msg2 != null ? msg2.length : 0)];
        System.arraycopy(msg1, 0, msg, 0, msg1.length);
        if (msg2 != null) System.arraycopy(msg2, 0, msg, msg1.length, msg2.length);
        // Compute the hash of the concatenated message
        requestMap = new HashMap<>();
        requestMap.put("algorithm", CommonUtil.hexToInt("01"));
        requestMap.put("value", msg);
        context.crypto("Hash", requestMap);
        byte[] hashValue = (byte[]) context.getCryptoRequest();
        context.logData("[ICC RSA Public Key Certificate] Msg1 HASH : " + CommonUtil.bytesToHex(hashValue), LogType.DEBUG);
        // Verify the hash against the extracted H value
        return Arrays.equals(hashValue, H);
    }

    // Method to recover and validate the PAN from the ICC certificate
    private boolean recoverPAN(byte[] iccPKCert, byte[] pan) {
        if (pan == null || pan.length == 0) {
            return false;
        }
        // Loop through the first 10 bytes and compare the PAN values with the ICC certificate
        for (int i = 0; i < 10; i++) {

            if (i < pan.length) {

                // Compare PAN value from the certificate with the input PAN
                if (pan[i] != iccPKCert[i + 2]) {

                    return false;
                }

            } else if (iccPKCert[i + 2] != (byte) 0xFF) {
                // If PAN is shorter, ensure remaining bytes in certificate are 0xFF
                return false;
            }
        }
        // If all checks pass, the PAN is validated successfully

        return true;
    }

    /**
     * Validates whether the expiration date from the ICC certificate is valid (i.e., not expired).
     *
     * @param expiryDate The expiration date from the ICC certificate (2 bytes, representing MMYY).
     * @return True if the expiration date is equal to or later than the current date, false otherwise.
     */
    private boolean validExpiryDate(byte[] expiryDate) {
        int month = Integer.parseInt(CommonUtil.byteToHex(expiryDate[0]));

        int twoDigitYear = Integer.parseInt(CommonUtil.byteToHex(expiryDate[1]));
        // Convert two-digit year to a four-digit year (assuming 2000-based year range)
        int fullYear = (twoDigitYear >= 0 && twoDigitYear <= 99) ? (2000 + twoDigitYear) : twoDigitYear;
        context.logData("[ICC RSA Public Key Certificate] Full year : " + fullYear, LogType.DEBUG);
        // Create a YearMonth object from the ICC expiration date
        YearMonth iccExpirationYearMonth = YearMonth.of(fullYear, month);
        // Get the current date and the last day of the ICC expiration month
        LocalDate currentDate = LocalDate.now();
        LocalDate lastDayOfMonth = iccExpirationYearMonth.atEndOfMonth();
        // Check if the ICC certificate expires on or after the current date
        return !lastDayOfMonth.isBefore(currentDate);
    }
}