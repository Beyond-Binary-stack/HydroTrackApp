package com.group.hydrotrack;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

// This is the first screen the user sees when they open the app.
// It shows their daily water intake progress and lets them log water quickly.
public class MainActivity extends AppCompatActivity {

    // A unique code used to identify the notification permission request result
    private static final int NOTIFICATION_PERMISSION_CODE = 100;

    TextView txtGreeting;          // shows "Welcome, [name]!" at the top
    TextView txtTodayCount;         // shows how many drinks were logged today
    CircularProgressView circularProgress; // the circular arc that fills as you drink
    DatabaseHelper dbHelper;        // handles reading/writing intake records in the database
    SharedPreferences prefs;        // stores simple settings like name and goal

    int goal = 2000;                // default daily goal is 2000 mL
    private boolean goalCelebrationShown = false; // prevents the celebration from showing more than once per session

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences("HydroTrackPrefs", MODE_PRIVATE);

        txtGreeting = findViewById(R.id.txtGreeting);
        txtTodayCount = findViewById(R.id.txtTodayCount);
        circularProgress = findViewById(R.id.circularProgress);

        Button btn250 = findViewById(R.id.btn250);
        Button btn500 = findViewById(R.id.btn500);
        Button btnCustom = findViewById(R.id.btnCustom);
        Button btnReset = findViewById(R.id.btnReset);
        TextView btnHistory = findViewById(R.id.btnHistory);
        ImageButton btnSettings = findViewById(R.id.btnSettings);

        // On Android 13 and higher, the app must ask the user for permission to send notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }

        // When the user taps "+250 mL", save 250 mL to the database and refresh the screen
        btn250.setOnClickListener(v -> {
            dbHelper.insertIntake(250);
            updateDisplay();
        });

        // When the user taps "+500 mL", save 500 mL to the database and refresh the screen
        btn500.setOnClickListener(v -> {
            dbHelper.insertIntake(500);
            updateDisplay();
        });

        // When the user taps "Custom", show a dialog where they can type any amount in mL
        btnCustom.setOnClickListener(v -> {
            EditText editText = new EditText(this);
            editText.setInputType(InputType.TYPE_CLASS_NUMBER); // only allow number input

            new AlertDialog.Builder(this)
                    .setTitle("Enter Water Amount (ml)")
                    .setView(editText)
                    .setPositiveButton("Add", (dialog, which) -> {
                        String value = editText.getText().toString();
                        if (!value.isEmpty()) {
                            dbHelper.insertIntake(Integer.parseInt(value));
                            updateDisplay();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // When the user taps "Reset", ask for confirmation before deleting today's records
        btnReset.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Reset Today's Log")
                        .setMessage("Clear all of today's water intake records?")
                        .setPositiveButton("Reset", (dialog, which) -> {
                            dbHelper.clearTodayIntakes();     // delete today's records from the database
                            goalCelebrationShown = false;     // allow the celebration to show again after reset
                            updateDisplay();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        // Open the History screen when the user taps "History"
        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        // Open the Settings screen when the user taps the settings icon
        btnSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload name and goal from SharedPreferences each time the screen becomes visible
        String name = prefs.getString("name", "");
        goal = prefs.getInt("goal", 2000);

        if (!name.isEmpty()) {
            txtGreeting.setText("Welcome, " + name + "! 💧");
        } else {
            txtGreeting.setText("Welcome! Stay hydrated! 💧");
        }

        updateDisplay();
    }

    // Reads the latest intake data from the database and updates everything on screen
    private void updateDisplay() {
        int currentIntake = dbHelper.getTodayTotal(); // total mL drunk today
        circularProgress.setProgress(currentIntake, goal); // update the arc
        int count = dbHelper.getTodayCount(); // number of drink entries today
        txtTodayCount.setText("Today's Drinks (" + count + ")");

        // If the user has reached their goal for the first time this session, show the celebration
        if (currentIntake >= goal && goal > 0 && !goalCelebrationShown) {
            goalCelebrationShown = true;
            showCelebration();
        }
    }

    // Shows a full-screen dialog with a confetti animation when the user hits their daily goal
    private void showCelebration() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE); // no title bar on the dialog
        dialog.setContentView(R.layout.dialog_celebration);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent); // transparent background
            dialog.getWindow().setLayout(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ConfettiView confetti = dialog.findViewById(R.id.confettiView);
        confetti.start(); // start the confetti particle animation
        dialog.show();

        // Automatically close the dialog after 3.5 seconds
        new Handler().postDelayed(dialog::dismiss, 3500);
    }
}