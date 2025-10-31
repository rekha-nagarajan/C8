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
import com.payhuddle.common.Classes.ProcessCData;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles GPO (Get Processing Options) privacy for secure communication.
 * Reference: C-8 Kernel_8 book (V1.1) Section 7.2.3 & EMV Book E (V1.0)
 */

public class GPOPrivacy {
    private final CryptoResponse cryptoResponse;
    private ProcessCData processCData;
    private C8Kernel context;

    public GPOPrivacy(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();
        this.cryptoResponse = context.getCryptoResponse();
        context.logData("[GPOPrivacy] Instance created successfully", LogType.INFO);
    }

    /**
     * Executes the GPO privacy process, which includes generating ECC key pairs,
     * deriving session keys, and storing them for secure communication.
     *
     * @param cardKeyData The card's public key data used in the key agreement process.
     */
    public CryptoResponse execute(byte[] cardKeyData) {
        context.logData("[GPOPrivacy] Starting GPO privacy process", LogType.INFO);
        context.logData("[GPOPrivacy] Card Key Data: " + CommonUtil.bytesToHex(cardKeyData), LogType.DEBUG);

        // Derive session keys and store them in the process context
        try {
            Map<String, byte[]> requestMap = new HashMap<>();
            requestMap.put("cardKeyData", cardKeyData);

            context.logData("[GPOPrivacy] Performing BDH Key Derivation", LogType.DEBUG);
            context.crypto("BDHKeyDerivation", requestMap);
            byte[] sessionkey = (byte[]) context.getCryptoRequest();

            context.logData("[GPOPrivacy] Session key derived successfully", LogType.SUCCESS);
            context.logData("[GPOPrivacy] Session key: " + CommonUtil.bytesToHex(sessionkey), LogType.DEBUG);

            byte[] skc = new byte[16];
            byte[] ski = new byte[16];

            System.arraycopy(sessionkey, 0, skc, 0, 16);
            System.arraycopy(sessionkey, 16, ski, 0, 16);

            context.logData("[GPOPrivacy] SKC (Session Key for Confidentiality): " + CommonUtil.bytesToHex(skc), LogType.DEBUG);
            context.logData("[GPOPrivacy] SKI (Session Key for Integrity): " + CommonUtil.bytesToHex(ski), LogType.DEBUG);

            //To set session key for confidentiality SKC in Process C Data
            processCData.setsKC(skc);
            //To set session key for Integrity SKI in Process C Data
            processCData.setsKI(ski);
            //To set session key for keysRecovered
            processCData.setSessionKeysRecovered(true);

            context.logData("[GPOPrivacy] Session keys set in ProcessCData", LogType.SUCCESS);

            // Decrypt R
            context.logData("[GPOPrivacy] Decrypting R value", LogType.DEBUG);
            decryptR();

            context.logData("[GPOPrivacy] Session Key Recovered: " + processCData.isSessionKeysRecovered(), LogType.DEBUG);

            // Increment CMC
            byte[] currentCMC = processCData.getCmc();
            byte[] newCMC = CommonUtil.incrementCMC(currentCMC);
            processCData.setCmc(newCMC);
            context.logData("[GPOPrivacy] CMC incremented from " + CommonUtil.bytesToHex(currentCMC) + " to " + CommonUtil.bytesToHex(newCMC), LogType.DEBUG);

            cryptoResponse.setGpoPrivacyResult(true);
            context.logData("[GPOPrivacy] GPO privacy process: SUCCESSFUL", LogType.SUCCESS);

        } catch (Exception e) {
            context.logData("[GPOPrivacy] GPO privacy process: FAILED - " + e.getMessage(), LogType.ERROR);
            e.printStackTrace();
            cryptoResponse.setGpoPrivacyResult(false);
            throw new RuntimeException(e);
        }

        context.logData("[GPOPrivacy] GPO privacy process completed", LogType.INFO);
        return cryptoResponse;
    }

    private void decryptR() {
        context.logData("[GPOPrivacy] Starting R decryption", LogType.DEBUG);

        Map<String, byte[]> requestMap = new HashMap<>();
        requestMap.put("SKC", processCData.getsKC());
        requestMap.put("CMC", processCData.getCmc());
        requestMap.put("msg", processCData.getEncryptR());

        context.logData("[GPOPrivacy] Encrypted R: " + CommonUtil.bytesToHex(processCData.getEncryptR()), LogType.DEBUG);
        context.logData("[GPOPrivacy] Using SKC: " + CommonUtil.bytesToHex(processCData.getsKC()), LogType.DEBUG);
        context.logData("[GPOPrivacy] Using CMC: " + CommonUtil.bytesToHex(processCData.getCmc()), LogType.DEBUG);

        context.crypto("AESCTRDecrypt", requestMap);
        byte[] decryptR = (byte[]) context.getCryptoRequest();

        context.logData("[GPOPrivacy] Decrypted R: " + CommonUtil.bytesToHex(decryptR), LogType.DEBUG);
        processCData.setDecryptR(decryptR);
        context.logData("[GPOPrivacy] R decryption completed successfully", LogType.SUCCESS);
    }
}