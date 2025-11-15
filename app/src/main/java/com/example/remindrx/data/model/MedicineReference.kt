package com.example.remindrx.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class MedicineReference(
    @PrimaryKey val refId: String,
    val genericName: String,
    val brandNames: List<String>,
    val interactions: List<String>, // List of generic names it interacts with
    val indications_en: String,
    val indications_hi: String,
    val sideEffects_en: String,
    val sideEffects_hi: String,
    val precautions_en: String,
    val precautions_hi: String
)

