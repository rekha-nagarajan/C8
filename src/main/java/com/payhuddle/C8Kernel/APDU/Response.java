/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.APDU;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
/**
 * The Response class stores a list of APDU responses.

 * This class provides methods to add, retrieve, and clear APDU responses,
 * ensuring proper encapsulation and data management.

 */
public class Response {
    /**
     * A thread-safe list to store APDU responses.
     * This list is private to ensure encapsulation and is accessed via
     * getter and setter methods.
     */
    private static final List<byte[]> responseList = Collections.synchronizedList(new ArrayList<>());
    /**
     * Adds an APDU response to the list.
     *
     * @param response The APDU response to be added.
     */
    public static void addResponse(byte[] response) {
        if (response != null) {
            responseList.add(response);
        }
    }
    /**
     * Retrieves all APDU responses as an unmodifiable list.
     *
     * @return A list of APDU responses.
     */
    public static List<byte[]> getResponses() {
        return Collections.unmodifiableList(responseList);
    }

}
