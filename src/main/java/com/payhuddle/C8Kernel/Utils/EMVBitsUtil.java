/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author: Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.Utils;

import com.payhuddle.common.Parser.TLVParser;

/**
 * Utility class for manipulating EMV bits. Provides methods for setting, resetting,
 * checking, and performing bitwise operations on byte arrays.
 */
public class EMVBitsUtil {
    private final byte[] data;
    private final TLVParser tlvParser;

    /**
     * Constructs an EMVBitsUtil instance with a given TLVParser and data array.
     *
     * @param tlvParser The TLVParser instance used for tag parsing.
     * @param data      The byte array representing the EMV data.
     */
    public EMVBitsUtil(TLVParser tlvParser, byte[] data) {
        this.data = data;
        this.tlvParser = tlvParser;
    }

    /**
     * Returns the byte array of EMV data.
     *
     * @return The byte array representing the EMV data.
     */
    public byte[] getData() {
        return data;
    }

    /**
     * Sets a specific bit in the data array at the specified byte and bit positions.
     *
     * @param tag          The tag to be set.
     * @param bytePosition The byte index (1-based) where the bit should be set.
     * @param bitPosition  The bit index (1-based) within the byte to be set.
     * @throws ArrayIndexOutOfBoundsException if bitPosition is outside 1-8.
     */
    public void setBit(String tag, int bytePosition, int bitPosition) {
        bytePosition = bytePosition - 1;  // Convert to 0-based index
        // Ensure that the bitPosition is within the valid range (1-8)
        if (bitPosition <= 8 && bitPosition >= 1) {
            // Set the specific bit by applying a bitwise OR operation
            data[bytePosition] |= (1 << bitPosition-1);  // Set the bit at the specified position
        } else {
            throw new ArrayIndexOutOfBoundsException("bit should be mentioned between 1-8");
        }
        tlvParser.setTag(tag, data);

    }

    /**
     * Resets a specific bit in the data array at the specified byte and bit positions.
     *
     * @param tag          The tag to be set.
     * @param bytePosition The byte index (1-based) where the bit should be reset.
     * @param bitPosition  The bit index (1-based) within the byte to be reset.
     * @throws ArrayIndexOutOfBoundsException if bitPosition is outside 1-8.
     */
    public void resetBit(String tag, int bytePosition, int bitPosition) {
        bytePosition = bytePosition - 1;  // Convert to 0-based index
        // Ensure that the bitPosition is within the valid range (1-8)
        if (bitPosition <= 8 && bitPosition >= 1) {
            // Reset the specific bit by applying a bitwise AND with the complement
            data[bytePosition] &= ~(1 << bitPosition-1);  // Clear the bit at the specified position
        } else {
            throw new ArrayIndexOutOfBoundsException("bit should be mentioned between 1-8");
        }
        tlvParser.setTag(tag, data);
    }

    /**
     * Performs a bitwise AND operation on a specific byte in the data array.
     *
     * @param bytePosition The byte index (1-based) to perform the AND operation.
     * @param andValue     The value to AND with the byte at the specified position.
     * @throws ArrayIndexOutOfBoundsException if the bytePosition is out of bounds.
     */
    public void andOperator(int bytePosition, byte andValue) {
        // Ensure that the bytePosition is within bounds
        if (data.length < bytePosition) {
            throw new ArrayIndexOutOfBoundsException("Wrong byte position mentioned, available length of byte is " + data.length);
        }
        // Apply the bitwise AND operation
        data[bytePosition] = (byte) (data[bytePosition] & andValue);
    }

    /**
     * Performs a bitwise OR operation on a specific byte in the data array.
     *
     * @param bytePosition The byte index (1-based) to perform the OR operation.
     * @param orValue      The value to OR with the byte at the specified position.
     * @throws ArrayIndexOutOfBoundsException if the bytePosition is out of bounds.
     */
    public void orOperator(int bytePosition, byte orValue) {
        // Ensure that the bytePosition is within bounds
        if (data.length < bytePosition) {
            throw new ArrayIndexOutOfBoundsException("Wrong byte position mentioned, available length of byte is " + data.length);
        }
        // Apply the bitwise OR operation
        data[bytePosition] = (byte) (data[bytePosition] | orValue);
    }

    /**
     * Checks if a specific bit is set (1) or not (0) in the data array at the specified byte and bit positions.
     *
     * @param bytePosition The byte index (1-based) where the bit should be checked.
     * @param bitPosition  The bit index (1-based) within the byte to be checked.
     * @return True if the bit is set (1), false if it is not set (0).
     */
    public boolean checkBit(int bytePosition, int bitPosition) {
        // Ensure the bit position is valid
        int results = this.data[bytePosition - 1] >> (bitPosition - 1);  // Shift the bit to the right
        int result = results & 1;  // Isolate the least significant bit
        return result != 0;  // Return true if the bit is set (1), false if not
    }

    /**
     * Sets a specific bit in the destination byte array based on the value of a specific bit in the source byte array.
     *
     * @param tag           The tag to be set.
     * @param dest          The destination byte array where the bit will be set.
     * @param destByteIndex The byte index (1-based) in the destination array where the bit will be set.
     * @param destBitIndex  The bit index (1-based) in the destination byte to be set.
     * @param src           The source byte array to retrieve the bit from.
     * @param srcByteIndex  The byte index (1-based) in the source array from which the bit will be read.
     * @param srcBitIndex   The bit index (1-based) in the source byte to be read.
     */
    public void setBit(String tag, byte[] dest, int destByteIndex, int destBitIndex, byte[] src, int srcByteIndex, int srcBitIndex) {
        // Get the bit value from the source byte array
        boolean bitValue = (src[srcByteIndex - 1] & (1 << srcBitIndex)) != 0;
        // Set or clear the bit in the destination byte array
        if (bitValue) {
            dest[destByteIndex - 1] |= (1 << destBitIndex);  // Set the bit at the specified position
        }
        tlvParser.setTag(tag, dest);
    }
}