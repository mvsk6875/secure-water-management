package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

// *** THIS IS THE CRITICAL LINE THAT WAS MISSING ***
public class eaduanactivity extends BaseActivity {

    // --- UI ELEMENT DECLARATIONS ---
    private EditText aduanInput;
    private Button eaduanBtn;
    private ProgressBar progressBar;

    // --- FIREBASE DECLARATIONS ---
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_e_aduan);

        // --- INITIALIZE FIREBASE ---
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // --- HOOK UI ELEMENTS FROM XML ---
        aduanInput = findViewById(R.id.aduan);
        eaduanBtn = findViewById(R.id.eaduan_btn);
        progressBar = findViewById(R.id.eaduan_progress_bar);

        // --- SAFETY CHECK FOR THE BUTTON ---
        if (eaduanBtn != null) {
            eaduanBtn.setOnClickListener(v -> {
                // Get text from the EditText
                String complaintText = aduanInput.getText().toString().trim();

                // --- VALIDATION ---
                if (complaintText.isEmpty()) {
                    aduanInput.setError("Please explain your issue.");
                    aduanInput.requestFocus();
                    return;
                }
                if (complaintText.length() < 10) {
                    aduanInput.setError("Complaint must be at least 10 characters long.");
                    aduanInput.requestFocus();
                    return;
                }

                // If validation passes, submit the complaint
                submitComplaint(complaintText);
            });
        }
    }

    private void submitComplaint(String complaintDetails) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Error: You must be logged in.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress and disable button
        progressBar.setVisibility(View.VISIBLE);
        eaduanBtn.setEnabled(false);

        // Create a data map for Firestore
        Map<String, Object> complaint = new HashMap<>();
        complaint.put("user_uid", currentUser.getUid());
        complaint.put("details", complaintDetails);
        complaint.put("status", "Pending");
        complaint.put("timestamp", FieldValue.serverTimestamp());

        // Save to Firestore
        db.collection("complaints").add(complaint)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(eaduanactivity.this, "Complaint submitted successfully!", Toast.LENGTH_LONG).show();
                    finish(); // Close the activity on success
                })
                .addOnFailureListener(e -> {
                    // On failure, re-enable the UI
                    progressBar.setVisibility(View.GONE);
                    eaduanBtn.setEnabled(true);
                    Toast.makeText(eaduanactivity.this, "Submission failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    // This is for your "Upload Photo" button's android:onClick
    public void showPhotoUploadToast(View view) {
        Toast.makeText(this, "Photo upload feature is not yet implemented.", Toast.LENGTH_SHORT).show();
    }

    // This is for your "Back" button's android:onClick
    public void BackEAduan(View view) {
        finish();
    }

    // This is for your "Emergency" card's android:onClick
    public void EmergencyEAduan(View view) {
        startActivity(new Intent(this, helplineactivity.class));
    }

// *** THIS IS THE MISSING CLOSING BRACE FOR THE CLASS ***
}
