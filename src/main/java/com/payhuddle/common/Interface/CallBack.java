/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Interface;
import com.payhuddle.Logging.LogType;
import com.payhuddle.Logging.UserFriendlyLogEntry;

import java.util.Map;

public interface CallBack {
    void startServer(int portnumber);

    void apduCmd(byte[] cmdData);

    void cryptoRequest(String stringName, Map<String, byte[]> requestMap);
    void userFriendlyLog(UserFriendlyLogEntry userFriendlyLogEntry);
    void pinEntry(String stringName, Map<String, byte[]> requestMap);

    void sendSignalData(byte[] data);

    void logData(String data);
    void logData(String data, LogType type);
    void stopServer();

    byte[] getResponse();
    Object getCryptoRequest();

    Object getpinEntry();
}
