package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.FrameLayout; // <-- Import FrameLayout

import java.util.Locale;

public class FpxBankActivity extends BaseActivity {

    // Data from previous activity
    private String billId;
    private double billAmount;

    // --- START: NEW UI ELEMENT DECLARATIONS ---
    private GridLayout bankGrid;
    private FrameLayout selectionContainer;
    private TextView selectedBankText;
    private Button proceedButton;
    // --- END: NEW UI ELEMENT DECLARATIONS ---

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fpx_bank);

        // Retrieve data from intent
        billId = getIntent().getStringExtra(PaymentActivity.EXTRA_BILL_ID);
        billAmount = getIntent().getDoubleExtra(PaymentActivity.EXTRA_BILL_AMOUNT, 0.0);

        // --- START: HOOK ALL NEW UI ELEMENTS ---
        bankGrid = findViewById(R.id.bank_grid); // Assuming you add an ID to your GridLayout
        selectionContainer = findViewById(R.id.selection_container);
        selectedBankText = findViewById(R.id.selected_bank_text);
        proceedButton = findViewById(R.id.proceed_button);
        // --- END: HOOK ALL NEW UI ELEMENTS ---


        // Display the amount
        TextView amountTextView = findViewById(R.id.amount_display);
        amountTextView.setText(String.format(Locale.US, "Amount: RM %.2f", billAmount));

        // Setup back button
        ImageButton backButton = findViewById(R.id.back_button_fpx);
        backButton.setOnClickListener(v -> {
            // If a bank is already selected, go back to the grid view. Otherwise, finish.
            if (selectionContainer.getVisibility() == View.VISIBLE) {
                selectionContainer.setVisibility(View.GONE);
                bankGrid.setVisibility(View.VISIBLE);
            } else {
                finish();
            }
        });


        // --- START: UPDATED CLICK LISTENER LOGIC ---
        // Create click listeners for each bank that pass the bank name
        findViewById(R.id.bank_maybank).setOnClickListener(v -> onBankSelected("Maybank"));
        findViewById(R.id.bank_cimb).setOnClickListener(v -> onBankSelected("CIMB"));
        findViewById(R.id.bank_public).setOnClickListener(v -> onBankSelected("Public Bank"));
        findViewById(R.id.bank_rhb).setOnClickListener(v -> onBankSelected("RHB"));
        findViewById(R.id.bank_hongleong).setOnClickListener(v -> onBankSelected("Hong Leong Bank"));
        findViewById(R.id.bank_ambank).setOnClickListener(v -> onBankSelected("AmBank"));

        // Setup the proceed button's listener
        proceedButton.setOnClickListener(v -> {
            // Navigate to the dummy login page
            Intent intent = new Intent(FpxBankActivity.this, BankLoginActivity.class);
            // Pass the bill details along to the next screen
            intent.putExtra(PaymentActivity.EXTRA_BILL_ID, billId);
            intent.putExtra(PaymentActivity.EXTRA_BILL_AMOUNT, billAmount);
            startActivity(intent);
        });
        // --- END: UPDATED CLICK LISTENER LOGIC ---
    }

    /**
     * This method is called when any bank logo is clicked.
     * It updates the UI to show the selection.
     * @param bankName The name of the selected bank.
     */
    private void onBankSelected(String bankName) {
        // 1. Hide the grid of bank logos
        bankGrid.setVisibility(View.GONE);

        // 2. Show the selection container
        selectionContainer.setVisibility(View.VISIBLE);

        // 3. Update the text to show which bank was selected
        selectedBankText.setText("You have selected " + bankName);
    }

    // Add this to your activity to handle the back press correctly
    @Override
    public void onBackPressed() {
        if (selectionContainer.getVisibility() == View.VISIBLE) {
            selectionContainer.setVisibility(View.GONE);
            bankGrid.setVisibility(View.VISIBLE);
        } else {
            super.onBackPressed();
        }
    }
}
