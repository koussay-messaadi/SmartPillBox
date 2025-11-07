package com.pillbox.smart.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pillbox.smart.data.db.dao.*
import com.pillbox.smart.data.db.entity.*
import com.pillbox.smart.data.preload.MedicationSeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MedicationEntity::class,
        CompartmentEntity::class,
        ScheduleEntity::class,
        IntakeLogEntity::class,
        DrugInteractionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@androidx.room.TypeConverters(Converters::class)
abstract class PillBoxDatabase : RoomDatabase() {

    abstract fun medicationDao(): MedicationDao
    abstract fun compartmentDao(): CompartmentDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun intakeLogDao(): IntakeLogDao
    abstract fun drugInteractionDao(): DrugInteractionDao

    companion object {
        @Volatile
        private var INSTANCE: PillBoxDatabase? = null

        fun getDatabase(context: Context): PillBoxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PillBoxDatabase::class.java,
                    "pillbox_database"
                )
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Seed data on first creation
            CoroutineScope(Dispatchers.IO).launch {
                val database = getDatabase(context)

                // Seed medications
                val medIds = MedicationSeedData.getMedications().map { med ->
                    database.medicationDao().insertMedication(med)
                }

                // Seed drug interactions (indices into medIds list)
                val interactions = MedicationSeedData.getInteractions(medIds)
                database.drugInteractionDao().insertInteractions(interactions)

                // Initialize 7 empty compartments (Mon=0 to Sun=6)
                val compartments = (0..6).map { day ->
                    CompartmentEntity(dayOfWeek = day, medicationId = null)
                }
                database.compartmentDao().insertCompartments(compartments)
            }
        }
    }
}
