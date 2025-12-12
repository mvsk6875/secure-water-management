package com.nursyuhada.waterappmanagement;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton; // <-- IMPORT ADDED
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ComplaintStatusActivity extends BaseActivity {

    // UI ELEMENTS
    private RecyclerView recyclerView;
    private ImageButton backButton; // <-- DECLARATION ADDED
    private ProgressBar progressBar;
    private TextView emptyView;

    // DATA & ADAPTER
    private ComplaintStatusAdapter adapter;
    private List<ComplaintModel> complaintList;

    // FIREBASE
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_status);

        // --- START: BACK BUTTON ACTIVATION ---
        backButton = findViewById(R.id.back_button); // Find the button by its ID
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // This closes the current activity and goes back
            }
        });
        // --- END: BACK BUTTON ACTIVATION ---

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Initialize other UI elements from the layout
        recyclerView = findViewById(R.id.complaints_recycler_view);
        progressBar = findViewById(R.id.progress_bar);
        emptyView = findViewById(R.id.empty_view);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        complaintList = new ArrayList<>();
        adapter = new ComplaintStatusAdapter(complaintList);
        recyclerView.setAdapter(adapter);

        // Load data from Firestore
        loadComplaints();
    }

    private void loadComplaints() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "You must be logged in to view your complaints.", Toast.LENGTH_LONG).show();
            finish(); // Go back if user is not logged in
            return;
        }

        // Show progress bar while loading
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("complaints")
                .whereEqualTo("user_uid", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING) // Show newest first
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    progressBar.setVisibility(View.GONE); // Hide progress bar
                    complaintList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        ComplaintModel complaint = document.toObject(ComplaintModel.class);
                        // Make sure to set the document ID if you need it later
                        complaint.setDocumentId(document.getId());
                        complaintList.add(complaint);
                    }
                    adapter.notifyDataSetChanged();

                    // Show a message if the list is empty
                    if (complaintList.isEmpty()) {
                        emptyView.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        emptyView.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE); // Hide progress bar on failure
                    Toast.makeText(this, "Failed to load complaints: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
