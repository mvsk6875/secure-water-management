// In SecurityUtils.java
package com.nursyuhada.waterappmanagement;

import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Handles encryption and decryption of data using a key securely
 * managed by the Android Keystore System.
 */
public class SecurityUtils {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12; // 96 bits
    private static final int GCM_TAG_LENGTH = 128; // 128 bits
    private static final String TAG = "SecurityUtils";

    private KeyStoreHelper keyStoreHelper;

    public SecurityUtils() {
        try {
            this.keyStoreHelper = new KeyStoreHelper();
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize KeyStoreHelper", e);
            // In a real app, you might want to handle this more gracefully
            // For this project, logging the error is sufficient.
        }
    }

    public String encrypt(String plaintext) {
        if (keyStoreHelper == null || plaintext == null) {
            return null;
        }

        try {
            SecretKey secretKey = keyStoreHelper.getOrCreateSecretKey();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            // Create a random Initialization Vector (IV)
            byte[] iv = new byte[GCM_IV_LENGTH];
            new SecureRandom().nextBytes(iv);
            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            cipher.init(Cipher.ENCRYPT_MODE, secretKey, parameterSpec);

            byte[] encryptedData = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            // IMPORTANT: Prepend the IV to the ciphertext for decryption
            byte[] ivAndEncryptedData = new byte[iv.length + encryptedData.length];
            System.arraycopy(iv, 0, ivAndEncryptedData, 0, iv.length);
            System.arraycopy(encryptedData, 0, ivAndEncryptedData, iv.length, encryptedData.length);

            Log.d(TAG, "Encryption successful.");
            return Base64.encodeToString(ivAndEncryptedData, Base64.DEFAULT);

        } catch (Exception e) {
            Log.e(TAG, "Encryption failed.", e);
            return null;
        }
    }

    public String decrypt(String encryptedString) {
        if (keyStoreHelper == null || encryptedString == null) {
            return null;
        }

        try {
            byte[] ivAndEncryptedData = Base64.decode(encryptedString, Base64.DEFAULT);

            SecretKey secretKey = keyStoreHelper.getOrCreateSecretKey();
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);

            // Extract the IV from the beginning of the data
            byte[] iv = new byte[GCM_IV_LENGTH];
            System.arraycopy(ivAndEncryptedData, 0, iv, 0, iv.length);

            GCMParameterSpec parameterSpec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, parameterSpec);

            // Decrypt the rest of the data (after the IV)
            byte[] decryptedData = cipher.doFinal(ivAndEncryptedData, iv.length, ivAndEncryptedData.length - iv.length);

            Log.d(TAG, "Decryption successful.");
            return new String(decryptedData, StandardCharsets.UTF_8);

        } catch (Exception e) {
            Log.e(TAG, "Decryption failed.", e);
            return null;
        }
    }
}
