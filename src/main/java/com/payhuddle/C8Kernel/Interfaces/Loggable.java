/**
 * Copyright (C) 2022 by PayHuddle Solutions Pvt Ltd.                       *
 * *
 * This file is part of the emv Kernel										*
 *
 * @file Loggable.java
 * This contains the structures for the kernel which are required to perform the payment transaction.
 *
 * @author Saravanan K
 */

package com.payhuddle.C8Kernel.Interfaces;

/**
 * Loggable interface
 */
public interface Loggable {
    /**
     * To log the bytes
     * @param data
     */
    void logBytes(byte[] data);

    /**
     * To log the string
     * @param str
     */
    void logString(String str);

    /**
     * To log the single byte
     * @param str
     */
    void logByte(byte str);
}
