/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Classes;

import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.DPASConnectCTL.Constants.StatusConstants;
import com.payhuddle.DPASConnectCTL.Constants.TagConstant;
import com.payhuddle.common.Parser.TLVParser;


/**
 * SetConfiguration class is responsible for setting terminal and transaction configuration values
 * in the TLV (Tag-Length-Value) parser. This class is designed as per the EMV C-8 Kernel_8 Book Version 1.1,
 * Section A.3 SetConfiguration Data Objects.
 * <p>
 * The mandatory and optional data objects, when missing, will influence the transaction process.
 */

public class SetConfiguration {

    private TLVParser tlvParser;
    private CAKey cakeys;

    public TLVParser getTlvParser() {
        return tlvParser;
    }

    public void setTlvParser(TLVParser tlvParser) {
        this.tlvParser = tlvParser;
    }

    public CAKey getCakeys() {
        return cakeys;
    }

    /**
     * Constructor initializes the SetConfiguration object with a TLV parser.
     *
     * @param tlvParser the TLV parser used to set configuration values
     */
    public SetConfiguration(TLVParser tlvParser) {
        this.tlvParser = tlvParser;
    }

    /**
     * Sets terminal configuration values in the TLV parser.
     * <p>
     * Various terminal-specific parameters such as account type, acquirer ID, terminal capabilities,
     * merchant information, and transaction-related values are set here.
     *
     * @param configValue the terminal configuration object containing terminal parameters
     */
    public void setTerminalConfigValue(TerminalConfiguration configValue) {

        setCakeys(configValue.getCaKey());
        // Set various terminal configuration tags in the TLV parser

        tlvParser.setTag(TagConstant.ACQUIRER_ID, configValue.getAcquirerIdentifier());
        tlvParser.setTag(TagConstant.ADDITIONAL_TERMINAL_CAPABILITIES, configValue.getAdditionalTerminalCapabilites());
        tlvParser.setTag(TagConstant.TERMINAL_APP_VERSION_NUMBER, configValue.getReaderApplicationVersionNumber());
        //tlvParser.setTag(TagConstant.TERMINAL_APP_VERSION_NUMBER, configValue.getReaderApplicationVersionNumber());
        tlvParser.setTag(TagConstants.CARD_DATA_INPUT_CAPABILITY, configValue.getCardDataInputCapability());
        tlvParser.setTag(TagConstants.CVM_Capability_CVM_Required, configValue.getCvmCapabilityCVMrequired());
        tlvParser.setTag(TagConstants.CVM_Capability_NOCVM_Required, configValue.getCvmCapabilityNoCVMrequired());
        tlvParser.setTag(TagConstants.Data_Envelopes_To_Write, configValue.getDataEnvelopesToWrite());
        tlvParser.setTag(TagConstants.DEFAULT_CDOL1, configValue.getDefaultCDOL1());
        tlvParser.setTag(TagConstants.Default_IADMAC_Offset, configValue.getDefaultIADMACOffset());
        tlvParser.setTag(TagConstants.Discretionary_Data_Tag_List, configValue.getDiscretionaryDataTagList());
        tlvParser.setTag(TagConstants.HOLD_TIME_VALUE, configValue.getHoldTimeValue());
        tlvParser.setTag(TagConstants.IFD_SERIAL_NUMBER, configValue.getInterfaceDeviceSerialNumber());
        tlvParser.setTag(TagConstants.KERNEL_CONFIGURATION, configValue.getKernelConfiguration());
        tlvParser.setTag(TagConstants.Kernel_Reserved_TVR_Mask, configValue.getKernelReservedTVRMask());
        tlvParser.setTag(TagConstants.Maximum_Relay_Resistance_Grace_Period, configValue.getMaximumRelayResistanceGracePeriod());
        tlvParser.setTag(TagConstant.MCC, configValue.getMerchantCategoryCode());
        tlvParser.setTag(TagConstant.MERCHANT_ID, configValue.getMerchantId());
        tlvParser.setTag(TagConstant.MERCHANT_NAME_AND_LOCATION, configValue.getMerchantNameAndLocation());
        tlvParser.setTag(TagConstants.Message_Hold_Time, configValue.getMsgHoldTime());
        tlvParser.setTag(TagConstants.Message_Identifiers_On_Restart, configValue.getMsgIdOnRestart());
        tlvParser.setTag(TagConstants.Minimum_Relay_Resistance_Grace_Period, configValue.getMinRelayResistanceGracePeriod());
        tlvParser.setTag(TagConstants.Proceed_To_First_Write_Flag, configValue.getProceedToFirstWriteFlag());
        tlvParser.setTag(TagConstants.Reader_CTL_Floor_Limit, configValue.getReaderCTLFloorLimit());
        tlvParser.setTag(TagConstants.Reader_CVM_Required_Limit, configValue.getReaderCVMRequiredLimit());
        tlvParser.setTag(TagConstants.Relay_Resistance_Accuracy_Threshold, configValue.getRelayResistanceAccuracyThreshold());
        tlvParser.setTag(TagConstants.Relay_Resistance_Transmission_Time_Mismatch_Threshold, configValue.getRelayResistanceTransmissionTimeMismatchThreshold());
        tlvParser.setTag(TagConstants.SECURITY_CAPABILITY, configValue.getSecurityCapability());
        tlvParser.setTag(TagConstants.Tags_To_Read, configValue.getTagsToRead());
        tlvParser.setTag(TagConstants.TAC_Denial, configValue.getTACDenial());
        tlvParser.setTag(TagConstants.TAC_Online, configValue.getTACOnline());
        tlvParser.setTag(TagConstant.TERMINAL_COUNTRY_CODE, configValue.getTerminalCountryCode());
        tlvParser.setTag(TagConstants.Terminal_Expected_Transmission_Time_For_RR_CAPDU, configValue.getTerminalExpectedTransmissionTimeForRelayResistanceCAPDU());
        tlvParser.setTag(TagConstants.Terminal_Expected_Transmission_Time_For_RR_RAPDU, configValue.getTerminalExpectedTransmissionTimeForRelayResistanceRAPDU());
        tlvParser.setTag(TagConstant.TERMINAL_ID, configValue.getTerminalIdentification());
        tlvParser.setTag(TagConstant.TERMINAL_RISK_MANAGEMENT_DATA, configValue.getTerminalRiskManagementData());
        tlvParser.setTag(TagConstant.TERMINAL_TYPE, configValue.getTerminalType());
        tlvParser.setTag(TagConstants.TimeOut_Value, configValue.getTimeoutValue());
        tlvParser.setTag(TagConstants.Data_Envelope_1_10, configValue.getDataEnvelope110());
        tlvParser.setTag(TagConstant.TERMINAL_CAPABILITIES, configValue.getTerminalCapabilities());
        tlvParser.setTag(TagConstant.TERMINAL_FLOOR_LIMIT, configValue.getTerminalFloorLimit());
        tlvParser.setTag(TagConstant.TERMINAL_APP_VERSION_NUMBER, configValue.getTerminalApplicationVersionNumber());
        tlvParser.setTag(TagConstant.TTQ,configValue.getTTQ());
    }


    /**
     * Sets transaction configuration values in the TLV parser.
     * <p>
     * Transaction-specific values such as transaction amount, transaction date, and currency codes
     * are set here.
     *
     * @param configValue the transaction configuration object containing transaction-related parameters
     */
    public void setTransactionConfigValue(TransactionConfiguration configValue) {

        System.out.println("Transaction Configuration : ");
        tlvParser.setTag(TagConstant.AMOUNT_AUTH_NUMERIC, configValue.getAmountAuthorized());
        tlvParser.setTag(TagConstant.AMOUNT_OTHER_NUMERIC, configValue.getAmountOther());
        tlvParser.setTag(TagConstant.TRANSACTION_DATE, configValue.getTransactionDate());
        tlvParser.setTag(TagConstant.TRANSACTION_CURRENCY_CODE, configValue.getTransactionCurrencyCode());
        tlvParser.setTag(TagConstant.TRANS_CURRENCY_EXP, configValue.getTransactionCurrencyExponent());
        tlvParser.setTag(TagConstant.TRANS_TIME, configValue.getTransactionTime());
        tlvParser.setTag(TagConstant.TRANSACTION_TYPE, configValue.getTransactionType());
    }

    public byte mandatoryTransactionTagChecking() {
        String[] tagsToCheck = {
                TagConstant.AMOUNT_AUTH_NUMERIC,
                TagConstant.AMOUNT_OTHER_NUMERIC,
                TagConstant.TERMINAL_APP_VERSION_NUMBER,
                // TagConstants.IFD_SERIAL_NUMBER,
                TagConstant.TERMINAL_COUNTRY_CODE,
                TagConstant.TTQ,
                TagConstant.TRANSACTION_CURRENCY_CODE,
                TagConstant.TRANSACTION_DATE,
                TagConstant.TRANSACTION_TYPE

        };
        byte result = checkEmptyTagValue(tagsToCheck);
        return result;
    }

    public byte checkEmptyTagValue(String[] tagConstants) {

        for (String tagName : tagConstants) {
            byte[] tagValue = tlvParser.getTag(tagName);

            // Check if the tag value is null or has zero length
            if (tagValue == null || tagValue.length == 0) {
                System.out.println("Empty Value:"+tagName);
                return StatusConstants.NULL_VALUE;
            }
        }

        return StatusConstants.SUCCESS;
    }


    public CAKey getCAKeys() {
        return this.cakeys;
    }

    private void setCakeys(CAKey caKey) {
        this.cakeys = caKey;
    }

    public byte mandatoryTagChecking() {
        String[] tagsToCheck = {
                TagConstant.ADDITIONAL_TERMINAL_CAPABILITIES,
               TagConstant.TERMINAL_APP_VERSION_NUMBER,
                TagConstants.CARD_DATA_INPUT_CAPABILITY,
                TagConstants.CVM_Capability_CVM_Required,
                TagConstants.CVM_Capability_NOCVM_Required,
                TagConstants.Default_IADMAC_Offset,
                TagConstants.HOLD_TIME_VALUE,
                TagConstants.KERNEL_CONFIGURATION,
                TagConstants.Kernel_Reserved_TVR_Mask,
                TagConstants.Message_Hold_Time,
                TagConstants.Message_Identifiers_On_Restart,
                TagConstants.Reader_CTL_Floor_Limit,
                TagConstants.Reader_CVM_Required_Limit,
                TagConstants.SECURITY_CAPABILITY,
                TagConstants.TAC_Denial,
                TagConstants.TAC_Online,
                TagConstant.TERMINAL_COUNTRY_CODE,
                TagConstant.TERMINAL_RISK_MANAGEMENT_DATA,
                TagConstant.TERMINAL_TYPE,
                TagConstants.TimeOut_Value
        };
        byte result = checkEmptyTagValue(tagsToCheck);
        return result;
    }

}