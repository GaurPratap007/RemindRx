package com.example.remindrx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Schedule(
    @PrimaryKey(autoGenerate = true) val scheduleId: Long = 0,
    val medId: Long,
    val type: String, // "fixed", "PRN"
    val times: List<String>, // e.g., ["09:00", "21:00"]
    val daysOfWeek: List<Int>, // [1, 2, 3, 4, 5, 6, 7] for daily
    val startDate: Long,
    val endDate: Long?
)

