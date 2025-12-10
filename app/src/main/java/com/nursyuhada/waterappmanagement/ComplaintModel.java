package com.nursyuhada.waterappmanagement;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

// This class is a "model" for a single complaint document in Firestore.
public class ComplaintModel {

    // These variable names MUST match the field names in your Firestore "complaints" collection.

    // --- FIX: Changed "complaint" to "details" to match what you save in eaduanactivity ---
    private String details;
    private String status;

    // --- FIX: Changed "date" to "timestamp" to match what you save in eaduanactivity ---
    @ServerTimestamp // This annotation helps Firebase manage the timestamp automatically
    private Date timestamp;

    // IMPORTANT: An empty constructor is required for Firestore's automatic data conversion.
    public ComplaintModel() {}

    public ComplaintModel(String details, String status, Date timestamp) {
        this.details = details;
        this.status = status;
        this.timestamp = timestamp;
    }

    // --- Getters (Required for the adapter to read data) ---

    // --- FIX: Renamed getter to match the new variable name ---
    public String getDetails() {
        return details;
    }

    public String getStatus() {
        return status;
    }

    // --- FIX: Renamed getter to match the new variable name ---
    public Date getTimestamp() {
        return timestamp;
    }


    // --- Setters (Optional, but good practice) ---

    // --- FIX: Renamed setter to match the new variable name ---
    public void setDetails(String details) {
        this.details = details;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // --- FIX: Renamed setter to match the new variable name ---
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
