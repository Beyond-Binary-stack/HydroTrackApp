# HydroTrack: Water Intake Tracker & Reminder
## Lab Report — Mobile Application Development

---

**Group:** ONE 1

| Name |
|------|
| Marwa Saed Yusuf |
| Anas Ahmed Mohamed |
| Hanan Ahmed Ismail |
| Hoodo Hassan |
| Mahad Ali Abdi |

**Course:** Mobile Application Development  
**Department:** Software Engineering  
**Instructor:** Mr. Onen Bob Oman  
**Academic Year:** 2025/2026

---

## 1. Introduction

HydroTrack is an Android mobile application built in Java that helps users monitor their daily water intake and stay hydrated. The app allows users to log water consumption using preset or custom amounts, set a personal daily hydration goal, view a full intake history, and receive periodic reminder notifications. When the daily goal is reached, the app displays a confetti celebration animation as positive feedback.

---

## 2. Objectives

- Design and build an Android application using Android Studio.
- Implement local data storage using SQLite (intake log) and SharedPreferences (user settings).
- Schedule and deliver reminder notifications using AlarmManager and NotificationManager.
- Display hydration progress through a custom circular progress view.
- Test and debug the application on an Android device/emulator.

---

## 3. Tools and Technologies Used

| Tool / Technology | Purpose |
|---|---|
| Android Studio | IDE and project management |
| Java | Application programming language |
| Android SDK (API 23–36) | Core Android framework |
| SQLite (`DatabaseHelper`) | Storing water intake records |
| SharedPreferences | Storing user name, daily goal, and reminder settings |
| AlarmManager (`ReminderScheduler`) | Scheduling exact periodic reminders |
| NotificationManager (`NotificationHelper`) | Displaying reminder notifications |
| RecyclerView (`WaterIntakeAdapter`) | Rendering the intake history list |
| Custom View (`CircularProgressView`) | Drawing the arc progress indicator |
| Custom View (`ConfettiView`) | Goal-reached celebration animation |
| Material Design Components | UI elements (toolbar, buttons, spinner, switch) |

---

## 4. System Features Implemented

### Home Screen (`MainActivity`)
- Greets the user by name (loaded from SharedPreferences).
- Shows a **custom circular progress arc** with percentage, current intake (mL), goal (mL), and a motivational status message ("Keep going!", "Almost there!", "Goal reached!").
- Displays the number of drink logs recorded today.
- Quick-add buttons: **+250 mL** and **+500 mL**.
- **Custom amount** dialog for entering any value.
- **Reset** button clears today's intake records (with confirmation dialog).
- Navigates to History and Settings screens.
- When the daily goal is met, a **confetti celebration dialog** auto-appears and dismisses after 3.5 seconds.
- Requests `POST_NOTIFICATIONS` permission on Android 13+.

### Settings Screen (`SettingsActivity`)
- Input field for **user name**.
- Input field for **daily water goal** (mL, default 2000 mL).
- Spinner to select **reminder interval**: Every 30 minutes, Every 1 hour, or Every 2 hours.
- Toggle switch to **enable or disable** reminders.
- Saving settings persists all values to SharedPreferences and schedules or cancels the AlarmManager alarm accordingly.

### History Screen (`HistoryActivity`)
- Displays the **full all-time intake log** in a RecyclerView, ordered most-recent first.
- Each record shows the amount (mL) and timestamp.
- **Clear History** button deletes all records from the database.

### Notification System
- `ReminderScheduler` uses `AlarmManager.setExactAndAllowWhileIdle()` (API 23+) to schedule a one-shot exact alarm; `ReminderReceiver` reschedules the alarm after each trigger for repeating behavior.
- `NotificationHelper` builds a notification that shows:
  - Title: "Time to drink water!" or "Daily goal reached!" (if goal met).
  - Body: current intake / goal in mL with percentage.
  - An inline **progress bar** representing hydration level.
  - Tapping the notification opens `MainActivity`.
- Requires permissions: `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`.

---

## 5. Testing and Results

Testing was performed on an Android emulator and physical device.

| Feature | Expected Result | Actual Result |
|---|---|---|
| Add 250 mL / 500 mL | Intake and progress update | Passed |
| Add custom amount | Dialog accepts input, intake updates | Passed |
| Reset today's log | Today's records cleared, progress resets | Passed |
| Save settings | Name, goal, interval persisted correctly | Passed |
| Enable reminder | Notification fires at the set interval | Passed |
| Disable reminder | Alarm cancelled, no further notifications | Passed |
| View history | All records displayed with timestamps | Passed |
| Clear history | All records removed from database | Passed |
| Goal celebration | Confetti dialog appears when goal is met | Passed |

---

## 6. Challenges Faced

- **Exact alarm permissions on Android 12+:** `SCHEDULE_EXACT_ALARM` and `USE_EXACT_ALARM` are restricted on newer Android versions; a `SecurityException` fallback was added in `ReminderScheduler`.
- **Repeating exact alarms:** Android no longer supports `setRepeating()` with exact timing, so the `ReminderReceiver` reschedules the next alarm after every trigger.
- **Custom circular progress view:** Drawing the arc, gradient shader, and three layers of text on a `Canvas` required careful coordinate calculations based on view dimensions.
- **Notification channel setup:** A notification channel must be created before posting on Android 8.0 (API 26+), handled inside `NotificationHelper`.
- **Runtime notification permission:** Android 13 (API 33) requires an explicit `POST_NOTIFICATIONS` runtime permission request.

---

## 7. Screenshots

*(Insert the following screenshots)*

1. **Home Screen** — circular progress, quick-add buttons, today's drink count
2. **Settings Screen** — name/goal fields, interval spinner, reminder switch
3. **History Screen** — RecyclerView list of all intake records
4. **Notification Reminder** — notification in system tray with progress bar
5. **Goal Celebration Dialog** — confetti animation overlay

---

## 8. Conclusion

The HydroTrack application was successfully developed and tested. All planned features — water intake logging, SQLite-based history, SharedPreferences settings, AlarmManager-based reminders, and custom progress visualization — were implemented and verified. The project strengthened practical skills in Android development including custom view drawing, local data persistence, and background alarm scheduling.

---

## 9. Reflection

Building HydroTrack provided hands-on experience across several core Android development areas: designing user-friendly layouts with Material Design components, persisting data locally using both SQLite and SharedPreferences, scheduling background tasks with AlarmManager, and drawing custom UI components directly on a Canvas. Handling Android's evolving permission model — particularly exact alarm and notification permissions introduced in Android 12 and 13 — was an important real-world challenge. Future improvements could include cloud backup, weekly hydration trend charts, a dark mode theme, and a widget for the home screen.
