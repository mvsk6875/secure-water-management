// File: NotificationModel.java
package com.nursyuhada.waterappmanagement;

import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class NotificationModel {

    // --- Member Variables ---
    // These variable names MUST EXACTLY match the field names in your Firestore documents.
    private String title;
    private String body;    // This must match the 'body' field in Firestore
    private String user_id;
    private String type;    // Added 'type' field to match your database structure

    // Use @ServerTimestamp to tell Firestore to handle this automatically.
    // The data type MUST be 'Date' or 'com.google.firebase.Timestamp'. 'Date' is easier.
    @ServerTimestamp
    private Date timestamp;

    // --- Constructors ---
    // A public, no-argument constructor is REQUIRED for Firestore's .toObject() method to work.
    public NotificationModel() {
    }

    // --- Getters and Setters ---
    // These are also required for Firestore's .toObject() method.

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // FIX: This is the getter for the 'body' field that the adapter needs.
    public String getBody() {
        return body;
    }

    // FIX: This is the setter for the 'body' field.
    public void setBody(String body) {
        this.body = body;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    // Getter and setter for the 'type' field.
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
