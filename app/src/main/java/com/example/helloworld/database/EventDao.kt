package com.example.helloworld.database

import androidx.room.*

@Dao
interface EventDao {
    @Insert
    suspend fun insert(event: CalendarEvent)

    @Query("SELECT * FROM calendar_event WHERE dateStr = :date ORDER BY startTime ASC")
    suspend fun getEventsByDate(date: String): List<CalendarEvent>

    @Query("SELECT * FROM calendar_event ORDER BY startTime ASC")
    suspend fun getAllEvents(): List<CalendarEvent>

    @Query("SELECT * FROM calendar_event WHERE id = :id")
    suspend fun getEventById(id: Int): CalendarEvent?

    @Delete
    suspend fun delete(event: CalendarEvent)

    @Update
    suspend fun update(event: CalendarEvent)
}