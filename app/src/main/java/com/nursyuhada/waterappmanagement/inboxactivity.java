package com.nursyuhada.waterappmanagement;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

// This class does not need to extend your abstract BaseActivity unless it provides other functionality.
// For now, extending AppCompatActivity directly is fine.
public class inboxactivity extends AppCompatActivity { // Changed from BaseActivity for clarity

    private static final String TAG = "InboxActivity"; // For logging errors

    RecyclerView inboxRecyclerView;
    NotificationAdapter adapter;
    List<NotificationModel> notificationList;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox);

        // 1. Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. Initialize RecyclerView
        inboxRecyclerView = findViewById(R.id.inbox_recycler_view);
        inboxRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        notificationList = new ArrayList<>();
        // Assuming you have a NotificationAdapter that can handle NotificationModel
        adapter = new NotificationAdapter(notificationList);
        inboxRecyclerView.setAdapter(adapter);

        // 3. Check Authentication and Load Data
        if (mAuth.getCurrentUser() != null) {
            loadNotifications(mAuth.getCurrentUser().getUid());
        } else {
            Toast.makeText(this, "Please sign in to view your inbox.", Toast.LENGTH_LONG).show();
            // Optional: Redirect to login
            // startActivity(new Intent(this, signinactivity.class));
            // finish();
        }
    }

    /**
     * Fetches notifications from Firestore for a specific user, ordered by newest first.
     * @param userId The UID of the currently logged-in user.
     */
    private void loadNotifications(String userId) {
        db.collection("notifications")
                .whereEqualTo("user_id", userId) // Filter by current user
                .orderBy("timestamp", Query.Direction.DESCENDING) // Show newest first
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        notificationList.clear(); // Clear old data before adding new data

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // --- THIS IS THE FIX ---
                            // Let Firestore automatically convert the document into our NotificationModel object.
                            // This works ONLY IF NotificationModel.java uses the correct data type (Date or Timestamp).
                            NotificationModel notification = document.toObject(NotificationModel.class);
                            notificationList.add(notification);
                            // --- NO MORE MANUAL TIMESTAMP HANDLING IS NEEDED HERE ---
                            // The manual conversion was the cause of your crash.
                        }

                        // Tell the RecyclerView adapter that the data has changed so it can refresh the list.
                        adapter.notifyDataSetChanged();

                        // Show a message if the inbox is empty after fetching.
                        if (notificationList.isEmpty()) {
                            Toast.makeText(this, "Your inbox is empty.", Toast.LENGTH_SHORT).show();
                        }

                    } else {
                        // If fetching fails, log the error and show a user-friendly message.
                        Log.e(TAG, "Error fetching inbox: ", task.getException());
                        Toast.makeText(this, "Error fetching inbox: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // --- Navigation Methods ---

    public void BackInbox (View view){
        startActivity(new Intent(getApplicationContext(), HomepageActivity.class));
        finish();
    }

    public void guideCardInbox (View view){
        startActivity(new Intent(getApplicationContext(), helpcenteractivity.class));
        finish();
    }
}
