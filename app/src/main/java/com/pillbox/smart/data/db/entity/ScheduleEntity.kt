package com.pillbox.smart.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "schedules",
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("medicationId")]
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicationId: Long,
    val dayOfWeek: Int,         // 0=Monday … 6=Sunday
    val timeHour: Int,          // 0–23
    val timeMinute: Int,        // 0–59
    val dosageCount: Int = 1,   // Pills per intake
    val isActive: Boolean = true,
    val alarmRequestCode: Int = 0
)
