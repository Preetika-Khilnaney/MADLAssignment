package com.example.madlassignment.data

data class Reminder(
    val id: Int = 0,
    val title: String,
    val description: String,
    val time: String,
    val location: String?,
    val priority: String,
    val category: String,
    val status: String = "Pending"
)
