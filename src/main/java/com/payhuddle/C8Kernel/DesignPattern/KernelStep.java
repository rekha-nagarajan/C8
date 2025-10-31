package com.payhuddle.C8Kernel.DesignPattern;

import com.payhuddle.C8Kernel.AbstractClass.EDADecisionHandler;
import com.payhuddle.C8Kernel.AbstractClass.GPODecisionHandler;
import com.payhuddle.C8Kernel.AbstractClass.KernelHandler;
import com.payhuddle.C8Kernel.KernelSteps.CommonProcess.*;
import com.payhuddle.C8Kernel.KernelSteps.*;

/**
 * This class is responsible for initializing the chain of responsibility for the kernel,
 * setting up the appropriate handlers based on the provided starting handler.
 */
public class KernelStep {
    /**
     * Initializes the chain of responsibility for the kernel by defining all possible handlers
     * and linking them in the correct order based on the starting handler type.
     *
     * @param handler The initial command handler (e.g., PPSECommand, GPOCommand).
     * @return The constructed chain starting from the provided handler.
     */
    public void initializeSteps(KernelHandler handler) {

        KernelHandler ppseResponse = new PPSEResponse();
        KernelHandler finalSelectCommand = new FinalSelectCommand();
        KernelHandler finalselectResponse = new FinalSelectResponse();
        KernelHandler gpoCommand = new GPOCommand();
        KernelHandler gpoResponse = new GPOResponse();
        KernelHandler readRecordCommand = new ReadRecordCommand();
        KernelHandler readRecordResponse = new ReadRecordResponse();
        KernelHandler readDataCommand = new ReadDataCommand();
        KernelHandler readDataResponse = new ReadDataResponse();
        KernelHandler exchangeRelayResistanceCommand = new ExchangeRelayResistanceDataCommand();
        KernelHandler exchangeRelayResistanceResponse = new ExchangeRelayResistanceDataResponse();
        KernelHandler s2021222324 = new CommonProcessS2021222324();
        KernelHandler s202122232425 = new CommonProcessS202122232425();
        KernelHandler s2021 = new CommonProcessS2021();
        KernelHandler s2627 = new CommonProcessS2627();
        KernelHandler s2930 = new CommonProcessS2930();
        KernelHandler genACCommand = new GenACCommand();
        KernelHandler genACResponse = new GenACResponse();
        KernelHandler iadMAC = new IADMAC();
        KernelHandler edaResults = new EDAResults();
        KernelHandler writeDataCommand = new WriteDataCommand();
        KernelHandler writeDataResponse = new WriteDataResponse();

        //GPO Decision Set the next handlers for each command to their corresponding responses
        exchangeRelayResistanceCommand.setNextHandler(exchangeRelayResistanceResponse);
        exchangeRelayResistanceResponse.setNextHandler(s2021);
        readRecordCommand.setNextHandler(readRecordResponse);
        //readRecordResponse.setNextHandler(readRecordCommand);
        s2021222324.setNextHandler(s202122232425);
        readDataCommand.setNextHandler(readDataResponse);

        //EDA Decision Set the nex handlers
        writeDataCommand.setNextHandler(writeDataResponse);
        writeDataResponse.setNextHandler(s2930);

        // Create the  GPO decision handler and EDA Decision Handler
        KernelHandler decisionHandler = new GPODecisionHandler(
                readRecordCommand, readDataCommand, exchangeRelayResistanceCommand, s2021, s2021222324);

        KernelHandler edaHandler = new EDADecisionHandler(writeDataCommand, s2930);

        if (handler instanceof GPOCommand) {
            handler
                    .setNextHandler(gpoResponse)
                    .setNextHandler(decisionHandler)
                    .setNextHandler(s202122232425)
                    .setNextHandler(genACCommand)
                    .setNextHandler(genACResponse)
                    .setNextHandler(s2627)
                    .setNextHandler(iadMAC)
                    .setNextHandler(edaResults)
                    .setNextHandler(edaHandler);
        }else {
            // Set up the chain of responsibility
            handler
                    .setNextHandler(ppseResponse)
                    .setNextHandler(finalSelectCommand)
                    .setNextHandler(finalselectResponse)
                    .setNextHandler(gpoCommand)
                    .setNextHandler(gpoResponse)
                    .setNextHandler(decisionHandler)
                    .setNextHandler(s202122232425)
                    .setNextHandler(genACCommand)
                    .setNextHandler(genACResponse)
                    .setNextHandler(s2627)
                    .setNextHandler(iadMAC)
                    .setNextHandler(edaResults)
                    .setNextHandler(edaHandler);
        }

    }

}