/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Classes;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.payhuddle.common.Classes.CAKey;
import com.payhuddle.common.Classes.DataStorage;
import com.payhuddle.common.Classes.ExtendedLogging;
import com.payhuddle.common.Classes.TerminalConfiguration;

public class TerminalRegistrationRequest {

    public TerminalConfiguration getTerminalConfig() {
        return terminalConfig;
    }

    public void setTerminalConfig(TerminalConfiguration terminalConfig) {
        this.terminalConfig = terminalConfig;
    }

    public CAKey getCakeys() {
        return cakeys;
    }

    public void setCakeys(CAKey cakeys) {
        this.cakeys = cakeys;
    }

    public DataStorage getDataStorage() {
        return dataStorage;
    }

    public void setDataStorage(DataStorage dataStorage) {
        this.dataStorage = dataStorage;
    }

    public ExtendedLogging getExtendedLogging() {
        return extendedLogging;
    }

    public void setExtendedLogging(ExtendedLogging extendedLogging) {
        this.extendedLogging = extendedLogging;
    }

    @JsonProperty("terminalConfig")
    private TerminalConfiguration terminalConfig;
    @JsonProperty("cakeys")
    private CAKey cakeys;
    @JsonProperty("dataStorage")
    private DataStorage dataStorage;
    @JsonProperty("extendedLogging")
    private ExtendedLogging extendedLogging;
}
