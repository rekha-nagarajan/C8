/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.common.Parser;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payhuddle.DPASConnectCTL.Utils.CommonUtils;
import com.payhuddle.common.Classes.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.*;

public class JsonConfigParser {
    private Object convertValue(Class<?> fieldType, String value) {
        try {
            if (value == null || value.isEmpty() || value.equalsIgnoreCase("string")) {
                return null;  // Return null for invalid values instead of throwing an exception.
            }

            if (fieldType.isArray() && fieldType.getComponentType() == byte.class) {
                int len = value.length();
                byte[] byteArray = new byte[len / 2];
                for (int i = 0; i < len; i += 2) {
                    byteArray[i / 2] = (byte) ((Character.digit(value.charAt(i), 16) << 4)
                            + Character.digit(value.charAt(i + 1), 16));
                }
                return byteArray;
            } else if (fieldType == byte[].class) {
                return value.getBytes();
            } else if (fieldType == byte.class || fieldType == Byte.class) {
                return value.isEmpty() ? 0 : Byte.parseByte(value);
            } else if (fieldType == boolean.class || fieldType == Boolean.class) {
                return Boolean.parseBoolean(value);
            } else if (fieldType == int.class || fieldType == Integer.class) {
                return Integer.parseInt(value);
            } else if (fieldType == String.class) {
                return value;
            } else if (fieldType == List.class) {
                return new ArrayList<>();
            } else if (fieldType == Map.class) {
                return new HashMap<>();
            }
            return null;
        } catch (Exception e) {
            System.err.println("Error converting value: " + value + " to type: " + fieldType);
            return null;
        }
    }


    private void parseNode(JsonNode node, Object target, Class<?> clazz) throws Exception {
        Field[] fields = clazz.getDeclaredFields();
        Iterator<Map.Entry<String, JsonNode>> fieldsIterator = node.fields();

        while (fieldsIterator.hasNext()) {
            Map.Entry<String, JsonNode> entry = fieldsIterator.next();
            String jsonFieldName = entry.getKey();
            JsonNode jsonValue = entry.getValue();

            for (Field field : fields) {
                if (field.getName().equalsIgnoreCase(jsonFieldName)) {
                    field.setAccessible(true);

                    if (Map.class.isAssignableFrom(field.getType())) {
                        // Handle Map fields
                        Map<String, Object> map = new HashMap<>();
                        Iterator<Map.Entry<String, JsonNode>> mapFields = jsonValue.fields();
                        while (mapFields.hasNext()) {
                            Map.Entry<String, JsonNode> mapEntry = mapFields.next();
                            // Get the map value type from generic parameters
                            ParameterizedType type = (ParameterizedType) field.getGenericType();
                            Class<?> valueType = (Class<?>) type.getActualTypeArguments()[1];
                            Object convertedValue = convertValue(valueType, mapEntry.getValue().asText());
                            map.put(mapEntry.getKey(), convertedValue);
                        }
                        field.set(target, map);
                    } else if (jsonValue.isObject()) {
                        Object nestedObject = field.getType().getDeclaredConstructor().newInstance();
                        parseNode(jsonValue, nestedObject, field.getType());
                        field.set(target, nestedObject);
                    } else if (jsonValue.isArray()) {
                        List<Object> list = new ArrayList<>();
                        for (JsonNode arrayElement : jsonValue) {
                            if (arrayElement.isObject()) {
                                Class<?> elementType = Class.forName(field.getGenericType().getTypeName()
                                        .replace("java.util.List<", "").replace(">", ""));
                                Object element = elementType.getDeclaredConstructor().newInstance();
                                parseNode(arrayElement, element, elementType);
                                list.add(element);
                            } else {
                                list.add(convertValue(Object.class, arrayElement.asText()));
                            }
                        }
                        field.set(target, list);
                    } else {
                        Object convertedValue = convertValue(field.getType(), jsonValue.asText());
                        if (convertedValue != null) {
                            field.set(target, convertedValue);
                        }
                    }
                    break;
                }
            }
        }
    }


    public TransactionConfiguration transConfigParse(String json) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(json);
            JsonNode terminalConfigNode = rootNode.path("TransactionConfiguration");
            TransactionConfiguration transConfig = new TransactionConfiguration();
            Field[] fields = TransactionConfiguration.class.getDeclaredFields();
            Iterator<Map.Entry<String, JsonNode>> fieldsIterator = terminalConfigNode.fields();
            while (fieldsIterator.hasNext()) {
                Map.Entry<String, JsonNode> entry = fieldsIterator.next();
                String jsonFieldName = entry.getKey();
                JsonNode jsonValue = entry.getValue();
                for (Field field : fields) {
                    if (field.getName().equalsIgnoreCase(jsonFieldName)) {
                        field.setAccessible(true);
                        Object convertedValue = convertValue(field.getType(), jsonValue.asText());
                        field.set(transConfig, convertedValue);
                        break;
                    }
                }
            }
            return transConfig;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


    public TerminalConfiguration terminalConfigParse(String json) {
        try {

            if (json == null || json.isEmpty()) {
                System.err.println("Error: JSON input is null or empty");
                return null;
            }

            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode;

            // Parse the JSON input
            try {
                rootNode = objectMapper.readTree(json);
            } catch (JsonParseException e) {
                System.err.println("Invalid JSON input: " + json);
                e.printStackTrace();
                return null;
            } catch (IOException e) {
                System.err.println("Error reading JSON input: " + e.getMessage());
                e.printStackTrace();
                return null;
            }

            // Extract TerminalConfiguration and CAKeys nodes
            JsonNode schemeNode = rootNode.path("Scheme");
            JsonNode terminalConfigNode = rootNode.path("TerminalConfiguration");
            JsonNode caKeysNode = rootNode.path("CAKeys");
            JsonNode dsNode = rootNode.path("DataStorage");
            JsonNode extendedLoggingNode = rootNode.path("ExtendedLogging");


            TerminalConfiguration terminalConfig = new TerminalConfiguration();
            Field[] fields = TerminalConfiguration.class.getDeclaredFields();

            // Parse terminal configuration
            Iterator<Map.Entry<String, JsonNode>> fieldsIterator = terminalConfigNode.fields();
            while (fieldsIterator.hasNext()) {
                Map.Entry<String, JsonNode> entry = fieldsIterator.next();
                String jsonFieldName = entry.getKey();
                JsonNode jsonValue = entry.getValue();

                for (Field field : fields) {
                    if (field.getName().equalsIgnoreCase(jsonFieldName)) {
                        field.setAccessible(true);
                        if (!jsonFieldName.equals("applicationID") && !jsonFieldName.equals("tagMappingList")) {
                            Object convertedValue = convertValue(field.getType(), jsonValue.asText());
                            field.set(terminalConfig, convertedValue);
                        } else if (jsonFieldName.equals("tagMappingList")) {
                            Map<String, Object> map = new HashMap<>();
                            Iterator<Map.Entry<String, JsonNode>> mapFields = jsonValue.fields();
                            while (mapFields.hasNext()) {
                                Map.Entry<String, JsonNode> mapEntry = mapFields.next();
                                map.put(mapEntry.getKey(), mapEntry.getValue().asText());
                            }
                            field.set(terminalConfig, map);
                        } else if (jsonFieldName.equals("applicationID")) {
                            List<AID> applicationIDs = new ArrayList<>();
                            if (jsonValue.isArray()) {
                                for (JsonNode appNode : jsonValue) {
                                    AID appId = new AID();
                                    appId.setApplicationSelectionIndicator(appNode.get("applicationSelectionIndicator").asBoolean());
                                    appId.setAid(CommonUtils.hexToByteArray(appNode.get("aid").asText()));
                                    appId.setAidLength(appNode.get("aidLength").asInt());
                                    applicationIDs.add(appId);
                                }
                            }
                            field.set(terminalConfig, applicationIDs);
                        }
                        break;
                    }
                }
            }

            // Parse CA Keys
            if (caKeysNode.has("key") && caKeysNode.get("key").isArray()) {
                CAKey caKey = new CAKey();
                List<PublicKey> publicKeys = new ArrayList<>();
                JsonNode keysArray = caKeysNode.get("key");

                // Set the count of public keys
                caKey.publicKeysCount = keysArray.size();

                // Parse each public key
                for (JsonNode keyNode : keysArray) {
                    PublicKey publicKey = new PublicKey();

                    // Convert hex string RID to byte array
                    publicKey.setRID(CommonUtils.hexToByteArray(keyNode.get("rid").asText()));

                    // Convert hex string keyIndex to byte
                    publicKey.setKeyIndex((byte) Integer.parseInt(keyNode.get("keyIndex").asText(), 16));

                    // Parse other fields
                    publicKey.setKeySize((byte) Integer.parseInt(keyNode.get("keysize").asText()));
                    publicKey.setArithIndex(CommonUtils.hexToByteArray(keyNode.get("arithIndex").asText()));
                    publicKey.setIndex((byte) Integer.parseInt(keyNode.get("index").asText(), 16));
                    publicKey.setKeyModulus(CommonUtils.hexToByteArray(keyNode.get("module").asText()));
                    publicKey.setKeyExponent(CommonUtils.hexToByteArray(keyNode.get("exponent").asText()));
                    publicKey.setCheckSum(CommonUtils.hexToByteArray(keyNode.get("checksum").asText()));
                    publicKey.setAsi(CommonUtils.hexToByteArray(keyNode.get("asi").asText()));

                    publicKeys.add(publicKey);
                }

                caKey.publicKeys = publicKeys;


                terminalConfig.setCaKey(caKey);
            }

            if (dsNode.has("DS") && dsNode.get("DS").isArray()) {
                List<DataStorage> dataStorage = new ArrayList<>();
                JsonNode dsArray = dsNode.get("DS");
                for (JsonNode datastorageNode : dsArray) {
                    /**
                     *   public byte[] trxamount;
                     *     public byte[] DSUpdateTemplate;
                     *     public byte[] DSWriteCommitControl;
                     *     public byte[] AmtAuthorized;
                     *     public byte[] AmtOther ;
                     *     public byte[] TerminalCountryCode;
                     *     public byte[] TrxCurrencyCode;
                     *     public byte[] TrxDate;
                     *     public byte[] TrxType;
                     *     public byte[] mcc ;
                     *     public byte[] terminalType;
                     */
                    DataStorage dataStorage1 = new DataStorage();
                    dataStorage1.setTrxamount(CommonUtils.hexToByteArray(datastorageNode.get("TrxAmount").asText()));
                    dataStorage1.setDSUpdateTemplate(CommonUtils.hexToByteArray(datastorageNode.get("DSUpdateTemplate").asText()));
                    dataStorage1.setDSWriteCommitControl(CommonUtils.hexToByteArray(datastorageNode.get("DSWriteCommitControl").asText()));
                    dataStorage1.setAmtAuthorized(CommonUtils.hexToByteArray(datastorageNode.get("AmountAuthorized").asText()));
                    dataStorage1.setAmtOther(CommonUtils.hexToByteArray(datastorageNode.get("AmountOther").asText()));
                    dataStorage1.setTerminalCountryCode(CommonUtils.hexToByteArray(datastorageNode.get("TerminalCountryCode").asText()));
                    dataStorage1.setTrxCurrencyCode(CommonUtils.hexToByteArray(datastorageNode.get("TransactionCurrencyCode").asText()));
                    dataStorage1.setTrxDate(CommonUtils.hexToByteArray(datastorageNode.get("TransactionDate").asText()));
                    dataStorage1.setTrxType(CommonUtils.hexToByteArray(datastorageNode.get("TransactionType").asText()));
                    dataStorage1.setMcc(CommonUtils.hexToByteArray(datastorageNode.get("MerchantCountryCode").asText()));
                    dataStorage1.setTerminalType(CommonUtils.hexToByteArray(datastorageNode.get("TerminalType").asText()));
                    dataStorage.add(dataStorage1);

                }
                terminalConfig.setDataStorage(dataStorage);
            }

            if (extendedLoggingNode.has("ES") && extendedLoggingNode.get("ES").isArray()) {
                List<ExtendedLogging> extendedLogging = new ArrayList<>();
                JsonNode esArray = extendedLoggingNode.get("DS");
                for (JsonNode esNode : esArray) {
                    /**
                     *   public byte[] trxamount;
                     *   public byte[] extendedLogging;
                     */
                    ExtendedLogging extendedLogging1 = new ExtendedLogging();
                    extendedLogging1.setTrxamount(CommonUtils.hexToByteArray(esNode.get("TrxAmount").asText()));
                    extendedLogging1.setExtendedLogging(CommonUtils.hexToByteArray(esNode.get("ExtendedLogging").asText()));
                    extendedLogging.add(extendedLogging1);
                }
                terminalConfig.setExtendedLogging(extendedLogging);
            }
            return terminalConfig;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    /**
     * Parses a single TerminalConfiguration JSON node into TerminalConfiguration object.
     */
    public TerminalConfiguration terminalConfigParse(JsonNode element) {
        try {
            TerminalConfiguration terminalConfig = new TerminalConfiguration();

            // TerminalConfiguration node
            JsonNode terminalConfigNode = element.path("TerminalConfiguration");
            Field[] fields = TerminalConfiguration.class.getDeclaredFields();
            Iterator<Map.Entry<String, JsonNode>> fieldsIterator = terminalConfigNode.fields();

            while (fieldsIterator.hasNext()) {
                Map.Entry<String, JsonNode> entry = fieldsIterator.next();
                String jsonFieldName = entry.getKey();
                JsonNode jsonValue = entry.getValue();

                for (Field field : fields) {
                    if (field.getName().equalsIgnoreCase(jsonFieldName)) {
                        field.setAccessible(true);

                        if (!jsonFieldName.equals("applicationID") && !jsonFieldName.equals("tagMappingList")) {
                            Object convertedValue = convertValue(field.getType(), jsonValue.asText());
                            field.set(terminalConfig, convertedValue);
                        } else if (jsonFieldName.equals("tagMappingList")) {
                            Map<String, Object> map = new HashMap<>();
                            Iterator<Map.Entry<String, JsonNode>> mapFields = jsonValue.fields();
                            while (mapFields.hasNext()) {
                                Map.Entry<String, JsonNode> mapEntry = mapFields.next();
                                map.put(mapEntry.getKey(), mapEntry.getValue().asText());
                            }
                            field.set(terminalConfig, map);
                        } else if (jsonFieldName.equals("applicationID")) {
                            List<AID> applicationIDs = new ArrayList<>();
                            if (jsonValue.isArray()) {
                                for (JsonNode appNode : jsonValue) {
                                    AID appId = new AID();
                                    appId.setApplicationSelectionIndicator(appNode.get("applicationSelectionIndicator").asBoolean());
                                    appId.setAid(CommonUtils.hexToByteArray(appNode.get("aid").asText()));
                                    appId.setAidLength(appNode.get("aidLength").asInt());
                                    applicationIDs.add(appId);
                                }
                            }
                            field.set(terminalConfig, applicationIDs);
                        }
                        break;
                    }
                }
            }

            // CAKeys
            JsonNode caKeysNode = element.path("CAKeys");
            if (caKeysNode.has("key") && caKeysNode.get("key").isArray()) {
                CAKey caKey = new CAKey();
                List<PublicKey> publicKeys = new ArrayList<>();
                JsonNode keysArray = caKeysNode.get("key");
                caKey.publicKeysCount = keysArray.size();

                for (JsonNode keyNode : keysArray) {
                    PublicKey publicKey = new PublicKey();
                    publicKey.setRID(CommonUtils.hexToByteArray(keyNode.get("rid").asText()));
                    publicKey.setKeyIndex((byte) Integer.parseInt(keyNode.get("keyIndex").asText(), 16));
                    publicKey.setKeySize((byte) Integer.parseInt(keyNode.get("keysize").asText()));
                    publicKey.setArithIndex(CommonUtils.hexToByteArray(keyNode.get("arithIndex").asText()));
                    publicKey.setIndex((byte) Integer.parseInt(keyNode.get("index").asText(), 16));
                    publicKey.setKeyModulus(CommonUtils.hexToByteArray(keyNode.get("module").asText()));
                    publicKey.setKeyExponent(CommonUtils.hexToByteArray(keyNode.get("exponent").asText()));
                    publicKey.setCheckSum(CommonUtils.hexToByteArray(keyNode.get("checksum").asText()));
                    publicKey.setAsi(CommonUtils.hexToByteArray(keyNode.get("asi").asText()));
                    publicKeys.add(publicKey);
                }

                caKey.publicKeys = publicKeys;
                terminalConfig.setCaKey(caKey);
            }

            // DataStorage
            JsonNode dsNode = element.path("DataStorage");
            if (dsNode.has("DSConfig") && dsNode.get("DSConfig").isArray()) {
                List<DataStorage> dataStorageList = new ArrayList<>();
                for (JsonNode dsItem : dsNode.get("DSConfig")) {
                    DataStorage ds = new DataStorage();

                    ds.setTrxamount(CommonUtils.hexToByteArray(getSafeText(dsItem, "trxAmount")));
                    ds.setDSUpdateTemplate(CommonUtils.hexToByteArray(getSafeText(dsItem, "DSUpdateTemplate")));
                    ds.setDSWriteCommitControl(CommonUtils.hexToByteArray(getSafeText(dsItem, "DSWriteCommitControl")));
                    ds.setAmtAuthorized(CommonUtils.hexToByteArray(getSafeText(dsItem, "AmtAuthorized")));
                    ds.setAmtOther(CommonUtils.hexToByteArray(getSafeText(dsItem, "AmtOther")));
                    ds.setTerminalCountryCode(CommonUtils.hexToByteArray(getSafeText(dsItem, "TerminalCountryCode")));
                    ds.setTrxCurrencyCode(CommonUtils.hexToByteArray(getSafeText(dsItem, "TrxCurrencyCode")));
                    ds.setTrxDate(CommonUtils.hexToByteArray(getSafeText(dsItem, "TrxDate")));
                    ds.setTrxType(CommonUtils.hexToByteArray(getSafeText(dsItem, "TrxType")));
                    ds.setMcc(CommonUtils.hexToByteArray(getSafeText(dsItem, "MCC")));
                    ds.setTerminalType(CommonUtils.hexToByteArray(getSafeText(dsItem, "TerminalType")));

                    dataStorageList.add(ds);
                }

                terminalConfig.setDataStorage(dataStorageList);
            }

            // ExtendedLogging
            JsonNode extendedLoggingNode = element.path("ExtendedLogging");
            if (extendedLoggingNode.has("ESConfig") && extendedLoggingNode.get("ESConfig").isArray()) {
                List<ExtendedLogging> extendedLoggingList = new ArrayList<>();
                for (JsonNode esNode : extendedLoggingNode.get("ESConfig")) {
                    ExtendedLogging es = new ExtendedLogging();
                    es.setTrxamount(CommonUtils.hexToByteArray(getSafeText(esNode,"trxamount")));
                    es.setExtendedLogging(CommonUtils.hexToByteArray(getSafeText(esNode,"extendedLogging")));
                    extendedLoggingList.add(es);
                }
                terminalConfig.setExtendedLogging(extendedLoggingList);
            }

            return terminalConfig;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    /**
     * Parse full JSON array and return Map<Scheme, TerminalConfiguration>
     */
    public Map<String, TerminalConfiguration> parseSchemeTerminalMap(String json) {
        Map<String, TerminalConfiguration> schemeMap = new HashMap<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootArray = objectMapper.readTree(json);

            if (rootArray.isArray()) {
                for (JsonNode element : rootArray) {
                    String scheme = element.path("Scheme").asText();
                    if (!scheme.isEmpty()) {
                        TerminalConfiguration terminalConfig = terminalConfigParse(element);
                        schemeMap.put(scheme, terminalConfig);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return schemeMap;
    }

    private String getSafeText(JsonNode node, String fieldName) {
        JsonNode fieldNode = node.get(fieldName);
        return fieldNode != null ? fieldNode.asText() : "";
    }

}