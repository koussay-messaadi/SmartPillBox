package com.pillbox.smart.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "compartments",
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("medicationId")]
)
data class CompartmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dayOfWeek: Int,         // 0=Monday … 6=Sunday
    val medicationId: Long?,
    val pillCount: Int = 0,
    val maxPillCount: Int = 10,
    val status: CompartmentStatus = CompartmentStatus.EMPTY
)

enum class CompartmentStatus {
    EMPTY, FILLED, TAKEN
}
