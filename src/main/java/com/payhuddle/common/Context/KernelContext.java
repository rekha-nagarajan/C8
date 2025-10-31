package com.payhuddle.common.Context;
import com.payhuddle.Logging.LogType;
import com.payhuddle.Logging.UserFriendlyLogEntry;
import com.payhuddle.common.Classes.CryptoResponse;
import com.payhuddle.KernelApplication;
import com.payhuddle.DPASConnectCTL.SignalR.WebSocket;
import com.payhuddle.common.Classes.CAKey;
import com.payhuddle.common.Classes.ProcessCData;
import com.payhuddle.common.Classes.TerminalConfiguration;
import com.payhuddle.common.Classes.TransactionConfiguration;
import com.payhuddle.common.Interface.CallBack;
import com.payhuddle.common.Interface.IClosableKernelCommunication;
import com.payhuddle.common.Parser.TLVParser;

import java.io.IOException;
import java.util.Map;
import java.util.Properties;

public class KernelContext implements IClosableKernelCommunication {
    private TransactionConfiguration transactionConfiguration;
    private Map<String, TerminalConfiguration> terminalConfiguration;
    private TLVParser tlvParser;
    private CallBack callBack;
    private CAKey caKey;
    private int callBackFunction;
    private int portnumber;
    private ProcessCData processCData;
    private CryptoResponse cryptoResponse;
    private String registerID;

    {
        Properties properties = new Properties();
        try {
            properties.load(KernelApplication.class.getResourceAsStream("/Application.properties"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String property = properties.getProperty("ServerConnection");
        System.out.println("Proerty"+property);
        callBackFunction = Integer.parseInt(property);
        String property1 = properties.getProperty("ServerPort");
        portnumber = Integer.parseInt(property1);

    }

    public KernelContext(String registerID, TLVParser tlvParser, ProcessCData processCData, CryptoResponse cryptoResponse, Map<String, TerminalConfiguration> terminalConfiguration, CAKey cakeys, TransactionConfiguration transactionConfiguration) {
        this.transactionConfiguration = transactionConfiguration;
        this.terminalConfiguration = terminalConfiguration;
        this.caKey = cakeys;
        this.registerID = registerID;
        this.tlvParser = tlvParser;
        this.processCData = processCData;
        this.cryptoResponse = cryptoResponse;
        if (callBackFunction == 1) {
            this.callBack = new WebSocket(registerID);
        }
        startServer(portnumber);
    }

    public KernelContext() {

    }

    /**
     * Starts the server with the specified register ID.
     */
    private void startServer(int portnumber) {
        callBack.startServer(portnumber);
    }

    @Override
    public void close() {
        callBack.stopServer();
    }

    @Override
    public byte[] communicate(byte[] command) {
        return new byte[0];
    }

    @Override
    public void sendCommand(byte[] cmdData) {
        callBack.apduCmd(cmdData);
    }

    @Override
    public void pinEntry(String stringName, Map<String, byte[]> requestMap) {
        callBack.pinEntry(stringName, requestMap);
    }

    @Override
    public void crypto(String stringName, Map<String, byte[]> requestMap) {
        callBack.cryptoRequest(stringName, requestMap);
    }

    @Override
    public void sendSignalData(byte[] data) {
        callBack.sendSignalData(data);
    }

    @Override
    public void logData(String data, LogType type) {
        callBack.logData(data,type);
    }

    @Override
    public void userFriendlyLog(UserFriendlyLogEntry userFriendlyLogEntry) {
        callBack.userFriendlyLog(userFriendlyLogEntry);
    }

    @Override
    public void logData(String data) {
        callBack.logData(data);
    }

    @Override
    public byte[] getResponse() {
        return callBack.getResponse();
    }

    @Override
    public Object getCryptoRequest() {
        return callBack.getCryptoRequest();
    }

    @Override
    public Object getPinEntry() {
        return callBack.getpinEntry();
    }

    @Override
    public byte[] receiveResponse() {
        return new byte[0];
    }

    // Standard Java getter and setter methods (replacing Lombok @Data)

    public TransactionConfiguration getTransactionConfiguration() { return transactionConfiguration; }
    public void setTransactionConfiguration(TransactionConfiguration transactionConfiguration) { this.transactionConfiguration = transactionConfiguration; }

    public Map<String, TerminalConfiguration> getTerminalConfiguration() { return terminalConfiguration; }
    public void setTerminalConfiguration(Map<String, TerminalConfiguration> terminalConfiguration) { this.terminalConfiguration = terminalConfiguration; }

    public TLVParser getTlvParser() { return tlvParser; }
    public void setTlvParser(TLVParser tlvParser) { this.tlvParser = tlvParser; }

    public CallBack getCallBack() { return callBack; }
    public void setCallBack(CallBack callBack) { this.callBack = callBack; }

    public CAKey getCaKey() { return caKey; }
    public void setCaKey(CAKey caKey) { this.caKey = caKey; }

    public int getCallBackFunction() { return callBackFunction; }
    public void setCallBackFunction(int callBackFunction) { this.callBackFunction = callBackFunction; }

    public int getPortnumber() { return portnumber; }
    public void setPortnumber(int portnumber) { this.portnumber = portnumber; }

    public ProcessCData getProcessCData() { return processCData; }
    public void setProcessCData(ProcessCData processCData) { this.processCData = processCData; }

    public CryptoResponse getCryptoResponse() { return cryptoResponse; }
    public void setCryptoResponse(CryptoResponse cryptoResponse) { this.cryptoResponse = cryptoResponse; }

    public String getRegisterID() { return registerID; }
    public void setRegisterID(String registerID) { this.registerID = registerID; }
}

