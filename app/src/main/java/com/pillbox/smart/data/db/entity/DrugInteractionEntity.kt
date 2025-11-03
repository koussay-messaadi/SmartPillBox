package com.pillbox.smart.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drug_interactions")
data class DrugInteractionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val medicationId1: Long,
    val medicationId2: Long,
    val severity: InteractionSeverity = InteractionSeverity.WARNING,
    val description: String
)

enum class InteractionSeverity {
    WARNING, DANGER
}
