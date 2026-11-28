package com.example

import com.example.domain.CarbonCalculatorEngine
import com.example.model.ConservationHabitId
import com.example.model.EarthZone
import com.example.model.HabitInputState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun averageLifestyleProducesExpectedBaselineAndZone() {
        val result = CarbonCalculatorEngine.calculate(
            input = HabitInputState.AverageLifestyle,
            appliedHabits = emptySet()
        )
        assertTrue(result.effectiveAnnualTonnes > 5.0)
        assertEquals(result.effectiveAnnualTonnes / 2.0, result.effectiveEarths, 0.001)
        assertEquals(EarthZone.HIGH_OVERSHOOT, result.effectiveZone)
        assertEquals(6, result.conservationCards.size)
    }

    @Test
    fun applyingConservationHabitsReducesEmissionsAndEarths() {
        val baseline = CarbonCalculatorEngine.calculate(
            input = HabitInputState.AverageLifestyle,
            appliedHabits = emptySet()
        )
        val conserved = CarbonCalculatorEngine.calculate(
            input = HabitInputState.AverageLifestyle,
            appliedHabits = ConservationHabitId.entries.toSet()
        )
        assertTrue(conserved.effectiveAnnualKg < baseline.effectiveAnnualKg)
        assertTrue(conserved.effectiveEarths < baseline.effectiveEarths)
        assertEquals(EarthZone.MODERATE, conserved.effectiveZone)
        assertEquals(6, conserved.appliedHabitsCount)
    }

    @Test
    fun lowFootprintEntersSustainableZone() {
        val ecoInput = HabitInputState(
            acCount = 0,
            fanCount = 2,
            fanHoursPerDay = 8f,
            bulbCount = 4,
            bulbHoursPerDay = 4f,
            carCount = 0,
            bikeCount = 0,
            busKmPerDay = 5f,
            metroKmPerDay = 10f,
            flightHoursPerYear = 0f,
            tShirtsPerYear = 4,
            jeansPerYear = 1,
            jacketsShoesPerYear = 1
        )
        val result = CarbonCalculatorEngine.calculate(ecoInput, emptySet())
        assertTrue(result.effectiveEarths <= 1.0)
        assertEquals(EarthZone.SUSTAINABLE, result.effectiveZone)
    }
}
