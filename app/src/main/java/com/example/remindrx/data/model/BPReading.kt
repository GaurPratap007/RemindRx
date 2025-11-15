package com.example.remindrx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class BPReading(
    @PrimaryKey(autoGenerate = true) val readingId: Long = 0,
    val userId: String,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int,
    val timestamp: Long,
    val position: String, // "sitting", "standing", "lying"
    val note: String?
)

