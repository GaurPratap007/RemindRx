package com.example.remindrx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class User(
    @PrimaryKey val userId: String = "PRIMARY_USER",
    val name: String?,
    val dob: Long?, // Timestamp
    val weightKg: Double?,
    val conditions: List<String>,
    val allergies: List<String>,
    val emergencyContactName: String?,
    val emergencyContactPhone: String?
)

