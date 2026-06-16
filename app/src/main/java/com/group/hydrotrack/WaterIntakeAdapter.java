package com.group.hydrotrack;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// This adapter feeds data from the database into the RecyclerView on the History screen.
// Each row in the list shows one water intake record (amount + timestamp).
public class WaterIntakeAdapter extends RecyclerView.Adapter<WaterIntakeAdapter.ViewHolder> {

    private List<WaterIntakeModel> intakeList; // the list of records currently displayed

    // Constructor: receives the initial list of records when the adapter is first created
    public WaterIntakeAdapter(List<WaterIntakeModel> intakeList) {
        this.intakeList = intakeList;
    }

    // Swaps in a new list of records and tells the RecyclerView to redraw all rows
    public void updateData(List<WaterIntakeModel> newList) {
        this.intakeList = newList;
        notifyDataSetChanged(); // forces the list UI to refresh
    }

    // Called by RecyclerView when it needs a new row view — inflates the item layout
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_water_intake, parent, false);
        return new ViewHolder(view);
    }

    // Called for each visible row — fills in the amount and timestamp text
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WaterIntakeModel item = intakeList.get(position); // get the record for this row
        holder.txtAmount.setText(item.getAmountMl() + " ml");   // e.g. "250 ml"
        holder.txtTimestamp.setText(item.getTimestamp());         // e.g. "2025-06-15 14:30:00"
    }

    // Tells the RecyclerView how many rows to display
    @Override
    public int getItemCount() {
        return intakeList.size();
    }

    // ViewHolder holds direct references to the text views in each row to avoid slow lookups
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtAmount;    // displays the amount in mL
        TextView txtTimestamp; // displays when it was logged

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAmount = itemView.findViewById(R.id.txtAmount);
            txtTimestamp = itemView.findViewById(R.id.txtTimestamp);
        }
    }
}
