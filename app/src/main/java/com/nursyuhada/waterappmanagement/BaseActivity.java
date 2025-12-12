package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.content.SharedPreferences; // NEW: Import SharedPreferences
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper; // NEW: Import Looper
import android.util.Log; // NEW: Import Log for debugging

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

/**
 * This is the base class for ALL activities in the app.
 * It handles the session timeout logic for an ACTIVE app session
 * and persists the user's last activity time for launch-time checks.
 */
public class BaseActivity extends AppCompatActivity {

    // MODIFIED: Use a more descriptive name and specify Looper.getMainLooper() for clarity and best practice.
    private final Handler sessionHandler = new Handler(Looper.getMainLooper());
    private Runnable sessionRunnable;
    private static final long SESSION_TIMEOUT_MS = 10 * 60 * 1000; // 10 minutes

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionRunnable = () -> {
            // This code runs when the user has been idle within the app for 10 minutes.
            Log.d("SessionManager", "BaseActivity: Session timed out due to inactivity. Logging out.");
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(BaseActivity.this, signinactivity.class);
            // MODIFIED: Flags are correct, just adding a more descriptive extra key.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("SESSION_STATUS_MESSAGE", "Your session has expired due to inactivity.");
            startActivity(intent);
            finish();
        };
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        // Any user interaction (touch, key press) resets the timer and updates the last active timestamp.
        resetSessionTimer();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // When the activity comes to the foreground, reset the timer.
        resetSessionTimer();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // When the activity goes to the background, stop the active timer.
        // The last active time is already saved, so we are covered on app restart.
        stopSessionTimer();
    }

    private void resetSessionTimer() {
        // --- THIS IS THE CORE OF THE FIX ---
        // NEW: Every time the user interacts, we persist the current time.
        // This is the timestamp that MainActivity will check on app launch.
        SharedPreferences prefs = getSharedPreferences("AppSession", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong("last_active_time", System.currentTimeMillis());
        editor.apply();
        Log.d("SessionManager", "BaseActivity: User interaction detected. Last active timestamp updated.");
        // --- END OF NEW LOGIC ---

        // The rest of the logic remains the same: reset the in-memory timer.
        stopSessionTimer();
        sessionHandler.postDelayed(sessionRunnable, SESSION_TIMEOUT_MS);
    }

    private void stopSessionTimer() {
        // Stop the in-memory timer by removing the callback.
        sessionHandler.removeCallbacks(sessionRunnable);
    }
}
