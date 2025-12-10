package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager; // Keep this for the security flag
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

// Imports for Firestore are no longer needed here as this activity won't process payments directly
// import com.google.firebase.firestore.FirebaseFirestore;
// import com.google.firebase.firestore.FieldValue;

import java.util.Locale;

// This activity is now a router, so extending AppCompatActivity is fine.
public class PaymentActivity extends BaseActivity {

    // --- UI Elements ---
    private TextView amountTextView;
    private RadioGroup paymentMethodRadioGroup;
    private Button confirmPaymentButton;
    private ImageButton backButton;

    // --- Data from Intent ---
    private String billId;
    private double billAmount;

    public static final String EXTRA_BILL_ID = "extra_bill_id";
    public static final String EXTRA_BILL_AMOUNT = "extra_bill_amount";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- YOUR SECURITY IMPLEMENTATION IS REMOVED FROM HERE ---
        // This page is no longer sensitive, so we don't need to block screenshots.
        // getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);

        setContentView(R.layout.activity_payment);

        // --- Hook UI elements ---
        amountTextView = findViewById(R.id.payment_amount_text);
        paymentMethodRadioGroup = findViewById(R.id.payment_method_group);
        confirmPaymentButton = findViewById(R.id.confirm_payment_button);
        backButton = findViewById(R.id.back_button);

        billId = getIntent().getStringExtra(EXTRA_BILL_ID);
        billAmount = getIntent().getDoubleExtra(EXTRA_BILL_AMOUNT, 0.0);

        if (billId == null || billAmount <= 0) {
            Toast.makeText(this, "Error: Bill details are missing.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        amountTextView.setText(String.format(Locale.US, "RM %.2f", billAmount));

        // ======================================================================
        // --- START OF THE CRITICAL FIX ---
        // Replace the old setOnClickListener with this new routing logic.
        // ======================================================================
        confirmPaymentButton.setOnClickListener(v -> {
            int selectedRadioButtonId = paymentMethodRadioGroup.getCheckedRadioButtonId();

            if (selectedRadioButtonId == -1) {
                Toast.makeText(this, "Please select a payment method.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedRadioButtonId == R.id.radio_fpx) {
                // User selected FPX, start the FPX bank selection flow
                Intent fpxIntent = new Intent(PaymentActivity.this, FpxBankActivity.class);
                fpxIntent.putExtra(EXTRA_BILL_ID, billId);
                fpxIntent.putExtra(EXTRA_BILL_AMOUNT, billAmount);
                startActivity(fpxIntent);

            } else if (selectedRadioButtonId == R.id.radio_card) {
                // User selected Card, start the card details flow
                Intent cardIntent = new Intent(PaymentActivity.this, CardDetailsActivity.class);
                cardIntent.putExtra(EXTRA_BILL_ID, billId);
                cardIntent.putExtra(EXTRA_BILL_AMOUNT, billAmount);
                startActivity(cardIntent);
            }
        });
        // ======================================================================
        // --- END OF THE CRITICAL FIX ---
        // ======================================================================

        backButton.setOnClickListener(v -> finish());
    }

    // The old processPaymentInFirestore() and updateBillStatusAndFinish() methods
    // are now handled by CardDetailsActivity and BankLoginActivity,
    // so they are completely REMOVED from this file.
}
