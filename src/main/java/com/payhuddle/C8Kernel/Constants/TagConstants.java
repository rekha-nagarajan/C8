/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Constants;

import java.lang.reflect.Field;

/**
 * TagTagConstants
 * To Save the Tag
 */
public class TagConstants {


    public static final String FCI_TEMPLATE = "6F";
    public static final String DF_NAME = "84";
    public static final String FCI_PROP_TEMPLATE = "A5";
    public static final String LANGUAGE_PREFERENCE = "5F2D";
    public static final String ISSUER_CODE_TABLE_INDEX = "9F11";
    public static final String FCI_ISSUER_DISCR_DATA = "BF0C";
    public static final String APPLICATION_LABEL = "50";
    public static final String APP_PRIORITY_INDICATOR = "87";
    public static final String PDOL = "9F38";
    public static final String TVR = "95";
    public static final String APPLICATION_TEMPLATE = "61";
    public static final String ADF_NAME = "4F";
    public static final String APP_PREFERRED_NAME = "9F12";
    public static final String TERMINAL_CAPABILITIES = "9F33";
    public static final String ADDITIONAL_TERMINAL_CAPABILITIES = "9F40";
    public static final String AID = "9F06";
    public static final String IFD_SERIAL_NUMBER = "9F1E";
    public static final String TERMINAL_COUNTRY_CODE = "9F1A";
    public static final String TERMINAL_TYPE = "9F35";
    public static final String ACQUIRER_ID = "9F01";
    public static final String CARD_APPLICATION_VERSION_NUMBER = "9F08";
    public static final String MCC = "9F15";
    public static final String MERCHANT_ID = "9F16";
    public static final String MERCHANT_NAME_AND_LOCATION = "9F4E";
    public static final String TERMINAL_FLOOR_LIMIT = "9F1B";
    public static final String TERMINAL_ID = "9F1C";
    public static final String TERMINAL_RISK_MANAGEMENT_DATA = "9F1D";
    public static final String AIP = "82";
    public static final String AFL = "94";
    public static final String RESPONSE_FORMAT_1 = "80";
    public static final String RESPONSE_FORMAT_2 = "77";
    public static final String READ_RECORD_RESPONSE_TEMPLATE = "70";
    public static final String APPLICATION_EXP_DATE = "5F24";
    public static final String PAN = "5A";
    public static final String CDOL_1 = "8C";
    public static final String IAD = "91";
    public static final String ARC = "8A";
    public static final String UN = "9F37";
    public static final String CVM_RESULTS = "9F34";
    public static final String CVM_LIST = "8E";
    public static final String APPLICATION_EFFECTIVE_DATE = "5F25";
    public static final String TRANSACTION_DATE = "9A";
    public static final String TRANSACTION_TYPE = "9C";
    public static final String AMOUNT_AUTH_NUMERIC = "9F02";
    public static final String ISSUER_APPLICATION_DATA = "9F10";
    public static final String APPLICATION_CRYPTOGRAM = "9F26";
    public static final String TRANSACTION_CURRENCY_CODE = "5F2A";
    public static final String ACCOUNT_TYPE = "5F57";
    public static final String AMOUNT_OTHER_NUMERIC = "9F03";
    public static final String CARDHOLDER_NAME = "5F20";
    public static final String APPLICATION_CURRENCY_CODE = "9F42";
    public static final String APPLICATION_CURRENCY_EXP = "9F44";
    public static final String PAN_SEQ_NUMBER = "5F34";
    public static final String APPLICATION_REFERENCE_CURRENCY_CODE = "9F3B";
    public static final String APPLICATION_REFERENCE_CURRENCY_EXP = "9F43";
    public static final String ISSUER_COUNTRY_CODE = "5F28";
    public static final String TRANS_CURRENCY_EXP = "5F36";
    public static final String TRANS_TIME="9F21";
    public static final String TRACK2 = "9F20";
    public static final String IAC_DENIAL = "9F0E";
    public static final String IAC_DEFAULT = "9F0D";
    public static final String IAC_ONLINE = "9F0F";
    public static final String ATC = "9F36";
    public static final String APP_USAGE_CONTROL = "9F07";
    public static final String TERMINAL_APP_VERSION_NUMBER = "9F09";
    public static final String CID = "9F27";
    public static final String ISSUER_SCRIPT_RESULTS = "DF00"; // Custom Tags
    public static final String PAYMENT_ACCOUNT_REFERENCE = "9F24";
    public static final String KERNEL_ID = "9F2A";
    public static final String ISSUER_PUB_KEY_CERTIFICATE = "90";
    public static final String ISSUER_PUB_KEY_REMAINDER = "92";
    public static final String ISSUER_PUB_KEY_EXPONENT = "9F32";
    public static final String ICC_PUB_KEY_CERTIFICATE = "9F46";
    public static final String ICC_PUB_KEY_EXPONENT = "9F47";
    public static final String ICC_PUB_KEY_REMAINDER = "9F48";
    public static final String TRACK2_EQUIVALENT_DATA = "57";
    public static final String KERNEL_CONFIGURATION = "9F8209";
    public static final String CARD_QUALIFIER = "9F2C";
    public static final String CARD_KEY_DATA = "9F8103";
    public static final String DEFAULT_CDOL1 = "9F8220";
    public static final String HOLD_TIME_VALUE = "9F8212";
    public static final String ERROR_INDICATION = "9F8204";
    public static final String OUTCOME_PARAM_SET = "9F8210";
    public static final String UIRD1 = "9F8205";
    public static final String UIRD2 = "9F8219";
    public static final String KERNEL_KEY_DATA = "9E";
    public static final String Terminal_Expected_Transmission_Time_For_RR_CAPDU = "9F8215";
    public static final String Terminal_Expected_Transmission_Time_For_RR_RAPDU = "9F8216";
    public static final String Minimum_Relay_Resistance_Grace_Period = "9F8213";
    public static final String SECURITY_CAPABILITY = "9F820A";
    public static final String CARD_DATA_INPUT_CAPABILITY = "9F8206";
    public static final String Maximum_Relay_Resistance_Grace_Period = "9F8214";
    public static final String Relay_Resistance_Transmission_Time_Mismatch_Threshold = "9F8218";
    public static final String Relay_Resistance_Accuracy_Threshold = "9F8217";
    public static final String Relay_Resistance_Time_Excess = "9F810C";
    public static final String Tags_To_Read = "9F8203";
    public static final String Data_Needed = "9F8201";
    public static final String Kernel_Qualifier = "9F2B";
    public static final String TAC_Denial = "9F820B";
    public static final String TAC_Online = "9F820C";
    public static final String Message_Hold_Time = "9F8211";
    public static final String CV_Decision = "9F8102";
    public static final String EDA_MAC = "9F8105";
    public static final String Reader_CVM_Required_Limit = "9F820E";
    public static final String Reader_CTL_Floor_Limit = "9F820D";
    public static final String Extended_SDA_Tag_List = "9F810A";
    public static final String Application_Identifier = "9F06";
    public static final String Data_To_Send = "BF8101";
    public static final String Data_Envelopes_To_Write = "BF8104";
    public static final String Proceed_To_First_Write_Flag = "9F8202";
    public static final String Default_IADMAC_Offset = "9F821E";
    public static final String IADMAC_Offset = "9F8107";
    public static final String IADMAC = "9F8109";
    public static final String ICC_ECC_PubKey_Recovered = "9F810B";
    public static final String Restart_Indicator = "9F8108";
    public static final String Data_Record = "BF8102";
    public static final String Discretionary_Data = "BF8103";
    public static final String AUTHENTICATED_APP_DATA = "9F8106";
    public static final String CARD_CAPABILITIES_INFORMATION = "9F810D";
    public static final String TOKEN_REQUEST_ID = "9F19";
    public static final String Tag_Mapping_List = "9F8221";
    public static final String Discretionary_Data_Tag_List = "9F821F";
    public static final String CVM_Capability_CVM_Required = "9F8207";
    public static final String CVM_Capability_NOCVM_Required = "9F8208";
    public static final String Kernel_Reserved_TVR_Mask = "9F821A";
    public static final String Message_Identifiers_On_Restart = "9F821D";
    public static final String TimeOut_Value = "9F820F";
    //Proprietary Tag  for Data Envelope 1-10=9F8111 to 9F811A
    public static final String Data_Envelope_1_10="FF8101";

    public static final String CARD_TVR="9F8104";
    public static final String CA_KEY="8F";
public static final String TTQ="9F66";
    public static final String KERNEL_ID_TERMINAL = "96";

    /**
     * Tag is present or not in Tag Constants class
     * @param tag
     * @return
     */
    public static boolean isKnown(String tag) {
        try {
            // Get all fields from the Tag class
            Field[] fields = TagConstants.class.getDeclaredFields();
            for (Field field : fields) {
                // Check if the field is static and of type String
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) && field.getType() == String.class) {
                    // Get the value of the static field
                    String value = (String) field.get(null);
                    if (tag.equals(value)) {
                        return true;
                    }
                }
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return false;
    }
}
