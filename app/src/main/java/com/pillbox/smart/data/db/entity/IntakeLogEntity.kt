package com.pillbox.smart.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "intake_logs",
    foreignKeys = [
        ForeignKey(
            entity = ScheduleEntity::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("scheduleId")]
)
data class IntakeLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val scheduleId: Long,
    val date: String,           // "yyyy-MM-dd"
    val status: IntakeStatus = IntakeStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis()
)

enum class IntakeStatus {
    PENDING, TAKEN, MISSED, SNOOZED
}
