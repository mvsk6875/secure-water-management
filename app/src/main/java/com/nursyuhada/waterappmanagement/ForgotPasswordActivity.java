package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import java.util.Objects;

public class ForgotPasswordActivity extends BaseActivity {

    private TextInputLayout emailInput;
    private Button sendLinkButton;
    private ImageView backButton;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // 1. Initialize UI and Firebase
        emailInput = findViewById(R.id.forgot_password_email);
        sendLinkButton = findViewById(R.id.forgot_password_send_btn);
        backButton = findViewById(R.id.forgot_password_back_btn);
        mAuth = FirebaseAuth.getInstance();

        // 2. Set Click Listeners
        backButton.setOnClickListener(v -> finish()); // Closes the activity

        sendLinkButton.setOnClickListener(v -> {
            String email = Objects.requireNonNull(emailInput.getEditText()).getText().toString().trim();
            if (validateEmail(email)) {
                sendPasswordResetEmail(email);
            }
        });
    }

    private void sendPasswordResetEmail(String email) {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ForgotPasswordActivity.this, "Password reset link sent to your email.", Toast.LENGTH_LONG).show();
                        // Optional: Automatically close this screen after success
                        finish();
                    } else {
                        Toast.makeText(ForgotPasswordActivity.this, "Error: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private boolean validateEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        if (email.isEmpty()) {
            emailInput.setError("Field cannot be empty");
            return false;
        } else if (!email.matches(emailPattern)) {
            emailInput.setError("Invalid email address");
            return false;
        } else {
            emailInput.setError(null);
            emailInput.setErrorEnabled(false);
            return true;
        }
    }
}
