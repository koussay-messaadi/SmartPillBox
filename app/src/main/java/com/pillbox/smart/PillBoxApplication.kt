package com.pillbox.smart

import android.app.Application
import com.pillbox.smart.data.db.PillBoxDatabase
import com.pillbox.smart.data.repository.MedicationRepository
import com.pillbox.smart.data.repository.ScheduleRepository

class PillBoxApplication : Application() {

    val database: PillBoxDatabase by lazy { PillBoxDatabase.getDatabase(this) }

    val medicationRepository: MedicationRepository by lazy {
        MedicationRepository(
            database.medicationDao(),
            database.compartmentDao(),
            database.drugInteractionDao()
        )
    }

    val scheduleRepository: ScheduleRepository by lazy {
        ScheduleRepository(
            database.scheduleDao(),
            database.intakeLogDao()
        )
    }
}
