/*
 * Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 * Author : Rekha Nagarajan
 *
 */

package com.payhuddle.C8Kernel.Constants;

public class C8CloudConstant {
    public static final byte SUCCESS = 0x00;
    public static final byte CAPKMISSING = 0x01;

    //Error Indication
    //NEXT Command
    public static final byte READRECORD = 0x00;
    public static final byte READDATA = 0x01;
    public static final byte NONE = 0x02;

    /* L1 Error Indication */
    public static byte L1OK = 0x00;
    public static byte TIMEOUTERROR = 0x01;
    public static byte TRANSMISSIONERROR = 0x02;
    public static byte PROTOCOLERROR = 0x03;

    /* L2 Error Indication */
    public static byte OK = 0x00;
    public static byte CARDDATAMISSING = 0x01;
    public static byte STATUSBYTES = 0x03;
    public static byte PARSINGERROR = 0x04;
    public static byte CARDDATAERROR = 0x06;
    public static byte TERMINALDATAERROR = 0x0F;
    public static byte DECRYPTIONFAILED = 0x10;
    public static byte IAD_MAC_FAILED = 0x12;

    /* L3 Error Indication */
    public static byte EDA_MAC_FAILED = 0x13;
    public static byte MSG_FAILED = 0x14;    // Output Parameter Set
    public static byte EI_NA = (byte) 0xFF;
    public static byte TIMEOUT = 0x01;
    public static byte TRANSACTION_DATA_MISSING = 0x03;
    /* Byte 1- C8CloudConstant Output Parameter Set 9F8210*/
    public static byte APPROVED = 0x10;
    public static byte DECLINED = 0x20;
    public static byte ONLINEREQUEST = 0x30;
    public static byte ENDAPPLICATION = 0x40;
    public static byte SELECTNEXT = 0x50;
    public static byte TRYANOTHERINTERFACE = 0x60;
    public static byte TRYAGAIN = 0x70;
    public static byte OPS_NA = (byte) 0xF0;
    /*Byte 2- START Output Parameter Set 9F8210*/
    public static byte STARTA = 0x00;
    public static byte STARTB = 0x10;
    public static byte STARTC = 0x20;
    public static byte STARTD = 0x30;
    /* Byte 4- CVM */
    public static byte NOCVM = 0x00;
    public static byte OBTAINSIGNATURE = 0x10;
    public static byte ONLINEPIN = 0x20;
    public static byte CONFIRMATIONCODEVERIFIED = 0x30;
    /* Byte 6- Alternate Interface preference */
    public static byte CONTACTCHIP = 0x10;
    public static byte MAGSTRIPE = 0x20;
    /* Byte 7-Field Off Request*/
    public static byte FIELDOFF = (byte) 0xFF;
    //Reference Control Parameter
    //AC Type
    public static byte AAC = 0x00;
    public static byte TC = 0x40;
    public static byte ARQC = (byte) 0x80;
    public static byte RFU = (byte) 0xC0;    //UIRD - MSG IDENTIFIER
    public static byte CARD_READ_OK = 0x17;
    public static byte TRY_AGAIN = 0x21;
    public static byte UIRD_APPROVED = 0x03;
    public static byte APPROVED_SIGN = 0x1A;
    public static byte UIRD_DECLINED = 0x07;
    public static byte TRY_ANOTHER_INTERFACE = 0x18;
    public static byte ERROR_OTHER_CARD = 0x1C;
    public static byte INSERT_CARD = 0x1D;
    public static byte SEE_PHONE = 0x20;
    public static byte AUTHORISING_PLEASE_WAIT = 0x1B;
    public static byte CLEAR_DISPLAY = 0x1E;
    public static byte UIRD_NA = (byte) 0xFF;    //UIRD - STATUS
    public static byte NOT_READY = 0x00;
    public static byte IDLE = 0x01;
    public static byte READY_TO_READ = 0x02;
    public static byte PROCESSING = 0x03;
    public static byte CARD_READ_SUCCESSFULLY = 0x04;
    public static byte PROCESSING_ERROR = 0x05;

    //UIRD - Value Qualifier
    public static byte UIRD_NONE = 0x00;
    public static byte AMOUNT = 0x10;
    public static byte BALANCE = 0x20;    //Kernel Decision
    public static byte DECLINE = 0x00;
    public static byte ACCEPT = 0x40;
    public static byte ONLINE = (byte) 0x80;
    public static byte READ = 0x00;
    public static byte WRITE = 0x01;

    public static byte ISSUER_CERT_FAILED = 0x21;
    public static byte ICC_CERT_FAILED = 0x22;



}
