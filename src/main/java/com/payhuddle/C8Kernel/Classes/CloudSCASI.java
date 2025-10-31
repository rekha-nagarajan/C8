/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.Classes;
import java.util.ArrayList;
import java.util.List;
/**
 * The CloudSCASI class holds constants and provides a method to get the list of supported SCASI values.
 */
public class CloudSCASI {
    // Constant BDH value
    public static final byte BDH = 0x00;
    // Constant BDH1 value
    public static final byte BDH1 = (byte) 0x88;
    /**
     * Returns a list containing the supported SCASI values.
     *
     * @return a list of SCASI values
     */
    public static List<Byte> cloudSCASIList() {
        List<Byte> scasiList = new ArrayList<>();
        scasiList.add(BDH);
        scasiList.add(BDH1);
        return scasiList;
    }
}