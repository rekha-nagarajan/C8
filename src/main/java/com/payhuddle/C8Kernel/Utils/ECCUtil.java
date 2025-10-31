/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */

package com.payhuddle.C8Kernel.Utils;

import org.bouncycastle.math.ec.ECPoint;
import org.bouncycastle.math.ec.custom.sec.SecP256R1Curve;

import java.math.BigInteger;

public class ECCUtil {
    private static  SecP256R1Curve curve = new SecP256R1Curve();
    public ECCUtil(SecP256R1Curve curve) {
        curve = curve;
    }
    public static ECPoint byteArrayToECPoint(byte[] xBytes) {
        if (xBytes.length != 32) {
            throw new IllegalArgumentException("Expected 32-byte x-coordinate");
        }
        BigInteger x = new BigInteger(1, xBytes);
        BigInteger p = curve.getQ();
        BigInteger a = curve.getA().toBigInteger();
        BigInteger b = curve.getB().toBigInteger();
        // Calculate y² = x³ + ax + b (mod p)
        BigInteger ySquared = x.pow(3).add(a.multiply(x)).add(b).mod(p);
        // Calculate y = sqrt(y²) (mod p)
        BigInteger y = ySquared.modPow(p.add(BigInteger.ONE).divide(BigInteger.valueOf(4)), p);
        // Validate the point is on the curve
        if (y.pow(2).mod(p).compareTo(ySquared) != 0) {
            throw new IllegalArgumentException("Invalid point derived from x-coordinate");
        }
        return curve.createPoint(x, y);
    }

    /**
     * Convert ECPoint To ByteArray
     *
     * @param point
     * @return
     */
    public static byte[] getECPointBytes(ECPoint point) {
        byte[] xBytes = point.getAffineXCoord().getEncoded();
        byte[] yBytes = point.getAffineYCoord().getEncoded();
        byte[] combined = new byte[xBytes.length + yBytes.length];
        System.arraycopy(xBytes, 0, combined, 0, xBytes.length);
        System.arraycopy(yBytes, 0, combined, xBytes.length, yBytes.length);
        return combined;
    }

}
