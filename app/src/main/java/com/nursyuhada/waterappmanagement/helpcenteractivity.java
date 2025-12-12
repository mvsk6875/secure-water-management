package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

public class helpcenteractivity extends BaseActivity {

    // --- ADD THIS ENTIRE METHOD ---
    public void complaintHistoryCard(View view) {
        startActivity(new Intent(getApplicationContext(), ComplaintStatusActivity.class));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_center);
    }

    public void BackHelpCenter (View view){
        startActivity(new Intent(getApplicationContext(), HomepageActivity.class));
        finish();
    }

    public void InboxHelpCenter (View view){
        startActivity(new Intent(getApplicationContext(), inboxactivity.class));
        finish();
    }

    public void emergencyHelpCenter (View view){
        startActivity(new Intent(getApplicationContext(), helplineactivity.class));
        finish();
    }

    public void inquiriesCard(View view) {
        startActivity(new Intent(getApplicationContext(), inquiries.class)); // Correctly points to the inquiries screen
    }


    public void faqsCard(View view) {
        startActivity(new Intent(getApplicationContext(), faqs.class));
        finish();
    }
}