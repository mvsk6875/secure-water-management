package com.nursyuhada.waterappmanagement;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

// This class is a "model" for a single complaint document in Firestore.
public class ComplaintModel {

    // These variable names MUST match the field names in your Firestore "complaints" collection.
    private String details;
    private String status;
    private String category;

    // ******************** START: PASTE THE NEW CODE HERE ********************
    // This variable name MUST match the "user_uid" field in your Firestore database.
    private String user_uid;

    // --- GETTERS AND SETTERS for user_uid ---

    public String getUser_uid() {
        return user_uid;
    }

    public void setUser_uid(String user_uid) {
        this.user_uid = user_uid;
    }
    // ********************* END: PASTE THE NEW CODE HERE *********************

    @ServerTimestamp // This annotation helps Firebase manage the timestamp automatically
    private Date timestamp;

    // --- START: ADDED CODE TO FIX THE ERROR ---
    private String documentId;

    // The @Exclude annotation tells Firestore not to save this field back to the database,
    // as it's metadata we are using only within the app.
    @Exclude
    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
    // --- END: ADDED CODE ---


    // IMPORTANT: An empty constructor is required for Firestore's automatic data conversion.
    public ComplaintModel() {}

    // This constructor is useful for creating objects manually if needed.
    public ComplaintModel(String details, String status, String category, Date timestamp) {
        this.details = details;
        this.status = status;
        this.category = category;
        this.timestamp = timestamp;
    }

    // --- Getters (Required for the adapter to read data) ---

    public String getDetails() {
        return details;
    }

    public String getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }

    public Date getTimestamp() {
        return timestamp;
    }


    // --- Setters (Optional, but good practice) ---

    public void setDetails(String details) {
        this.details = details;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
