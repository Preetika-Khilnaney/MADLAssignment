package com.example.madlassignment.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import com.example.madlassignment.data.Reminder
import com.example.madlassignment.data.ReminderDatabaseHelper
import java.text.SimpleDateFormat
import java.util.*

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = ReminderDatabaseHelper(application)
    val reminders = mutableStateListOf<Reminder>()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.getDefault())

    init {
        loadReminders()
    }

    fun loadReminders() {
        val allReminders = dbHelper.getAllReminders()
        val sortedReminders = allReminders.sortedBy { reminder ->
            try {
                dateFormat.parse(reminder.time)
            } catch (e: Exception) {
                Date(0) // Fallback for unparseable dates
            }
        }
        reminders.clear()
        reminders.addAll(sortedReminders)
    }

    fun addReminder(reminder: Reminder) {
        dbHelper.addReminder(reminder)
        loadReminders()
    }

    fun deleteReminder(reminder: Reminder) {
        dbHelper.deleteReminder(reminder.id)
        loadReminders()
    }
    
    fun markAsDone(reminder: Reminder) {
        dbHelper.updateStatus(reminder.id, "Done")
        loadReminders()
    }
}
