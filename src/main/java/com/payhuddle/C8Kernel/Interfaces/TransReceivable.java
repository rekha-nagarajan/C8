/**
 * Copyright (C) 2022 by PayHuddle Solutions Pvt Ltd.                       *
 * *
 * This file is part of the emv Kernel										*
 *
 * @file TransReceivable.java
 * This contains the structures for the kernel which are required to perform the payment transaction.
 *
 * @author Saravanan K
 */

package com.payhuddle.C8Kernel.Interfaces;

import javax.smartcardio.CardException;

/**
 * TransReceivable interface
 */
public interface TransReceivable {
    /**
     * To connect the reader
     */
    void connect();

    /**
     * To send the command and receive responseList
     *
     * @param command
     * @return
     */
    byte[] transceive(byte[] command);

    /**
     * To disconnect the reader connection
     */
    void disconnect();

    /**
     * To check whether the card is present or not
     *
     * @return
     */
    boolean isCardPresent() throws CardException;

}