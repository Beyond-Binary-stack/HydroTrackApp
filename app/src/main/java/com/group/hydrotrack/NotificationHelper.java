package com.group.hydrotrack;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

// This class builds and shows the "time to drink water" notification.
// It is called by ReminderReceiver every time an alarm fires.
public class NotificationHelper {

    private static final String CHANNEL_ID = "hydro_reminder_channel"; // unique ID for the notification channel
    private static final String CHANNEL_NAME = "Water Reminders";        // name shown in system notification settings
    private static final String CHANNEL_DESC = "Periodic water intake reminders"; // description in settings
    private static final int NOTIFICATION_ID = 1001;                     // ID used to update/replace the same notification

    // Builds and displays a notification showing the user's current intake vs. their goal.
    // currentIntake = mL drunk so far today, goal = daily target in mL
    public static void showReminderNotification(Context context, int currentIntake, int goal) {
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Android 8.0+ requires a "channel" to be registered before sending any notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription(CHANNEL_DESC);
            manager.createNotificationChannel(channel);
        }

        // When the user taps the notification, open the Home screen
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        int safeGoal = goal > 0 ? goal : 2000; // avoid divide-by-zero if no goal is set
        int pct = (int) ((currentIntake * 100f) / safeGoal); // calculate percentage of goal reached
        pct = Math.min(pct, 100); // cap at 100% so progress bar does not overflow

        // Choose a different title depending on whether the goal has been reached
        String title = currentIntake >= safeGoal
                ? "🎉 Daily goal reached!"
                : "💧 Time to drink water!";
        String body = currentIntake + " / " + safeGoal + " mL  (" + pct + "%)"; // notification message text

        Notification notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_arrow_back)                           // small icon in status bar
                .setContentTitle(title)                                            // bold heading
                .setContentText(body)                                              // detail line
                .setSubText("HydroTrack")                                          // app name label
                .setProgress(safeGoal, Math.min(currentIntake, safeGoal), false)  // horizontal progress bar
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)                                   // action when tapped
                .setAutoCancel(true)                                               // dismiss when tapped
                .build();

        manager.notify(NOTIFICATION_ID, notification);
    }
}
