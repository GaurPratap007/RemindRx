package com.example.remindrx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DoseLog(
    @PrimaryKey(autoGenerate = true) val logId: Long = 0,
    val medId: Long,
    val timestamp: Long,
    val status: String // "taken", "skipped"
)

