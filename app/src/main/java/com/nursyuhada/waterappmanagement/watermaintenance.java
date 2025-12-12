package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class watermaintenance extends BaseActivity {

    // --- UI Elements ---
    AutoCompleteTextView regionDropdown;
    TextView activityMaintenance, startMaintenance, endMaintenance, regionMaintenance, areaMaintenance;

    // --- Firebase ---
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_watermaintenance);

        // --- 1. Initialize ---
        db = FirebaseFirestore.getInstance();
        initializeUI();

        // --- 2. Setup Dropdown Menu ---
        setupRegionDropdown();

        // --- 3. Set Initial UI State ---
        clearMaintenanceData();
    }

    private void initializeUI() {
        regionDropdown = findViewById(R.id.search_txt);
        activityMaintenance = findViewById(R.id.activity_maintenance);
        startMaintenance = findViewById(R.id.start_maintenance);
        endMaintenance = findViewById(R.id.end_maintenance);
        regionMaintenance = findViewById(R.id.region_maintenance);
        areaMaintenance = findViewById(R.id.area_maintenance);
    }

    private void setupRegionDropdown() {
        String[] regions = new String[]{"Selangor", "Kedah", "Johor", "Perak", "Pahang"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                regions
        );
        regionDropdown.setAdapter(adapter);

        regionDropdown.setOnItemClickListener((parent, view, position, id) -> {
            String selectedRegion = (String) parent.getItemAtPosition(position);
            searchDataInFirestore(selectedRegion);
        });
    }

    private void searchDataInFirestore(String region) {
        clearMaintenanceData();

        db.collection("Maintenance").document(region)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            Toast.makeText(watermaintenance.this, "Data found for " + region, Toast.LENGTH_SHORT).show();

                            String activity = document.getString("Activity");
                            String areaAffected = document.getString("AreaAffected");

                            // ==========================================================
                            //                      THE FIX
                            //  Changed field names to match the database exactly.
                            // ==========================================================
                            Timestamp startTime = document.getTimestamp("Start"); // Was "start"
                            Timestamp endTime = document.getTimestamp("Completion"); // Was "completion"
                            // ==========================================================

                            String startString = formatTimestamp(startTime);
                            String endString = formatTimestamp(endTime);

                            activityMaintenance.setText(activity);
                            startMaintenance.setText(startString);
                            endMaintenance.setText(endString);
                            regionMaintenance.setText(region);
                            areaMaintenance.setText(areaAffected);

                        } else {
                            Toast.makeText(watermaintenance.this, "No maintenance schedule found for " + region, Toast.LENGTH_SHORT).show();
                            clearMaintenanceData();
                        }
                    } else {
                        Toast.makeText(watermaintenance.this, "Error fetching data: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String formatTimestamp(Timestamp timestamp) {
        if (timestamp == null) {
            return "N/A";
        }
        Date date = timestamp.toDate();
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy, hh:mm a", Locale.getDefault());
        return sdf.format(date);
    }

    private void clearMaintenanceData() {
        activityMaintenance.setText("Select a region to see details");
        startMaintenance.setText("N/A");
        endMaintenance.setText("N/A");
        regionMaintenance.setText("N/A");
        areaMaintenance.setText("N/A");
    }

    public void BackMaintenance(View view) {
        finish();
    }
}
