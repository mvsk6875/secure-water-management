package com.nursyuhada.waterappmanagement;

import android.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class SecurityUtils {
    // In a real production app, store this in Android Keystore.
    // For this prototype, we use a hardcoded key for demonstration.
    private static final String SECRET_KEY = "1234567890123456"; // 16 chars = 128 bit

    public static String encrypt(String input) {
        try {
            SecretKeySpec key = new SecretKeySpec(SECRET_KEY.getBytes(), "AES");
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encryptedVal = cipher.doFinal(input.getBytes());
            return Base64.encodeToString(encryptedVal, Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return input;
        }
    }
}