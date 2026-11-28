package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.domain.CarbonCalculatorEngine
import com.example.model.AcType
import com.example.model.BikeFuelType
import com.example.model.BulbType
import com.example.model.CarFuelType
import com.example.model.CarbonCalculationResult
import com.example.model.ConservationHabitId
import com.example.model.DietType
import com.example.model.EmissionCategory
import com.example.model.FanType
import com.example.model.HabitInputState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppDestination(val route: String) {
    DASHBOARD("dashboard"),
    CALCULATOR("calculator"),
    CONSERVE("conserve")
}

enum class InputSectionId {
    ELECTRICITY,
    TRANSPORT,
    LIFESTYLE
}

data class EcoMeterUiState(
    val input: HabitInputState = HabitInputState.AverageLifestyle,
    val appliedHabits: Set<ConservationHabitId> = emptySet(),
    val result: CarbonCalculationResult = CarbonCalculatorEngine.calculate(
        HabitInputState.AverageLifestyle,
        emptySet()
    ),
    val selectedCategory: EmissionCategory? = null,
    val expandedSections: Set<InputSectionId> = setOf(
        InputSectionId.ELECTRICITY,
        InputSectionId.TRANSPORT,
        InputSectionId.LIFESTYLE
    ),
    val activeInputTab: InputSectionId? = null, // null = show all collapsible cards
    val isDarkTheme: Boolean = true,
    val currentDestination: AppDestination = AppDestination.DASHBOARD,
    val showSettingsSheet: Boolean = false,
    val showShareSheet: Boolean = false,
    val previousSnapshotForUndo: Pair<HabitInputState, Set<ConservationHabitId>>? = null
)

class EcoMeterViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EcoMeterUiState())
    val uiState: StateFlow<EcoMeterUiState> = _uiState.asStateFlow()

    private fun updateInput(transform: (HabitInputState) -> HabitInputState) {
        _uiState.update { state ->
            val updatedInput = transform(state.input)
            state.copy(
                input = updatedInput,
                result = CarbonCalculatorEngine.calculate(updatedInput, state.appliedHabits)
            )
        }
    }

    // --- Navigation & UI Chrome ---
    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun selectBreakdownCategory(category: EmissionCategory?) {
        _uiState.update { state ->
            val next = if (state.selectedCategory == category) null else category
            state.copy(selectedCategory = next)
        }
    }

    fun toggleInputSection(section: InputSectionId) {
        _uiState.update { state ->
            val updated = if (section in state.expandedSections) {
                state.expandedSections - section
            } else {
                state.expandedSections + section
            }
            state.copy(expandedSections = updated)
        }
    }

    fun selectInputFilterTab(tab: InputSectionId?) {
        _uiState.update { state ->
            val expanded = if (tab != null) state.expandedSections + tab else state.expandedSections
            state.copy(activeInputTab = tab, expandedSections = expanded)
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        _uiState.update { it.copy(isDarkTheme = isDark) }
    }

    fun setShowSettingsSheet(show: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = show) }
    }

    fun setShowShareSheet(show: Boolean) {
        _uiState.update { it.copy(showShareSheet = show) }
    }

    // --- Grid Factor ---
    fun setGridEmissionFactor(factor: Double) {
        val clamped = factor.coerceIn(0.05, 1.10)
        updateInput { it.copy(gridEmissionFactor = clamped) }
    }

    // --- A. Home Electricity ---
    fun setAcCount(count: Int) = updateInput { it.copy(acCount = count.coerceIn(0, 6)) }
    fun setAcHours(hours: Float) = updateInput { it.copy(acHoursPerDay = hours.coerceIn(0f, 24f)) }
    fun setAcType(type: AcType) = updateInput { it.copy(acType = type) }

    fun setFanCount(count: Int) = updateInput { it.copy(fanCount = count.coerceIn(0, 10)) }
    fun setFanHours(hours: Float) = updateInput { it.copy(fanHoursPerDay = hours.coerceIn(0f, 24f)) }
    fun setFanType(type: FanType) = updateInput { it.copy(fanType = type) }

    fun setBulbCount(count: Int) = updateInput { it.copy(bulbCount = count.coerceIn(0, 30)) }
    fun setBulbHours(hours: Float) = updateInput { it.copy(bulbHoursPerDay = hours.coerceIn(0f, 24f)) }
    fun setBulbType(type: BulbType) = updateInput { it.copy(bulbType = type) }

    // --- B. Transportation & Travel ---
    fun setCarCount(count: Int) = updateInput { it.copy(carCount = count.coerceIn(0, 4)) }
    fun setCarKmPerDay(km: Float) = updateInput { it.copy(carKmPerDay = km.coerceIn(0f, 150f)) }
    fun setCarFuelType(fuel: CarFuelType) = updateInput { it.copy(carFuelType = fuel) }

    fun setBikeCount(count: Int) = updateInput { it.copy(bikeCount = count.coerceIn(0, 4)) }
    fun setBikeKmPerDay(km: Float) = updateInput { it.copy(bikeKmPerDay = km.coerceIn(0f, 100f)) }
    fun setBikeFuelType(fuel: BikeFuelType) = updateInput { it.copy(bikeFuelType = fuel) }

    fun setPublicTransportWeeklyMode(weekly: Boolean) =
        updateInput { it.copy(publicTransportWeeklyMode = weekly) }

    fun setBusKmPerDay(km: Float) = updateInput { it.copy(busKmPerDay = km.coerceIn(0f, 100f)) }
    fun setMetroKmPerDay(km: Float) = updateInput { it.copy(metroKmPerDay = km.coerceIn(0f, 100f)) }

    fun setFlightHoursPerYear(hours: Float) =
        updateInput { it.copy(flightHoursPerYear = hours.coerceIn(0f, 80f)) }

    fun addFlightHours(deltaHours: Float) =
        updateInput { it.copy(flightHoursPerYear = (it.flightHoursPerYear + deltaHours).coerceIn(0f, 80f)) }

    // --- C. Lifestyle & Clothes ---
    fun setTShirtsPerYear(count: Int) = updateInput { it.copy(tShirtsPerYear = count.coerceIn(0, 50)) }
    fun setJeansPerYear(count: Int) = updateInput { it.copy(jeansPerYear = count.coerceIn(0, 20)) }
    fun setJacketsShoesPerYear(count: Int) = updateInput { it.copy(jacketsShoesPerYear = count.coerceIn(0, 15)) }
    fun setDietType(diet: DietType) = updateInput { it.copy(dietType = diet) }

    // --- Conservation Habits ---
    fun toggleConservationHabit(habitId: ConservationHabitId) {
        _uiState.update { state ->
            val updatedHabits = if (habitId in state.appliedHabits) {
                state.appliedHabits - habitId
            } else {
                state.appliedHabits + habitId
            }
            state.copy(
                appliedHabits = updatedHabits,
                result = CarbonCalculatorEngine.calculate(state.input, updatedHabits)
            )
        }
    }

    fun applyAllConservationHabits() {
        _uiState.update { state ->
            val all = ConservationHabitId.entries.toSet()
            state.copy(
                appliedHabits = all,
                result = CarbonCalculatorEngine.calculate(state.input, all)
            )
        }
    }

    fun clearAllConservationHabits() {
        _uiState.update { state ->
            state.copy(
                appliedHabits = emptySet(),
                result = CarbonCalculatorEngine.calculate(state.input, emptySet())
            )
        }
    }

    // --- Reset & Undo ---
    fun resetToAverageLifestyle() {
        _uiState.update { state ->
            val defaults = HabitInputState.AverageLifestyle.copy(
                gridEmissionFactor = state.input.gridEmissionFactor
            )
            state.copy(
                previousSnapshotForUndo = state.input to state.appliedHabits,
                input = defaults,
                appliedHabits = emptySet(),
                selectedCategory = null,
                result = CarbonCalculatorEngine.calculate(defaults, emptySet())
            )
        }
    }

    fun undoReset() {
        _uiState.update { state ->
            val snapshot = state.previousSnapshotForUndo ?: return@update state
            state.copy(
                input = snapshot.first,
                appliedHabits = snapshot.second,
                previousSnapshotForUndo = null,
                result = CarbonCalculatorEngine.calculate(snapshot.first, snapshot.second)
            )
        }
    }

    fun buildShareReport(): String {
        val state = _uiState.value
        return CarbonCalculatorEngine.buildSummaryReport(state.input, state.result)
    }
}
