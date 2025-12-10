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

public class CardDetailsActivity extends BaseActivity {

    private Button payButton;
    private ProgressBar progressBar;

    private String billId;
    private double billAmount;

    // --- 2. DECLARE FIRESTORE ---
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_card_details);

        // --- 3. INITIALIZE FIRESTORE ---
        db = FirebaseFirestore.getInstance();

        payButton = findViewById(R.id.pay_now_button);
        progressBar = findViewById(R.id.card_progress_bar);

        billId = getIntent().getStringExtra(PaymentActivity.EXTRA_BILL_ID);
        billAmount = getIntent().getDoubleExtra(PaymentActivity.EXTRA_BILL_AMOUNT, 0.0);

        findViewById(R.id.back_button_card).setOnClickListener(v -> finish());

        payButton.setOnClickListener(v -> {
            simulateCardPayment();
        });
    }

    private void simulateCardPayment() {
        payButton.setText("");
        progressBar.setVisibility(View.VISIBLE);
        payButton.setEnabled(false);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // --- 4. CALL THE FIRESTORE UPDATE ---
            updateBillStatusInFirestore();
        }, 2000);
    }

    // --- 5. ADD THE FIRESTORE UPDATE METHOD (same as the other file) ---
    private void updateBillStatusInFirestore() {
        if (billId == null || billId.isEmpty()) {
            Toast.makeText(this, "Critical Error: Bill ID is missing.", Toast.LENGTH_LONG).show();
            payButton.setText("Pay Now");
            progressBar.setVisibility(View.GONE);
            payButton.setEnabled(true);
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "Paid");
        updates.put("payment_date", FieldValue.serverTimestamp());

        db.collection("bills").document(billId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    // SUCCESS: Now go to the success screen.
                    goToSuccessScreen();
                })
                .addOnFailureListener(e -> {
                    // FAILURE: Show an error.
                    Toast.makeText(CardDetailsActivity.this, "Payment failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    payButton.setText("Pay Now");
                    progressBar.setVisibility(View.GONE);
                    payButton.setEnabled(true);
                });
    }

    private void goToSuccessScreen() {
        Intent intent = new Intent(CardDetailsActivity.this, PaymentSuccessActivity.class);
        String receiptRef = "DUMMY-CARD-" + System.currentTimeMillis();
        intent.putExtra(PaymentSuccessActivity.EXTRA_RECEIPT_REF, receiptRef);
        intent.putExtra(PaymentSuccessActivity.EXTRA_PAID_AMOUNT, billAmount);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
