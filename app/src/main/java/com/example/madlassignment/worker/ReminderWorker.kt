package com.example.madlassignment.worker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.madlassignment.data.ReminderDatabaseHelper
import java.text.SimpleDateFormat
import java.util.*

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val dbHelper = ReminderDatabaseHelper(applicationContext)
        val reminders = dbHelper.getAllReminders()

        // Formatting current time to match the database format
        val sdf = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.getDefault())
        val currentTimeString = sdf.format(Date())

        // ITERATING THROUGH REMINDERS
        for (reminder in reminders) {
            /**
             * TEST MODE:
             * I have commented out the 'if' condition below so that a notification
             * will fire for EVERY reminder in your database as soon as the worker runs.
             * This allows you to verify the notification appears on your phone.
             */
            // if (reminder.time == currentTimeString) {
            sendNotification(reminder.title, reminder.description)
            // }
        }

        /**
         * EMERGENCY FALLBACK:
         * If your database is empty, uncomment the line below to force a
         * notification to appear anyway when the background task runs.
         */
        // sendNotification("Worker Active", "Checking for reminders...")

        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val context = applicationContext

        // This ID MUST match the one created in MainActivity.kt
        val channelId = "REMINDER_CH_ID"

        // 1. Build the notification UI
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // System info icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        // 2. Show the notification
        try {
            with(NotificationManagerCompat.from(context)) {
                // Check if the user granted notification permissions (Android 13+)
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    // Use unique ID (current time) to prevent notifications from overwriting each other
                    val notificationId = System.currentTimeMillis().toInt()
                    notify(notificationId, builder.build())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}