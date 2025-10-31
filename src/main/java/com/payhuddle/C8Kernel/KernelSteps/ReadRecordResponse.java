/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 *  
 *  ENHANCED VERSION - Logging System Integration
 *  Last Modified: October 28, 2025
 *  Changes: Updated all logData calls to include LogType parameter
 *           Added correlation tracking for command-response pairs
 *           Integrated with WebSocket streaming infrastructure
 */
package com.payhuddle.C8Kernel.KernelSteps;


import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.Classes.DataObject;
import com.payhuddle.C8Kernel.Classes.ErrorIndication;
import com.payhuddle.C8Kernel.Classes.OPS;
import com.payhuddle.C8Kernel.Classes.UIRD1;
import com.payhuddle.C8Kernel.Constants.KeywordConstant;
import com.payhuddle.C8Kernel.Constants.StatusConstant;
import com.payhuddle.C8Kernel.Constants.TagConstants;
import com.payhuddle.C8Kernel.Context.C8Kernel;
import com.payhuddle.C8Kernel.CrytpographicProcess.RecordReceived;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.CommonProcess;
import com.payhuddle.C8Kernel.Signals.Signal;
import com.payhuddle.C8Kernel.Utils.CommonUtil;
import com.payhuddle.C8Kernel.Utils.ListHandlingUtil;
import com.payhuddle.C8Kernel.Utils.StatusUtil;
import com.payhuddle.Logging.LogType;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.common.Parser.TLVParser;

import java.util.List;

/**
 * Handles the processing of the Read Record response and validates mandatory data.
 */
public class ReadRecordResponse extends KernelHandler {

    RecordReceived recordReceived;
    private CryptoResponse cryptoResponse;
    private TLVParser tlvParser;
    private ListHandlingUtil listHandling;
    private CommonProcess commonProcess;
    private DataObject dataObject;
    private byte result = StatusConstant.SUCCESS;
    private C8Kernel context;
    private UIRD1 uird1;
    private ErrorIndication errorIndication;
    private StatusUtil statusUtil;
    private OPS ops;

    /**
     * Extracts the response from the last APDU, parses it, and processes it based on specific conditions.
     *
     * @param context The current context of the kernel.
     * @return The result of the processing.
     */
    @Override
    public byte execute(C8Kernel context) {
        recordReceived = new RecordReceived(context);
        this.context = context;
        this.cryptoResponse = context.getCryptoResponse();
        this.tlvParser = context.getTlvParser();
        this.listHandling = context.getListHandling();
        this.commonProcess = context.getCommonProcess();
        this.dataObject = context.getDataObject();
        this.uird1 = context.getUird1();
        this.errorIndication = context.getErrorIndication();
        this.statusUtil = context.getStatusUtil();
        this.ops = context.getOps();
        // Get the last APDU response
        byte[] responseApdu = context.getResponse();
        context.logData("[ReadRecordResponse] Retrieved APDU response, length: " + responseApdu.length, LogType.DEBUG);

        context.logData("[ReadRecordResponse] "+ CommonUtil.bytesToHex(responseApdu), LogType.APDU_RESPONSE);

        byte[] response = new byte[responseApdu.length - 2];
        if (responseApdu.length > 2) {
            System.arraycopy(responseApdu, 0, response, 0, responseApdu.length - 2);

        }
        //s22.B
        if (responseApdu[responseApdu.length - 2] == (byte) 0x90 && responseApdu[responseApdu.length - 1] == (byte) 0x00) {
            List<byte[]> activeAFL = dataObject.getActiveAFL();
            result = parseRecord(response, context);
            if (result != StatusConstant.SUCCESS) {
                errorIndication.setL2(result);
                statusUtil.setErrorIndication();
                s202122232425E();
            } else {
                // Update AFL handling with bounds checking
                if (activeAFL != null && !activeAFL.isEmpty()) {
                    updateActiveAFL(activeAFL);

                    if (context.getDataStorage().isEnabled) {
                        setNextCommandBasedOnTags(context);
                    }

                    if (activeAFL.isEmpty()) {
                        result = handleEmptyAFL(context);
                    } else {
                        result = handleNonEmptyAFL(context);
                    }
                    if (result != StatusConstant.SUCCESS) {
                        return result;
                    }
                    if (nextHandler != null) {
                        result = nextHandler.execute(context);
                    }
                   // return result;
                }
            }
        } else {

            errorIndication.setMsgOnError(StatusConstant.TRY_AGAIN);
            errorIndication.setSW(new byte[]{responseApdu[responseApdu.length - 2], responseApdu[responseApdu.length - 1]});
            statusUtil.setErrorIndication();

            s202122232425E();

        }


        /*
           TO Set Static Data
            Reference : V4.4 BOOK-3 Application Specification
            10.3 Offline Data Authentication
            Pg no: 98
            SFI in the range 1 to 10, the record tag ('70') and
            the record length are excluded from the offline data authentication process.
            All other data in the data field of the response to the READ RECORD command
            (excluding SW1 SW2) is included.
            SFI in the range 11 to 30, the record tag ('70') and
            the record length are not excluded from the offline data authentication process.
            Thus, all data in the data field of the response to the READ RECORD command
            (excluding SW1 SW2) is included
         */

        byte[] b = dataObject.getCurrentAFL();

        if ((b[0] >> 3) <= 10) {
            if (b[3] != 0 && (b[1] >= dataObject.getCurrentAFLRecord() && b[3] <= dataObject.getCurrentAFLRecord())) {
                byte[] readRecordResponseTemplate = tlvParser.getTag(TagConstants.READ_RECORD_RESPONSE_TEMPLATE);
                if (readRecordResponseTemplate != null) {
                    context.logData("readRecordResponseTemplate : " + CommonUtil.bytesToHex(readRecordResponseTemplate), LogType.DEBUG);
                    dataObject.setStaticData(readRecordResponseTemplate);
                }
            }
        } else if ((b[0] >> 3) > 10) {
            if (b[3] != 0x00) {
                dataObject.setStaticData(response);
            }
        }

        if (context.getDataStorage().isEnabled) {
            handleDataStorage();
        }

        if (cryptoResponse.isRecordDecryptedResult()) {
            commonProcess.recordDecrypted(cryptoResponse.getRecordDecrypted(), context);
        }
        
        // End command-response pair tracking
        //context.endCommandResponsePair("READ_RECORD");
        
        return executeNextHandler(context);
    }

    private void s202122232425E() {
        uird1.setMsgIdentifier(StatusConstant.ERROR_OTHER_CARD);
        uird1.setStatus(StatusConstant.NOT_READY);
        statusUtil.setUIRD1();

        ops.setStatus(StatusConstant.ENDAPPLICATION);
        ops.setStart(StatusConstant.OPS_NA);
        statusUtil.setOPS();

        // Send OUT signal
        statusUtil.outSignal(context, TagConstants.OUTCOME_PARAM_SET, TagConstants.UIRD1);

    }

    /**
     * Handles the data storage-related operations.
     */
    private void handleDataStorage() {
        byte[] syncData = Signal.getDETSignal();
        listHandling.updateWithDetData(syncData);
        byte[] decryptedRDResponse = cryptoResponse.getDecryptRDResponse();
        if (cryptoResponse.isMessageOK()) {
            commonProcess.readDataResponseDecrypted(decryptedRDResponse);
        } else {
            commonProcess.messageFailed();
        }
    }


    /**
     * Parses the record and updates the context and data objects accordingly.
     *
     * @param response The APDU response containing the record data.
     * @param context  The current context of the kernel.
     * @return The result of the parsing.
     */
    private byte parseRecord(byte[] response, C8Kernel context) {
        List<byte[]> activeAFL = dataObject.getActiveAFL();

        if (activeAFL.isEmpty()) {
            return StatusConstant.SUCCESS;
        }
        byte[] firstAFL = activeAFL.get(0);
        if (firstAFL[3] > 0) {
            dataObject.setSignedFlag(true);
        }

        if (response.length > 1) {
            if (response[0] == (byte) 0xDA) {
                incrementCryptoReadRecordCounter();
                result = decryptRecord(response, context);
                return result;
            } else if (response[0] == (byte) 0x70) {
                boolean parsingResult = tlvParser.parseAndStoreCardResponse(response);

                if (!parsingResult) {
                    errorIndication.setL2(StatusConstant.PARSINGERROR);
                    statusUtil.setErrorIndication();
                    s202122232425E();
                }
            }
        }


        return result;
    }

    /**
     * Increments the Crypto Read Record Counter in the context's data object.
     */
    private void incrementCryptoReadRecordCounter() {
        int cryptoReadRecordCounter = dataObject.getCryptoReadRecordCounter();
        dataObject.setCryptoReadRecordCounter((byte) (cryptoReadRecordCounter + 1));
    }

    /**
     * Handles the decrypted record and updates the context accordingly.
     *
     * @param response The APDU response.
     * @param context  The current context of the kernel.
     * @return The result of the handling.
     */
    private byte decryptRecord(byte[] response, C8Kernel context) {
        if (response == null || response.length < 1) {
            return StatusConstant.PARSINGERROR;
        }

        if (response[0] == (byte) 0xDA) {
            try {
                // Get decrypted data from cloud response
                // cloudResponse = apiWrapper.recordReceivedWrapper(requestMap);
                cryptoResponse = recordReceived.execute(response, dataObject.isSignedFlag());
                byte[] decryptedData = cryptoResponse.getRecordDecrypted();
                // Validate decrypted data
                if (decryptedData == null || decryptedData.length < 2) {
                    result = StatusConstant.DECRYPTIONFAILED;
                    return result;
                }

                // Parse the decrypted response
                if (!tlvParser.parseAndStoreCardResponse(decryptedData)) {
                    result = StatusConstant.PARSINGERROR;
                    return result;
                }

                //context.logData("Decrypted response length: " + decryptedData.length);
                context.logData("[Read Record Response] Decrypted response: " + CommonUtil.bytesToHex(decryptedData), LogType.DEBUG);

                // Create static data array with safe bounds checking
                int staticDataLength = decryptedData.length - 2;
                if (staticDataLength > 0) {
                    byte[] staticData = new byte[staticDataLength];
                    System.arraycopy(decryptedData, 2, staticData, 0, staticDataLength);
                    dataObject.setStaticData(staticData);
                }
            } catch (ArrayIndexOutOfBoundsException e) {
                System.err.println("Array bounds error in decryptRecord: " + e.getMessage());
                return StatusConstant.DECRYPTIONFAILED;
            } catch (Exception e) {
                System.err.println("Error in decryptRecord: " + e.getMessage());
                return StatusConstant.DECRYPTIONFAILED;
            }
        }


        return result;
    }


    /**
     * Updates the active AFL list based on the current record.
     *
     * @param activeAFL The list of active AFL records.
     */
    private void updateActiveAFL(List<byte[]> activeAFL) {
        if (activeAFL.get(0)[2] != dataObject.getRecords()) {

            dataObject.setAflFlag(false);
            byte record = dataObject.getRecords();
            dataObject.setRecords((byte) (record + 1));
            System.out.println("updateActiveAFL if :" + dataObject.getRecords());

        } else {
            byte record = dataObject.getRecords();
            dataObject.setRecords((byte) (record + 1));
            System.out.println("updateActiveAFL else :" + dataObject.getRecords());
            dataObject.setAflFlag(true);
            activeAFL.remove(0);
        }
    }

    /**
     * Sets the next command based on the tags to read.
     *
     * @param context The current context of the kernel.
     */
    private void setNextCommandBasedOnTags(C8Kernel context) {
        byte[] activeTag = ListHandlingUtil.getNextReadDataTagFromList(context.getDataStorage().tagsToReadYet);
        if (activeTag != null && activeTag.length > 0) {
            dataObject.setNextCmd(StatusConstant.READDATA);
            context.setKeyword(KeywordConstant.RD);
        }
    }

    /**
     * Handles the case where the active AFL is empty.
     *
     * @param context The current context of the kernel.
     * @return The result of the handling.
     */
    private byte handleEmptyAFL(C8Kernel context) {
        dataObject.setNextCmd(StatusConstant.NONE);
        context.setKeyword(KeywordConstant.S2021222324);
        return StatusConstant.SUCCESS;
    }

    /**
     * Handles the case where the active AFL is not empty.
     *
     * @param context The current context of the kernel.
     * @return The result of the handling.
     */
    private byte handleNonEmptyAFL(C8Kernel context) {
        dataObject.setNextCmd(StatusConstant.READRECORD);
        context.setKeyword(KeywordConstant.RR);
        return StatusConstant.SUCCESS;
    }

    /**
     * Executes the next handler in the chain, if any.
     *
     * @param context The current context of the kernel.
     * @return The result of the next handler's execution.
     */
    private byte executeNextHandler(C8Kernel context) {
        if (result != StatusConstant.SUCCESS) {
            return result;
        }
        if (nextHandler != null) {
            result = nextHandler.execute(context);
        }
        return result;
    }
}


