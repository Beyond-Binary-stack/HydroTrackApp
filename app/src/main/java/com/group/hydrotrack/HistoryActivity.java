package com.group.hydrotrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

// This screen shows the full history of all water intake records stored in the database.
// The user can also clear all records from here.
public class HistoryActivity extends AppCompatActivity {

    RecyclerView rvHistory;       // scrollable list that displays intake records
    WaterIntakeAdapter adapter;    // connects the database records to the list UI
    DatabaseHelper dbHelper;       // used to read and delete intake records

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        rvHistory = findViewById(R.id.rvHistory);
        Button btnClearHistory = findViewById(R.id.btnClearHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this)); // lay out items vertically
        loadHistory(); // load records from the database and display them

        // When the user taps "Clear History", delete every record and refresh the list
        btnClearHistory.setOnClickListener(v -> {
            dbHelper.clearAllIntakes(); // wipe all rows from the database table
            loadHistory();              // refresh the list (it will now be empty)
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
        });
    }

    // Fetches all records from the database and updates the list on screen
    private void loadHistory() {
        List<WaterIntakeModel> intakeList = dbHelper.getAllIntakes(); // get all saved records
        if (adapter == null) {
            // First time: create the adapter and attach it to the RecyclerView
            adapter = new WaterIntakeAdapter(intakeList);
            rvHistory.setAdapter(adapter);
        } else {
            // Already attached: just refresh the data
            adapter.updateData(intakeList);
        }
    }
}