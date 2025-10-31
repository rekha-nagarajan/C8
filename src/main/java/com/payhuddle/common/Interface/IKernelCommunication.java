/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Interface;
import com.payhuddle.Logging.LogType;
import com.payhuddle.Logging.UserFriendlyLogEntry;

import java.util.Map;

public interface IKernelCommunication {
    byte[] communicate(byte[] command);

    void sendCommand(byte[] cmdData);
    void pinEntry(String stringName, Map<String, byte[]> requestMap);
    void crypto(String stringName, Map<String, byte[]> requestMap);
    void sendSignalData(byte[] data);
    void logData(String data, LogType type);
    void userFriendlyLog(UserFriendlyLogEntry userFriendlyLogEntry);
    void logData(String data);
    byte[] getResponse();
    Object getCryptoRequest();
    Object getPinEntry();

    byte[] receiveResponse();

    void close();
}
