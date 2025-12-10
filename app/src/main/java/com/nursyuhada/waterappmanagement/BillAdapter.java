package com.nursyuhada.waterappmanagement;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.BillViewHolder> {

    private final List<BillModel> bills;

    public BillAdapter(List<BillModel> bills) {
        this.bills = bills;
    }

    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.bill_row_item, parent, false);
        return new BillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        BillModel bill = bills.get(position);

        // Set bill details from the model
        holder.billMonth.setText(bill.getBill_month());
        holder.billAmount.setText(String.format("RM %.2f", bill.getAmount()));
        holder.billStatus.setText(bill.getStatus());

        // Adjust view based on payment status
        if ("Paid".equalsIgnoreCase(bill.getStatus())) {
            holder.billStatus.setTextColor(Color.GREEN);
            holder.payButton.setVisibility(View.GONE); // Hide button if paid
        } else {
            holder.billStatus.setTextColor(Color.RED);
            holder.payButton.setVisibility(View.VISIBLE); // Show button if unpaid
        }

        // Set the click listener for the "Pay Now" button
        holder.payButton.setOnClickListener(v -> {
            // Create an Intent to start your PaymentActivity
            Intent intent = new Intent(holder.itemView.getContext(), PaymentActivity.class);

            // Pass the necessary bill data to the PaymentActivity
            intent.putExtra(PaymentActivity.EXTRA_BILL_ID, bill.getDocumentId());
            intent.putExtra(PaymentActivity.EXTRA_BILL_AMOUNT, bill.getAmount());

            // Start the activity
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return bills != null ? bills.size() : 0;
    }

    public static class BillViewHolder extends RecyclerView.ViewHolder {
        TextView billMonth, billAmount, billStatus;
        Button payButton;

        public BillViewHolder(@NonNull View itemView) {
            super(itemView);
            billMonth = itemView.findViewById(R.id.bill_month_text);
            billAmount = itemView.findViewById(R.id.bill_amount_text);
            billStatus = itemView.findViewById(R.id.bill_status_text);
            payButton = itemView.findViewById(R.id.pay_bill_button);
        }
    }
}
