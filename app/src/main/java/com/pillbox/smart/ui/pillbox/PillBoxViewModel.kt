package com.pillbox.smart.ui.pillbox

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pillbox.smart.PillBoxApplication
import com.pillbox.smart.data.db.entity.CompartmentEntity
import com.pillbox.smart.data.db.entity.CompartmentStatus
import com.pillbox.smart.data.db.entity.MedicationEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class CompartmentUiItem(
    val dayOfWeek: Int,
    val compartment: CompartmentEntity,
    val medication: MedicationEntity?,
    val isSelected: Boolean = false
)

class PillBoxViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as PillBoxApplication
    private val medRepo = app.medicationRepository

    val allCompartments = medRepo.allCompartments
    val allMedications = medRepo.allMedications
    val lowPillCompartments = medRepo.lowPillCompartments

    private val _selectedDay = MutableStateFlow(-1)
    val selectedDay: StateFlow<Int> = _selectedDay

    private val _compartmentItems = MutableStateFlow<List<CompartmentUiItem>>(emptyList())
    val compartmentItems: StateFlow<List<CompartmentUiItem>> = _compartmentItems

    init {
        viewModelScope.launch {
            combine(allCompartments, _selectedDay) { compartments, selected ->
                compartments.map { comp ->
                    val med = comp.medicationId?.let { medRepo.getMedicationById(it) }
                    CompartmentUiItem(
                        dayOfWeek = comp.dayOfWeek,
                        compartment = comp,
                        medication = med,
                        isSelected = comp.dayOfWeek == selected
                    )
                }
            }.collect { _compartmentItems.value = it }
        }
    }

    fun selectDay(day: Int) {
        _selectedDay.value = if (_selectedDay.value == day) -1 else day
    }

    fun placePill(pillCount: Int) {
        val day = _selectedDay.value
        if (day == -1) return
        viewModelScope.launch {
            val comp = medRepo.getCompartmentByDay(day) ?: return@launch
            if (comp.medicationId != null) {
                medRepo.updatePillCount(day, pillCount)
            }
        }
    }

    fun removePill() {
        val day = _selectedDay.value
        if (day == -1) return
        viewModelScope.launch {
            val comp = medRepo.getCompartmentByDay(day) ?: return@launch
            val newCount = (comp.pillCount - 1).coerceAtLeast(0)
            medRepo.updatePillCount(day, newCount)
            if (newCount == 0) {
                medRepo.clearCompartment(day)
            }
        }
    }

    fun assignMedication(day: Int, medicationId: Long, pillCount: Int) {
        viewModelScope.launch {
            medRepo.assignMedicationToCompartment(day, medicationId, pillCount)
        }
    }

    fun getSelectedCompartment(): CompartmentUiItem? {
        return _compartmentItems.value.find { it.dayOfWeek == _selectedDay.value }
    }
}
