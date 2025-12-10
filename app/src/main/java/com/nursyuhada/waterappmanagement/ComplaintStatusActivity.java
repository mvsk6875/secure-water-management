package com.nursyuhada.waterappmanagement;

import android.os.Bundle;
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

    private RecyclerView recyclerView;
    private ComplaintStatusAdapter adapter;
    private List<ComplaintModel> complaintList;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint_status);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.complaints_recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        complaintList = new ArrayList<>();
        adapter = new ComplaintStatusAdapter(complaintList);
        recyclerView.setAdapter(adapter);

        loadComplaints();
    }

    private void loadComplaints() {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "You must be logged in to view your complaints.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();

        db.collection("complaints")
                .whereEqualTo("user_uid", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING) // Show newest first
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    complaintList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        ComplaintModel complaint = document.toObject(ComplaintModel.class);
                        complaintList.add(complaint);
                    }
                    adapter.notifyDataSetChanged();
                    if (complaintList.isEmpty()) {
                        Toast.makeText(this, "You have not submitted any complaints.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load complaints: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
