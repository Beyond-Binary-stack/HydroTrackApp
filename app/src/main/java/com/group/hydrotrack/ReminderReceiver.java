package com.group.hydrotrack;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

// This class wakes up when the alarm fires.
// It shows a notification, then immediately schedules the next alarm so reminders keep repeating.
public class ReminderReceiver extends BroadcastReceiver {

    // Android calls this method automatically when the alarm fires
    @Override
    public void onReceive(Context context, Intent intent) {
        // Open the saved settings to read the goal and interval
        SharedPreferences prefs = context.getSharedPreferences(
                "HydroTrackPrefs", Context.MODE_PRIVATE);

        // Get the user's current intake from the database so the notification shows accurate info
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        int currentIntake = dbHelper.getTodayTotal(); // total mL logged today
        int goal = prefs.getInt("goal", 2000);        // the user's daily target

        // Send the reminder notification to the user's status bar
        NotificationHelper.showReminderNotification(context, currentIntake, goal);

        // AlarmManager does not repeat on its own, so we must schedule the next alarm here
        boolean enabled = prefs.getBoolean("reminder_enabled", false);
        int intervalMinutes = prefs.getInt("reminder_interval_minutes", 60);

        // Only reschedule if the user still has reminders turned on
        if (enabled) {
            ReminderScheduler.scheduleReminder(context, intervalMinutes);
        }
    }
}
