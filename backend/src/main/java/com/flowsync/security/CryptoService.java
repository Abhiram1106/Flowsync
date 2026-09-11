package com.flowsync.security;

import com.flowsync.common.ErrorCode;
import com.flowsync.common.FlowSyncException;
import com.flowsync.config.FlowSyncProperties;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

@Service
public class CryptoService {
    private static final int IV_BYTES = 12;
    private final SecureRandom random = new SecureRandom();
    private final SecretKeySpec key;

    public CryptoService(FlowSyncProperties properties) {
        byte[] decoded = Base64.getDecoder().decode(properties.getWebhook().getEncryptionKey());
        try { key = new SecretKeySpec(decoded, "AES"); }
        finally { Arrays.fill(decoded, (byte) 0); }
    }

    public String randomToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        try { return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
        finally { Arrays.fill(bytes, (byte) 0); }
    }

    public String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty() || plaintext.length() > 4096) {
            throw new IllegalArgumentException("Invalid secret length");
        }
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv);
        byte[] clear = plaintext.getBytes(StandardCharsets.UTF_8);
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
            return Base64.getEncoder().encodeToString(iv) + ":"
                    + Base64.getEncoder().encodeToString(cipher.doFinal(clear));
        } catch (GeneralSecurityException exception) {
            throw new FlowSyncException(ErrorCode.INTERNAL_ERROR);
        } finally { Arrays.fill(clear, (byte) 0); }
    }

    public String decrypt(String encoded) {
        byte[] clear = null;
        try {
            if (encoded == null || encoded.length() > 8192) { throw new IllegalArgumentException(); }
            String[] parts = encoded.split(":", -1);
            if (parts.length != 2) { throw new IllegalArgumentException(); }
            byte[] iv = Base64.getDecoder().decode(parts[0]);
            byte[] ciphertext = Base64.getDecoder().decode(parts[1]);
            if (iv.length != IV_BYTES || ciphertext.length < 16) { throw new IllegalArgumentException(); }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
            clear = cipher.doFinal(ciphertext);
            return new String(clear, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new FlowSyncException(ErrorCode.INTERNAL_ERROR);
        } finally { if (clear != null) { Arrays.fill(clear, (byte) 0); } }
    }

    public String sha256(String value) {
        if (value == null) { throw new IllegalArgumentException("Missing token"); }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new FlowSyncException(ErrorCode.INTERNAL_ERROR);
        }
    }

    public boolean constantTimeHashEquals(String expectedHex, String actualHex) {
        if (expectedHex == null || actualHex == null || expectedHex.length() != 64 || actualHex.length() != 64) {
            return false;
        }
        try {
            return MessageDigest.isEqual(HexFormat.of().parseHex(expectedHex), HexFormat.of().parseHex(actualHex));
        } catch (IllegalArgumentException exception) { return false; }
    }
}
