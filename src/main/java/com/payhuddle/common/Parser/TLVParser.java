/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.common.Parser;
import com.payhuddle.DPASConnectCTL.Utils.CommonUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * TLVParser class to handle parsing and storing of TLV (Tag-Length-Value) data.
 */
public class TLVParser {
    private final TreeMap<String, byte[]> tags = new TreeMap<>();
    private boolean isConstructed = false;

    /**
     * Sets the tags value by adding them to the existing tag map.
     *
     * @param tag Map of tags to be set
     * @return Updated tag map
     */
    private TreeMap<String, byte[]> SetAllTags(TreeMap<String, byte[]> tag) {
        tags.putAll(tag);
        return tag;
    }

    /**
     * Sets the value of a particular tag.
     *
     * @param tag   Tag to be set
     * @param value Value to be associated with the tag
     * @return Previous value associated with the tag
     */
    public byte[] setTag(String tag, byte[] value) {
        byte[] result = tags.get(tag);
        if (result != null && result.length > 0) {
            tags.remove(tag);
        }
        tags.put(tag, value);
        return result;
    }

    /**
     * Retrieves the value associated with a particular tag.
     *
     * @param tag Tag whose value is to be retrieved
     * @return Value associated with the tag
     */
    public byte[] getTag(String tag) {
        return tags.get(tag);
    }

    /**
     * Checks if a particular tag is present in the tag map.
     *
     * @param tag Tag to be checked
     * @return True if the tag is present, false otherwise
     */
    public boolean isTagPresent(String tag) {
        return tags.containsKey(tag);
    }

    /**
     * Parses and stores the card response in TLV format.
     *
     * @param data Card response data
     * @return True if parsing and storing are successful, false otherwise
     */
    public boolean parseAndStoreCardResponse(byte[] data) {
        TreeMap<String, byte[]> tlvs = new TreeMap<>();
        try {
            if (data == null || data.length == 0) {
                return false;
            }
            int index = 0;
            while (index < data.length) {
                // Parse Tag
                String tag = parseTag(data, index);
                if (tag == null) {
                    return false;
                }
                index += (tag.length() == 2) ? 1 : 2;
                if (index >= data.length) {
                    return false;
                }
                if (tag.length() == 6) {
                    index += 1;
                }
                if (index >= data.length) {
                    return false;
                }

                // Parse Length
                int[] lengthAndBytes = parseLength(data, index);
                int length = lengthAndBytes[0];
                index += lengthAndBytes[1];
                if (index + length > data.length) {
                    return false;
                }
                // Parse Value
                byte[] value = new byte[length];
                System.arraycopy(data, index, value, 0, length);

                index += length;
                // Check if constructed and parse recursively
                if (isConstructed) {
                    if (!parseAndStoreCardResponse(value)) {
                        return false;
                    }
                    tlvs.putAll(tlvs);
                    SetAllTags(tlvs);
                }
                tlvs.put(tag, value);
                SetAllTags(tlvs);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Parses a 3-byte tag from the data array.
     *
     * @param data  Data array containing the tag
     * @param index Current index in the data array
     * @return Parsed tag as a string
     */
    public String parseTag(byte[] data, int index) {
        isConstructed = (data[index] & (byte) 0x20) == (byte) 0x20;
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%02X", data[index]));
        if ((data[index] & 0x1F) == 0x1F) {
            index++;
            sb.append(String.format("%02X", data[index]));
            if ((data[index] & 0x80) == 0x80) {
                index++;
                sb.append(String.format("%02X", data[index]));
            }
        }
        return sb.toString();
    }

    /**
     * Parses the length of a tag.
     *
     * @param data  Data array containing the length
     * @param index Current index in the data array
     * @return Array containing length and number of bytes used for length
     */
    public int[] parseLength(byte[] data, int index) {
        int length = data[index] & 0xFF;
        int lengthBytes = 1;
        if ((length & 0x80) == 0x80) {
            int numLengthBytes = length & 0x7F;
            length = 0;
            lengthBytes += numLengthBytes;
            for (int i = 0; i < numLengthBytes; i++) {
                length = (length << 8) + (data[index + 1 + i] & 0xFF);
            }
        }
        return new int[]{length, lengthBytes};
    }

    /**
     * Retrieves the TLV-coded data for a particular tag.
     *
     * @param tag Tag whose TLV data is to be retrieved
     * @return TLV data for the tag
     */
    public byte[] getTLV(String tag) {
        if (!isTagPresent(tag)) {
            return CommonUtils.hexToByteArray(tag.concat("00"));
        } else {
            if (getTag(tag) == null) {
                return tag.concat("00").getBytes();
            } else {
                byte[] value = getTag(tag);
                byte[] tagBytes = CommonUtils.hexToByteArray(tag);
                byte[] tagLengthValue = new byte[tagBytes.length + 1 + value.length];
                System.arraycopy(tagBytes, 0, tagLengthValue, 0, tagBytes.length);
                tagLengthValue[tagBytes.length] = (byte) value.length;
                System.arraycopy(value, 0, tagLengthValue, tagBytes.length + 1, value.length);
                return tagLengthValue;
            }
        }
    }

    /**
     * Replaces an old tag with a new tag in the TLV data.
     *
     * @param oldTag Tag to be replaced
     * @param newTag Tag to replace with
     * @return Modified TLV data with the new tag
     */
    public byte[] replaceTag(String oldTag, String newTag) {
        byte[] value = getTag(oldTag);
        byte[] tag = newTag.getBytes();
        byte[] tagLengthValue = new byte[tag.length + value.length + 1];
        System.arraycopy(tag, 0, tagLengthValue, 0, tag.length);
        tagLengthValue[tag.length] = (byte) value.length;
        System.arraycopy(value, 0, tagLengthValue, tag.length + 1, value.length);
        return tagLengthValue;
    }

    public List<String> makeTLV(byte[] data) {
        List<String> tlvList = new ArrayList<>();
        for (int index = 0; index < data.length; index++) {

            String tag = parseTag(data, index);
            index += (tag.length() == 2) ? 1 : 2;
            if (tag.length() == 6) {

                index += 1;
            }
            // Parse Length
            int[] lengthAndBytes = parseLength(data, index);
            int length = lengthAndBytes[0];
            index += lengthAndBytes[1];
            byte[] value = new byte[length];
            System.arraycopy(data, index, value, 0, length);
            String valueString = CommonUtils.bytesToHex(value);
            setTag(tag, value);
            String tlvString = tag.concat(String.valueOf(length)).concat(valueString);
            tlvList.add(tlvString);

        }
        return tlvList;
    }
    public int getLength(String tag) {
        int length = 0;
        byte[] value = getTag(tag);
        if (value != null) {
            length = value.length;
        }
        return length;

    }
    
    /**
     * Updates the value of a tag. This method is an alias for setTag for consistency.
     *
     * @param tag   Tag to be updated
     * @param value New value to be associated with the tag
     * @return Previous value associated with the tag
     */
    public byte[] updateTag(String tag, byte[] value) {
        return setTag(tag, value);
    }
}
