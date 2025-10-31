/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Classes;

import com.payhuddle.C8Kernel.Constants.TagConstants;

import java.util.ArrayList;
import java.util.List;

/**
 * The DataRecord class handles the addition of tags to data record tags.
 * It adds predefined tags related to transaction and application data into a list,
 * and then stores them in a DataStorage object.
 */
public class DataRecord {
    /**
     * Adds tags to the DataRecordTags in DataStorage.
     * This method initializes a list of predefined tags and stores them in the DataStorage object.
     */
    public static void dataRecordsTag() {
        List<String> tags = new ArrayList<>();
        tags.add(TagConstants.AMOUNT_AUTH_NUMERIC);
        tags.add(TagConstants.AMOUNT_OTHER_NUMERIC);
        tags.add(TagConstants.APPLICATION_CRYPTOGRAM);
        tags.add(TagConstants.AIP);
        tags.add(TagConstants.APPLICATION_EXP_DATE);
        tags.add(TagConstants.APPLICATION_LABEL);
        tags.add(TagConstants.PAN);
        tags.add(TagConstants.PAN_SEQ_NUMBER);
        tags.add(TagConstants.APP_PREFERRED_NAME);
        tags.add(TagConstants.ATC);
        tags.add(TagConstants.APP_USAGE_CONTROL);
        tags.add(TagConstants.TERMINAL_APP_VERSION_NUMBER);
        tags.add(TagConstants.AUTHENTICATED_APP_DATA);
        tags.add(TagConstants.CARD_CAPABILITIES_INFORMATION);
        tags.add(TagConstants.CID);
        tags.add(TagConstants.CVM_RESULTS);
        tags.add(TagConstants.DF_NAME);
        tags.add(TagConstants.IFD_SERIAL_NUMBER);
        tags.add(TagConstants.IAD);
        tags.add(TagConstants.IADMAC);
        tags.add(TagConstants.ISSUER_CODE_TABLE_INDEX);
        tags.add(TagConstants.PAYMENT_ACCOUNT_REFERENCE);
        tags.add(TagConstants.TERMINAL_CAPABILITIES);
        tags.add(TagConstants.TERMINAL_COUNTRY_CODE);
        tags.add(TagConstants.TERMINAL_TYPE);
        tags.add(TagConstants.TVR);
        tags.add(TagConstants.TOKEN_REQUEST_ID);
        tags.add(TagConstants.TRACK2);
        tags.add(TagConstants.TRANS_CURRENCY_EXP);
        tags.add(TagConstants.TRANSACTION_DATE);
        tags.add(TagConstants.TRANSACTION_TYPE);
        tags.add(TagConstants.UN);

        // Initialize DataStorage and set the data record tags
        DataStorage ds = new DataStorage();
        ds.setDataRecordTags(tags); // Setting the tags to DataStorage
    }
}
