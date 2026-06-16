package com.group.hydrotrack;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

// This screen lets the user change their name, daily water goal, and reminder settings.
public class SettingsActivity extends AppCompatActivity {

    // The text options shown in the reminder interval dropdown
    private static final String[] INTERVAL_LABELS = {
            "Every 30 minutes", "Every 1 hour", "Every 2 hours"
    };
    // The actual minute values matching each label above
    private static final int[] INTERVAL_MINUTES = {30, 60, 120};

    EditText etName, etGoal;    // text fields for user name and daily goal
    Spinner spinnerInterval;      // dropdown for choosing reminder frequency
    Switch switchReminder;        // on/off toggle for reminders
    Button btnSave;               // saves all settings when tapped
    SharedPreferences prefs;      // used to read and write all settings

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.etName);
        etGoal = findViewById(R.id.etGoal);
        spinnerInterval = findViewById(R.id.spinnerInterval);
        switchReminder = findViewById(R.id.switchReminder);
        btnSave = findViewById(R.id.btnSave);

        prefs = getSharedPreferences("HydroTrackPrefs", MODE_PRIVATE);

        // Fill the dropdown list with the three interval choices
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, INTERVAL_LABELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerInterval.setAdapter(adapter);

        // Load the settings the user saved last time and show them in the fields
        etName.setText(prefs.getString("name", ""));
        etGoal.setText(String.valueOf(prefs.getInt("goal", 2000)));
        switchReminder.setChecked(prefs.getBoolean("reminder_enabled", false));

        // Find which interval was saved before and select it in the dropdown
        int savedInterval = prefs.getInt("reminder_interval_minutes", 60);
        for (int i = 0; i < INTERVAL_MINUTES.length; i++) {
            if (INTERVAL_MINUTES[i] == savedInterval) {
                spinnerInterval.setSelection(i);
                break;
            }
        }

        btnSave.setOnClickListener(v -> saveSettings());
    }

    // Reads all input fields and saves the values; also starts or stops the alarm
    private void saveSettings() {
        String name = etName.getText().toString().trim(); // get the entered name
        int goal = 2000; // fallback value if the goal field is empty
        if (!etGoal.getText().toString().isEmpty()) {
            goal = Integer.parseInt(etGoal.getText().toString()); // use what the user typed
        }

        int intervalPos = spinnerInterval.getSelectedItemPosition(); // which option is selected (0, 1, or 2)
        int intervalMinutes = INTERVAL_MINUTES[intervalPos];          // convert position to minutes
        boolean reminderEnabled = switchReminder.isChecked();         // is the reminder switch on?

        // Save everything to SharedPreferences so it survives app restarts
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("name", name);
        editor.putInt("goal", goal);
        editor.putInt("reminder_interval_minutes", intervalMinutes);
        editor.putBoolean("reminder_enabled", reminderEnabled);
        editor.apply();

        // If reminders are on, schedule the alarm; if off, cancel any existing alarm
        if (reminderEnabled) {
            ReminderScheduler.scheduleReminder(this, intervalMinutes);
        } else {
            ReminderScheduler.cancelReminder(this);
        }

        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}