/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.Signals;

import com.payhuddle.C8Kernel.Context.C8Kernel;

public class Signal {

    // Static variables for actSignal and dETSignal
    public static byte[] actSignal;
    public static byte[] dETSignal;

    /**
     * Retrieves the current actSignal.
     *
     * @return actSignal byte array
     */
    public static byte[] getACTSignal() {
        return actSignal;
    }

    /**
     * Sets the actSignal value.
     *
     * @param actSignal byte array to be set
     */
    public static void setActSignal(byte[] actSignal) {
        Signal.actSignal = actSignal;
    }

    /**
     * Returns the input data as DEK signal.
     *
     * @param data Input byte array
     * @return The same input byte array as DEK signal
     */
    public static byte[] DEKSignal(byte[] data) {
        return data;
    }

    /**
     * Returns the input data as MSG signal.
     *
     * @param data Input byte array
     * @return The same input byte array as MSG signal
     */
    public static byte[] sendMSG(byte[] data) {
        return data;
    }

    /**
     * Sends an OUT signal using the provided C8Kernel and data.
     *
     * @param context context instance for managing the signal
     * @param data    byte array representing the signal data
     */
    public static void sendOUT(C8Kernel context, byte[] data) {
        context.sendSignalData(data);
    }

    /**
     * Retrieves the current dETSignal.
     *
     * @return dETSignal byte array
     */
    public static byte[] getDETSignal() {
        return dETSignal;
    }

    /**
     * Sets the dETSignal value.
     *
     * @param dETSignal byte array to be set
     */
    public static void setDETSignal(byte[] dETSignal) {
        Signal.dETSignal = dETSignal;
    }

    /**
     * Sets the actSignal using the provided byte array.
     *
     * @param data byte array to set actSignal
     */
    public void ACTSignal(byte[] data) {
        setActSignal(data);
    }

    /**
     * Sets the dETSignal using the provided byte array.
     *
     * @param data byte array to set dETSignal
     */
    public void DETSignal(byte[] data) {
        setDETSignal(data);
    }
}
