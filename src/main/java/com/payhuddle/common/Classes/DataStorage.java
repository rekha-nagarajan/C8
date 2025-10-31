/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Classes;


import com.payhuddle.entryPoint.Context.EntryPoint;
import com.payhuddle.entryPoint.Utils.CommonUtil;
import com.payhuddle.entryPoint.Utils.ListHandlingUtil;
import com.payhuddle.entryPoint.constant.TagConstant;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class DataStorage {
    public byte[] trxamount;
    public byte[] DSUpdateTemplate;
    public byte[] DSWriteCommitControl;
    public byte[] AmtAuthorized;
    public byte[] AmtOther ;
    public byte[] TerminalCountryCode;
    public byte[] TrxCurrencyCode;
    public byte[] TrxDate;
    public byte[] TrxType;
    public byte[] mcc ;
    public byte[] terminalType;

    public byte getReadDataStatus() {
        return readDataStatus;
    }

    public void setReadDataStatus(byte readDataStatus) {
        this.readDataStatus = readDataStatus;
    }

    public byte getWriteDataStatus() {
        return writeDataStatus;
    }

    public void setWriteDataStatus(byte writeDataStatus) {
        this.writeDataStatus = writeDataStatus;
    }

    public List<byte[]> getDataNeeded() {
        return dataNeeded;
    }

    public void setDataNeeded(List<byte[]> dataNeeded) {
        this.dataNeeded = dataNeeded;
    }

    public List<byte[]> getDataToSend() {
        return dataToSend;
    }

    public void setDataToSend(List<byte[]> dataToSend) {
        this.dataToSend = dataToSend;
    }

    public List<byte[]> getTagsToRead() {
        return tagsToRead;
    }

    public void setTagsToRead(List<byte[]> tagsToRead) {
        this.tagsToRead = tagsToRead;
    }

    public List<byte[]> getTagsToReadYet() {
        return tagsToReadYet;
    }

    public void setTagsToReadYet(List<byte[]> tagsToReadYet) {
        this.tagsToReadYet = tagsToReadYet;
    }

    public List<byte[]> getReadDataTagsToValidateYet() {
        return readDataTagsToValidateYet;
    }

    public void setReadDataTagsToValidateYet(List<byte[]> readDataTagsToValidateYet) {
        this.readDataTagsToValidateYet = readDataTagsToValidateYet;
    }

    public List<byte[]> getDataEnvelopesToWrite() {
        return dataEnvelopesToWrite;
    }

    public void setDataEnvelopesToWrite(List<byte[]> dataEnvelopesToWrite) {
        this.dataEnvelopesToWrite = dataEnvelopesToWrite;
    }

    public List<byte[]> getDataEnvelopesToWriteYet() {
        return dataEnvelopesToWriteYet;
    }

    public void setDataEnvelopesToWriteYet(List<byte[]> dataEnvelopesToWriteYet) {
        this.dataEnvelopesToWriteYet = dataEnvelopesToWriteYet;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }

    public List<byte[]> getDataRecord() {
        return dataRecord;
    }

    public void setDataRecord(List<byte[]> dataRecord) {
        this.dataRecord = dataRecord;
    }

    public List<byte[]> getDiscretionaryData() {
        return discretionaryData;
    }

    public void setDiscretionaryData(List<byte[]> discretionaryData) {
        this.discretionaryData = discretionaryData;
    }

    public List<String> getDataRecordTags() {
        return dataRecordTags;
    }

    public void setDataRecordTags(List<String> dataRecordTags) {
        this.dataRecordTags = dataRecordTags;
    }

    private byte[] loyaltyProgramID;
    private byte[] valueAddedTax1;
    private byte[] valueAddedTax2;
    public byte readDataStatus;
    public byte writeDataStatus;
    // Lists for storing various data
    public List<byte[]> dataNeeded = new ArrayList<>();
    public List<byte[]> dataToSend = new ArrayList<>();
    public List<byte[]> tagsToRead = new ArrayList<>();
    public List<byte[]> tagsToReadYet = new ArrayList<>();
    public List<byte[]> readDataTagsToValidateYet = new ArrayList<>();
    public List<byte[]> dataEnvelopesToWrite = new ArrayList<>();
    public List<byte[]> dataEnvelopesToWriteYet = new ArrayList<>();
    // Flag for enabling or disabling data storage
    public boolean isEnabled;
    // Lists to store data records and discretionary data
    public List<byte[]> dataRecord;
    public List<byte[]> discretionaryData;
    // List of data record tags
    private List<String> dataRecordTags;

    /**
     * Loads the data storage enabled status from the application properties.
     * It reads the configuration file and determines if data storage is enabled.
     */ {
        Properties properties = new Properties();
        try {
            properties.load(EntryPoint.class.getResourceAsStream("/Application.properties"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String property = properties.getProperty("dataStorageEnabled");
        isEnabled = Boolean.parseBoolean(property);
        System.out.println("Data storage enabled: " + isEnabled);
    }



    // Standard Java getter and setter methods (replacing Lombok @Data)

    public byte[] getLoyaltyProgramID() { return loyaltyProgramID; }
    public void setLoyaltyProgramID(byte[] loyaltyProgramID) { this.loyaltyProgramID = loyaltyProgramID; }

    public byte[] getValueAddedTax1() { return valueAddedTax1; }
    public void setValueAddedTax1(byte[] valueAddedTax1) { this.valueAddedTax1 = valueAddedTax1; }

    public byte[] getValueAddedTax2() { return valueAddedTax2; }
    public void setValueAddedTax2(byte[] valueAddedTax2) { this.valueAddedTax2 = valueAddedTax2; }

    public byte[] getTrxamount() {
        return trxamount;
    }

    public void setTrxamount(byte[] trxamount) {
        this.trxamount = trxamount;
    }

    public byte[] getDSUpdateTemplate() {
        return DSUpdateTemplate;
    }

    public void setDSUpdateTemplate(byte[] DSUpdateTemplate) {
        this.DSUpdateTemplate = DSUpdateTemplate;
    }

    public byte[] getDSWriteCommitControl() {
        return DSWriteCommitControl;
    }

    public void setDSWriteCommitControl(byte[] DSWriteCommitControl) {
        this.DSWriteCommitControl = DSWriteCommitControl;
    }

    public byte[] getAmtAuthorized() {
        return AmtAuthorized;
    }

    public void setAmtAuthorized(byte[] amtAuthorized) {
        AmtAuthorized = amtAuthorized;
    }

    public byte[] getAmtOther() {
        return AmtOther;
    }

    public void setAmtOther(byte[] amtOther) {
        AmtOther = amtOther;
    }

    public byte[] getTerminalCountryCode() {
        return TerminalCountryCode;
    }

    public void setTerminalCountryCode(byte[] terminalCountryCode) {
        TerminalCountryCode = terminalCountryCode;
    }

    public byte[] getTrxCurrencyCode() {
        return TrxCurrencyCode;
    }

    public void setTrxCurrencyCode(byte[] trxCurrencyCode) {
        TrxCurrencyCode = trxCurrencyCode;
    }

    public byte[] getTrxDate() {
        return TrxDate;
    }

    public void setTrxDate(byte[] trxDate) {
        TrxDate = trxDate;
    }

    public byte[] getTrxType() {
        return TrxType;
    }

    public void setTrxType(byte[] trxType) {
        TrxType = trxType;
    }

    public byte[] getMcc() {
        return mcc;
    }

    public void setMcc(byte[] mcc) {
        this.mcc = mcc;
    }

    public byte[] getTerminalType() {
        return terminalType;
    }

    public void setTerminalType(byte[] terminalType) {
        this.terminalType = terminalType;
    }

    /**
     * Initializes the lists for data storage.
     * Clears existing data lists to prepare for new data.
     */
    public void initialiseDS() {
        dataNeeded = new ArrayList<>();
        dataToSend = new ArrayList<>();
        tagsToRead = new ArrayList<>();
        tagsToReadYet = new ArrayList<>();
        readDataTagsToValidateYet = new ArrayList<>();
        dataEnvelopesToWrite = new ArrayList<>();
        dataEnvelopesToWriteYet = new ArrayList<>();
    }

    /**
     * Initializes the data storage by setting the data status and reading tags and data envelopes from the context.
     * It ensures that tags and envelopes are correctly handled depending on the configuration.
     *
     * @param context C8Kernel to get data and tags
     */
    public void initialiseDataStorage(EntryPoint context) {
        List<byte[]> addvalue;
        setReadDataStatus((byte) 0x80);
        setWriteDataStatus((byte) 0x00);

        // Initialize various data storage lists
        initialiseDS();

        byte[] tagToRead = context.getTlvParser().getTag(TagConstant.Tags_To_Read);
        byte[] dataEnvelopeToWrite = context.getTlvParser().getTag(TagConstant.Data_Envelopes_To_Write);

        // Check if tags to read are not null and convert byte array to list
        if (tagToRead != null) {
            addvalue = new ArrayList<>();
            for (int index = 0; index < tagToRead.length; ) {
                String tag = context.getTlvParser().parseTag(tagToRead, index);
                index += tag.length();
                addvalue.add(CommonUtil.hexToByteArray(tag));
            }
            setTagsToRead(addvalue);
        }

        // Check if data envelope to write is not null and convert byte array to list
        if (context.getTlvParser().isTagPresent(TagConstant.Data_Envelopes_To_Write) && dataEnvelopeToWrite != null) {
            addvalue = new ArrayList<>();
            for (int index = 0; index < dataEnvelopeToWrite.length; ) {
                String tag = context.getTlvParser().parseTag(dataEnvelopeToWrite, index);
                index += tag.length();
                addvalue.add(CommonUtil.hexToByteArray(tag));
            }
            setDataEnvelopesToWrite(addvalue);
        }

        // Check if tags to read are present
        if (context.getTlvParser().isTagPresent(TagConstant.Tags_To_Read)) {
            // Check if tagsToRead list is empty and add tags to dataNeeded list if empty
            if (getTagsToRead().isEmpty()) {
                byte[] tagToReadBytes = CommonUtil.hexToByteArray(TagConstant.Tags_To_Read);
                ListHandlingUtil.addToList(tagToReadBytes, dataNeeded);
            } else {
                // Add tags to tagsToReadYet list if not empty
                ListHandlingUtil.addListToList(tagsToRead, tagsToReadYet);
            }
        }

        // Check if data envelopes to write are present
        if (context.getTlvParser().isTagPresent(TagConstant.Data_Envelopes_To_Write)) {
            // Check if dataEnvelopesToWrite list is empty and add tags to dataNeeded list if empty
            if (getDataEnvelopesToWrite().isEmpty()) {
                byte[] dataEnvelopesToWriteBytes = CommonUtil.hexToByteArray(TagConstant.Data_Envelopes_To_Write);
                ListHandlingUtil.addToList(dataEnvelopesToWriteBytes, dataNeeded);
            } else {
                // Add data envelopes to dataEnvelopesToWriteYet list if not empty
                ListHandlingUtil.addListToList(dataEnvelopesToWrite, dataEnvelopesToWriteYet);
            }
        }
    }

}
