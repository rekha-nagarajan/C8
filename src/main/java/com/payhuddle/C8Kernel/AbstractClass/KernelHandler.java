/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.C8Kernel.AbstractClass;

import com.payhuddle.C8Kernel.Context.C8Kernel;

/**
 * The KernelHandler class is an abstract class that represents a handler in the kernel processing chain.
 * It follows the Chain of Responsibility pattern, allowing multiple handlers to process a request
 * sequentially.
 * Subclasses must implement the execute method to define
 * specific processing logic.
 */
public abstract class KernelHandler {
    /**
     * Reference to the next handler in the chain.
     * If null, this is the last handler in the chain.
     */
    protected KernelHandler nextHandler;

    /**
     * Sets the next handler in the chain.
     * This method establishes a chain of responsibility,
     * where each handler processes the request and passes
     * it to the next handler if needed.
     *
     * @param nextHandler The next handler to be linked in the chain.
     * @return The newly set next handler, enabling method chaining.
     */
    public KernelHandler setNextHandler(KernelHandler nextHandler) {
        this.nextHandler = nextHandler;
        return nextHandler;
    }

    /**
     * Executes the processing logic of the current handler.
     * <p>
     * Subclasses must implement this method to define how the handler processes the given C8Kernel.
     *
     * @param context The C8Kernel containing necessary configurations and data for processing.
     * @return A byte value representing the result status of the execution.
     * The meaning of the return value should be defined by implementing classes.
     */
    public abstract byte execute(C8Kernel context);
}