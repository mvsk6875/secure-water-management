package com.nursyuhada.waterappmanagement;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class BillActivity extends BaseActivity {

    RecyclerView billRecyclerView;
    BillAdapter adapter;
    List<BillModel> billList;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill);

        // 1. Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. Setup RecyclerView
        billRecyclerView = findViewById(R.id.bills_recycler_view);
        billRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        billList = new ArrayList<>();
        adapter = new BillAdapter(billList);
        billRecyclerView.setAdapter(adapter);

        // 3. Load bills for the current user
        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            loadUserBills(userId);
        } else {
            Toast.makeText(this, "You need to be logged in to view bills.", Toast.LENGTH_LONG).show();
            // Optional: Redirect to login screen
            // startActivity(new Intent(this, signinactivity.class));
            // finish();
        }
    }

    private void loadUserBills(String userId) {
        // Query the "bills" collection where the "user_id" field matches the current user's UID
        db.collection("bills")
                .whereEqualTo("user_id", userId)
                .orderBy("bill_month", Query.Direction.DESCENDING) // Optional: Show newest first
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        billList.clear(); // Clear the list before adding new data
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Convert the Firestore document into a BillModel object
                            BillModel bill = document.toObject(BillModel.class);
                            // Set the unique document ID on the model object. This is crucial for payments.
                            bill.setDocumentId(document.getId());
                            billList.add(bill);
                        }
                        adapter.notifyDataSetChanged(); // Refresh the list in the UI

                        if (billList.isEmpty()) {
                            Toast.makeText(BillActivity.this, "No bills found.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(BillActivity.this, "Failed to load bills: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    public void BackBill(View view) {
        startActivity(new Intent(getApplicationContext(), HomepageActivity.class));
        finish();
    }
}
