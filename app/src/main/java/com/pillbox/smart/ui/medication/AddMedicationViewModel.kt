package com.pillbox.smart.ui.medication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pillbox.smart.PillBoxApplication
import com.pillbox.smart.alarm.AlarmScheduler
import com.pillbox.smart.data.db.entity.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AddMedicationViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PillBoxApplication
    private val medRepo = app.medicationRepository
    private val scheduleRepo = app.scheduleRepository

    val allMedications = medRepo.allMedications

    private val _interactionWarning = MutableStateFlow<DrugInteractionEntity?>(null)
    val interactionWarning: StateFlow<DrugInteractionEntity?> = _interactionWarning

    private val _saveSuccess = MutableStateFlow(false)
    val saveSuccess: StateFlow<Boolean> = _saveSuccess

    /**
     * Check if newMedId conflicts with any medication already in a compartment.
     * Uses .first() to get one snapshot instead of infinite collect.
     */
    fun checkInteractions(newMedId: Long) {
        viewModelScope.launch {
            _interactionWarning.value = null
            try {
                val comps = medRepo.allCompartments.first()
                for (comp in comps) {
                    val existingMedId = comp.medicationId ?: continue
                    if (existingMedId == newMedId) continue
                    val interaction = medRepo.checkInteraction(newMedId, existingMedId)
                    if (interaction != null) {
                        _interactionWarning.value = interaction
                        return@launch
                    }
                }
            } catch (e: Exception) {
                // No interaction check if DB not ready
            }
        }
    }

    fun saveSchedule(
        medication: MedicationEntity,
        dayOfWeek: Int,
        times: List<Pair<Int, Int>>,
        pillsPerDose: Int
    ) {
        viewModelScope.launch {
            // Use existing id if preloaded, otherwise insert
            val medId = if (medication.id != 0L) {
                medication.id
            } else {
                medRepo.insertMedication(medication)
            }

            // Assign to compartment with total pill count
            medRepo.assignMedicationToCompartment(dayOfWeek, medId, pillsPerDose * times.size)

            // Create schedule entries + set alarms
            times.forEach { (hour, minute) ->
                val requestCode = ((medId * 1000 + dayOfWeek * 100 + hour * 10 + minute) % Int.MAX_VALUE).toInt()
                val schedule = ScheduleEntity(
                    medicationId = medId,
                    dayOfWeek = dayOfWeek,
                    timeHour = hour,
                    timeMinute = minute,
                    dosageCount = pillsPerDose,
                    alarmRequestCode = requestCode
                )
                val scheduleId = scheduleRepo.insertSchedule(schedule)
                scheduleRepo.updateAlarmCode(scheduleId, requestCode)

                AlarmScheduler.scheduleAlarm(
                    getApplication(),
                    schedule.copy(id = scheduleId),
                    medication.name
                )
            }

            _saveSuccess.value = true
        }
    }
}
