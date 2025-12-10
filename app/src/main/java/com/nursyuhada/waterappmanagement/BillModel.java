package com.nursyuhada.waterappmanagement;

import com.google.firebase.firestore.Exclude; // <-- IMPORT THIS

public class BillModel {

    // This field will hold the ID from the Firestore document.
    // The @Exclude annotation tells Firestore to ignore this field during save/update operations.
    @Exclude
    private String documentId;

    // These are your existing fields that match your Firestore documents
    private String bill_month;
    private double amount;
    private String status;

    // A public no-argument constructor is required by Firestore for converting documents to objects
    public BillModel() {
    }

    // --- GETTER AND SETTER FOR THE DOCUMENT ID ---
    // This is the method that BillAdapter is looking for.
    public String getDocumentId() {
        return documentId;
    }

    // This is the method that BillActivity will use to set the ID.
    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }


    // --- YOUR EXISTING GETTERS AND SETTERS ---
    public String getBill_month() {
        return bill_month;
    }

    public void setBill_month(String bill_month) {
        this.bill_month = bill_month;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
