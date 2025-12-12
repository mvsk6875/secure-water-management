package com.nursyuhada.waterappmanagement;

// --- 1. IMPORTS FOR ENCRYPTED PREFERENCES ---
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import android.content.SharedPreferences;

import androidx.appcompat.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// It correctly extends BaseActivity for session timeout
public class myaccountactivity extends BaseActivity {

    // Declarations: Added accountNo
    TextInputLayout fullName, email, phoneNo, address, accountNo;
    TextView nameLabel, usernameLabel;
    Button updateButton, changePasswordButton;
    FirebaseAuth mAuth;
    FirebaseFirestore db;
    String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_account);

        // Initialization
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUserId = mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getUid() : null;

        // Link views to their XML IDs: Added accountNo
        accountNo = findViewById(R.id.acc_no_layout);
        fullName = findViewById(R.id.fullname_acc);
        email = findViewById(R.id.email_acc);
        phoneNo = findViewById(R.id.phoneNo_acc);
        address = findViewById(R.id.address_acc);
        nameLabel = findViewById(R.id.name_label);
        usernameLabel = findViewById(R.id.username_label);
        updateButton = findViewById(R.id.update_info_btn);
        changePasswordButton = findViewById(R.id.change_password_btn);


        // Instantly load the user's name from the secure cache for a fast UI response.
        String locallyStoredName = loadSecureData("user_full_name");
        if (locallyStoredName != null && !locallyStoredName.isEmpty()) {
            nameLabel.setText(locallyStoredName); // Set the name instantly from secure cache
        }

        if (currentUserId != null) {
            // This will run in the background to get the freshest data from Firestore
            fetchUserData();
        } else {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, signinactivity.class));
            finish();
        }

        // The re-authentication logic remains the same and is a great security feature.
        updateButton.setOnClickListener(v -> {
            promptForPassword(() -> updateUserData());
        });

        changePasswordButton.setOnClickListener(v -> {
            promptForPassword(() -> sendPasswordReset());
        });
    }

    private void fetchUserData() {
        db.collection("users").document(currentUserId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Retrieve all necessary data from the document
                        String nameDB = documentSnapshot.getString("fullName");
                        String usernameDB = documentSnapshot.getString("username");
                        String emailDB = documentSnapshot.getString("email");
                        String phoneDB = documentSnapshot.getString("phoneNo");
                        String addressDB = documentSnapshot.getString("address");
                        String accountNoDB = documentSnapshot.getString("accountNo"); // Get the Account Number

                        // After getting the latest data, save the name to the encrypted cache.
                        if (nameDB != null) {
                            saveSecureData("user_full_name", nameDB);
                        }

                        // Update UI with the fresh data from Firestore
                        nameLabel.setText(nameDB);
                        usernameLabel.setText("@" + usernameDB);
                        Objects.requireNonNull(accountNo.getEditText()).setText(accountNoDB); // Set the Account Number text
                        Objects.requireNonNull(fullName.getEditText()).setText(nameDB);
                        Objects.requireNonNull(email.getEditText()).setText(emailDB);
                        Objects.requireNonNull(phoneNo.getEditText()).setText(phoneDB);
                        Objects.requireNonNull(address.getEditText()).setText(addressDB);
                    }
                });
    }

    // --- START OF SECURE STORAGE METHODS ---

    /**
     * Saves data securely using the modern EncryptedSharedPreferences API.
     */
    private void saveSecureData(String key, String value) {
        try {
            MasterKey masterKey = new MasterKey.Builder(getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            SharedPreferences sharedPreferences = EncryptedSharedPreferences.create(
                    getApplicationContext(),
                    "secret_user_data", // Filename for the encrypted file
                    masterKey,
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

    /**
     * Retrieves decrypted data using the modern EncryptedSharedPreferences API.
     */
    private String loadSecureData(String key) {
        try {
            MasterKey masterKey = new MasterKey.Builder(getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            SharedPreferences sharedPreferences = EncryptedSharedPreferences.create(
                    getApplicationContext(),
                    "secret_user_data",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );

            return sharedPreferences.getString(key, "");

        } catch (GeneralSecurityException | IOException e) {
            e.printStackTrace();
            return ""; // Return empty string on error to prevent crashes
        }
    }

    // --- END OF SECURE STORAGE METHODS ---

    private void promptForPassword(Runnable onVerified) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Cannot verify user. Please log in again.", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Verify Your Identity");
        builder.setMessage("Please enter your password to continue.");

        final EditText passwordInput = new EditText(this);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(passwordInput);

        builder.setPositiveButton("Verify", (dialog, which) -> {
            String password = passwordInput.getText().toString();
            if (password.isEmpty()) {
                Toast.makeText(this, "Password cannot be empty.", Toast.LENGTH_SHORT).show();
                return;
            }

            AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), password);

            user.reauthenticate(credential).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(myaccountactivity.this, "Verification successful.", Toast.LENGTH_SHORT).show();
                    onVerified.run();
                } else {
                    Toast.makeText(myaccountactivity.this, "Verification failed. Incorrect password.", Toast.LENGTH_LONG).show();
                }
            });
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void sendPasswordReset() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null && user.getEmail() != null) {
            String userEmail = user.getEmail();
            mAuth.sendPasswordResetEmail(userEmail)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(myaccountactivity.this, "Password reset link sent to: " + userEmail, Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(myaccountactivity.this, "Failed to send reset email.", Toast.LENGTH_LONG).show();
                        }
                    });
        }
    }

    private void updateUserData() {
        // We only get data from the editable fields.
        String newFullName = Objects.requireNonNull(fullName.getEditText()).getText().toString().trim();
        String newPhoneNo = Objects.requireNonNull(phoneNo.getEditText()).getText().toString().trim();
        String newAddress = Objects.requireNonNull(address.getEditText()).getText().toString().trim();

        if (newFullName.isEmpty() || newPhoneNo.isEmpty() || newAddress.isEmpty()) {
            Toast.makeText(this, "Please fill in all editable fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> updatedData = new HashMap<>();
        updatedData.put("fullName", newFullName);
        updatedData.put("phoneNo", newPhoneNo);
        updatedData.put("address", newAddress);

        db.collection("users").document(currentUserId)
                .update(updatedData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(myaccountactivity.this, "Profile Updated Successfully!", Toast.LENGTH_SHORT).show();
                    // After updating, save the new name to the secure cache as well
                    saveSecureData("user_full_name", newFullName);
                    fetchUserData(); // Re-fetch to ensure UI is consistent
                })
                .addOnFailureListener(e -> Toast.makeText(myaccountactivity.this, "Update Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    public void logoutMyAcc(View view) {
        FirebaseAuth.getInstance().signOut();
        // Clear sensitive cached data on logout for security
        saveSecureData("user_full_name", "");

        Intent intent = new Intent(getApplicationContext(), signinactivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void BackMyAcc(View view) {
        finish();
    }
}
