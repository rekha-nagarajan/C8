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

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class IssuerRSAPublicKeyCertificate {
    private PublicKey caPubKey; // The public key of the Certification Authority (CA)
    private CryptoResponse cryptoResponse; // RequestFactory response object to store results

    private C8Kernel context;

    // Constructor to initialize context
    public IssuerRSAPublicKeyCertificate(C8Kernel context) {
        this.context = context;
        this.cryptoResponse = context.getCryptoResponse();
    }

    /**
     * Processes and validates the Issuer RSA Certificate.
     *
     * @param caKeys - CA public key.
     * @param list   - Byte arrays containing issuer certificate, PAN, DF Name, etc.
     * @return CryptoResponse with validation results.
     */
    public CryptoResponse processIssuerRSACertificate(PublicKey caKeys, List<byte[]> list) {
        context.logData("[Issuer RSA Public Key Certificate] Processing Issuer RSA Certificate", LogType.INFO);

        boolean result = true;

        byte[] sissPKCert, sissExp, sissRem = new byte[0], pan, caPKIndex, dfName, asi;
        // Extract values based on the size of input
        if (list.size() == 6) {
            sissPKCert = list.get(0);
            sissExp = list.get(1);
            pan = list.get(2);
            caPKIndex = list.get(3);
            dfName = list.get(4);
            asi = list.get(5);
        } else {
            sissPKCert = list.get(0);
            sissExp = list.get(1);

            pan = list.get(2);
            caPKIndex = list.get(3);
            dfName = list.get(4);
            asi = list.get(5);
            sissRem = list.get(6);
        }
        // Extract the RID (first 5 bytes of DF Name)
        byte[] rid = new byte[5];
        System.arraycopy(dfName, 0, rid, 0, 5);
        // Set the CA public key
        caPubKey = caKeys;
        if (caPubKey == null) {
            context.logData("[Issuer RSA Public Key Certificate] CAKey is not present", LogType.ERROR);
            result = false;
        }
        int caPKModSize = caPubKey.getKeyModulus().length;
        context.logData("[Issuer RSA Public Key Certificate] CA PK Index : " + CommonUtil.bytesToHex(caPKIndex), LogType.DEBUG);
        context.logData("[Issuer RSA Public Key Certificate] CA PK Modulus : " + CommonUtil.bytesToHex(caPubKey.getKeyModulus()), LogType.DEBUG);
        byte[] issPKCert;
        // Check if Issuer Certificate Signature length matches CA Public Key modulus length
        if (caPKModSize == sissPKCert.length) {
            context.logData("[Issuer RSA Public Key Certificate] Decrypting Issuer Certificate", LogType.INFO);
            // Decrypt the Issuer certificate using the CA public key
            Map<String, byte[]> requestMap = new HashMap<>();
            requestMap.put("Modulus", caPubKey.getKeyModulus());
            requestMap.put("Exponent", caPubKey.getKeyExponent());
            requestMap.put("Data", sissPKCert);
            context.crypto("RSADecrypt", requestMap);
            issPKCert = (byte[]) context.getCryptoRequest();

            context.logData("[Issuer RSA Public Key Certificate] Validating Certificate", LogType.INFO);
            // Perform multiple validation checks on the decrypted certificate
            result = validateCertificate(issPKCert, pan);
            // If all validations pass, extract the Issuer Public Key Modulus and Exponent
            if (result) {
                context.logData("[Issuer RSA Public Key Certificate] Extracting Issuer Public Key Modulus", LogType.INFO);
                byte[] issuerPKModulus = extractIssuerPublicKeyModulus(issPKCert, caPKModSize);
                if (sissRem != null) {
                    System.arraycopy(sissRem, 0, issuerPKModulus, issuerPKModulus.length - sissRem.length, sissRem.length);
                }
                // Extract the Issuer Certificate Signature for RSA signature validation
                byte[] m2 = new byte[sissRem.length + sissExp.length];
                if (sissRem != null) {
                    System.arraycopy(sissRem, 0, m2, 0, sissRem.length);
                }
                if (sissExp != null) {
                    System.arraycopy(sissExp, 0, m2, sissRem.length, sissExp.length);
                }

//                byte[] signature = new byte[248];
//                System.arraycopy(issPKCert, 15 + issuerPKModulus.length, signature, 0, signature.length);
//

                context.logData("[Issuer RSA Public Key Certificate] Verifying RSA Signature", LogType.INFO);
                // Verify RSA Signature using the CA public key
                result = validRSASignature(issPKCert, m2, caPubKey);

                caPubKey.setKeyModulus(issuerPKModulus);
                cryptoResponse.setIssuerCertificate(caPubKey);
                cryptoResponse.setISSCertResult(result);

            }
        } else {
            result = false;
            cryptoResponse.setISSCertResult(result);
        }

        context.logData("[Issuer RSA Public Key Certificate] Issuer RSA Certificate Processing Completed with result: " + result, LogType.INFO);
        return cryptoResponse;
    }

    /**
     * Verifies the RSA signature of the issuer certificate.
     *
     * @param signature - Signature to verify.
     * @param msg2      - Concatenated data to compare against signature.
     * @param caKeys    - CA public key used for verification.
     * @return boolean result of signature verification.
     */
    public boolean validRSASignature(byte[] signature, byte[] msg2, PublicKey caKeys) {


        Map<String, byte[]> requestMap = new HashMap<>();

        byte[] msg1 = new byte[signature.length - 22];
        System.arraycopy(signature, 1, msg1, 0, msg1.length);
        context.logData("[Issuer RSA Public Key Certificate] MSg1 : " + CommonUtil.bytesToHex(msg1), LogType.DEBUG);
        byte[] H = new byte[20];
        System.arraycopy(signature, msg1.length + 1, H, 0, 20);
        context.logData("[Issuer RSA Public Key Certificate] H : " + CommonUtil.bytesToHex(H), LogType.DEBUG);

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
        context.logData("[Issuer RSA Public Key Certificate] Msg1 HASH : " + CommonUtil.bytesToHex(hashValue), LogType.DEBUG);
        // Verify the hash against the extracted H value
        return Arrays.equals(hashValue, H);
    }

    /**
     * Validates the Issuer Certificate format, identifier, and algorithm indicators.
     *
     * @param issPKCert - Issuer certificate in byte array form.
     * @param pan       - PAN (Primary Account Number) to validate against.
     * @return boolean result of validation.
     */
    private boolean validateCertificate(byte[] issPKCert, byte[] pan) {
        // Check if the certificate format is '02'
        if (issPKCert[1] != 0x02) {
            context.logData("[Issuer RSA Public Key Certificate] Issuer certificate format check failed.", LogType.ERROR);
            return false;
        }else{
            context.logData("[Issuer RSA Public Key Certificate] Issuer certificate format check passed.", LogType.SUCCESS);
        }
        // Validate the issuer identifier using the PAN
        if (!validateIssuerIdentifier(issPKCert, pan)) {
            context.logData("[Issuer RSA Public Key Certificate] Issuer identifier check failed.", LogType.ERROR);
            return false;
        }else{
            context.logData("[Issuer RSA Public Key Certificate] Issuer identifier check passed.", LogType.SUCCESS);
        }
        // Check if the Issuer Hash Algorithm Indicator is '01'
        if (issPKCert[11] != 0x01) {
            context.logData("[Issuer RSA Public Key Certificate] Issuer hash algorithm indicator check failed.", LogType.ERROR);
            return false;
        }else{
            context.logData("[Issuer RSA Public Key Certificate] Issuer hash algorithm indicator check Passed.", LogType.SUCCESS);
        }
        // Check if the Issuer Public Key Algorithm Indicator is '01'
        if (issPKCert[12] != 0x01) {
            context.logData("[Issuer RSA Public Key Certificate] Issuer public key algorithm indicator check failed.", LogType.ERROR);
            return false;
        }else{
            context.logData("[Issuer RSA Public Key Certificate] Issuer public key algorithm indicator check passed.", LogType.SUCCESS);
        }
        return true;
    }

    /**
     * Extracts the issuer's public key modulus from the certificate.
     *
     * @param issPKCert   - Issuer certificate.
     * @param caPKModSize - Size of CA public key modulus.
     * @return byte[] containing the issuer's public key modulus.
     */
    private byte[] extractIssuerPublicKeyModulus(byte[] issPKCert, int caPKModSize) {
        int issPKModSize = issPKCert[13] & 0xFF;
        byte[] issuerPKModulus = new byte[issPKModSize];


        //If length of Issuer public key modulus less than the issuer public key certificate
        if (issPKCert[13] <= caPKModSize - 36) {
            System.arraycopy(issPKCert, 15, issuerPKModulus, 0, issPKModSize);

        } else {
            System.arraycopy(issPKCert, 15, issuerPKModulus, 0, issPKModSize);
        }
        context.logData("[Issuer RSA Public Key Certificate] Issuer PK Modulus : " + CommonUtil.bytesToHex(issuerPKModulus), LogType.DEBUG);
        return issuerPKModulus;
    }

    /**
     * Validates the Issuer Identifier against the PAN (Primary Account Number).
     *
     * @param issPKCert - Issuer certificate in byte array form.
     * @param pan       - PAN (Primary Account Number) in byte array form.
     * @return boolean result of validation.
     */
    private boolean validateIssuerIdentifier(byte[] issPKCert, byte[] pan) {
        boolean panFlag = false;
        if (pan == null || pan.length == 0) {
            return false;
        }
        // Check first byte of PAN against the certificate's identifier
        if (pan[0] != issPKCert[2]) {
            panFlag = true;
        }
        for (int i = 0; i < 4; i++) {
            byte a = (byte) (issPKCert[i + 2] >> 4);
            byte b = (byte) (issPKCert[i + 2] << 4);
            if (a == (byte) 0x0F) {
                break;
            } else if (b == 0xF0) {
                byte data = (byte) Math.abs(issPKCert[i + 2]);
                byte panData = (byte) (pan[i] | (byte) 0x0F);
                if (panData != data) {
                    panFlag = true;
                    break;
                }
                break;
            } else {

                if (pan[i] != issPKCert[i + 2]) {
                    panFlag = true;
                    break;
                }
            }
        }

        return panFlag;
    }
}