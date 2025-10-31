/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Classes;

import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.KernelApplication;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * The DataStorage class manages the data storage for the kernel.
 * It provides methods to initialize and store various data elements,
 * as well as configuring data tags to read and write.
 */

public class DataStorage {
    // Data storage status bytes for read and write operations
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
            properties.load(KernelApplication.class.getResourceAsStream("/Application.properties"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String property = properties.getProperty("dataStorageEnabled");
        isEnabled = Boolean.parseBoolean(property);
        System.out.println("Data storage enabled: " + isEnabled);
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
    public void initialiseDataStorage(C8Kernel context) {
        List<byte[]> addvalue;
        setReadDataStatus((byte) 0x80);
        setWriteDataStatus((byte) 0x00);

        // Initialize various data storage lists
        initialiseDS();

        byte[] tagToRead = context.getTlvParser().getTag(TagConstants.Tags_To_Read);
        byte[] dataEnvelopeToWrite = context.getTlvParser().getTag(TagConstants.Data_Envelopes_To_Write);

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
        if (context.getTlvParser().isTagPresent(TagConstants.Data_Envelopes_To_Write) && dataEnvelopeToWrite != null) {
            addvalue = new ArrayList<>();
            for (int index = 0; index < dataEnvelopeToWrite.length; ) {
                String tag = context.getTlvParser().parseTag(dataEnvelopeToWrite, index);
                index += tag.length();
                addvalue.add(CommonUtil.hexToByteArray(tag));
            }
            setDataEnvelopesToWrite(addvalue);
        }

        // Check if tags to read are present
        if (context.getTlvParser().isTagPresent(TagConstants.Tags_To_Read)) {
            // Check if tagsToRead list is empty and add tags to dataNeeded list if empty
            if (getTagsToRead().isEmpty()) {
                byte[] tagToReadBytes = CommonUtil.hexToByteArray(TagConstants.Tags_To_Read);
                ListHandlingUtil.addToList(tagToReadBytes, dataNeeded);
            } else {
                // Add tags to tagsToReadYet list if not empty
                ListHandlingUtil.addListToList(tagsToRead, tagsToReadYet);
            }
        }

        // Check if data envelopes to write are present
        if (context.getTlvParser().isTagPresent(TagConstants.Data_Envelopes_To_Write)) {
            // Check if dataEnvelopesToWrite list is empty and add tags to dataNeeded list if empty
            if (getDataEnvelopesToWrite().isEmpty()) {
                byte[] dataEnvelopesToWriteBytes = CommonUtil.hexToByteArray(TagConstants.Data_Envelopes_To_Write);
                ListHandlingUtil.addToList(dataEnvelopesToWriteBytes, dataNeeded);
            } else {
                // Add data envelopes to dataEnvelopesToWriteYet list if not empty
                ListHandlingUtil.addListToList(dataEnvelopesToWrite, dataEnvelopesToWriteYet);
            }
        }
    }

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
}
