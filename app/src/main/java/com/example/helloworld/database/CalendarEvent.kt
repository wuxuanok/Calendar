package com.example.helloworld.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calendar_event")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val location: String = "",
    val startTime: Long,
    val endTime: Long,
    val dateStr: String,
    val hasReminder: Boolean = false,
    val reminderTime: Long = 0,
    val color: String = "#2196F3"
)