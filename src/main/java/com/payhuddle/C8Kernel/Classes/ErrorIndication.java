/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Classes;



/**
 * The ErrorIndication class represents the error indication data structure.
 * It holds error-related data at different levels and status words to indicate errors in the kernel's process.
 */

public class ErrorIndication {
    // Error levels and status words
    public byte L1;  // Error Level 1

    public byte getL1() {
        return L1;
    }

    public void setL1(byte l1) {
        L1 = l1;
    }

    public byte getL2() {
        return L2;
    }

    public void setL2(byte l2) {
        L2 = l2;
    }

    public byte getL3() {
        return L3;
    }

    public void setL3(byte l3) {
        L3 = l3;
    }

    public byte[] getSW() {
        return SW;
    }

    public void setSW(byte[] SW) {
        this.SW = SW;
    }

    public byte getMsgOnError() {
        return MsgOnError;
    }

    public void setMsgOnError(byte msgOnError) {
        MsgOnError = msgOnError;
    }

    public byte L2;  // Error Level 2
    public byte L3;  // Error Level 3
    public byte[] SW = new byte[2];  // Status Words
    public byte MsgOnError;  // Message to indicate error
}
