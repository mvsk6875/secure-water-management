// File: NotificationAdapter.java
package com.nursyuhada.waterappmanagement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

// Import these classes to handle Date formatting
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private final List<NotificationModel> notificationList;

    public NotificationAdapter(List<NotificationModel> notificationList) {
        this.notificationList = notificationList;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflates the layout for a single notification item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.inbox_item_placeholder, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        // Get the specific notification for this position in the list
        NotificationModel model = notificationList.get(position);

        // Set the title from the model to the TextView
        holder.title.setText(model.getTitle());

        // **FIX:** Use model.getBody() to match the database field name
        holder.body.setText(model.getBody());

        // --- Corrected timestamp handling ---
        Date timestamp = model.getTimestamp();
        if (timestamp != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
            holder.date.setText("Posted: " + sdf.format(timestamp));
        } else {
            holder.date.setText("No date available");
        }
    }

    @Override
    public int getItemCount() {
        // Returns the total number of items in the list
        return notificationList.size();
    }

    // This ViewHolder holds the views for a single item in the RecyclerView
    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView title, body, date;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            // Links the Java objects to the widgets in the XML layout file
            title = itemView.findViewById(R.id.item_title); // ID from inbox_item_placeholder.xml
            body = itemView.findViewById(R.id.item_body);   // ID from inbox_item_placeholder.xml
            date = itemView.findViewById(R.id.item_date);   // ID from inbox_item_placeholder.xml
        }
    }
}
