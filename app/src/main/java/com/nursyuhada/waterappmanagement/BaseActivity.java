package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity; // Use AppCompatActivity
import com.google.firebase.auth.FirebaseAuth;

/**
 * This is the base class for ALL activities in the app.
 * It handles the session timeout logic.
 * By extending AppCompatActivity, it remains compatible with most themes.
 */
// After
public class BaseActivity extends AppCompatActivity {

    private final Handler sessionHandler = new Handler();
    private Runnable sessionRunnable;
    private static final long SESSION_TIMEOUT_MS = 10 * 60 * 1000; // 10 minutes

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionRunnable = () -> {
            // This code runs when the session times out
            FirebaseAuth.getInstance().signOut(); // Log out the user
            Intent intent = new Intent(BaseActivity.this, signinactivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("SESSION_EXPIRED", true); // Optional: show a message
            startActivity(intent);
            finish();
        };
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        // Any user interaction (touch, key press) resets the timer
        resetSessionTimer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // When the activity comes to the foreground, reset the timer
        resetSessionTimer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // When the activity goes to the background, stop the timer
        stopSessionTimer();
    }

    private void resetSessionTimer() {
        // Remove any old timer callbacks and start a new one
        stopSessionTimer();
        sessionHandler.postDelayed(sessionRunnable, SESSION_TIMEOUT_MS);
    }

    private void stopSessionTimer() {
        // Stop the timer by removing the callback
        sessionHandler.removeCallbacks(sessionRunnable);
    }
}
