/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 * Author : Rekha Nagarajan
 *
 * ENHANCED VERSION - Logging System Integration
 * Last Modified: October 28, 2025
 * Changes: Updated all logData calls to include LogType parameter
 *          Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.CrytpographicProcess;

import com.payhuddle.C8Kernel.Classes.CloudSCASI;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Classes.ProcessCData;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.Logging.LogType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SecureChannel manages cryptographic operations and ensures secure communication setup.
 */

public class SecureChannel {
    private final C8Kernel context;        // Kernel session context
    private final CryptoResponse cryptoResponse; // Stores cryptographic results
    private final ProcessCData processCData;    // Process C-related data

    /**
     * Constructor for SecureChannel.
     * Initializes required objects using C8Kernel.
     *
     * @param context The C8Kernel containing necessary session data.
     */
    public SecureChannel(C8Kernel context) {
        this.context = context;
        this.processCData = context.getProcessCData();
        this.cryptoResponse = context.getCryptoResponse();
    }

    /**
     * Executes the secure channel setup process.
     *
     * @param cardQualifier Byte array representing card qualifier data.
     * @param KC            EMVBitsUtil instance for bit-wise checks.
     * @return CryptoResponse containing execution results.
     */
    public CryptoResponse execute(byte[] cardQualifier, EMVBitsUtil KC) {
        context.logData("[Secure Channel] Initializing Secure Channel", LogType.INFO);

        if (cardQualifier == null || cardQualifier.length < 4) {
            context.logData("[Secure Channel] Invalid cardQualifier: must be at least 4 bytes.", LogType.ERROR);
            throw new IllegalArgumentException("cardQualifier must be at least 4 bytes long.");
        }
        context.logData("[Secure Channel] Card Qualifier = " + CommonUtil.bytesToHex(cardQualifier), LogType.DEBUG);

        context.logData("[Secure Channel] Extracting and Matching SC ASI", LogType.INFO);
        // Extract and process SC ASI list from the card
        List<Byte> cardSCASIList = extractSCASIList(cardQualifier);
        List<Byte> cloudSCASIList = CloudSCASI.cloudSCASIList(); // Fetch cloud SC ASI list
        // Match SC ASI values between card and cloud
        Byte matchedSCASI = findMatchingSCASI(cardSCASIList, cloudSCASIList);
        if (matchedSCASI == null) {
            context.logData("[Secure Channel] Secure Channel initialization failed: No matching SC ASI found.", LogType.ERROR);
            cryptoResponse.setInitProcessResult(false);
            return cryptoResponse;
        }
        processCData.setsCASI(new byte[]{matchedSCASI});
        context.logData("[Secure Channel] SC ASI matched: " + CommonUtil.byteToHex(matchedSCASI), LogType.SUCCESS);

        context.logData("[Secure Channel] Generating ECC Key Pair", LogType.INFO);
        // Generate ECC key pair for secure communication
        try {
            Map<String, byte[]> requestMap = new HashMap<>();
            context.crypto("BDH", requestMap);
            byte[] kernelPublicKey = (byte[]) context.getCryptoRequest();

            context.logData("[Secure Channel] Kernel Public Key: {}" + CommonUtil.bytesToHex(kernelPublicKey), LogType.DEBUG);
            cryptoResponse.setKernelPublicKey(kernelPublicKey);
        } catch (Exception e) {
            context.logData("[Secure Channel] Error generating ECC key pair" + e, LogType.ERROR);
            throw new RuntimeException("ECC key generation failed", e);
        }

        context.logData("[Secure Channel] Initializing Process C Data", LogType.INFO);
        // Initialize Process C data
        initializeProcessCData(KC);
        // Mark process initialization as successful
        cryptoResponse.setInitProcessResult(true);
        context.logData("[Secure Channel] Secure Channel successfully initialized.", LogType.SUCCESS);
        return cryptoResponse;
    }

    /**
     * Extracts SC ASI (Secure Channel Algorithm Suite Indicator) from card qualifier.
     *
     * @param cardQualifier Byte array containing SC ASI data.
     * @return List of extracted SC ASI bytes.
     */
    private List<Byte> extractSCASIList(byte[] cardQualifier) {
        List<Byte> scasiList = new ArrayList<>();
        for (int i = 1; i <= 3; i++) { // Extracting bytes 1, 2, 3
            scasiList.add(cardQualifier[i]);
        }
        return scasiList;
    }

    /**
     * Finds a matching SC ASI between card and cloud.
     *
     * @param cardSCASIList  List of SC ASI values from the card.
     * @param cloudSCASIList List of SC ASI values from the cloud.
     * @return The matched SC ASI byte, or null if no match is found.
     */
    private Byte findMatchingSCASI(List<Byte> cardSCASIList, List<Byte> cloudSCASIList) {
        for (Byte cloudSCASI : cloudSCASIList) {
            if (cardSCASIList.contains(cloudSCASI)) {
                return cloudSCASI;
            }
        }
        return null;
    }

    /**
     * Initializes cryptographic session parameters and RSA settings.
     *
     * @param KC EMVBitsUtil instance for checking RSA certificate support.
     */
    private void initializeProcessCData(EMVBitsUtil KC) {
        processCData.setSessionKeysRecovered(false);
        processCData.setKmc(new byte[]{0x00, 0x00});
        processCData.setCmc(new byte[]{(byte) 0x80, 0x00});
        processCData.setiCCECCPKRecovered(false);
        processCData.setKeyType(new byte[0]);
        processCData.setStaticDataToBeAuthenticated(new byte[0]);
        processCData.setSignedRecords(new byte[0]);
        // Check RSA certificate support
        boolean rsaEnabled = KC.checkBit(1, 6);
        processCData.setRsaCertificatesEnabled(rsaEnabled);
        // Set CASI list based on RSA support
        byte[] casiList = rsaEnabled ? new byte[]{0x01, 0x10, (byte) 0xFF} : new byte[]{0x10, (byte) 0xFF, (byte) 0xFF};
        processCData.setcASIList(casiList);
        cryptoResponse.setCASIList(casiList);
        context.logData("[Secure Channel] RSA Certificates Enabled: " + rsaEnabled, LogType.DEBUG);
    }
}