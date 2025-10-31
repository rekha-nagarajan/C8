/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Classes;

import com.payhuddle.common.Classes.PublicKey;

import org.bouncycastle.math.ec.ECPoint;

import java.math.BigInteger;
import java.security.PrivateKey;

/**
 * The ECC class handles elliptic curve cryptography (ECC) related operations.
 * It stores necessary keys and parameters related to ECC, such as private key, public key, and shared secret.
 */

public class ECC {
    public PrivateKey dk;  // Private key for ECC
    public PublicKey Qk;   // Public key for ECC
    public ECPoint g;      // Base point on the elliptic curve
    public BigInteger r;   // Random integer used in ECC operations
    public ECPoint sharedSecret;  // Shared secret computed from ECC
    public ECPoint QKPoint;      // ECC public key point

    public PrivateKey getDk() {
        return dk;
    }

    public void setDk(PrivateKey dk) {
        this.dk = dk;
    }

    public PublicKey getQk() {
        return Qk;
    }

    public void setQk(PublicKey qk) {
        Qk = qk;
    }

    public ECPoint getG() {
        return g;
    }

    public void setG(ECPoint g) {
        this.g = g;
    }

    public BigInteger getR() {
        return r;
    }

    public void setR(BigInteger r) {
        this.r = r;
    }

    public ECPoint getSharedSecret() {
        return sharedSecret;
    }

    public void setSharedSecret(ECPoint sharedSecret) {
        this.sharedSecret = sharedSecret;
    }

    public ECPoint getQKPoint() {
        return QKPoint;
    }

    public void setQKPoint(ECPoint QKPoint) {
        this.QKPoint = QKPoint;
    }
}
