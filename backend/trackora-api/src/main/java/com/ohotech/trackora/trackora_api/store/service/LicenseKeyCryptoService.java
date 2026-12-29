package com.ohotech.trackora.trackora_api.store.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Provides AES-256-GCM authenticated encryption and versioned keyed HMAC-SHA256
 * fingerprinting for third-party software license keys, with full key rotation support.
 *
 * <p>Fails closed if encryption or HMAC keys are not configured in the environment.
 * Never logs or returns plaintext keys in exceptions.
 */
@Service
public class LicenseKeyCryptoService {

    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_BITS = 128;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final byte[] encryptionKeyBytes;
    private final byte[] hmacKeyBytes;
    private final int keyVersion;
    private final int hmacKeyVersion;
    private final Map<Integer, byte[]> decryptionKeysByVersion = new HashMap<>();
    private final Map<Integer, byte[]> hmacKeysByVersion = new HashMap<>();

    public LicenseKeyCryptoService(String encryptionKeyB64OrText, String hmacKeyText) {
        this(encryptionKeyB64OrText, 1, "", hmacKeyText, 1, "");
    }

    public LicenseKeyCryptoService(
            String encryptionKeyB64OrText,
            int keyVersion,
            String previousKeysCsv,
            String hmacKeyText
    ) {
        this(encryptionKeyB64OrText, keyVersion, previousKeysCsv, hmacKeyText, 1, "");
    }

    @Autowired
    public LicenseKeyCryptoService(
            @Value("${trackora.store.license-encryption-key:}") String encryptionKeyB64OrText,
            @Value("${trackora.store.license-encryption-key-version:1}") int keyVersion,
            @Value("${trackora.store.license-previous-encryption-keys:}") String previousKeysCsv,
            @Value("${trackora.store.license-hmac-key:}") String hmacKeyText,
            @Value("${trackora.store.license-hmac-key-version:1}") int hmacKeyVersion,
            @Value("${trackora.store.license-previous-hmac-keys:}") String previousHmacKeysCsv
    ) {
        this.keyVersion = Math.max(1, keyVersion);
        this.hmacKeyVersion = Math.max(1, hmacKeyVersion);
        this.encryptionKeyBytes = deriveAes256Key(encryptionKeyB64OrText);
        if (this.encryptionKeyBytes.length == 32) {
            this.decryptionKeysByVersion.put(this.keyVersion, this.encryptionKeyBytes);
        }
        parseVersionedSecrets(previousKeysCsv, this.decryptionKeysByVersion, true);

        this.hmacKeyBytes = (hmacKeyText != null && !hmacKeyText.isBlank())
                ? hmacKeyText.trim().getBytes(StandardCharsets.UTF_8)
                : new byte[0];
        if (this.hmacKeyBytes.length >= 16) {
            this.hmacKeysByVersion.put(this.hmacKeyVersion, this.hmacKeyBytes);
        }
        parseVersionedSecrets(previousHmacKeysCsv, this.hmacKeysByVersion, false);
    }

    private static void parseVersionedSecrets(String csv, Map<Integer, byte[]> target, boolean aesDerive) {
        if (csv == null || csv.isBlank()) return;
        for (String entry : csv.split(",")) {
            String trimmed = entry.trim();
            int colon = trimmed.indexOf(':');
            if (colon > 0 && colon < trimmed.length() - 1) {
                int ver = Integer.parseInt(trimmed.substring(0, colon).trim());
                String secretVal = trimmed.substring(colon + 1).trim();
                byte[] bytes = aesDerive ? deriveAes256Key(secretVal) : secretVal.getBytes(StandardCharsets.UTF_8);
                if ((aesDerive && bytes.length == 32) || (!aesDerive && bytes.length >= 16)) {
                    target.putIfAbsent(ver, bytes);
                }
            }
        }
    }

    private static byte[] deriveAes256Key(String raw) {
        if (raw == null || raw.isBlank()) {
            return new byte[0];
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(raw.trim());
            if (decoded.length == 32) {
                return decoded;
            }
        } catch (IllegalArgumentException ignored) {
            // Fall back to SHA-256 derivation of non-base64 secret passphrase
        }
        try {
            return MessageDigest.getInstance("SHA-256").digest(raw.trim().getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to initialize AES-256 key.", ex);
        }
    }

    public boolean isConfigured() {
        return encryptionKeyBytes.length == 32 && hmacKeyBytes.length >= 16;
    }

    public boolean isHmacConfigured() {
        return hmacKeyBytes.length >= 16;
    }

    public int getKeyVersion() {
        return keyVersion;
    }

    public int getHmacKeyVersion() {
        return hmacKeyVersion;
    }

    public String encrypt(String plaintextKey) {
        if (!isConfigured()) {
            throw new IllegalStateException("Store license encryption keys (STORE_LICENSE_ENC_KEY / STORE_LICENSE_HMAC_KEY) are not configured.");
        }
        if (plaintextKey == null || plaintextKey.isBlank()) {
            throw new IllegalArgumentException("License key cannot be blank.");
        }
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(encryptionKeyBytes, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] ciphertext = cipher.doFinal(plaintextKey.trim().getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);
            return "v" + keyVersion + ":" + Base64.getEncoder().encodeToString(combined);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to encrypt license key.");
        }
    }

    public String decrypt(String encryptedPayload) {
        if (!isConfigured()) {
            throw new IllegalStateException("Store license encryption keys are not configured.");
        }
        if (encryptedPayload == null || !encryptedPayload.startsWith("v") || !encryptedPayload.contains(":")) {
            throw new IllegalArgumentException("Invalid encrypted license payload.");
        }
        try {
            int colon = encryptedPayload.indexOf(':');
            int payloadVersion = Integer.parseInt(encryptedPayload.substring(1, colon));
            byte[] keyBytes = decryptionKeysByVersion.get(payloadVersion);
            if (keyBytes == null || keyBytes.length != 32) {
                throw new IllegalStateException("No decryption key available for key version v" + payloadVersion + ".");
            }
            String b64 = encryptedPayload.substring(colon + 1);
            byte[] combined = Base64.getDecoder().decode(b64);
            byte[] iv = new byte[GCM_IV_LENGTH];
            byte[] ciphertext = new byte[combined.length - GCM_IV_LENGTH];
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH);
            System.arraycopy(combined, GCM_IV_LENGTH, ciphertext, 0, ciphertext.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(GCM_TAG_BITS, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (IllegalStateException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to decrypt license key.");
        }
    }

    public String reEncryptToCurrentVersion(String encryptedPayload) {
        String plaintext = decrypt(encryptedPayload);
        return encrypt(plaintext);
    }

    public String fingerprint(String plaintextKey) {
        if (hmacKeyBytes.length < 16) {
            throw new IllegalStateException("Store license HMAC key (STORE_LICENSE_HMAC_KEY) is not configured.");
        }
        return "v" + hmacKeyVersion + ":" + computeRawHmacHex(plaintextKey, hmacKeyBytes);
    }

    /**
     * Returns all valid fingerprint representations across current and previous HMAC key versions
     * (plus legacy unversioned hex) so duplicate detection remains intact during HMAC key rotation.
     */
    public List<String> allCandidateFingerprints(String plaintextKey) {
        if (hmacKeyBytes.length < 16) {
            throw new IllegalStateException("Store license HMAC key (STORE_LICENSE_HMAC_KEY) is not configured.");
        }
        Set<String> candidates = new LinkedHashSet<>();
        candidates.add(fingerprint(plaintextKey));
        for (Map.Entry<Integer, byte[]> entry : hmacKeysByVersion.entrySet()) {
            String hex = computeRawHmacHex(plaintextKey, entry.getValue());
            candidates.add("v" + entry.getKey() + ":" + hex);
            candidates.add(hex);
        }
        return new ArrayList<>(candidates);
    }

    private String computeRawHmacHex(String plaintextKey, byte[] keyBytes) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keyBytes, "HmacSHA256"));
            byte[] digest = mac.doFinal(plaintextKey.trim().toUpperCase().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to compute license fingerprint.");
        }
    }

    public static String maskKey(String plaintextKey) {
        if (plaintextKey == null || plaintextKey.isBlank()) {
            return "****";
        }
        String trimmed = plaintextKey.trim();
        if (trimmed.length() <= 4) {
            return "****";
        }
        return "****-****-" + trimmed.substring(trimmed.length() - 4);
    }

    public static String extractLast4(String plaintextKey) {
        if (plaintextKey == null) return "";
        String trimmed = plaintextKey.trim();
        return trimmed.length() <= 4 ? trimmed : trimmed.substring(trimmed.length() - 4);
    }
}
