/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.common.Interface;

public interface IClosableKernelCommunication extends IKernelCommunication, AutoCloseable {
    // Combines communication methods with close capability
}
