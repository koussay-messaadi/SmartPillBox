package com.pillbox.smart.data.db

import androidx.room.TypeConverter
import com.pillbox.smart.data.db.entity.CompartmentStatus
import com.pillbox.smart.data.db.entity.IntakeStatus
import com.pillbox.smart.data.db.entity.InteractionSeverity

class Converters {
    @TypeConverter
    fun fromCompartmentStatus(value: CompartmentStatus) = value.name

    @TypeConverter
    fun toCompartmentStatus(value: String) = enumValueOf<CompartmentStatus>(value)

    @TypeConverter
    fun fromIntakeStatus(value: IntakeStatus) = value.name

    @TypeConverter
    fun toIntakeStatus(value: String) = enumValueOf<IntakeStatus>(value)

    @TypeConverter
    fun fromInteractionSeverity(value: InteractionSeverity) = value.name

    @TypeConverter
    fun toInteractionSeverity(value: String) = enumValueOf<InteractionSeverity>(value)
}
