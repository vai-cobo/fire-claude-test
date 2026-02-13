package com.weathergis.enterprise.util;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Cryptography Utilities
 *
 * CRITICAL VULNERABILITIES:
 * - Uses weak algorithms (DES, MD5, SHA-1)
 * - Hardcoded encryption keys
 * - Uses deprecated/insecure Bouncy Castle 1.52
 * - ECB mode (no IV, pattern leakage)
 * - Weak key sizes
 * - Deprecated Java security APIs
 */
@SuppressWarnings("deprecation")
public class CryptoUtils {

    static {
        // Old Bouncy Castle provider (1.52 from 2015 with vulnerabilities)
        Security.addProvider(new BouncyCastleProvider());
    }

    // CRITICAL: Hardcoded encryption keys
    private static final String DES_KEY = "12345678"; // 8 bytes for DES
    private static final String AES_KEY = "0123456789ABCDEF"; // 16 bytes for AES-128

    /**
     * VULNERABLE: DES encryption (deprecated, weak 56-bit key)
     * ECB mode leaks patterns (no IV)
     */
    public static String encryptDES(String plaintext) throws Exception {
        // WEAK: DES is deprecated and broken
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");

        // VULNERABLE: Hardcoded key
        byte[] keyBytes = DES_KEY.getBytes();
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "DES");

        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        byte[] encrypted = cipher.doFinal(plaintext.getBytes());

        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * VULNERABLE: DES decryption with hardcoded key
     */
    public static String decryptDES(String ciphertext) throws Exception {
        Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");

        byte[] keyBytes = DES_KEY.getBytes();
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "DES");

        cipher.init(Cipher.DECRYPT_MODE, keySpec);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(ciphertext));

        return new String(decrypted);
    }

    /**
     * VULNERABLE: AES with ECB mode (no IV, pattern leakage)
     */
    public static String encryptAESECB(String plaintext) throws Exception {
        // VULNERABLE: ECB mode doesn't use IV, identical blocks produce identical ciphertext
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");

        // VULNERABLE: Hardcoded key
        SecretKeySpec keySpec = new SecretKeySpec(AES_KEY.getBytes(), "AES");

        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        byte[] encrypted = cipher.doFinal(plaintext.getBytes());

        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * VULNERABLE: MD5 hashing (cryptographically broken)
     */
    public static String hashMD5(String input) throws NoSuchAlgorithmException {
        // WEAK: MD5 is broken, collision attacks possible
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] hash = md.digest(input.getBytes());

        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }

        return hexString.toString();
    }

    /**
     * VULNERABLE: SHA-1 hashing (deprecated, collision attacks)
     */
    public static String hashSHA1(String input) throws NoSuchAlgorithmException {
        // WEAK: SHA-1 is deprecated, use SHA-256 or better
        MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
        byte[] hash = sha1.digest(input.getBytes());

        return Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Password "hashing" using MD5 - EXTREMELY WEAK
     */
    public static String hashPassword(String password) {
        try {
            // CRITICAL: MD5 for passwords with no salt!
            return hashMD5(password);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verify password using MD5 - timing attack vulnerable
     */
    public static boolean verifyPassword(String password, String hash) {
        try {
            String computedHash = hashMD5(password);

            // VULNERABLE: Not using constant-time comparison (timing attack)
            return computedHash.equals(hash);

        } catch (NoSuchAlgorithmException e) {
            return false;
        }
    }

    /**
     * Generate weak RSA key pair (512-bit - too small!)
     */
    public static KeyPair generateWeakRSAKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");

        // WEAK: 512-bit RSA is breakable, should use 2048+ bits
        keyGen.initialize(512);

        return keyGen.generateKeyPair();
    }

    /**
     * Encrypt with weak RSA
     */
    public static String encryptRSA(String plaintext, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        byte[] encrypted = cipher.doFinal(plaintext.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * Sign data with MD5withRSA (deprecated, weak)
     */
    public static String signWithMD5RSA(String data, PrivateKey privateKey) throws Exception {
        // WEAK: MD5withRSA is deprecated and vulnerable
        Signature signature = Signature.getInstance("MD5withRSA");
        signature.initSign(privateKey);
        signature.update(data.getBytes());

        byte[] sig = signature.sign();
        return Base64.getEncoder().encodeToString(sig);
    }

    /**
     * Generate random token using weak SecureRandom seeding
     */
    public static String generateToken() {
        // VULNERABLE: Not using proper random seeding
        SecureRandom random = new SecureRandom();

        // Weak: Using predictable seed
        random.setSeed(System.currentTimeMillis());

        byte[] bytes = new byte[16];
        random.nextBytes(bytes);

        return Base64.getEncoder().encodeToString(bytes);
    }

    /**
     * XOR "encryption" - toy cipher, not cryptographically secure
     */
    public static String xorEncrypt(String plaintext, String key) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < plaintext.length(); i++) {
            // Simple XOR with repeating key
            result.append((char) (plaintext.charAt(i) ^ key.charAt(i % key.length())));
        }

        return Base64.getEncoder().encodeToString(result.toString().getBytes());
    }
}
