/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.APIController;

import com.payhuddle.KernelManager.KernelManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

/**
 * REST API Controller for managing C8 Kernel operations.
 * This controller provides endpoints for terminal registration,
 * transaction initiation, entry-point configuration, and version retrieval.
 */
@RestController
@RequestMapping("api/kernel")
public class KernelController {

    private final KernelManager kernelManager = new KernelManager();
    // Application version retrieved from configuration (default: "unknown" if not set)
    @Value("${c8Kernel.version:1.1}")
    private String c8appVersion;
    @Value("${c6Kernel.version:1.0}")
    private String c6appVersion;
    @Value("${ctKernel.version:1.0}")
    private String ctappVersion;

    /**
     * Registers a terminal with the provided configuration.
     *
     * @return Registration response as a String.
     */
    @PostMapping("/register-terminal")
    public String registerTerminal(@RequestBody String terminalRegistrationRequest) {

        String registerId = kernelManager.registerTerminal(terminalRegistrationRequest);
        return registerId;
    }

    /**
     * Initiates a transaction with the given register ID and transaction configuration.
     *
     * @param registerID               Unique identifier for the register.
     * @param transactionConfiguration SetConfiguration details for the transaction.
     */
    @PostMapping("/start-transaction/{registerID}")
    public String startTransaction(@PathVariable String registerID,
                                   @RequestBody String transactionConfiguration) {
        return kernelManager.startTransaction(registerID, transactionConfiguration);
    }

    /**
     * Retrieves the current application version.
     *
     * @return Application version as a String.
     */
    @GetMapping("/version")
    public String getVersion() {
        return "C8 Kernel "+this.c8appVersion+"\n"+"C6 Kernel "+this.c6appVersion+"\n"+"Dpas CT Kernel "+this.ctappVersion;
    }

    @PostMapping("/entry-point-flag")
    public String setEntryPointFlag(@RequestBody String entrypoint) {
        return kernelManager.entrypointFlag(entrypoint);
    }

    @PostMapping("/update-terminalconfig/{registerID}")
    public String updateTerminalConfig(@PathVariable String registerID,
                                       @RequestBody String terminalConfig) {
        return kernelManager.updateTerminalConfig(registerID, terminalConfig);
    }

    @GetMapping("/health-check")
    public String healthCheck(){
        return "Application is running....!!!!";
    }

    @PostMapping("/issuer-script/{registerID}")
    public String issuerScript(@PathVariable String registerID,
                               @RequestBody String jsonConfig){
        return kernelManager.issuerScript(registerID,jsonConfig);
    }

    @PostMapping("/host-request-tags/{registerID}")
    public String hostReqTags(@PathVariable String registerID,
                              @RequestBody String reqTags){
       return kernelManager.hostReqTags(registerID,reqTags);
    }
}


