package com.example.remindrx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Medicine(
    @PrimaryKey(autoGenerate = true) val medId: Long = 0,
    val userId: String,
    val genericName: String?,
    val brandName: String,
    val strength: String, // e.g., "500 mg"
    val form: String, // e.g., "Tablet"
    val instructions: String?, // e.g., "With food"
    val scheduleId: Long,
    val refillCount: Int?,
    val refillReminderThreshold: Int?,
    val notes: String?,
    val imagePath: String?, // Local file path to the user-added photo
    val isArchived: Boolean = false
)

