// In KeyStoreHelper.java

package com.nursyuhada.waterappmanagement;

import android.os.Build;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Log;

import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableEntryException;
import java.security.cert.CertificateException;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * Manages the creation and retrieval of cryptographic keys
 * from the Android Keystore System. This provides hardware-backed
 * security, preventing key extraction.
 */
public class KeyStoreHelper {

    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String KEY_ALIAS = "MySuperSecretKeyAlias"; // An alias to identify our key in the Keystore
    private static final String TAG = "KeyStoreHelper";

    private KeyStore keyStore;

    public KeyStoreHelper() throws KeyStoreException, CertificateException, NoSuchAlgorithmException, IOException {
        keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
        keyStore.load(null);
    }

    /**
     * Gets the SecretKey from the Keystore. If it doesn't exist, it creates a new one.
     * @return The SecretKey to be used for encryption/decryption.
     * @throws Exception if key generation or retrieval fails.
     */
    public SecretKey getOrCreateSecretKey() throws Exception {
        // Check if the key already exists
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            Log.d(TAG, "Key not found in Keystore. Generating a new one.");
            generateSecretKey();
        }
        Log.d(TAG, "Key found in Keystore. Retrieving it.");
        // Retrieve the existing key
        KeyStore.SecretKeyEntry secretKeyEntry = (KeyStore.SecretKeyEntry) keyStore.getEntry(KEY_ALIAS, null);
        return secretKeyEntry.getSecretKey();
    }

    private void generateSecretKey() throws NoSuchProviderException, NoSuchAlgorithmException, InvalidAlgorithmParameterException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);

        KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM) // A modern, secure block mode
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256); // A strong key size

        keyGenerator.init(builder.build());
        keyGenerator.generateKey();
        Log.d(TAG, "New AES 256 key generated and stored in Keystore under alias: " + KEY_ALIAS);
    }
}
