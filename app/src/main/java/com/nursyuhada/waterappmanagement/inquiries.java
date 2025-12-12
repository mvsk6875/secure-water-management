package com.nursyuhada.waterappmanagement;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// Make sure it extends BaseActivity
public class inquiries extends BaseActivity {

    // UI Elements
    TextInputEditText inquirySubject, inquiryMessage;
    Button submitButton;
    ProgressBar progressBar;

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inquiries);

        // Initialize UI Elements
        inquirySubject = findViewById(R.id.inquiry_subject);
        inquiryMessage = findViewById(R.id.inquiry_message);
        submitButton = findViewById(R.id.submit_inquiry_btn);
        progressBar = findViewById(R.id.inquiry_progress_bar);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        submitButton.setOnClickListener(v -> submitInquiry());
    }

    private void submitInquiry() {
        String subject = Objects.requireNonNull(inquirySubject.getText()).toString().trim();
        String message = Objects.requireNonNull(inquiryMessage.getText()).toString().trim();

        // Input validation
        if (subject.isEmpty()) {
            inquirySubject.setError("Subject cannot be empty");
            inquirySubject.requestFocus();
            return;
        }
        if (message.isEmpty()) {
            inquiryMessage.setError("Message cannot be empty");
            inquiryMessage.requestFocus();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to submit an inquiry.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress and disable the button
        submitButton.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        // ---
        // Create a Map with fields that match our new 'inquiries' collection
        // ---
        Map<String, Object> inquiryData = new HashMap<>();
        inquiryData.put("user_uid", currentUser.getUid()); // CRITICAL for security rule
        inquiryData.put("subject", subject);

        inquiryData.put("message", message);
        inquiryData.put("timestamp", FieldValue.serverTimestamp());
        inquiryData.put("is_answered", false); // Default value

        // ---
        // THE FIX: Save to the new 'inquiries' collection using .add()
        // ---
        db.collection("inquiries")
                .add(inquiryData) // Use .add() to let Firestore generate the ID
                .addOnSuccessListener(documentReference -> {
                    // Success!
                    Toast.makeText(inquiries.this, "Inquiry submitted successfully! You will receive a reply in your inbox.", Toast.LENGTH_LONG).show();
                    finish(); // Close the activity
                })
                .addOnFailureListener(e -> {
                    // This is where the PERMISSION_DENIED error was happening.
                    // With the new rules, this should now succeed.
                    Toast.makeText(inquiries.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();

                    // On failure, re-enable the button and hide progress
                    submitButton.setEnabled(true);
                    progressBar.setVisibility(View.GONE);
                });
    }

    public void BackInquiries(View view) {
        finish();
    }
}
