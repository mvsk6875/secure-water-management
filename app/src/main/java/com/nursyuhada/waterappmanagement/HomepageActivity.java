package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

// It correctly extends BaseActivity for session timeout
public class HomepageActivity extends BaseActivity {

    // Firebase
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);

        // --- Initialize Firebase ---
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // --- Fetch and Display User Name ---
        fetchUserName();

        // --- Setup Navigation ---
        // This is the new, safer way to set up click listeners.
        setupNavigation();
    }

    private void fetchUserName() {
        TextView welcomeText = findViewById(R.id.welcome_user_txt);
        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            db.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String name = documentSnapshot.getString("fullName");
                    if (name != null && !name.isEmpty()) {
                        welcomeText.setText("Hello, " + name);
                    } else {
                        welcomeText.setText("Hello, User");
                    }
                }
            });
        }
    }

    /**
     * This new method finds all the cards and safely sets a click listener
     * ONLY IF the card is not null. This will prevent the app from crashing.
     */
    private void setupNavigation() {
        // --- This is the CRASH-PROOF way to set listeners ---

        // Find each view by its ID
        CardView billCard = findViewById(R.id.bill_card);
        CardView waterInfoCard = findViewById(R.id.waterInfo_card);
        CardView helpCenterCard = findViewById(R.id.helpCenter_card);
        CardView eAduanCard = findViewById(R.id.eAduan_card);
        CardView myAccCard = findViewById(R.id.myAcc_card);
        CardView contactUsCard = findViewById(R.id.contactus_card);
        CardView guideCard = findViewById(R.id.guide_card);
        CardView announcement1Card = findViewById(R.id.announcement_1);
        CardView announcement2Card = findViewById(R.id.announcement_2);
        ImageButton inboxButton = findViewById(R.id.inbox_btn);
        ImageView logoutBtn = findViewById(R.id.logout);

        // Set listener only if the view exists (is not null)
        if (billCard != null) billCard.setOnClickListener(v -> startActivity(new Intent(this, BillActivity.class)));
        if (waterInfoCard != null) waterInfoCard.setOnClickListener(v -> startActivity(new Intent(this, waterinfoactivity.class)));
        if (helpCenterCard != null) helpCenterCard.setOnClickListener(v -> startActivity(new Intent(this, helpcenteractivity.class)));
        if (eAduanCard != null) eAduanCard.setOnClickListener(v -> startActivity(new Intent(this, eaduanactivity.class)));
        if (myAccCard != null) myAccCard.setOnClickListener(v -> startActivity(new Intent(this, myaccountactivity.class)));
        if (contactUsCard != null) contactUsCard.setOnClickListener(v -> startActivity(new Intent(this, helplineactivity.class)));
        if (guideCard != null) guideCard.setOnClickListener(v -> startActivity(new Intent(this, helpcenteractivity.class)));
        if (announcement1Card != null) announcement1Card.setOnClickListener(v -> startActivity(new Intent(this, waternews.class)));
        if (announcement2Card != null) announcement2Card.setOnClickListener(v -> startActivity(new Intent(this, watermaintenance.class)));
        if (inboxButton != null) inboxButton.setOnClickListener(v -> startActivity(new Intent(this, inboxactivity.class)));

        if (logoutBtn != null) {
            logoutBtn.setOnClickListener(v -> {
                mAuth.signOut();
                startActivity(new Intent(HomepageActivity.this, signinactivity.class));
                finish();
            });
        }
    }
}
