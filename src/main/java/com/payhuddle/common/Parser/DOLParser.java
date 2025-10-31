/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Parser;
import com.payhuddle.DPASConnectCTL.Utils.CommonUtils;

import java.util.Arrays;

/**
 * To DOL Parser
 *
 * Ref EMV4.4 Book-3 Application Specification
 * 5.4 Rules for using Data Object List
 * Pg no:42
 */
public class DOLParser {
    private TLVParser tlvParser;
    public DOLParser(TLVParser tlvParser) {
        this.tlvParser=tlvParser;
    }

    /**
     * To format the dol information by retrieving the tag data from the stored list
     *
     * @param dol Dol data
     * @return byte[] array of the outBuffer generated
     */
    public  byte[] formatDOL(byte[] dol) {

        int dolSize = dol.length;
        byte[] outBuffer = new byte[256];
        int outSize = 0;
        int index = 0;
        while (index < dolSize) {
            String tag;
            int size;
            byte[] findData;
            int findSize;
            int sizeToCopy;
            while (index < dolSize && (dol[index] == 0x00 || dol[index] == (byte) 0xFF)) {
                index++;
            }
            // if index is greater dhan dolSize
            if (index >= dolSize) {
                break;
            }
            // Parse Tag
            tag = tlvParser.parseTag(dol, index);
            index += (tag.length() == 2) ? 1 : 2;
            if (tag.length() == 6) {

                index += 1;
            }
            // Parse Length
            int[] lengthAndBytes = tlvParser.parseLength(dol, index);
            size = lengthAndBytes[0];
            index += lengthAndBytes[1];
            // Retrieve the data for the tag
            findData = tlvParser.getTag(tag);

            findSize = findData == null ? 0 : findData.length;

            sizeToCopy = Math.min(findSize, size);

            if (findData != null) {
                // If the original size of tag (findSize) is more than the requested size
                // then strip the left most bytes if numeric or else right most
                // Based on 5.4 Rules for Data Object List Book 3 version 4.4
                System.arraycopy(findData, 0, outBuffer, outSize, sizeToCopy);

                // if the requested size is more then fill with leading 0 if numeric or trailing FF
                if (size > findSize) {
                    //if Tag is Numeric then array fills with 00
                    if (CommonUtils.isTagNumeric(tag)) {
                        Arrays.fill(outBuffer, outSize + sizeToCopy, outSize + size, (byte) 0x00);
                    }
                    // if Tag is CompressedNumeric then array fills with FF
                    else if (CommonUtils.isTagCompressedNumeric(tag)) {
                        Arrays.fill(outBuffer, outSize + sizeToCopy, outSize + size, (byte) 0xFF);
                    }
                    // else array fills with 00
                    else {
                        Arrays.fill(outBuffer, outSize + sizeToCopy, outSize + size, (byte) 0x00);
                    }
                }
            } else {
                // if not data then fill it with 0
                Arrays.fill(outBuffer, outSize, outSize + size, (byte) 0x00);
            }
            outSize += size;
        }
        return Arrays.copyOf(outBuffer, outSize);
    }
}
