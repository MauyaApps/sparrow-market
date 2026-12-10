package com.sparrowmarket.store;

import android.util.Base64;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;

/**
 * Checks the signed catalog from GET /catalog.signed.
 * Format: first line = base64 RSA signature (SHA256withRSA) of everything after the first newline,
 * the rest = catalog.json exactly as it was signed.
 */
final class CatalogSig {
    private CatalogSig() {}

    /** Returns the catalog bytes if the signature is valid, otherwise null. */
    static byte[] open(byte[] data) {
        try {
            int nl = -1;
            for (int i = 0; i < data.length; i++) {
                if (data[i] == '\n') {
                    nl = i;
                    break;
                }
            }
            if (nl < 100) {
                return null;
            }
            byte[] sig = Base64.decode(new String(data, 0, nl, "US-ASCII").trim(), Base64.DEFAULT);
            byte[] body = new byte[data.length - nl - 1];
            System.arraycopy(data, nl + 1, body, 0, body.length);

            byte[] mod = Base64.decode(CatalogKey.MODULUS, Base64.DEFAULT);
            byte[] exp = Base64.decode(CatalogKey.EXPONENT, Base64.DEFAULT);
            PublicKey key = KeyFactory.getInstance("RSA")
                    .generatePublic(new RSAPublicKeySpec(new BigInteger(1, mod), new BigInteger(1, exp)));
            Signature s = Signature.getInstance("SHA256withRSA");
            s.initVerify(key);
            s.update(body);
            return s.verify(sig) ? body : null;
        } catch (Exception e) {
            return null;
        }
    }
}
