/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Constants;

public class StatusConstant {
    public static final byte SUCCESS = 0x00;
    public static final byte CAPKMISSING = 0x01;

    //Error Indication
    //NEXT Command
    public static final byte READRECORD = 0x00;
    public static final byte READDATA = 0x01;
    public static final byte NONE = 0x02;
    public static final byte NO_ENTRY_POINT =0x24 ;

    /* L1 Error Indication */
    public static final byte L1OK = 0x00;
    public static final byte TIMEOUTERROR = 0x01;
    public static final byte TRANSMISSIONERROR = 0x02;
    public static final byte PROTOCOLERROR = 0x03;

    /* L2 Error Indication */
    public static final byte OK = 0x00;
    public static final byte CARDDATAMISSING = 0x01;
    public static final byte STATUSBYTES = 0x03;
    public static final byte PARSINGERROR = 0x04;
    public static final byte CARDDATAERROR = 0x06;
    public static final byte TERMINALDATAERROR = 0x0F;
    public static final byte DECRYPTIONFAILED = 0x10;
    public static final byte IAD_MAC_FAILED = 0x12;

    /* L3 Error Indication */
    public static final byte EDA_MAC_FAILED = 0x13;
    public static final byte MSG_FAILED = 0x14;    // Output Parameter Set
    public static final byte EI_NA = (byte) 0xFF;
    public static final byte TIMEOUT = 0x01;
    public static final byte TRANSACTION_DATA_MISSING = 0x03;
    /* Byte 1- Status Output Parameter Set 9F8210*/
    public static final byte APPROVED = 0x10;
    public static final byte DECLINED = 0x20;
    public static final byte ONLINEREQUEST = 0x30;
    public static final byte ENDAPPLICATION = 0x40;
    public static final byte SELECTNEXT = 0x50;
    public static final byte TRYANOTHERINTERFACE = 0x60;
    public static final byte TRYAGAIN = 0x70;
    public static final byte OPS_NA = (byte) 0xF0;
    /*Byte 2- START Output Parameter Set 9F8210*/
    public static final byte STARTA = 0x00;
    public static final byte STARTB = 0x10;
    public static final byte STARTC = 0x20;
    public static final byte STARTD = 0x30;
    /* Byte 4- CVM */
    public static final byte NOCVM = 0x00;
    public static final byte OBTAINSIGNATURE = 0x10;
    public static final byte ONLINEPIN = 0x20;
    public static final byte CONFIRMATIONCODEVERIFIED = 0x30;
    /* Byte 6- Alternate Interface preference */
    public static final byte CONTACTCHIP = 0x10;
    public static final byte MAGSTRIPE = 0x20;
    /* Byte 7-Field Off Request*/
    public static final byte FIELDOFF = (byte) 0xFF;
    //Reference Control Parameter
    //AC Type
    public static final byte AAC = 0x00;
    public static final byte TC = 0x40;
    public static final byte ARQC = (byte) 0x80;
    public static final byte RFU = (byte) 0xC0;    //UIRD - MSG IDENTIFIER
    public static final byte CARD_READ_OK = 0x17;
    public static final byte TRY_AGAIN = 0x21;
    public static final byte UIRD_APPROVED = 0x03;
    public static final byte APPROVED_SIGN = 0x1A;
    public static final byte UIRD_DECLINED = 0x07;
    public static final byte TRY_ANOTHER_INTERFACE = 0x18;
    public static final byte ERROR_OTHER_CARD = 0x1C;
    public static final byte INSERT_CARD = 0x1D;
    public static final byte SEE_PHONE = 0x20;
    public static final byte AUTHORISING_PLEASE_WAIT = 0x1B;
    public static final byte CLEAR_DISPLAY = 0x1E;
    public static final byte UIRD_NA = (byte) 0xFF;    //UIRD - STATUS
    public static final byte NOT_READY = 0x00;
    public static final byte IDLE = 0x01;
    public static final byte READY_TO_READ = 0x02;
    public static final byte PROCESSING = 0x03;
    public static final byte CARD_READ_SUCCESSFULLY = 0x04;
    public static final byte PROCESSING_ERROR = 0x05;

    //UIRD - Value Qualifier
    public static final byte UIRD_NONE = 0x00;
    public static final byte AMOUNT = 0x10;
    public static final byte BALANCE = 0x20;    //Kernel Decision
    public static final byte DECLINE = 0x00;
    public static final byte ACCEPT = 0x40;
    public static final byte ONLINE = (byte) 0x80;
    public static final byte READ = 0x00;
    public static final byte WRITE = 0x01;

    public static final byte ISSUER_CERT_FAILED = 0x21;
    public static final byte ICC_CERT_FAILED = 0x22;

    public static final byte NULL_VALUE =0x23 ;
}
