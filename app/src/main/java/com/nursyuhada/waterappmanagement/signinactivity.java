package com.nursyuhada.waterappmanagement;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton; // <-- NEW IMPORT
import android.widget.Toast;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Executor; // <-- NEW IMPORT

public class signinactivity extends AppCompatActivity {

    // --- UI and Firebase Variables ---
    TextInputLayout Email, Password;
    Button SignIn;
    MaterialCardView SignUp;
    Button ForgotPassword;
    ImageButton biometricLoginButton; // <-- NEW: For fingerprint
    FirebaseAuth mAuth;

    // --- Biometric Variables ---
    private Executor executor;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        // --- Initialize ---
        mAuth = FirebaseAuth.getInstance();
        Email = findViewById(R.id.signin_email);
        Password = findViewById(R.id.signin_password);
        SignIn = findViewById(R.id.signin_btn);
        SignUp = findViewById(R.id.signintosignup_btn);
        ForgotPassword = findViewById(R.id.forgot_password_btn);
        biometricLoginButton = findViewById(R.id.biometric_login_btn); // Hook the new button

        // --- Set Click Listeners ---
        SignIn.setOnClickListener(v -> loginUser(true)); // Pass true to save credentials
        SignUp.setOnClickListener(v -> startActivity(new Intent(signinactivity.this, signupactivity.class)));

        // ======================================================================================
        // THIS IS THE FIX. The line below has been commented out to prevent the crash.
        // You can uncomment it later when you create the ForgotPasswordActivity.
        // ForgotPassword.setOnClickListener(v -> startActivity(new Intent(signinactivity.this, ForgotPasswordActivity.class)));
        // ======================================================================================

        // --- Biometric Setup ---
        executor = ContextCompat.getMainExecutor(this);
        // This is where you call the method you posted
        setupBiometricAuthentication();
    }

    // THIS IS THE METHOD YOU ASKED ABOUT - IT IS PLACED HERE
    private void setupBiometricAuthentication() {
        BiometricManager biometricManager = BiometricManager.from(this);
        switch (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL)) {
            case BiometricManager.BIOMETRIC_SUCCESS:
                biometricLoginButton.setVisibility(ImageButton.VISIBLE);
                break;
            case BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE:
            case BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE:
            case BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED:
                biometricLoginButton.setVisibility(ImageButton.GONE);
                break;
        }

        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                String savedEmail = loadSecureData("user_email");
                String savedPassword = loadSecureData("user_password");

                if (!savedEmail.isEmpty() && !savedPassword.isEmpty()) {
                    Email.getEditText().setText(savedEmail);
                    Password.getEditText().setText(savedPassword);
                    loginUser(false); // Pass false to avoid re-saving
                } else {
                    Toast.makeText(getApplicationContext(), "Please log in with password once to enable this feature.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(getApplicationContext(), "Authentication failed", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                // Don't show toast for user cancellation
                if (errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON && errorCode != BiometricPrompt.ERROR_USER_CANCELED) {
                    Toast.makeText(getApplicationContext(), "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
                }
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Water App Login")
                .setSubtitle("Log in using your biometric credential")
                .setNegativeButtonText("Use account password")
                .build();

        biometricLoginButton.setOnClickListener(v -> biometricPrompt.authenticate(promptInfo));
    }

    private void loginUser(boolean shouldSaveCredentials) {
        if (!validateEmail() || !validatePassword()) {
            return;
        }

        String email = Objects.requireNonNull(Email.getEditText()).getText().toString().trim();
        String password = Objects.requireNonNull(Password.getEditText()).getText().toString().trim();

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                FirebaseUser user = mAuth.getCurrentUser();
                if (user != null && user.isEmailVerified()) {
                    Toast.makeText(signinactivity.this, "Logged in Successfully", Toast.LENGTH_SHORT).show();
                    logAudit(user.getUid(), "LOGIN_SUCCESS");

                    if (shouldSaveCredentials) {
                        saveSecureData("user_email", email);
                        saveSecureData("user_password", password);
                    }

                    startActivity(new Intent(getApplicationContext(), homepageactivity.class));
                    finish();
                } else {
                    mAuth.signOut();
                    Toast.makeText(signinactivity.this, "Please verify your email address.", Toast.LENGTH_LONG).show();
                }
            } else {
                Toast.makeText(signinactivity.this, "Login Failed: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveSecureData(String key, String value) {
        try {
            MasterKey masterKey = new MasterKey.Builder(this).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build();
            SharedPreferences sharedPreferences = EncryptedSharedPreferences.create(
                    this, "secret_user_credentials", masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(key, value);
            editor.apply();
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
        }
    }

    private String loadSecureData(String key) {
        try {
            MasterKey masterKey = new MasterKey.Builder(this).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build();
            SharedPreferences sharedPreferences = EncryptedSharedPreferences.create(
                    this, "secret_user_credentials", masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
            return sharedPreferences.getString(key, "");
        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    private void logAudit(String userId, String action) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> logEntry = new HashMap<>();
        logEntry.put("user_uid", userId);
        logEntry.put("action", action);
        logEntry.put("ip_address", "192.168.1.1 (Mock)");
        logEntry.put("timestamp", FieldValue.serverTimestamp());
        db.collection("audit_logs").add(logEntry);
    }

    private Boolean validateEmail() {
        String val_email = Objects.requireNonNull(Email.getEditText()).getText().toString();
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        if (val_email.isEmpty()) {
            Email.setError("Field cannot be empty");
            return false;
        } else if (!val_email.matches(emailPattern)) {
            Email.setError("Invalid email address");
            return false;
        } else {
            Email.setError(null);
            Email.setErrorEnabled(false);
            return true;
        }
    }

    private Boolean validatePassword() {
        String val_password = Objects.requireNonNull(Password.getEditText()).getText().toString();
        if (val_password.isEmpty()) {
            Password.setError("Field cannot be empty");
            return false;
        } else {
            Password.setError(null);
            Password.setErrorEnabled(false);
            return true;
        }
    }
}
