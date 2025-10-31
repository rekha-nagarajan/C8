package com.payhuddle.C8Kernel.Interfaces;

public interface Cryptable {

    /**
     * To encrypt the data, with provided key
     * @param data
     * @param key
     * @param algorithm (0xA001 - RSA, 0xA002 - DES, 0xA003 - AES, 0xA004 - TRIPLEDES)
     * @return
     */
    byte[] encrypt(byte[] data, byte[] key, String algorithm);

    /**
     * To decrypt the data with the provided key
     * @param data
     * @param key
     * @param algorithm (0xA001 - RSA, 0xA002 - DES, 0xA003 - AES, 0xA004 - TRIPLEDES)
     * @return
     */
    byte[] decrypt(byte[] data, byte[] key, String algorithm);

    byte[] encrypt(byte[] data, byte[] publicModulus, byte[] publicExponent, String algorithm);

    byte[] decrypt(byte[] data, byte[] publicModulus, byte[] publicExponent, String algorithm);
}
