/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.KernelSteps.CommonProcess;

import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataStorage;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Context.C8Kernel;

import com.payhuddle.C8Kernel.Utils.ErrorUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Classes.DataObject;

public class CommonProcess extends KernelHandler {
    private ErrorUtil errorUtil;
    private C8Kernel context;
    private DataStorage dataStorage;
    private DataObject dataObject;

    /**
     * Decreases the Crypto Read Record Counter by a specified delta value.
     *
     * @param delta the value to subtract from the Crypto Read Record Counter
     */
    public void updateCryptoReadRecordCounter(int delta) {
        //Crypto Read Record Counter := Crypto Read Record Counter - 1
        int counter = dataObject.getCryptoReadRecordCounter();
        counter -= delta;
        dataObject.setCryptoReadRecordCounter((byte) counter);
    }

    /**
     * Processes the decrypted response and updates the Crypto Read Record Counter.
     * If the response is valid (length > 1 and starts with '70'), the response is
     * parsed and stored. If parsing is successful, the counter is decremented.
     * Otherwise, a parsing error is indicated.
     *
     * @param decryptResponse the decrypted response byte array
     */
    public void recordDecrypted(byte[] decryptResponse, C8Kernel context) {
        dataObject = context.getDataObject();
        errorUtil = context.getErrorUtil();
        //Length of Record > 1 AND response[0] = '70'
        if (decryptResponse.length > 1 && decryptResponse[0] == (byte) 0x70) {
            //Crypto Read Record Counter := Crypto Read Record Counter - 1
            boolean parsingResult = context.getTlvParser().parseAndStoreCardResponse(decryptResponse);
            if (parsingResult) {

                updateCryptoReadRecordCounter(1);
            } else {
                errorUtil.s202122232425E(context, StatusConstant.PARSINGERROR);
            }

        } else {
            errorUtil.s202122232425E(context, StatusConstant.PARSINGERROR);
        }
    }

    /**
     * Processes a decrypted read data response. If the tag (T) from the response
     * is in the list of tags to validate, it is removed from that list and the
     * response is added to the data to be sent. Otherwise, the Read Data Status is cleared.
     *
     * @param decryptResponse the decrypted read data response byte array
     */
    public void readDataResponseDecrypted(byte[] decryptResponse) {

        //T := Tag T in Decrypted Read Data Response[1:3]
        String tag = new String(decryptResponse, 0, 3);

        //Included In List
        //if List contains ListItem returns true
        if (dataStorage.getReadDataTagsToValidateYet().contains(tag)) {
            // RemoveFromList(T, Read Data Tags To Validate Yet)
            dataStorage.getReadDataTagsToValidateYet().remove(tag);
            //AddToList(Decrypted Read Data Response, Data To Send)
            ListHandlingUtil.addToList(decryptResponse, dataStorage.dataToSend);
            dataStorage.setDataToSend(dataStorage.dataToSend);
        } else {
            //CLEAR 'Completed' in Read Data Status
            dataStorage.setReadDataStatus((byte) 0x00);
        }

        updateCryptoReadRecordCounter(1);
    }

    /**
     * Handles the scenario where decryption fails. An error is indicated
     * with the status DECRYPTION FAILED.
     */
    public void decryptionFailed(C8Kernel context, ErrorUtil errorUtil) {
        /**
         * 'L2' in Error Indication := DECRYPTION FAILED
         */
        errorUtil.s202122232425E(context, StatusConstant.DECRYPTIONFAILED);
    }

    /**
     * Handles the scenario where a message processing fails. The Read Data Status
     * is cleared and the Crypto Read Record Counter is decremented.
     */
    public void messageFailed() {
        //CLEAR 'Completed' in Read Data Status
        dataStorage.setReadDataStatus((byte) 0x00);
        updateCryptoReadRecordCounter(1);
    }

    @Override
    public byte execute(C8Kernel context) {
        this.context = context;
        this.dataObject = context.getDataObject();
        this.errorUtil = context.getErrorUtil();
        this.dataStorage = context.getDataStorage();

        return 0;
    }
}


