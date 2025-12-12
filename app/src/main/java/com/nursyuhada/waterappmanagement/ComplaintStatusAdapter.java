package com.nursyuhada.waterappmanagement;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ComplaintStatusAdapter extends RecyclerView.Adapter<ComplaintStatusAdapter.ComplaintViewHolder> {

    private final List<ComplaintModel> complaintList;

    public ComplaintStatusAdapter(List<ComplaintModel> complaintList) {
        this.complaintList = complaintList;
    }

    @NonNull
    @Override
    public ComplaintViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.complaint_status_row, parent, false);
        return new ComplaintViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComplaintViewHolder holder, int position) {
        ComplaintModel complaint = complaintList.get(position);
        holder.detailsTextView.setText(complaint.getDetails());
        holder.statusTextView.setText("Status: " + complaint.getStatus());

        // Set status color
        if ("Pending".equalsIgnoreCase(complaint.getStatus())) {
            holder.statusTextView.setTextColor(Color.parseColor("#FFA500")); // Orange
        } else if ("Resolved".equalsIgnoreCase(complaint.getStatus())) {
            holder.statusTextView.setTextColor(Color.GREEN);
        } else {
            holder.statusTextView.setTextColor(Color.RED);
        }
    }

    @Override
    public int getItemCount() {
        return complaintList.size();
    }

    public static class ComplaintViewHolder extends RecyclerView.ViewHolder {
        TextView detailsTextView;
        TextView statusTextView;

        public ComplaintViewHolder(@NonNull View itemView) {
            super(itemView);
            detailsTextView = itemView.findViewById(R.id.complaint_details_text);
            statusTextView = itemView.findViewById(R.id.complaint_status_text);
        }
    }
}
