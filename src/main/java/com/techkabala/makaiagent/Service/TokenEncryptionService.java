package com.techkabala.makaiagent.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class TokenEncryptionService {

    private static final String TRANSFORMATION =
            "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;

    private final SecretKey key;
    private final SecureRandom secureRandom = new SecureRandom();

    public TokenEncryptionService(
            @Value("${app.token-encryption-key}") String encodedKey
    ) {
        byte[] decoded = Base64.getDecoder().decode(encodedKey);

        if (decoded.length != 32) {
            throw new IllegalArgumentException(
                    "TOKEN_ENCRYPTION_KEY must decode to 32 bytes"
            );
        }

        this.key = new SecretKeySpec(decoded, "AES");
    }

    public String encrypt(String plaintext) throws Exception {

        byte[] iv = new byte[IV_LENGTH];
        secureRandom.nextBytes(iv);

        Cipher cipher =
                Cipher.getInstance(TRANSFORMATION);

        cipher.init(
                Cipher.ENCRYPT_MODE,
                key,
                new GCMParameterSpec(TAG_LENGTH, iv)
        );

        byte[] ciphertext =
                cipher.doFinal(
                        plaintext.getBytes(StandardCharsets.UTF_8)
                );

        byte[] result =
                new byte[iv.length + ciphertext.length];

        System.arraycopy(
                iv,
                0,
                result,
                0,
                iv.length
        );

        System.arraycopy(
                ciphertext,
                0,
                result,
                iv.length,
                ciphertext.length
        );

        return Base64.getEncoder()
                .encodeToString(result);
    }

    public String decrypt(String encrypted) throws Exception {

        byte[] combined =
                Base64.getDecoder().decode(encrypted);

        byte[] iv =
                new byte[IV_LENGTH];

        byte[] ciphertext =
                new byte[combined.length - IV_LENGTH];

        System.arraycopy(
                combined,
                0,
                iv,
                0,
                IV_LENGTH
        );

        System.arraycopy(
                combined,
                IV_LENGTH,
                ciphertext,
                0,
                ciphertext.length
        );

        Cipher cipher =
                Cipher.getInstance(TRANSFORMATION);

        cipher.init(
                Cipher.DECRYPT_MODE,
                key,
                new GCMParameterSpec(TAG_LENGTH, iv)
        );

        byte[] plaintext =
                cipher.doFinal(ciphertext);

        return new String(
                plaintext,
                StandardCharsets.UTF_8
        );
    }
}



