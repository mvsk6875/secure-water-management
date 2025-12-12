package com.nursyuhada.waterappmanagement;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale; // Ensure this import is present

public class waternews extends BaseActivity {

    // UI Elements
    private MaterialCardView datePickerCard;
    private TextView datePickerText, newsTitle, newsDate, newsSource, newsSummary;
    private LinearLayout placeholderView;
    private ScrollView newsResultsView;

    // Firebase
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_waternews);

        db = FirebaseFirestore.getInstance();
        initializeUI();

        datePickerCard.setOnClickListener(v -> showDatePickerDialog());
        showPlaceholder();
    }

    private void initializeUI() {
        datePickerCard = findViewById(R.id.date_picker_card);
        datePickerText = findViewById(R.id.date_picker_text);
        placeholderView = findViewById(R.id.placeholder_view);
        newsResultsView = findViewById(R.id.news_results_view);
        newsTitle = findViewById(R.id.news_title);
        newsDate = findViewById(R.id.date_title);
        newsSource = findViewById(R.id.source_title);
        newsSummary = findViewById(R.id.summary_title);
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                waternews.this,
                (view, selectedYear, selectedMonth, selectedDayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(selectedYear, selectedMonth, selectedDayOfMonth);

                    // --- THIS IS THE FIX ---
                    // Create one formatter for the database query (always English)
                    SimpleDateFormat dbFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.ENGLISH);
                    String dateForDbQuery = dbFormat.format(selectedDate.getTime());

                    // Create a second formatter for what the user sees (uses their device language)
                    SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
                    String dateForDisplay = displayFormat.format(selectedDate.getTime());

                    // Update the UI text with the user's local language date
                    datePickerText.setText(dateForDisplay);

                    // Search Firestore using the English-formatted date string
                    searchForNews(dateForDbQuery);
                },
                year, month, day);

        datePickerDialog.show();
    }

    private void searchForNews(String dateDocumentId) {
        Toast.makeText(this, "Searching...", Toast.LENGTH_SHORT).show();

        db.collection("water_news").document(dateDocumentId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            // News Found
                            String title = document.getString("title");
                            String source = document.getString("source");
                            String summary = document.getString("summary");

                            newsTitle.setText(title);
                            newsDate.setText(dateDocumentId); // Show the English date for consistency
                            newsSource.setText(source);
                            newsSummary.setText(summary);
                            showResults();
                        } else {
                            // No News Found
                            Toast.makeText(waternews.this, "No news found for this date.", Toast.LENGTH_LONG).show();
                            showPlaceholder();
                        }
                    } else {
                        // Error
                        Toast.makeText(waternews.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        showPlaceholder();
                    }
                });
    }

    private void showPlaceholder() {
        placeholderView.setVisibility(View.VISIBLE);
        newsResultsView.setVisibility(View.GONE);
    }

    private void showResults() {
        placeholderView.setVisibility(View.GONE);
        newsResultsView.setVisibility(View.VISIBLE);
    }

    public void BackNews(View view) {
        finish();
    }
}
