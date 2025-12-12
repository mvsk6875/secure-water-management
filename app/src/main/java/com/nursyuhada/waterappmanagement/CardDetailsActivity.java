package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

// 1. IMPORT THE SECURE CLASS
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

public class CardDetailsActivity extends BaseActivity {

    private Button payButton;
    private ProgressBar progressBar;

    private String billId;
    private double billAmount;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.activity_card_details);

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
            if (isFinishing() || isDestroyed()) {
                Log.w("CardDetails", "Activity is finishing or destroyed. Aborting card payment task.");
                return;
            }
            updateBillStatusInFirestore();
        }, 2000);
    }

    private void updateBillStatusInFirestore() {
        if (billId == null || billId.isEmpty()) {
            if (!isFinishing()) {
                Toast.makeText(this, "Critical Error: Bill ID is missing.", Toast.LENGTH_LONG).show();
                payButton.setText("Pay Now");
                progressBar.setVisibility(View.GONE);
                payButton.setEnabled(true);
            }
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "Paid");
        updates.put("payment_date", FieldValue.serverTimestamp());

        db.collection("bills").document(billId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    if (!isFinishing()) {
                        Log.d("CardDetails", "Firestore update successful. Navigating to success screen.");
                        goToSuccessScreen();
                    }
                })
                .addOnFailureListener(e -> {
                    if (!isFinishing()) {
                        Log.e("CardDetails", "Payment failed.", e);
                        Toast.makeText(CardDetailsActivity.this, "Payment failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        payButton.setText("Pay Now");
                        progressBar.setVisibility(View.GONE);
                        payButton.setEnabled(true);
                    }
                });
    }

    private void goToSuccessScreen() {
        // --- START: SECURITY FIX IMPLEMENTATION ---

        // 2. CREATE an instance of SecureRandom
        SecureRandom secureRandom = new SecureRandom();

        // 3. GENERATE a secure random 6-digit number (100000 - 999999)
        int secureReceiptNumber = 100000 + secureRandom.nextInt(900000);
        String receiptRef = "CARD-" + secureReceiptNumber; // Create a secure and unique reference

        // --- END: SECURITY FIX IMPLEMENTATION ---

        Intent intent = new Intent(CardDetailsActivity.this, PaymentSuccessActivity.class);
        intent.putExtra(PaymentSuccessActivity.EXTRA_RECEIPT_REF, receiptRef);
        intent.putExtra(PaymentSuccessActivity.EXTRA_PAID_AMOUNT, billAmount);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
