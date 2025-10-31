/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.Utils;

import com.payhuddle.common.Parser.TLVParser;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Utility class providing common operations and data conversions used across the application.
 */
public class CommonUtil {
    // Stores the start time for performance measurement
    private static long startTime;

    // region Bitwise Operations

    /**
     * Performs a bitwise AND operation between two byte arrays.
     *
     * @param array1 The first byte array.
     * @param array2 The second byte array.
     * @return The result of the bitwise AND operation between the two arrays.
     */
    public static byte[] bitwiseAND(byte[] array1, byte[] array2) {
        int length = Math.min(array1.length, array2.length);
        byte[] result = new byte[length];
        for (int i = 0; i < length; i++) {
            result[i] = (byte) (array1[i] & array2[i]);
        }
        return result;
    }

    /**
     * Performs a bitwise OR operation between two byte arrays.
     *
     * @param array1 The first byte array.
     * @param array2 The second byte array.
     * @return The result of the bitwise OR operation between the two arrays.
     */
    public static byte[] bitwiseOR(byte[] array1, byte[] array2) {
        int length = Math.min(array1.length, array2.length);
        byte[] result = new byte[length];
        for (int i = 0; i < length; i++) {
            result[i] = (byte) (array1[i] | array2[i]);
        }
        return result;
    }

    /**
     * Performs a bitwise NOT operation on a byte array.
     *
     * @param array The byte array.
     * @return The result of the bitwise NOT operation on the byte array.
     */
    public static byte[] bitwiseNOT(byte[] array) {
        byte[] result = new byte[array.length];
        for (int i = 0; i < array.length; i++) {
            result[i] = (byte) ~array[i];
        }
        return result;
    }

    //endregion

    // region Byte Array operations

    /**
     * Appends one byte array to another.
     *
     * @param currentData The original byte array.
     * @param tlv         The byte array to append.
     * @return A new byte array containing both concatenated arrays.
     */
    public static byte[] appendTagData(byte[] currentData, byte[] tlv) {
        byte[] newData = new byte[currentData.length + tlv.length];
        System.arraycopy(currentData, 0, newData, 0, currentData.length);
        System.arraycopy(tlv, 0, newData, currentData.length, tlv.length);
        return newData;
    }

    /**
     * Concatenates multiple byte arrays into a single byte array.
     *
     * @param arrays The byte arrays to be concatenated.
     * @return A single byte array that contains all the input arrays.
     */
    public static byte[] concatenateArrays(byte[]... arrays) {
        int totalLength = Arrays.stream(arrays).mapToInt(arr -> arr.length).sum();
        byte[] result = new byte[totalLength];
        int position = 0;
        for (byte[] array : arrays) {
            System.arraycopy(array, 0, result, position, array.length);
            position += array.length;
        }
        return result;
    }

    /**
     * Converts a byte array to a long value.
     *
     * @param b The byte array to be converted.
     * @return The long value represented by the byte array.
     */
    public static long byteArrayToLong(byte[] b) {
        return new BigInteger(1, b).longValue();
    }

    /**
     * Compares two byte arrays for equality.
     *
     * @param array1 The first byte array.
     * @param array2 The second byte array.
     * @return True if the byte arrays are equal, false otherwise.
     */
    public static boolean byteArrayEquals(byte[] array1, byte[] array2) {
        return Arrays.equals(array1, array2);
    }

    /**
     * Parses a byte array into a list of byte arrays using TLV parsing.
     *
     * @param tlvParser The parser instance used for TLV decoding.
     * @param value     The byte array to be parsed.
     * @return A list of byte arrays parsed from the input byte array.
     * @throws RuntimeException If an error occurs during parsing.
     */
    public static List<byte[]> byteArrayToList(TLVParser tlvParser, byte[] value) {
        List<byte[]> list = new ArrayList<>();
        int index = 0;
        while (index < value.length) {
            try {
                String tagStr = tlvParser.parseTag(value, index);
                byte[] tag = hexToByteArray(tagStr);
                index += (tag.length == 2) ? 1 : 2;
                if (tag.length == 6) index += 1;
                list.add(tag);
            } catch (Exception e) {
                throw new RuntimeException("Error parsing TLV at index: " + index, e);
            }
        }
        return list;
    }

    //endregion

    //region Hashing and Cryptography

    /**
     * Computes a cryptographic hash of the given byte array using the specified algorithm.
     *
     * @param algIndicator The hash algorithm indicator (e.g., "01" for SHA-1, "02" for SHA-256, etc.).
     * @param plainText    The byte array to be hashed.
     * @return The computed hash of the input byte array.
     * @throws IllegalArgumentException If the algorithm indicator is invalid.
     */
    public static byte[] computeHash(String algIndicator, byte[] plainText) {
        if (algIndicator == null || plainText == null) {
            throw new IllegalArgumentException("Input parameters cannot be null");
        }
        // Determine the algorithm to use based on the provided indicator.
        String algorithm = switch (algIndicator) {
            case "01" -> "SHA-1";
            case "02" -> "SHA-256";
            case "03" -> "SHA-512";
            default -> throw new IllegalArgumentException("Unsupported hash algorithm: " + algIndicator);
        };
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            return md.digest(plainText);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hash algorithm error: " + algorithm, e);
        }
    }
    //endregion

    //region Validation Methods

    /**
     * Determines if a given year is a leap year.
     *
     * @param year The year to check.
     * @return True if it is a leap year, false otherwise.
     */
    public static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    /**
     * Validates if the given day, month, and year form a valid date.
     *
     * @param day   The day (1-31).
     * @param month The month (1-12).
     * @param year  The year (1950-2049).
     * @return True if the date is valid, false otherwise.
     */
    public static boolean isValidDate(int day, int month, int year) {
        if (year < 1950 || year > 2049 || month < 1 || month > 12 || day < 1 || day > 31) {
            return false;
        }
        if (month == 2) {
            return day <= (isLeapYear(year) ? 29 : 28);
        }
        return !(month == 4 || month == 6 || month == 9 || month == 11) || day <= 30;
    }


    /**
     * Checks if a given string contains only numeric characters.
     *
     * @param tag The string to be checked.
     * @return True if the string contains only numeric characters, false otherwise.
     */
    public static boolean isTagNumeric(String tag) {
        for (char ch : tag.toCharArray()) {
            if (!Character.isDigit(ch)) return false;
        }
        return true;
    }

    /**
     * Checks if a given string contains only valid hexadecimal digits (compressed numeric).
     *
     * @param tag The string to be checked.
     * @return True if the string contains only hexadecimal digits, false otherwise.
     */
    public static boolean isTagCompressedNumeric(String tag) {
        for (char ch : tag.toCharArray()) {
            if (!Character.isDigit(ch) && !(ch >= 'A' && ch <= 'F') && !(ch >= 'a' && ch <= 'f')) {
                return false;
            }
        }
        return true;
    }

    //endregion

    //region Conversion

    /**
     * Converts a hexadecimal string to an integer.
     *
     * @param hexValue The hexadecimal string to be converted.
     * @return The integer value of the hexadecimal string.
     * @throws IllegalArgumentException If the hexadecimal string is invalid.
     */
    public static byte[] hexToInt(String hexValue) {
        try {
            return new byte[]{Byte.parseByte(hexValue, 16)};
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid hexadecimal string: " + hexValue);
        }
    }

    /**
     * Converts a hexadecimal string to a byte array.
     *
     * @param hexValue The hexadecimal string to be converted.
     * @return The byte array corresponding to the hexadecimal string.
     * @throws IllegalArgumentException If the hexadecimal string has an odd length.
     */
    public static byte[] hexToByteArray(String hexValue) {
        if (hexValue.length() % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have an even length");
        }
        int len = hexValue.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hexValue.charAt(i), 16) << 4)
                    + Character.digit(hexValue.charAt(i + 1), 16));
        }
        return data;
    }

    /**
     * Converts a byte array to its hexadecimal string representation.
     *
     * @param bytes The byte array to be converted.
     * @return The hexadecimal string representation of the byte array.
     */
    public static String bytesToHex(byte[] bytes) {
        if(bytes==null){
            return null;
        }
        StringBuilder hexString = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString();
    }

    /**
     * Converts a single byte to its hexadecimal string representation.
     *
     * @param b The byte to convert.
     * @return The hexadecimal string representation of the byte.
     */
    public static String byteToHex(byte b) {
        String hex = Integer.toHexString(0xff & b);
        return hex.length() == 1 ? "0" + hex : hex;
    }


    public static byte[] stringToByteArray(String s) {
        // Since each byte needs 2 characters, the array should be half the string length
        if (s.length() % 2 != 0) {
            throw new IllegalArgumentException("String length must be even");
        }

        byte[] array = new byte[s.length() / 2];

        for (int i = 0; i < s.length(); i += 2) {
            // Convert each pair of characters to one byte
            array[i / 2] = (byte) Integer.parseInt(s.substring(i, i + 2));
        }

        return array;
    }
    //endregion

    //region Random and Time Operations

    /**
     * Generates a 4-byte random number.
     *
     * @return A byte array representing the generated random number.
     */
    public static byte[] generateUN() {
        byte[] random = new byte[4];
        new Random().nextBytes(random);
        return random;
    }


    /**
     * Measures the time taken for a 1-second sleep operation.
     *
     * @return The time taken in microseconds.
     * @throws InterruptedException If the thread is interrupted during sleep.
     */
    public static long computeTimeTaken() throws InterruptedException {
        long startTime = System.nanoTime() / 1000;
        Thread.sleep(1000);
        long endTime = System.nanoTime() / 1000;
        long timeTaken = endTime - startTime;
        return timeTaken;
    }

    /**
     * Starts a timer for performance measurement.
     *
     * @return The start time in milliseconds.
     */
    public static long startTimer() {
        startTime = System.currentTimeMillis();
        return startTime;
    }

    /**
     * Stops the timer and returns the elapsed time.
     *
     * @return The elapsed time in milliseconds.
     */
    public static long stopTimer() {
        return System.currentTimeMillis() - startTime;
    }


    //endregion

    public static long amountBytetoLong(byte[] inBuffer) {
        String str1 = bytesToHex(inBuffer);
        str1 = str1.replace(",", "");
        str1 = str1.replaceAll("\\s", "");
        long l = Long.parseLong(str1, 10);
        return l;
    }

    public static byte[] incrementCMC(byte[] cmc) {
        cmc[1] += 1;
        return cmc;
    }
}