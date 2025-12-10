package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

// --- 1. IMPORT FIREBASE LIBRARIES ---
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;
import java.util.HashMap;
import java.util.Map;
// --- END OF IMPORTS ---

// This class correctly extends BaseActivity
public class BankLoginActivity extends BaseActivity {

    private Button loginButton;
    private ProgressBar loginProgressBar;

    // Data from previous activity
    private String billId; // <-- We need the Bill ID to know which document to update
    private double billAmount;

    // --- 2. DECLARE FIRESTORE VARIABLE ---
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_bank_login);

        // --- 3. INITIALIZE FIRESTORE ---
        db = FirebaseFirestore.getInstance();

        loginButton = findViewById(R.id.login_button);
        loginProgressBar = findViewById(R.id.login_progress_bar);

        // Get bill ID and amount
        billId = getIntent().getStringExtra(PaymentActivity.EXTRA_BILL_ID); // <-- Get the Bill ID
        billAmount = getIntent().getDoubleExtra(PaymentActivity.EXTRA_BILL_AMOUNT, 0.0);

        loginButton.setOnClickListener(v -> {
            simulateLoginAndPayment();
        });
    }

    private void simulateLoginAndPayment() {
        loginButton.setText("");
        loginProgressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {

            // --- 4. START OF THE CRITICAL FIX ---
            updateBillStatusInFirestore();
            // --- END OF THE CRITICAL FIX ---

        }, 2000);
    }

    // --- 5. ADD THE FIRESTORE UPDATE METHOD ---
    private void updateBillStatusInFirestore() {
        if (billId == null || billId.isEmpty()) {
            Toast.makeText(this, "Critical Error: Bill ID is missing.", Toast.LENGTH_LONG).show();
            // Re-enable button on error
            loginButton.setText("Login & Pay");
            loginProgressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);
            return;
        }

        // Create a map to hold the data we want to update
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "Paid"); // Change the status field
        updates.put("payment_date", FieldValue.serverTimestamp()); // Optional: Record payment date

        // Update the document in the 'bills' collection
        db.collection("bills").document(billId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    // SUCCESS: The database is updated. Now go to the success screen.
                    goToSuccessScreen();
                })
                .addOnFailureListener(e -> {
                    // FAILURE: The database update failed. Show an error.
                    Toast.makeText(BankLoginActivity.this, "Payment failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    // Re-enable button on error
                    loginButton.setText("Login & Pay");
                    loginProgressBar.setVisibility(View.GONE);
                    loginButton.setEnabled(true);
                });
    }

    private void goToSuccessScreen() {
        Intent intent = new Intent(BankLoginActivity.this, PaymentSuccessActivity.class);
        String receiptRef = "DUMMY-FPX-" + System.currentTimeMillis();
        intent.putExtra(PaymentSuccessActivity.EXTRA_RECEIPT_REF, receiptRef);
        intent.putExtra(PaymentSuccessActivity.EXTRA_PAID_AMOUNT, billAmount);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish(); // Finish this and all previous payment activities
    }
}
