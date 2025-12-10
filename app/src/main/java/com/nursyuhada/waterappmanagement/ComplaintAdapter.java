package com.nursyuhada.waterappmanagement;

import android.content.Context;
import android.graphics.Color; // <-- This import was missing from your file but is needed.
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

// --- FIX: The name of this adapter was changed to match the file name. ---
public class ComplaintAdapter extends RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder> {

    private final List<ComplaintModel> complaintList;
    // The context was not used in your original file, so it has been removed for simplicity.

    public ComplaintAdapter(List<ComplaintModel> complaintList) {
        this.complaintList = complaintList;
    }

    @NonNull
    @Override
    public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This is a more standard way to inflate the view.
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.complaint_list_item, parent, false);
        return new ComplaintViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position) {
        ComplaintModel complaint = complaintList.get(position);

        // --- FIX #1: Changed getComplaint() to getDetails() ---
        // This now correctly calls the method from your updated ComplaintModel.
        holder.complaintText.setText(complaint.getDetails());

        // --- FIX #2: Changed getDate() to getTimestamp() ---
        // This sets the date using the correct method from your ComplaintModel.
        if (complaint.getTimestamp() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault());
            holder.complaintDate.setText(sdf.format(complaint.getTimestamp()));
        } else {
            holder.complaintDate.setText("No date");
        }

        // Set status and badge color
        String status = complaint.getStatus();
        holder.statusBadge.setText(status);

        // This logic correctly sets the background color based on the status.
        if ("Completed".equalsIgnoreCase(status) || "Resolved".equalsIgnoreCase(status)) {
            holder.statusBadge.setBackgroundResource(R.drawable.status_completed_bg);
        } else if ("In Progress".equalsIgnoreCase(status)) {
            holder.statusBadge.setBackgroundResource(R.drawable.status_inprogress_bg);
        } else { // Default to "Pending" style
            holder.statusBadge.setBackgroundResource(R.drawable.status_pending_bg);
        }
    }

    @Override
    public int getItemCount() {
        // Added a null check for safety
        return complaintList != null ? complaintList.size() : 0;
    }

    // This ViewHolder correctly holds the views for a single list item
    public static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        TextView complaintText, complaintDate, statusBadge;

        public ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            complaintText = itemView.findViewById(R.id.complaint_text);
            complaintDate = itemView.findViewById(R.id.complaint_date);
            statusBadge = itemView.findViewById(R.id.complaint_status_badge);
        }
    }
}
