package com.shopstream.userservice.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Reads RSA keys from PEM files. Error messages name the environment variable and the path,
 * never the key material.
 */
public final class PemKeys {

    private PemKeys() {
    }

    /** Reads a PKCS#8 PEM private key ("-----BEGIN PRIVATE KEY-----"). */
    public static RSAPrivateKey readPrivateKey(String file, String envName) {
        byte[] der = readPem(file, envName, "PRIVATE KEY");
        try {
            return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
        } catch (GeneralSecurityException | ClassCastException ex) {
            throw new IllegalStateException(envName + " does not point to a PKCS#8 RSA private key: " + file);
        }
    }

    /** Reads an X.509 PEM public key ("-----BEGIN PUBLIC KEY-----"). */
    public static RSAPublicKey readPublicKey(String file, String envName) {
        byte[] der = readPem(file, envName, "PUBLIC KEY");
        try {
            return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(der));
        } catch (GeneralSecurityException | ClassCastException ex) {
            throw new IllegalStateException(envName + " does not point to an X.509 RSA public key: " + file);
        }
    }

    private static byte[] readPem(String file, String envName, String type) {
        if (file == null || file.isBlank() || file.startsWith("${")) {
            throw new IllegalStateException(envName + " is not set; it must contain the path of the " + type + " PEM file");
        }
        String pem;
        try {
            pem = Files.readString(Path.of(file));
        } catch (IOException | RuntimeException ex) {
            throw new IllegalStateException(envName + " points to a file that cannot be read: " + file);
        }
        String begin = "-----BEGIN " + type + "-----";
        String end = "-----END " + type + "-----";
        int from = pem.indexOf(begin);
        int to = pem.indexOf(end);
        if (from < 0 || to < from) {
            throw new IllegalStateException(envName + " does not point to a " + type + " PEM file: " + file);
        }
        String base64 = pem.substring(from + begin.length(), to).replaceAll("\\s", "");
        try {
            return Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(envName + " points to a damaged PEM file: " + file);
        }
    }
}
