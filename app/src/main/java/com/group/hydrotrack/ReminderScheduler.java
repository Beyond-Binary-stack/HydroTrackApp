package com.group.hydrotrack;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

// This class uses Android's AlarmManager to schedule and cancel reminder alarms.
// It does not repeat automatically — ReminderReceiver calls scheduleReminder() again after each alarm fires.
public class ReminderScheduler {

    // A unique code used to identify this specific alarm (so we can cancel it later)
    private static final int ALARM_REQUEST_CODE = 2001;

    // Sets a one-shot alarm to fire after the given number of minutes
    public static void scheduleReminder(Context context, int intervalMinutes) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        // The intent that will be broadcast to ReminderReceiver when the alarm fires
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, ALARM_REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Calculate the exact clock time when the alarm should fire
        long triggerTime = System.currentTimeMillis() + (long) intervalMinutes * 60 * 1000;

        // setExactAndAllowWhileIdle works even when the device is in battery-saving (Doze) mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            } catch (SecurityException e) {
                // Fall back to a less-exact alarm if the exact-alarm permission was denied
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            }
        } else {
            // On older Android versions, a plain set() is sufficient
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        }
    }

    // Removes the pending alarm so no further notifications will be sent
    public static void cancelReminder(Context context) {
        AlarmManager alarmManager =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, ALARM_REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        alarmManager.cancel(pendingIntent);
    }
}
