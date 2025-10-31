/*
 *
 *  * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 30, 2025
 *  Changes: Added comprehensive logging throughout the class
 *           Integrated with WebSocket streaming infrastructure
 */

package com.payhuddle.C8Kernel.CrytpographicProcess;

import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ECCUtil;
import com.payhuddle.common.Classes.*;
import com.payhuddle.Logging.LogType;

import org.bouncycastle.math.ec.ECPoint;
import org.bouncycastle.math.ec.custom.sec.SecP256R1Curve;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * The Reader decrypts the blinding factor r' as follows:
 * Decrypt E(R) as R' using AES-CTR with counter CMC and SKC'
 * Consider R' as an integer r' mod n where 0 < r' < n
 * The Reader regenerates the Card blinded public key PC' with the Card public key QC and the blinding factor r' as described in section 8.8.6, where QC is recovered from the Card public key certificate or Static Data to be Authenticated
 */

public class BlindingFactor {
    private final SecP256R1Curve curve = new SecP256R1Curve();
    private final SecureRandom random = new SecureRandom();
    private C8Kernel context;
    private ProcessCData processCData;
    private CryptoResponse cryptoResponse;

    /**
     * Constructs a BlindingFactor instance with the provided CloudContext.
     *
     * @param context The CloudContext object containing necessary data and utilities.
     */
    public BlindingFactor(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();
        this.cryptoResponse = context.getCryptoResponse();
        context.logData("[BlindingFactor] Instance created successfully", LogType.INFO);
    }

    /**
     * Executes the blinding factor generation and validation process.
     *
     * @param blindedPK The blinded public key (not used in this method).
     * @param iccECCPK  The ICC ECC public key (not used in this method).
     * @return The updated CryptoResponse object with the result of the blinding factor generation.
     */
    public CryptoResponse execute(byte[] blindedPK, byte[] iccECCPK) {
        context.logData("[BlindingFactor] Starting blinding factor execution", LogType.INFO);
        context.logData("[BlindingFactor] Blinded PK: " + CommonUtil.bytesToHex(blindedPK), LogType.DEBUG);
        context.logData("[BlindingFactor] ICC ECC PK: " + CommonUtil.bytesToHex(iccECCPK), LogType.DEBUG);

        // Check if the ICC ECC Public Key has been recovered.
        if (processCData.isiCCECCPKRecovered()) {
            context.logData("[BlindingFactor] ICC ECC Public Key has been recovered", LogType.SUCCESS);

            // Retrieve the counter mode constant and session key (currently not used).
            byte[] cmc = processCData.getCmc();
            byte[] skc = processCData.getsKC();
            byte[] encryptR = processCData.getEncryptR();
            byte[] decryptR = processCData.getDecryptR();

            context.logData("[BlindingFactor] CMC: " + CommonUtil.bytesToHex(cmc), LogType.DEBUG);
            context.logData("[BlindingFactor] SKC: " + CommonUtil.bytesToHex(skc), LogType.DEBUG);
            context.logData("[BlindingFactor] Encrypted R: " + CommonUtil.bytesToHex(encryptR), LogType.DEBUG);

            BigInteger r = new BigInteger(1, decryptR);
            context.logData("[BlindingFactor] Decrypt R: " + CommonUtil.bytesToHex(decryptR), LogType.DEBUG);
            context.logData("[BlindingFactor] BigInteger r: " + r.toString(16), LogType.DEBUG);

            ECPoint QCPoint = ECCUtil.byteArrayToECPoint(iccECCPK);
            context.logData("[BlindingFactor] QC Point extracted from ICC ECC PK", LogType.DEBUG);

            ECPoint PC = QCPoint.multiply(r).normalize();
            context.logData("[BlindingFactor] PC calculated: " + CommonUtil.bytesToHex(PC.getXCoord().getEncoded()), LogType.DEBUG);

            boolean result = Arrays.equals(PC.getXCoord().getEncoded(), blindedPK);

            if(result) {
                context.logData("[BlindingFactor] Blinding factor validation: PASSED", LogType.SUCCESS);
                cryptoResponse.setBlindingFactorResult(true);
            } else {
                context.logData("[BlindingFactor] Blinding factor validation: FAILED", LogType.ERROR);
                context.logData("[BlindingFactor] Expected: " + CommonUtil.bytesToHex(blindedPK), LogType.DEBUG);
                context.logData("[BlindingFactor] Calculated: " + CommonUtil.bytesToHex(PC.getXCoord().getEncoded()), LogType.DEBUG);
                cryptoResponse.setBlindingFactorResult(false);
            }
        } else {
            // Set the result indicating that the ICC ECC Public Key has not been recovered.
            context.logData("[BlindingFactor] ICC ECC Public Key has NOT been recovered", LogType.ERROR);
            cryptoResponse.setBlindingFactorResult(false);
        }

        context.logData("[BlindingFactor] Execution completed", LogType.INFO);
        return cryptoResponse;
    }
}