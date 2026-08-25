package com.techkabala.makaiagent.Service;

//receive password from frontend and encrypt it using the AES Password Encryption Technique

import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Service
public class AESPasswordService {

    private static final String PASSPHRASE =
            "base64:xQlS1TJxN4yNH/BtS6nH8IeoqiVWthsY";

    private final SecureRandom random = new SecureRandom();

    public String encrypt(String password) throws Exception {

        // CryptoJS/OpenSSL uses an 8-byte salt
        byte[] salt = new byte[8];
        random.nextBytes(salt);

        byte[][] keyAndIv = evpBytesToKey(
                PASSPHRASE.getBytes(StandardCharsets.UTF_8),
                salt,
                32,
                16
        );

        SecretKeySpec key =
                new SecretKeySpec(keyAndIv[0], "AES");

        IvParameterSpec iv =
                new IvParameterSpec(keyAndIv[1]);

        Cipher cipher =
                Cipher.getInstance("AES/CBC/PKCS5Padding");

        cipher.init(
                Cipher.ENCRYPT_MODE,
                key,
                iv
        );

        byte[] ciphertext = cipher.doFinal(
                password.getBytes(StandardCharsets.UTF_8)
        );

        byte[] output = new byte[
                8 + salt.length + ciphertext.length
                ];

        System.arraycopy(
                "Salted__".getBytes(StandardCharsets.US_ASCII),
                0,
                output,
                0,
                8
        );

        System.arraycopy(
                salt,
                0,
                output,
                8,
                salt.length
        );

        System.arraycopy(
                ciphertext,
                0,
                output,
                16,
                ciphertext.length
        );

        return Base64.getEncoder()
                .encodeToString(output);
    }

    private byte[][] evpBytesToKey(
            byte[] password,
            byte[] salt,
            int keyLength,
            int ivLength
    ) throws Exception {

        byte[] derived = new byte[keyLength + ivLength];
        byte[] previous = new byte[0];

        int offset = 0;

        while (offset < derived.length) {

            MessageDigest md =
                    MessageDigest.getInstance("MD5");

            md.update(previous);
            md.update(password);
            md.update(salt);

            previous = md.digest();

            int length = Math.min(
                    previous.length,
                    derived.length - offset
            );

            System.arraycopy(
                    previous,
                    0,
                    derived,
                    offset,
                    length
            );

            offset += length;
        }

        return new byte[][] {
                Arrays.copyOfRange(
                        derived,
                        0,
                        keyLength
                ),
                Arrays.copyOfRange(
                        derived,
                        keyLength,
                        keyLength + ivLength
                )
        };
    }
}
