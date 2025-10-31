/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author: Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.Utils;


import com.payhuddle.C8Kernel.Classes.DataStorage;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.common.Parser.TLVParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
/**
 * Utility class for handling operations on lists of byte arrays.
 * Provides methods for adding, removing, and manipulating lists efficiently.
 */
public class ListHandlingUtil {
    private final TLVParser tlvParser;
    private final DataStorage dataStorage;
    /**
     * Constructor to initialize TLVParser and DataStorage.
     *
     * @param tlvParser   TLVParser instance for parsing TLV structures.
     * @param dataStorage DataStorage instance for storing parsed data.
     */
    public ListHandlingUtil(TLVParser tlvParser, DataStorage dataStorage) {
        this.tlvParser = tlvParser;
        this.dataStorage = dataStorage;
    }
    /**
     * Adds an item to the list if it is not already present.
     * Ensures no duplicate entries.
     *
     * @param listItem The byte array to be added.
     * @param list     The list to which the item should be added.
     */
    public static void addToList(byte[] listItem, List<byte[]> list) {
        if (list == null || !list.contains(listItem)) {
            list.add(listItem);
        }
    }
    /**
     * Removes an item from the list if it exists.
     *
     * @param listItem The byte array to be removed.
     * @param list     The list from which the item should be removed.
     */
    public static void removeFromList(byte[] listItem, List<byte[]> list) {
        list.remove(listItem);
    }
    /**
     * Merges two lists, ensuring only unique elements are added from list1 to list2.
     *
     * @param list1 Source list containing items to be added.
     * @param list2 Target list to which unique items will be added.
     */
    public static void addListToList(List<byte[]> list1, List<byte[]> list2) {
        for (byte[] item : list1) {
            if (!list2.contains(item)) {
                list2.add(item);
            }
        }
    }
    /**
     * Retrieves and removes the first element from the list.
     * Returns null if the list is empty.
     *
     * @param list The list to retrieve an item from.
     * @return The first byte array from the list or null if the list is empty.
     */
    public static byte[] getNextReadDataTagFromList(List<byte[]> list) {
        return list.isEmpty() ? null : list.remove(0);
    }
    /**
     * Initializes a new empty list and returns it.
     *
     * @param list The existing list (not used, replaced with a new list).
     * @return A new empty list.
     */
    public static List<byte[]> initialise1(List<byte[]> list) {
        return new ArrayList<>();
    }
    /**
     * Initializes a new empty list.
     *
     * @param list The list to be initialized.
     */
    public static void initialise(List<byte[]> list) {
        list = new ArrayList<>();
    }
    /**
     * Retrieves and removes all elements from the list.
     * Returns the first element before clearing the list.
     *
     * @param list The list to process.
     * @return The first byte array from the list.
     */
    public static byte[] getAndRemovesFromList(List<byte[]> list) {
        byte[] data = list.get(0);
        list.clear();
        return data;
    }
    /**
     * Creates a data record by parsing and storing TLV values from the given C8Kernel.
     *
     * @param context The C8Kernel containing data storage and terminal configuration.
     */
    public void createDataRecord(C8Kernel context) {
        List<byte[]> data = initialise1(context.getDataStorage().dataRecord);
        byte[] TLV;
        if (context.getDataStorage().getDataRecordTags() != null) {
            for (String tag : context.getDataStorage().getDataRecordTags()) {
                if (tlvParser.isTagPresent(tag)) {
                    TLV = tlvParser.getTLV(tag);
                    if (tlvParser.isTagPresent(TagConstants.Tag_Mapping_List)) {
                        Map<String, byte[]> tagMappingList = context.getTerminalConfiguration().getTagMappingList();
                        if (tagMappingList.containsKey(tag)) {
                            String replacingTag = CommonUtil.bytesToHex(tagMappingList.get(tag));
                            TLV = tlvParser.replaceTag(tag, replacingTag);
                        }
                    }
                    addToList(TLV, context.getDataStorage().dataRecord);
                    context.getDataStorage().setDataRecord(context.getDataStorage().dataRecord);
                }
            }
        }
    }
    /**
     * Creates discretionary data by extracting TLV values from C8Kernel.
     *
     * @param context The C8Kernel containing data storage and TLV information.
     */
    public void createDiscretionaryData(C8Kernel context) {
        // Initialize discretionary data
        List<byte[]> discretionaryData = initialise1(context.getDataStorage().discretionaryData);
        byte[] TLV = new byte[0];
        // Retrieve necessary tags
        byte[] discretionaryDataTagList = tlvParser.getTag(TagConstants.Discretionary_Data_Tag_List);
        byte[] errorIndication = tlvParser.getTLV(TagConstants.ERROR_INDICATION);
        // Add error indication to discretionary data
        addToList(errorIndication, discretionaryData);
        for (int index = 0; index < discretionaryDataTagList.length; ) {
            String tag = tlvParser.parseTag(discretionaryDataTagList, index);
            index += tag.length();
            if (tlvParser.isTagPresent(tag)) {
                TLV = tlvParser.getTLV(tag);
                if (tlvParser.isTagPresent(TagConstants.Tag_Mapping_List)) {
                    Map<String, byte[]> tagMappingList = context.getTerminalConfiguration().getTagMappingList();
                    if (tagMappingList.containsKey(tag)) {
                        String replacingTag = CommonUtil.bytesToHex(tagMappingList.get(tag));
                        TLV = tlvParser.replaceTag(tag, replacingTag);
                    }
                }
                addToList(TLV, discretionaryData);
            }
        }
    }
    /**
     * Updates the data storage with DET (Data Exchange Terminal) data.
     * Parses and stores TLV data while updating relevant lists.
     *
     * @param syncData The byte array containing DET data to be processed.
     */
    public void updateWithDetData(byte[] syncData) {
        List<byte[]> terminalSentData = new ArrayList<>();
        String tag = tlvParser.parseTag(syncData, 0);
        terminalSentData.add(CommonUtil.hexToByteArray(tag));
        // Store LV in the TLV database if the tag is known
        if (TagConstants.isKnown(tag)) {
            tlvParser.parseAndStoreCardResponse(syncData);
        }
        // Update pending read and write lists based on received data
        if (terminalSentData.contains(dataStorage.getTagsToRead())) {
            addListToList(dataStorage.tagsToRead, dataStorage.tagsToReadYet);
        }
        if (terminalSentData.contains(dataStorage.getDataEnvelopesToWrite())) {
            addListToList(dataStorage.dataEnvelopesToWrite, dataStorage.dataEnvelopesToWriteYet);
        }
    }
}
