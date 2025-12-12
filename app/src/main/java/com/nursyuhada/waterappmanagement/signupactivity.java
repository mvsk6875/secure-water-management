package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class signupactivity extends BaseActivity {

    // (Your variable declarations are fine)
    TextInputLayout FullName, Username, IdNo, AccountNo, PhoneNo, Email, Address, Password;
    Button SignUp;
    Button Signin;
    FirebaseAuth fAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // (Your onCreate method is fine and does not need changes)
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        fAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FullName = findViewById(R.id.signup_fullname);
        Username = findViewById(R.id.signup_username);
        IdNo = findViewById(R.id.signup_idNo);
        AccountNo = findViewById(R.id.signup_accountNo);
        PhoneNo = findViewById(R.id.signup_phoneNo);
        Email = findViewById(R.id.signup_email);
        Address = findViewById(R.id.signup_address);
        Password = findViewById(R.id.signup_password);
        SignUp = findViewById(R.id.signup_btn);
        Signin = findViewById(R.id.signuptosignin_btn);

        SignUp.setOnClickListener(v -> {
            if (!validateName() || !validateUsername() || !validateIdNo() || !validateAccountNo() || !validateEmail() || !validatePhoneNo() || !validateAddress() || !validatePassword()) {
                return;
            }
            registerUser();
        });

        Signin.setOnClickListener(v -> {
            Intent intent = new Intent(signupactivity.this, signinactivity.class);
            startActivity(intent);
        });
    }

    // --- FIX IS IN THIS METHOD ---
    private void registerUser() {
        String email = Objects.requireNonNull(Email.getEditText()).getText().toString().trim();
        String password = Objects.requireNonNull(Password.getEditText()).getText().toString().trim();

        // 1. Create the user
        fAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = fAuth.getCurrentUser();
                        if (firebaseUser == null) {
                            Toast.makeText(this, "User creation failed. Please try again.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // 2. Send the verification email FIRST
                        firebaseUser.sendEmailVerification()
                                .addOnCompleteListener(verificationTask -> {
                                    if (verificationTask.isSuccessful()) {
                                        // 3. ONLY if the email is sent successfully, proceed to save the profile.
                                        Toast.makeText(signupactivity.this, "Account created. Please check your email to verify.", Toast.LENGTH_LONG).show();
                                        saveUserProfile(firebaseUser.getUid()); // <-- MOVED HERE
                                    } else {
                                        // Handle the case where the email could not be sent
                                        Toast.makeText(signupactivity.this, "Account created, but failed to send verification email. " + verificationTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                                        // Still save the profile so the user exists
                                        saveUserProfile(firebaseUser.getUid());
                                    }
                                });
                    } else {
                        // Handle user creation failure (e.g., email already exists)
                        Toast.makeText(signupactivity.this, "Error! " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserProfile(String userId) {
        String name = Objects.requireNonNull(FullName.getEditText()).getText().toString().trim();
        String username = Objects.requireNonNull(Username.getEditText()).getText().toString().trim();
        String idno = Objects.requireNonNull(IdNo.getEditText()).getText().toString().trim();
        String accountNo = Objects.requireNonNull(AccountNo.getEditText()).getText().toString().trim();
        String phoneno = Objects.requireNonNull(PhoneNo.getEditText()).getText().toString().trim();
        String address = Objects.requireNonNull(Address.getEditText()).getText().toString().trim();
        String email = Objects.requireNonNull(Email.getEditText()).getText().toString().trim();

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("fullName", name);
        userMap.put("username", username);
        userMap.put("idNo", idno);
        userMap.put("accountNo", accountNo);
        userMap.put("email", email);
        userMap.put("phoneNo", phoneno);
        userMap.put("address", address);

        db.collection("users").document(userId).set(userMap)
                .addOnSuccessListener(aVoid -> {
                    // Sign out and redirect to the login screen
                    fAuth.signOut(); // Sign out to force the user to log in after verifying
                    Intent intent = new Intent(getApplicationContext(), signinactivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(signupactivity.this, "Account created, but failed to save details. Please contact support.", Toast.LENGTH_LONG).show();
                });
    }

    // (All of your validation methods remain the same, so they are not repeated here)
    private Boolean validatePassword() {
        String val_password = Objects.requireNonNull(Password.getEditText()).getText().toString();
        String passwordVal = "^" + "(?=.*[0-9])" + "(?=.*[a-z])" + "(?=.*[A-Z])" + "(?=\\S+$)" + ".{8,}" + "$";
        if (val_password.isEmpty()) {
            Password.setError("Field cannot be empty");
            return false;
        } else if (!val_password.matches(passwordVal)) {
            Password.setError("Password must be at least 8 characters, and include an uppercase letter, a lowercase letter, and a number. No spaces allowed.");
            return false;
        } else {
            Password.setError(null);
            Password.setErrorEnabled(false);
            return true;
        }
    }
    private Boolean validateAccountNo() {
        String val_accountNo = Objects.requireNonNull(AccountNo.getEditText()).getText().toString().trim();
        if (val_accountNo.isEmpty()) {
            AccountNo.setError("Field cannot be empty");
            return false;
        } else {
            AccountNo.setError(null);
            AccountNo.setErrorEnabled(false);
            return true;
        }
    }
    private Boolean validateName() {
        String val_name = Objects.requireNonNull(FullName.getEditText()).getText().toString();
        if (val_name.isEmpty()) {
            FullName.setError("Field cannot be empty");
            return false;
        } else {
            FullName.setError(null);
            FullName.setErrorEnabled(false);
            return true;
        }
    }
    private Boolean validateUsername() {
        String val_username = Objects.requireNonNull(Username.getEditText()).getText().toString();
        String noWhiteSpace = "\\A\\w{4,20}\\z";
        if (val_username.isEmpty()) {
            Username.setError("Field cannot be empty");
            return false;
        } else if (val_username.length() >= 15) {
            Username.setError("Username too long");
            return false;
        } else if (!val_username.matches(noWhiteSpace)) {
            Username.setError("White spaces are not allowed");
            return false;
        } else {
            Username.setError(null);
            Username.setErrorEnabled(false);
            return true;
        }
    }
    private Boolean validateIdNo() {
        String val_idNo = Objects.requireNonNull(IdNo.getEditText()).getText().toString();
        if (val_idNo.isEmpty()) {
            IdNo.setError("Field cannot be empty");
            return false;
        } else if (val_idNo.length() != 12) {
            IdNo.setError("ID Number must be 12 digits");
            return false;
        } else {
            IdNo.setError(null);
            IdNo.setErrorEnabled(false);
            return true;
        }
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
    private Boolean validatePhoneNo() {
        String val_phone = Objects.requireNonNull(PhoneNo.getEditText()).getText().toString();
        if (val_phone.isEmpty()) {
            PhoneNo.setError("Field cannot be empty");
            return false;
        } else {
            PhoneNo.setError(null);
            PhoneNo.setErrorEnabled(false);
            return true;
        }
    }
    private Boolean validateAddress() {
        String val_address = Objects.requireNonNull(Address.getEditText()).getText().toString();
        if (val_address.isEmpty()) {
            Address.setError("Field cannot be empty");
            return false;
        } else {
            Address.setError(null);
            Address.setErrorEnabled(false);
            return true;
        }
    }
}
