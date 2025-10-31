/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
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
import com.payhuddle.common.Classes.PublicKey;
import com.payhuddle.Logging.LogType;
import org.bouncycastle.math.ec.ECPoint;
import org.bouncycastle.math.ec.custom.sec.SecP256R1Curve;
import org.bouncycastle.util.encoders.Hex;

import java.math.BigInteger;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;


public class ECSDSASignature {

    private C8Kernel context;


    public ECSDSASignature(C8Kernel context) {
        this.context = context;
        context.logData("[ECSDSASignature] Instance created successfully", LogType.INFO);
    }


    /**
     * Validates an ECC (Elliptic Curve Cryptography) signature against a message.
     *
     * @param signature The signature to be validated.
     * @param msg       The original message that was signed.
     * @return True if the signature is valid, false otherwise.
     */
    public boolean validECCSignature(byte[] signature, byte[] msg) {
        context.logData("[ECSDSASignature] Starting ECC signature validation", LogType.INFO);
        context.logData("[ECSDSASignature] Signature: " + CommonUtil.bytesToHex(signature), LogType.DEBUG);
        context.logData("[ECSDSASignature] Message: " + CommonUtil.bytesToHex(msg), LogType.DEBUG);

        //G is EC Point
        ECPoint G = context.getEcc().getG();
        //dk is private Key
        PrivateKey dk = context.getEcc().getDk();
        //Qk is Public Key
        PublicKey QK = context.getEcc().getQk();

        context.logData("[ECSDSASignature] Retrieved ECC parameters from context", LogType.DEBUG);

        //r is random number
        BigInteger r = generateRandomNumber();
        context.logData("[ECSDSASignature] Generated random number r", LogType.DEBUG);

        //Consider s as a byte string S of NFIELD bytes
        BigInteger s = new BigInteger(CommonUtil.bytesToHex(signature), 16);
        context.logData("[ECSDSASignature] Signature as BigInteger s: " + s.toString(16), LogType.DEBUG);

        //S.G
        //Calculate s·G – r·Q = (x2, y2)
        ECPoint sg = G.multiply(s).normalize();
        context.logData("[ECSDSASignature] Calculated s·G", LogType.DEBUG);

        //r.Q
        //Q is signer's public key
        ECPoint Q = G.multiply((BigInteger) dk).normalize();
        context.logData("[ECSDSASignature] Calculated Q (signer's public key)", LogType.DEBUG);

        ECPoint rQ = Q.multiply(r).normalize();
        context.logData("[ECSDSASignature] Calculated r·Q", LogType.DEBUG);

        //Calculate s·G – r·Q = (x2, y2)
        ECPoint sgrq = sg.subtract(rQ).normalize();
        context.logData("[ECSDSASignature] Calculated s·G – r·Q = (x2, y2)", LogType.DEBUG);

        //Consider x2 as a byte string X2 of NFIELD bytes
        String X2 = String.valueOf(sgrq.getAffineXCoord());
        context.logData("[ECSDSASignature] X2: " + X2, LogType.DEBUG);

        //Calculate R' = Hash [X2 || M] of NHASH bytes
        String concatValue = X2.concat(String.valueOf(msg));
        context.logData("[ECSDSASignature] X2||Msg: " + concatValue, LogType.DEBUG);

        Map<String, byte[]> requestMap = new HashMap<>();
        requestMap.put("algorithm", CommonUtil.hexToInt("02"));
        requestMap.put("value", concatValue.getBytes());

        context.logData("[ECSDSASignature] Computing hash of X2||Msg", LogType.DEBUG);
        context.crypto("Hash", requestMap);
        byte[] hashValue = (byte[]) context.getCryptoRequest();
        context.logData("[ECSDSASignature] Hash computed: " + CommonUtil.bytesToHex(hashValue), LogType.DEBUG);

        //R is signature value
        byte[] R = new byte[32];
        System.arraycopy(signature, 0, R, 0, 32);
        context.logData("[ECSDSASignature] Extracted R from signature: " + CommonUtil.bytesToHex(R), LogType.DEBUG);

        // Verify if the computed hash matches the extracted R value from the signature.
        boolean result = verifyHash(hashValue, R, "02");

        if (result) {
            context.logData("[ECSDSASignature] ECC signature validation: PASSED", LogType.SUCCESS);
        } else {
            context.logData("[ECSDSASignature] ECC signature validation: FAILED", LogType.ERROR);
        }

        return result;
    }

    /**
     * Compares a hash of the specified plain text value to a given hashValue
     *
     * @param plainText      Plaintext value to be hashed. The function does not check whether this parameter is null.
     * @param inputHashValue HexString hash value produced by ComputeHash function.
     * @param algIndicator   Name of the hash algorithm Indicator. Allowed values are:"01-SHA1","02-SHA256" and "03-SHA512".
     * @return If computed hash matches the specified hash the function the return value is true; otherwise, the function returns false.
     */
    public boolean verifyHash(byte[] plainText, byte[] inputHashValue, String algIndicator) {
        context.logData("[ECSDSASignature] Starting hash verification", LogType.INFO);
        context.logData("[ECSDSASignature] Algorithm indicator: " + algIndicator, LogType.DEBUG);

        if (algIndicator == null || inputHashValue == null || plainText == null) {
            context.logData("[ECSDSASignature] Hash verification failed: Null parameters detected", LogType.ERROR);
            throw new NullPointerException("Input parameters cannot be null");
        }

        Map<String, byte[]> requestMap = new HashMap<>();
        requestMap.put("algorithm", CommonUtil.hexToInt(algIndicator));
        requestMap.put("value", plainText);

        context.logData("[ECSDSASignature] Computing hash for verification", LogType.DEBUG);
        context.crypto("Hash", requestMap);
        byte[] hashValue = (byte[]) context.getCryptoRequest();

        context.logData("[ECSDSASignature] Input Hash Value: " + CommonUtil.bytesToHex(inputHashValue), LogType.DEBUG);
        context.logData("[ECSDSASignature] Computed Hash Value: " + CommonUtil.bytesToHex(hashValue), LogType.DEBUG);

        //Compare the hashValue to input hashValue
        boolean result = hashValue.equals(inputHashValue);

        if (result) {
            context.logData("[ECSDSASignature] Hash verification: PASSED", LogType.SUCCESS);
        } else {
            context.logData("[ECSDSASignature] Hash verification: FAILED", LogType.ERROR);
        }

        return result;
    }

    public BigInteger generateRandomNumber() {
        context.logData("[ECSDSASignature] Generating random number", LogType.DEBUG);

        SecP256R1Curve curve = new SecP256R1Curve();
        SecureRandom random = new SecureRandom();
        BigInteger n = curve.getOrder();
        BigInteger r;

        do {
            // Generate a random big integer r
            r = new BigInteger(n.bitLength(), random);
        } while (r.compareTo(BigInteger.ONE) <= 0 || r.compareTo(n) >= 0);

        context.logData("[ECSDSASignature] Random number r: " + Hex.toHexString(r.toByteArray()), LogType.DEBUG);
        return r;
    }
}