/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 30, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Integrated with WebSocket streaming infrastructure
 *           Added comprehensive class name prefixed logging
 */

package com.payhuddle.C8Kernel.KernelSteps;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.common.Classes.*;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.*;

import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.EMVBitsUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.common.Parser.TLVParser;
import com.payhuddle.Logging.LogType;

import java.util.ArrayList;
import java.util.List;

public class ProcessCertificate extends KernelHandler {
    byte[] caPKKeyIndex;
    private PublicKey caPubKey;
    private CAKey caKey;
    private CryptoResponse cryptoResponse;
    private TLVParser tlvParser;
    private StatusUtil statusUtil;
    private DataObject dataObject;
    private ICCRSAPublicKeyCertificate iccrsaPublicKeyCertificate;
    private ICCECCPublicKeyCertificate icceccPublicKeyCertificate;
    private IssuerRSAPublicKeyCertificate issuerRSAPublicKeyCertificate;
    private IssuerECCPublicKeyCertificate issuerECCPublicKeyCertificate;
    private BlindingFactor blindingFactor;
    private ProcessCData processCData;

    private byte rpcD(C8Kernel context) {
        context.logData("[ProcessCertificate] Starting RPC-D - Processing ICC Certificate", LogType.INFO);
        byte result = 0;
        //  caPKKeyIndex = tlvParser.getTag(TagConstants.CA_KEY);
        byte[] extendedSDATagList = tlvParser.getTag(TagConstants.Extended_SDA_Tag_List);

        byte[] eSDATagListRelatedData = new byte[0];


        if (extendedSDATagList != null) {
            context.logData("[ProcessCertificate] Extended SDA Tag List found", LogType.DEBUG);
            // context.logData("extendedSDATagList : " + CommonUtil.bytesToHex(extendedSDATagList));
            if (dataObject.getCryptoReadRecordCounter() == 0) {
                context.logData("[ProcessCertificate] Crypto Read Record Counter is 0 - Creating Extended SDA Tag List Related Data", LogType.DEBUG);
                eSDATagListRelatedData = new byte[0];
                // Create Extended SDA Tag List Related Data
                int index = 0;

                while (index < extendedSDATagList.length) {
                    String tag = tlvParser.parseTag(extendedSDATagList, index);
                    index += (tag.length() == 2) ? 1 : 2;
                    if (tag.length() == 6) {
                        index += 1;
                    }
                    byte[] tlv = tlvParser.getTLV(tag);
                    eSDATagListRelatedData = CommonUtil.appendTagData(eSDATagListRelatedData, tlv);
                }
            } else {
                context.logData("[ProcessCertificate] Crypto Read Record Counter is not 0 - Validating Extended SDA Tag List", LogType.DEBUG);
                boolean eSDATagListPresent = true;
                int index = 0;

                while (index < extendedSDATagList.length) {
                    String tag = tlvParser.parseTag(extendedSDATagList, index);
                    index += (tag.length() == 2) ? 1 : 2;
                    if (tag.length() == 6) {
                        index += 1;
                    }
                    byte[] value = tlvParser.getTLV(tag);
                    if (value == null) {
                        eSDATagListPresent = false;
                    } else {
                        eSDATagListRelatedData = CommonUtil.appendTagData(eSDATagListRelatedData, value);

                    }
                }

                if (!eSDATagListPresent) {
                    context.logData("[ProcessCertificate] Extended SDA Tag List validation failed - Card data missing", LogType.ERROR);
                    return StatusConstant.CARDDATAMISSING;
                }
            }

        } else {
            context.logData("[ProcessCertificate] Extended SDA Tag List is null - Initializing", LogType.DEBUG);
            //RPC.14
            //Initialise(Extended SDA Tag List Related Data)
            eSDATagListRelatedData = new byte[0];

        }
        //RPC - E
        context.logData("[ProcessCertificate] Proceeding to RPC-E", LogType.DEBUG);
        result = rpcE(eSDATagListRelatedData, context);

        return result;
    }

    private byte rpcE(byte[] eSDATagListRelatedData, C8Kernel context) {
        context.logData("[ProcessCertificate] Starting RPC-E - Processing ICC Public Key Certificate", LogType.INFO);

        byte result = 0;
        byte[] dfName = tlvParser.getTag(TagConstants.DF_NAME);
        byte[] rid = new byte[5];
        System.arraycopy(dfName, 0, rid, 0, 5);
        caPubKey = caKey.getPublicKey(rid, caPKKeyIndex[0]);
        byte[] asi = caPubKey.getAsi();
        context.logData("[ProcessCertificate] ASI (Algorithm Suite Indicator): " + CommonUtil.bytesToHex(asi), LogType.DEBUG);

        byte[] aip = tlvParser.getTag(TagConstants.AIP);
        byte[] staticData = dataObject.getStaticData();
        byte[] iccPKCert = tlvParser.getTag(TagConstants.ICC_PUB_KEY_CERTIFICATE);
        byte[] iccRSAPKExp = tlvParser.getTag(TagConstants.ICC_PUB_KEY_EXPONENT);
        byte[] iccRSAPKRem = tlvParser.getTag(TagConstants.ICC_PUB_KEY_REMAINDER);
        byte cryptoRRCounter = dataObject.getCryptoReadRecordCounter();
        byte[] pan = tlvParser.getTag(TagConstants.PAN);


        List<byte[]> list = new ArrayList<>();
        byte[] iccECCPK = new byte[0];
        //RSA
        if (asi[0] == (byte) 0x01) {
            context.logData("[ProcessCertificate] Processing RSA ICC Certificate", LogType.INFO);
            iccECCPK = tlvParser.getTag(TagConstants.ICC_ECC_PubKey_Recovered);
            //RPC.6
            //RSA ICC Public Key Data Present or not
            if (iccPKCert != null && iccRSAPKExp != null &&
                    ((cryptoRRCounter == 0x00) || iccRSAPKRem != null) && pan != null) {

                context.logData("[ProcessCertificate] RSA ICC Public Key Data present - processing certificate", LogType.DEBUG);

                list.add(iccPKCert);
                list.add(iccRSAPKExp);
                list.add(staticData);
                list.add(pan);
                list.add(aip);
                list.add(dfName);
                list.add(eSDATagListRelatedData);
                //PROCESS ICC Certificate
                if (iccRSAPKRem != null) {
                    list.add(iccRSAPKRem);
                } else {
                    iccRSAPKRem = new byte[0];
                    list.add(iccRSAPKRem);
                }

                cryptoResponse = iccrsaPublicKeyCertificate.processICCRSACertificate(cryptoResponse.getIssuerCertificate(), list);

                if (cryptoResponse.isICCCertResult()) {
                    processCData.setiCCECCPKRecovered(true);
                    context.logData("[ProcessCertificate] ICC PK Certificate is Successful.", LogType.SUCCESS);
                } else {
                    context.logData("[ProcessCertificate] ICC PK Certificate is Failed.", LogType.ERROR);
                    result = StatusConstant.ICC_CERT_FAILED;
                }

            } else {
                context.logData("[ProcessCertificate] RSA ICC Public Key Data missing", LogType.ERROR);
                result = StatusConstant.CARDDATAMISSING;
            }
        }

        //ECC
        if (asi[0] == (byte) 0x00 || asi[0] == (byte) 0x88) {
            context.logData("[ProcessCertificate] Processing ECC ICC Certificate", LogType.INFO);
            //RPC.4
            //ECC ICC Public Key Present or not
            if (iccPKCert != null && pan != null) {
                context.logData("[ProcessCertificate] ECC ICC Public Key Data present - processing certificate", LogType.DEBUG);

                list.add(iccPKCert);
                list.add(pan);
                list.add(aip);
                list.add(eSDATagListRelatedData);
                cryptoResponse = icceccPublicKeyCertificate.processICCCertificate(cryptoResponse.getIssuerCertificate(), list);
                iccECCPK = cryptoResponse.getIccECCPK();
                if (cryptoResponse.isICCCertResult()) {
                    processCData.setiCCECCPKRecovered(true);
                    context.logData("[ProcessCertificate] ICC PK Certificate is Successful.", LogType.SUCCESS);
                } else {
                    context.logData("[ProcessCertificate] ICC PK Certificate is Failed.", LogType.ERROR);
                    return StatusConstant.ICC_CERT_FAILED;
                }

            } else {
                context.logData("[ProcessCertificate] ECC ICC Public Key Data missing", LogType.ERROR);
            }
        }

        //SET 'Process Issuer Certificate Requested' in EDA Status
        context.logData("[ProcessCertificate] Setting EDA Status - Process Issuer Certificate Requested", LogType.DEBUG);
        statusUtil.setEDAStatus(8, context);

        context.logData("[ProcessCertificate] Processing Blinding Factor", LogType.INFO);
        byte[] cardkeyData = tlvParser.getTag(TagConstants.CARD_KEY_DATA);
        byte[] blindedPK = new byte[32];
        System.arraycopy(cardkeyData, 0, blindedPK, 0, 32);
        //iccECCPK=new byte[]{(byte) 0x43, (byte) 0xCA, (byte) 0x18, (byte) 0x37, (byte) 0xF6, (byte) 0xB4, (byte) 0x32, (byte) 0x1C, (byte) 0xA7, (byte) 0x02, (byte) 0x62, (byte) 0x90, (byte) 0x20, (byte) 0x37, (byte) 0xEF, (byte) 0xCE, (byte) 0x79, (byte) 0x0D, (byte) 0xC5, (byte) 0x83, (byte) 0x82, (byte) 0x8A, (byte) 0xEA, (byte) 0x62, (byte) 0x8F, (byte) 0xFA, (byte) 0xAE, (byte) 0xFC, (byte) 0x08, (byte) 0x61, (byte) 0x86, (byte) 0x58};
        list = new ArrayList<>();
        list.add(blindedPK);
        list.add(iccECCPK);

        cryptoResponse = blindingFactor.execute(blindedPK, iccECCPK);

        if (cryptoResponse.isBlindingFactorResult()) {
            context.logData("[ProcessCertificate] Blinding Factor validation is successful.", LogType.SUCCESS);
        } else {
            context.logData("[ProcessCertificate] Blinding Factor validation is failed.", LogType.ERROR);
        }
        statusUtil.setEDAStatus(1, context);

        return result;
    }

    @Override
    public byte execute(C8Kernel context) {
        context.logData("[ProcessCertificate] Starting Process Certificate Execution", LogType.INFO);

        byte result = 0;
        this.cryptoResponse = context.getCryptoResponse();
        this.statusUtil = context.getStatusUtil();
        this.tlvParser = context.getTlvParser();
        this.dataObject = context.getDataObject();
        this.caKey = context.getCAKeys();
        this.processCData = context.getProcessCData();
        issuerECCPublicKeyCertificate = new IssuerECCPublicKeyCertificate(context);
        issuerRSAPublicKeyCertificate = new IssuerRSAPublicKeyCertificate(context);
        icceccPublicKeyCertificate = new ICCECCPublicKeyCertificate(context);
        iccrsaPublicKeyCertificate = new ICCRSAPublicKeyCertificate(context);
        blindingFactor = new BlindingFactor(context);
        EMVBitsUtil EDA = new EMVBitsUtil(tlvParser, dataObject.getEDAStatus());

        caPKKeyIndex = tlvParser.getTag(TagConstants.CA_KEY);

        //'Process Issuer Certificate Requested' in EDA Status is set
        if (EDA.checkBit(1, 8)) {
            context.logData("[ProcessCertificate] Process Issuer Certificate already requested", LogType.DEBUG);
            //RPC-C
            if (EDA.checkBit(1, 7)) {
                context.logData("[ProcessCertificate] Process ICC Certificate already completed", LogType.DEBUG);
                result = StatusConstant.SUCCESS;
            }
        }
        //IsNotEmpty(TagOf(CA Public Key Index (Card)))
        else if (caPKKeyIndex != null) {
            context.logData("[ProcessCertificate] CA Public Key Index found - proceeding with RPC-A", LogType.INFO);
            //CA Public Key Found
            result = rpcA(context);
        } else {
            context.logData("[ProcessCertificate] CA Public Key Index missing", LogType.ERROR);
            result = StatusConstant.CAPKMISSING;
        }

        context.logData("[ProcessCertificate] Process Certificate Execution Completed with result: " + result, LogType.INFO);
        return result;
    }

    private byte rpcA(C8Kernel context) {
        context.logData("[ProcessCertificate] Starting RPC-A - Processing Issuer Certificate", LogType.INFO);

        byte result = 0;
        List<byte[]> list = new ArrayList<>();
        EMVBitsUtil EDA = new EMVBitsUtil(tlvParser, dataObject.getEDAStatus());

        byte[] dfName = tlvParser.getTag(TagConstants.DF_NAME);
        byte[] rid = new byte[5];
        System.arraycopy(dfName, 0, rid, 0, 5);
        caPubKey = caKey.getPublicKey(rid, caPKKeyIndex[0]);
        byte[] asi;
        if (caPubKey != null) {
            asi = caPubKey.getAsi();
            context.logData("[ProcessCertificate] CA Public Key retrieved - ASI: " + CommonUtil.bytesToHex(asi), LogType.DEBUG);
        } else {
            context.logData("[ProcessCertificate] CA Public Key not found", LogType.ERROR);
            return StatusConstant.CARDDATAMISSING;
        }
        byte[] issuerPKCert = tlvParser.getTag(TagConstants.ISSUER_PUB_KEY_CERTIFICATE);
        context.logData("[ProcessCertificate] Issuer PK Cert : " + CommonUtil.bytesToHex(issuerPKCert), LogType.DEBUG);
        byte cryptoRRCounter = dataObject.getCryptoReadRecordCounter();
        byte[] pan = tlvParser.getTag(TagConstants.PAN);

        //RSA
        if (asi[0] == (byte) 0x01) {
            context.logData("[ProcessCertificate] Processing RSA Issuer Certificate", LogType.INFO);

            byte[] issuerRSAPKExp = tlvParser.getTag(TagConstants.ISSUER_PUB_KEY_EXPONENT);
            byte[] issuerRSAPKRem = tlvParser.getTag(TagConstants.ISSUER_PUB_KEY_REMAINDER);

            //RPC.6
            //RSA Issuer Public Key Data Present or not
            if (issuerPKCert != null && issuerRSAPKExp != null &&
                    ((cryptoRRCounter == 0x00) || issuerRSAPKRem != null) && pan != null) {

                context.logData("[ProcessCertificate] RSA Issuer Public Key Data present - processing certificate", LogType.DEBUG);

                list.add(issuerPKCert);
                list.add(issuerRSAPKExp);
                list.add(pan);
                list.add(caPKKeyIndex);
                list.add(dfName);
                list.add(asi);
                //PROCESS ISSUER Certificate
                if (issuerRSAPKRem != null) {
                    list.add(issuerRSAPKRem);
                }

                cryptoResponse = issuerRSAPublicKeyCertificate.processIssuerRSACertificate(caPubKey, list);

                if (cryptoResponse.isISSCertResult()) {
                    context.logData("[ProcessCertificate] Issuer PK Certificate is Successful.", LogType.SUCCESS);
                } else {
                    context.logData("[ProcessCertificate] Issuer PK Certificate is Failed.", LogType.ERROR);
                }

            } else {
                context.logData("[ProcessCertificate] RSA Issuer Public Key Data missing", LogType.ERROR);
                result = StatusConstant.CARDDATAMISSING;
            }
        }

        //ECC
        if (asi[0] == (byte) 0x00 || asi[0] == (byte) 0x88) {
            context.logData("[ProcessCertificate] Processing ECC Issuer Certificate", LogType.INFO);

            list.add(issuerPKCert);
            list.add(pan);
            list.add(caPKKeyIndex);
            list.add(dfName);
            list.add(asi);
            //RPC.4
            //ECC Issuer Public Key Present or not
            if (issuerPKCert != null && pan != null) {
                context.logData("[ProcessCertificate] ECC Issuer Public Key Data present - processing certificate", LogType.DEBUG);
                cryptoResponse = issuerECCPublicKeyCertificate.processIssuerECCCertificate(caPubKey, list);
                if (cryptoResponse.isISSCertResult()) {
                    context.logData("[ProcessCertificate] Issuer PK Certificate is Successful.", LogType.SUCCESS);
                } else {
                    context.logData("[ProcessCertificate] Issuer PK Certificate is Failed.", LogType.ERROR);
                }
            } else {
                context.logData("[ProcessCertificate] ECC Issuer Public Key Data missing", LogType.ERROR);
            }
        }

        //SET 'Process Issuer Certificate Requested' in EDA Status
        context.logData("[ProcessCertificate] Setting EDA Status - Process Issuer Certificate Requested", LogType.DEBUG);
        statusUtil.setEDAStatus(8, context);

        //'Process ICC Certificate Requested' in EDA Status is set
        if (EDA.checkBit(1, 7)) {
            context.logData("[ProcessCertificate] Process ICC Certificate already completed", LogType.DEBUG);
            result = StatusConstant.SUCCESS;
        } else {
            context.logData("[ProcessCertificate] Proceeding to RPC-D for ICC Certificate processing", LogType.DEBUG);
            result = rpcD(context);
        }
        return result;
    }
}