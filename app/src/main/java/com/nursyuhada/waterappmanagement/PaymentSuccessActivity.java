package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class PaymentSuccessActivity extends BaseActivity {

    // Keys to receive data from PaymentActivity
    public static final String EXTRA_RECEIPT_REF = "extra_receipt_ref";
    public static final String EXTRA_PAID_AMOUNT = "extra_paid_amount";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

        // --- 1. Get data from the Intent ---
        Intent intent = getIntent();
        String receiptRef = intent.getStringExtra(EXTRA_RECEIPT_REF);
        double paidAmount = intent.getDoubleExtra(EXTRA_PAID_AMOUNT, 0.0);

        // --- 2. Hooks for UI elements ---
        TextView successMessage = findViewById(R.id.success_message);
        TextView receiptRefText = findViewById(R.id.receipt_ref_text);
        Button doneButton = findViewById(R.id.done_button);

        // --- 3. Set the text on the screen ---
        successMessage.setText(String.format("Your payment of RM %.2f has been processed.", paidAmount));
        receiptRefText.setText("Receipt No: " + receiptRef);

        // --- 4. Set listener for the "Done" button ---
        doneButton.setOnClickListener(v -> {
            // Navigate back to the main homepage
            Intent homeIntent = new Intent(PaymentSuccessActivity.this, homepageactivity.class);
            // Clear the activity stack so the user can't go back to the payment flow
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finish();
        });
    }

    // Prevent user from going back to the payment processing screen
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Similar to clicking the "Done" button
        Intent homeIntent = new Intent(PaymentSuccessActivity.this, homepageactivity.class);
        homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(homeIntent);
        finish();
    }
}
