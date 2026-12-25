package com.shopstream.gatewayservice.security;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

final class PublicKeyLoader {

    private PublicKeyLoader() {
    }

    static RSAPublicKey load(Path file) {
        try {
            String base64 = Files.readString(file)
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] der = Base64.getDecoder().decode(base64);
            return (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new X509EncodedKeySpec(der));
        } catch (IOException | GeneralSecurityException | IllegalArgumentException | ClassCastException e) {
            throw new IllegalStateException("Cannot read an RSA public key from JWT_PUBLIC_KEY_FILE ("
                    + file + "). Check that the file exists and starts with -----BEGIN PUBLIC KEY-----.", e);
        }
    }
}
