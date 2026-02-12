package com.tariffe.common.security.encryption;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import javax.crypto.Cipher;

/**
 * RSA Encryptor
 *
 * <p>Provides RSA-2048 encryption, decryption, signing and verification
 *
 * @author Tariffe Platform
 * @since 1.0.0
 */
public class RsaEncryptor {

    private static final String ALGORITHM = "RSA";
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";
    private static final String TRANSFORMATION = "RSA/ECB/PKCS1Padding";
    private static final int KEY_SIZE = 2048;
    private static final int MAX_ENCRYPT_BLOCK = KEY_SIZE / 8 - 11; // 245 bytes for 2048-bit key

    /**
     * Generate RSA key pair (2048 bits)
     *
     * @return RSA key pair
     */
    public KeyPair generateKeyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM);
            keyPairGenerator.initialize(KEY_SIZE, new SecureRandom());
            return keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new SecurityException("Failed to generate RSA key pair", e);
        }
    }

    /**
     * Get public key as Base64 encoded string
     *
     * @param keyPair Key pair
     * @return Base64 encoded public key
     */
    public String getPublicKeyAsString(KeyPair keyPair) {
        return Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }

    /**
     * Get private key as Base64 encoded string
     *
     * @param keyPair Key pair
     * @return Base64 encoded private key
     */
    public String getPrivateKeyAsString(KeyPair keyPair) {
        return Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
    }

    /**
     * Create key pair from string representations
     *
     * @param publicKeyStr  Base64 encoded public key (can be null)
     * @param privateKeyStr Base64 encoded private key (can be null)
     * @return Key pair with available keys
     */
    public KeyPair keyPairFromStrings(String publicKeyStr, String privateKeyStr) {
        try {
            PublicKey publicKey = null;
            PrivateKey privateKey = null;

            if (publicKeyStr != null && !publicKeyStr.isEmpty()) {
                byte[] publicKeyBytes = Base64.getDecoder().decode(publicKeyStr);
                X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);
                KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
                publicKey = keyFactory.generatePublic(keySpec);
            }

            if (privateKeyStr != null && !privateKeyStr.isEmpty()) {
                byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyStr);
                PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
                KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
                privateKey = keyFactory.generatePrivate(keySpec);
            }

            return new KeyPair(publicKey, privateKey);
        } catch (Exception e) {
            throw new SecurityException("Failed to create key pair from strings", e);
        }
    }

    /**
     * Encrypt with RSA public key
     *
     * @param plainText   Text to encrypt
     * @param publicKeyStr Base64 encoded public key
     * @return Base64 encoded ciphertext
     * @throws IllegalArgumentException if parameters are invalid
     */
    public String encryptWithPublicKey(String plainText, String publicKeyStr) {
        validatePlainText(plainText);
        validatePublicKey(publicKeyStr);

        if (plainText.getBytes(StandardCharsets.UTF_8).length > MAX_ENCRYPT_BLOCK) {
            throw new IllegalArgumentException(
                    "plainText is too long for RSA encryption. Max size: " + MAX_ENCRYPT_BLOCK + " bytes");
        }

        try {
            KeyPair keyPair = keyPairFromStrings(publicKeyStr, null);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, keyPair.getPublic());

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("RSA encryption failed", e);
        }
    }

    /**
     * Decrypt with RSA private key
     *
     * @param cipherText   Base64 encoded ciphertext
     * @param privateKeyStr Base64 encoded private key
     * @return Decrypted plaintext
     * @throws IllegalArgumentException if parameters are invalid
     */
    public String decryptWithPrivateKey(String cipherText, String privateKeyStr) {
        validateCipherText(cipherText);
        validatePrivateKey(privateKeyStr);

        try {
            KeyPair keyPair = keyPairFromStrings(null, privateKeyStr);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, keyPair.getPrivate());

            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(cipherText));
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("RSA decryption failed", e);
        }
    }

    /**
     * Sign data with RSA private key
     *
     * @param data          Data to sign
     * @param privateKeyStr Base64 encoded private key
     * @return Base64 encoded signature
     * @throws IllegalArgumentException if parameters are invalid
     */
    public String sign(String data, String privateKeyStr) {
        validateData(data);
        validatePrivateKey(privateKeyStr);

        try {
            KeyPair keyPair = keyPairFromStrings(null, privateKeyStr);
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initSign(keyPair.getPrivate());
            signature.update(data.getBytes(StandardCharsets.UTF_8));

            byte[] signatureBytes = signature.sign();
            return Base64.getEncoder().encodeToString(signatureBytes);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new SecurityException("RSA signing failed", e);
        }
    }

    /**
     * Verify signature with RSA public key
     *
     * @param data         Original data
     * @param signatureStr Base64 encoded signature
     * @param publicKeyStr Base64 encoded public key
     * @return true if signature is valid, false otherwise
     * @throws IllegalArgumentException if parameters are invalid
     */
    public boolean verify(String data, String signatureStr, String publicKeyStr) {
        validateData(data);
        validateSignature(signatureStr);
        validatePublicKey(publicKeyStr);

        try {
            KeyPair keyPair = keyPairFromStrings(publicKeyStr, null);
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initVerify(keyPair.getPublic());
            signature.update(data.getBytes(StandardCharsets.UTF_8));

            byte[] signatureBytes = Base64.getDecoder().decode(signatureStr);
            return signature.verify(signatureBytes);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate plainText parameter
     *
     * @param plainText Text to validate
     */
    private void validatePlainText(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("plainText cannot be null");
        }
    }

    /**
     * Validate cipherText parameter
     *
     * @param cipherText Ciphertext to validate
     */
    private void validateCipherText(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) {
            throw new IllegalArgumentException("cipherText cannot be null or empty");
        }
    }

    /**
     * Validate data parameter
     *
     * @param data Data to validate
     */
    private void validateData(String data) {
        if (data == null) {
            throw new IllegalArgumentException("data cannot be null");
        }
    }

    /**
     * Validate publicKey parameter
     *
     * @param publicKey Public key to validate
     */
    private void validatePublicKey(String publicKey) {
        if (publicKey == null || publicKey.isEmpty()) {
            throw new IllegalArgumentException("publicKey cannot be null or empty");
        }
    }

    /**
     * Validate privateKey parameter
     *
     * @param privateKey Private key to validate
     */
    private void validatePrivateKey(String privateKey) {
        if (privateKey == null || privateKey.isEmpty()) {
            throw new IllegalArgumentException("privateKey cannot be null or empty");
        }
    }

    /**
     * Validate signature parameter
     *
     * @param signature Signature to validate
     */
    private void validateSignature(String signature) {
        if (signature == null || signature.isEmpty()) {
            throw new IllegalArgumentException("signature cannot be null or empty");
        }
    }
}
