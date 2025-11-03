package com.pillbox.smart.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,           // Trade name e.g. "Doliprane"
    val genericName: String,    // Generic e.g. "Paracétamol"
    val dosage: String,         // e.g. "1000mg"
    val category: String,       // e.g. "Analgesic"
    val description: String,
    val sideEffects: String,
    val foodNote: String,
    val colorHex: String = "#7C4DFF",
    val isPreloaded: Boolean = false
)
