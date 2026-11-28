package com.example.domain

import com.example.model.AcType
import com.example.model.BulbType
import com.example.model.CarbonCalculationResult
import com.example.model.CarFuelType
import com.example.model.CategoryBreakdownItem
import com.example.model.ConservationCardData
import com.example.model.ConservationHabitId
import com.example.model.DietType
import com.example.model.EarthZone
import com.example.model.EmissionCategory
import com.example.model.FanType
import com.example.model.HabitInputState
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

object CarbonCalculatorEngine {
    const val DAYS_PER_YEAR = 365.0
    const val HOURS_PER_YEAR = 8760.0
    const val SUSTAINABLE_TONNES_PER_YEAR = 2.0

    // Amortized vehicle manufacturing (10-year lifespan)
    const val CAR_MFG_TOTAL_KG = 8000.0
    const val BIKE_MFG_TOTAL_KG = 750.0
    const val VEHICLE_AMORTIZATION_YEARS = 10.0

    // Public transport & flights
    const val BUS_KG_PER_KM = 0.04
    const val METRO_KG_PER_KM = 0.02
    const val FLIGHT_KG_PER_HOUR = 200.0

    // Wardrobe per item
    const val TSHIRT_KG = 6.0
    const val JEANS_KG = 33.0
    const val JACKET_SHOE_KG = 25.0

    fun calculate(
        input: HabitInputState,
        appliedHabits: Set<ConservationHabitId>
    ): CarbonCalculationResult {
        val grid = input.gridEmissionFactor

        // --- A. Home Electricity (baseline) ---
        val baseAcKg = input.acCount * input.acHoursPerDay * input.acType.kwhPerHour * grid * DAYS_PER_YEAR
        val baseFansKg = input.fanCount * input.fanHoursPerDay * (input.fanType.watts / 1000.0) * grid * DAYS_PER_YEAR
        val baseBulbsKg = input.bulbCount * input.bulbHoursPerDay * (input.bulbType.watts / 1000.0) * grid * DAYS_PER_YEAR

        // --- B. Transportation & Travel (baseline) ---
        val carMfgKg = input.carCount * (CAR_MFG_TOTAL_KG / VEHICLE_AMORTIZATION_YEARS)
        val carOperatingKg = if (input.carCount > 0) {
            input.carKmPerDay * input.carFuelType.kgPerKm * DAYS_PER_YEAR
        } else {
            0.0
        }
        val bikeMfgKg = input.bikeCount * (BIKE_MFG_TOTAL_KG / VEHICLE_AMORTIZATION_YEARS)
        val bikeOperatingKg = if (input.bikeCount > 0) {
            input.bikeKmPerDay * input.bikeFuelType.kgPerKm * DAYS_PER_YEAR
        } else {
            0.0
        }
        val baseVehiclesKg = carMfgKg + carOperatingKg + bikeMfgKg + bikeOperatingKg

        val busAnnualKg = input.busKmPerDay * BUS_KG_PER_KM * DAYS_PER_YEAR
        val metroAnnualKg = input.metroKmPerDay * METRO_KG_PER_KM * DAYS_PER_YEAR
        val basePublicTransportKg = busAnnualKg + metroAnnualKg

        val baseFlightsKg = input.flightHoursPerYear * FLIGHT_KG_PER_HOUR

        // --- C. Lifestyle & Clothes (baseline) ---
        val baseClothesKg = (input.tShirtsPerYear * TSHIRT_KG) +
            (input.jeansPerYear * JEANS_KG) +
            (input.jacketsShoesPerYear * JACKET_SHOE_KG)
        val baseDietKg = input.dietType.annualKgCo2

        val baselineAnnualKg = baseAcKg + baseFansKg + baseBulbsKg +
            baseVehiclesKg + basePublicTransportKg + baseFlightsKg +
            baseClothesKg + baseDietKg

        // --- Build 6 Dynamic Conservation Comparisons & Active Reductions ---

        // 1. Cooling: AC at 18°C all night vs. AC at 25°C paired with ceiling fan (~28% less carbon)
        val hasAc = input.acCount > 0 && input.acHoursPerDay > 0f
        val coolingConventional = if (hasAc) {
            input.acCount * input.acHoursPerDay * AcType.STANDARD_1_5_TON.kwhPerHour * grid * DAYS_PER_YEAR
        } else {
            1 * 8.0 * AcType.STANDARD_1_5_TON.kwhPerHour * grid * DAYS_PER_YEAR
        }
        val coolingEco = coolingConventional * 0.72 // 28% reduction (25°C inverter + ceiling fan)
        val coolingAppliedSavings = if (hasAc) {
            // If user is on Standard 1.5-ton, matches exact 28% drop; if on inverter/eco, reflects fan+26°C/timer optimization
            when (input.acType) {
                AcType.STANDARD_1_5_TON -> baseAcKg * 0.28
                AcType.INVERTER_5_STAR -> baseAcKg * 0.22
                AcType.ECO_MODE -> baseAcKg * 0.12
            }
        } else 0.0

        // 2. Fans: Standard 70W vs. 28W BLDC (60% less carbon)
        val hasFans = input.fanCount > 0 && input.fanHoursPerDay > 0f
        val fansConventional = if (hasFans) {
            input.fanCount * input.fanHoursPerDay * (FanType.STANDARD_70W.watts / 1000.0) * grid * DAYS_PER_YEAR
        } else {
            2 * 10.0 * (FanType.STANDARD_70W.watts / 1000.0) * grid * DAYS_PER_YEAR
        }
        val fansEco = fansConventional * (FanType.BLDC_28W.watts / FanType.STANDARD_70W.watts) // exact 60% savings
        val fansAppliedSavings = if (hasFans && input.fanType == FanType.STANDARD_70W) {
            baseFansKg - (input.fanCount * input.fanHoursPerDay * (FanType.BLDC_28W.watts / 1000.0) * grid * DAYS_PER_YEAR)
        } else 0.0

        // 3. Lighting: Older 18W CFLs / lights left on vs. 10W LEDs + daylight harvesting (~64% less carbon)
        val hasBulbs = input.bulbCount > 0 && input.bulbHoursPerDay > 0f
        val bulbsConventional = if (hasBulbs) {
            input.bulbCount * max(input.bulbHoursPerDay.toDouble(), 4.0) * (BulbType.CFL_18W.watts / 1000.0) * grid * DAYS_PER_YEAR
        } else {
            6 * 6.0 * (BulbType.CFL_18W.watts / 1000.0) * grid * DAYS_PER_YEAR
        }
        val bulbsEco = if (hasBulbs) {
            input.bulbCount * (max(input.bulbHoursPerDay.toDouble(), 4.0) * 0.65) * (BulbType.LED_10W.watts / 1000.0) * grid * DAYS_PER_YEAR
        } else {
            6 * (6.0 * 0.65) * (BulbType.LED_10W.watts / 1000.0) * grid * DAYS_PER_YEAR
        }
        val bulbsAppliedSavings = if (hasBulbs) {
            val targetBulbKg = input.bulbCount * (input.bulbHoursPerDay * 0.60) * (BulbType.ECO_LED_7W.watts / 1000.0) * grid * DAYS_PER_YEAR
            max(0.0, baseBulbsKg - targetBulbKg)
        } else 0.0

        // 4. Daily Commute: Solo Petrol Car vs. Metro / Public Bus (~80% less carbon)
        val hasCarCommute = input.carCount > 0 && input.carKmPerDay > 0f
        val commuteKm = if (hasCarCommute) input.carKmPerDay.toDouble() else 20.0
        val commuteConventional = commuteKm * CarFuelType.PETROL.kgPerKm * DAYS_PER_YEAR
        val transitAvgKgPerKm = 0.03 // Blend of Metro (0.02) and Bus (0.04)
        val commuteEco = commuteKm * transitAvgKgPerKm * DAYS_PER_YEAR
        val commuteAppliedSavings = if (hasCarCommute) {
            max(0.0, carOperatingKg - (input.carKmPerDay * transitAvgKgPerKm * DAYS_PER_YEAR))
        } else 0.0

        // 5. Short Travel: Domestic Flight vs. Electric Train (~85% less carbon)
        val hasFlights = input.flightHoursPerYear > 0f
        val flightHoursForCard = if (hasFlights) input.flightHoursPerYear.toDouble() else 4.0
        val flightConventional = flightHoursForCard * FLIGHT_KG_PER_HOUR
        val flightEco = flightConventional * 0.15 // Electric rail ~85% lower CO2e
        val flightAppliedSavings = if (hasFlights) baseFlightsKg * 0.85 else 0.0

        // 6. Wardrobe: Fast Fashion (20+ items/yr) vs. Mindful Long-Wear Wardrobe (~65% less carbon)
        val hasClothes = baseClothesKg > 0.0
        val wardrobeConventional = if (hasClothes) baseClothesKg else {
            (18 * TSHIRT_KG) + (5 * JEANS_KG) + (4 * JACKET_SHOE_KG) // 373 kg fast-fashion baseline
        }
        val wardrobeEco = wardrobeConventional * 0.35 // 65% less carbon
        val wardrobeAppliedSavings = if (hasClothes) baseClothesKg * 0.65 else 0.0

        fun buildCard(
            id: ConservationHabitId,
            title: String,
            conventionalLabel: String,
            ecoLabel: String,
            convKg: Double,
            ecoKg: Double,
            actualSavings: Double,
            scaled: Boolean,
            scaleLabel: String
        ): ConservationCardData {
            val potential = max(0.0, convKg - ecoKg)
            val pct = if (convKg > 0.0) ((potential / convKg) * 100.0).roundToInt() else 0
            return ConservationCardData(
                id = id,
                categoryTitle = title,
                conventionalMethod = conventionalLabel,
                ecoMethod = ecoLabel,
                conventionalAnnualKg = convKg,
                ecoAnnualKg = ecoKg,
                potentialSavedKg = potential,
                savedPercent = pct,
                actualAppliedSavingsKg = actualSavings,
                isScaledToUser = scaled,
                scaleLabel = scaleLabel,
                isApplied = id in appliedHabits
            )
        }

        val conservationCards = listOf(
            buildCard(
                id = ConservationHabitId.COOLING_SMART,
                title = "Smart Cooling",
                conventionalLabel = "AC at 18°C all night",
                ecoLabel = "AC at 25°C + ceiling fan",
                convKg = coolingConventional,
                ecoKg = coolingEco,
                actualSavings = coolingAppliedSavings,
                scaled = hasAc,
                scaleLabel = if (hasAc) "Scaled to your ${input.acCount} AC × ${formatOneDecimal(input.acHoursPerDay.toDouble())}h/day" else "Example: 1 AC × 8h/day"
            ),
            buildCard(
                id = ConservationHabitId.BLDC_FANS,
                title = "Efficient Fans",
                conventionalLabel = "Standard 70W ceiling fans",
                ecoLabel = "28W BLDC energy-saver fans",
                convKg = fansConventional,
                ecoKg = fansEco,
                actualSavings = fansAppliedSavings,
                scaled = hasFans,
                scaleLabel = if (hasFans) {
                    if (input.fanType == FanType.BLDC_28W) "Already using BLDC fans!"
                    else "Scaled to your ${input.fanCount} fans × ${formatOneDecimal(input.fanHoursPerDay.toDouble())}h/day"
                } else "Example: 2 fans × 10h/day"
            ),
            buildCard(
                id = ConservationHabitId.LED_DAYLIGHT,
                title = "Smart Lighting",
                conventionalLabel = "Older 18W CFLs / lights left on",
                ecoLabel = "10W LEDs + daylight harvesting",
                convKg = bulbsConventional,
                ecoKg = bulbsEco,
                actualSavings = bulbsAppliedSavings,
                scaled = hasBulbs,
                scaleLabel = if (hasBulbs) "Scaled to your ${input.bulbCount} bulbs × ${formatOneDecimal(input.bulbHoursPerDay.toDouble())}h/day" else "Example: 6 bulbs × 6h/day"
            ),
            buildCard(
                id = ConservationHabitId.TRANSIT_COMMUTE,
                title = "Daily Commute",
                conventionalLabel = "Solo petrol car commute",
                ecoLabel = "Metro / Public bus commute",
                convKg = commuteConventional,
                ecoKg = commuteEco,
                actualSavings = commuteAppliedSavings,
                scaled = hasCarCommute,
                scaleLabel = if (hasCarCommute) "Scaled to your ${input.carKmPerDay.roundToInt()} km/day drive" else "Example: 20 km/day commute"
            ),
            buildCard(
                id = ConservationHabitId.RAIL_TRAVEL,
                title = "Short-Haul Travel",
                conventionalLabel = "Domestic flight travel",
                ecoLabel = "Electric intercity train",
                convKg = flightConventional,
                ecoKg = flightEco,
                actualSavings = flightAppliedSavings,
                scaled = hasFlights,
                scaleLabel = if (hasFlights) "Scaled to your ${formatOneDecimal(input.flightHoursPerYear.toDouble())} flight hrs/yr" else "Example: 4 flight hrs/yr"
            ),
            buildCard(
                id = ConservationHabitId.MINDFUL_WARDROBE,
                title = "Mindful Wardrobe",
                conventionalLabel = "Fast fashion (frequent buys)",
                ecoLabel = "Long-wear mindful wardrobe",
                convKg = wardrobeConventional,
                ecoKg = wardrobeEco,
                actualSavings = wardrobeAppliedSavings,
                scaled = hasClothes,
                scaleLabel = if (hasClothes) "Scaled to your ${input.tShirtsPerYear + input.jeansPerYear + input.jacketsShoesPerYear} items/yr" else "Example: 27 fast-fashion items/yr"
            )
        )

        // Apply active reductions to each category
        val effAcKg = max(0.0, baseAcKg - if (ConservationHabitId.COOLING_SMART in appliedHabits) coolingAppliedSavings else 0.0)
        val effFansKg = max(0.0, baseFansKg - if (ConservationHabitId.BLDC_FANS in appliedHabits) fansAppliedSavings else 0.0)
        val effBulbsKg = max(0.0, baseBulbsKg - if (ConservationHabitId.LED_DAYLIGHT in appliedHabits) bulbsAppliedSavings else 0.0)
        val effVehiclesKg = max(0.0, baseVehiclesKg - if (ConservationHabitId.TRANSIT_COMMUTE in appliedHabits) commuteAppliedSavings else 0.0)
        val effPublicTransportKg = basePublicTransportKg
        val effFlightsKg = max(0.0, baseFlightsKg - if (ConservationHabitId.RAIL_TRAVEL in appliedHabits) flightAppliedSavings else 0.0)
        val effClothesKg = max(0.0, baseClothesKg - if (ConservationHabitId.MINDFUL_WARDROBE in appliedHabits) wardrobeAppliedSavings else 0.0)
        val effDietKg = baseDietKg

        val effectiveAnnualKg = effAcKg + effFansKg + effBulbsKg +
            effVehiclesKg + effPublicTransportKg + effFlightsKg +
            effClothesKg + effDietKg

        val effectiveDailyKg = effectiveAnnualKg / DAYS_PER_YEAR
        val effectiveHourlyKg = effectiveAnnualKg / HOURS_PER_YEAR
        val effectiveTonnes = effectiveAnnualKg / 1000.0
        val effectiveEarths = effectiveTonnes / SUSTAINABLE_TONNES_PER_YEAR

        val baselineTonnes = baselineAnnualKg / 1000.0
        val baselineEarths = baselineTonnes / SUSTAINABLE_TONNES_PER_YEAR

        val totalActiveSavingsKg = max(0.0, baselineAnnualKg - effectiveAnnualKg)
        val totalActiveSavingsEarths = max(0.0, baselineEarths - effectiveEarths)

        val zone = when {
            effectiveEarths <= 1.0 -> EarthZone.SUSTAINABLE
            effectiveEarths <= 2.5 -> EarthZone.MODERATE
            else -> EarthZone.HIGH_OVERSHOOT
        }

        val rawBreakdown = buildList {
            add(EmissionCategory.AC to effAcKg)
            add(EmissionCategory.FANS to effFansKg)
            add(EmissionCategory.BULBS to effBulbsKg)
            add(EmissionCategory.VEHICLES to effVehiclesKg)
            add(EmissionCategory.PUBLIC_TRANSPORT to effPublicTransportKg)
            add(EmissionCategory.FLIGHTS to effFlightsKg)
            add(EmissionCategory.CLOTHES to effClothesKg)
            if (input.dietType != DietType.EXCLUDED) {
                add(EmissionCategory.DIET to effDietKg)
            }
        }

        val breakdown = rawBreakdown
            .map { (cat, kg) ->
                val share = if (effectiveAnnualKg > 0.0) (kg / effectiveAnnualKg).toFloat() else 0f
                CategoryBreakdownItem(category = cat, annualKg = kg, shareFraction = share)
            }
            .sortedByDescending { it.annualKg }

        return CarbonCalculationResult(
            effectiveAnnualKg = effectiveAnnualKg,
            effectiveDailyKg = effectiveDailyKg,
            effectiveHourlyKg = effectiveHourlyKg,
            effectiveAnnualTonnes = effectiveTonnes,
            effectiveEarths = effectiveEarths,
            effectiveZone = zone,
            baselineAnnualKg = baselineAnnualKg,
            baselineAnnualTonnes = baselineTonnes,
            baselineEarths = baselineEarths,
            totalActiveSavingsKg = totalActiveSavingsKg,
            totalActiveSavingsEarths = totalActiveSavingsEarths,
            appliedHabitsCount = appliedHabits.size,
            breakdown = breakdown,
            electricityAnnualKg = effAcKg + effFansKg + effBulbsKg,
            transportAnnualKg = effVehiclesKg + effPublicTransportKg + effFlightsKg,
            lifestyleAnnualKg = effClothesKg + effDietKg,
            carManufacturingAnnualKg = carMfgKg,
            bikeManufacturingAnnualKg = bikeMfgKg,
            conservationCards = conservationCards
        )
    }

    fun buildSummaryReport(
        input: HabitInputState,
        result: CarbonCalculationResult
    ): String {
        val zoneLabel = when (result.effectiveZone) {
            EarthZone.SUSTAINABLE -> "Sustainable Zone (<= 1.0 Earth)"
            EarthZone.MODERATE -> "Moderate Overshoot (1.1 - 2.5 Earths)"
            EarthZone.HIGH_OVERSHOOT -> "High Overshoot (> 2.5 Earths)"
        }

        val sb = StringBuilder()
        sb.appendLine("==========================================")
        sb.appendLine("  EcoMeter: Personal Carbon Footprint Report")
        sb.appendLine("==========================================")
        sb.appendLine()
        sb.appendLine("PLANETARY IMPACT")
        sb.appendLine("  Earths Needed : ${formatOneDecimal(result.effectiveEarths)} Earths")
        sb.appendLine("  Status        : $zoneLabel")
        sb.appendLine("  If everyone lived like you, humanity would need ${formatOneDecimal(result.effectiveEarths)} Earths to live comfortably.")
        sb.appendLine()
        sb.appendLine("LIVE EMISSIONS SUMMARY")
        sb.appendLine("  Hourly Rate   : ${formatTwoDecimals(result.effectiveHourlyKg)} kg CO2 / hr")
        sb.appendLine("  Daily Output  : ${formatOneDecimal(result.effectiveDailyKg)} kg CO2 / day")
        sb.appendLine("  Annual Total  : ${formatTwoDecimals(result.effectiveAnnualTonnes)} tonnes CO2e / yr (${result.effectiveAnnualKg.roundToInt()} kg)")
        sb.appendLine("  Grid Factor   : ${formatThreeDecimals(input.gridEmissionFactor)} kg CO2 / kWh")
        sb.appendLine()
        sb.appendLine("CATEGORY BREAKDOWN (Annual)")
        result.breakdown.forEach { item ->
            val pct = (item.shareFraction * 100f).roundToInt()
            val label = when (item.category) {
                EmissionCategory.AC -> "Air Conditioners"
                EmissionCategory.FANS -> "Ceiling & Room Fans"
                EmissionCategory.BULBS -> "LED Bulbs"
                EmissionCategory.VEHICLES -> "Cars & Bikes"
                EmissionCategory.PUBLIC_TRANSPORT -> "Public Transport"
                EmissionCategory.FLIGHTS -> "Flights"
                EmissionCategory.CLOTHES -> "Clothes & Wardrobe"
                EmissionCategory.DIET -> "Diet (${input.dietType.label})"
            }
            sb.appendLine("  - %-20s : %6d kg CO2e (%2d%%)".format(Locale.US, label, item.annualKg.roundToInt(), pct))
        }
        if (result.appliedHabitsCount > 0) {
            sb.appendLine()
            sb.appendLine("ACTIVE CONSERVATION SAVINGS (${result.appliedHabitsCount} habits applied)")
            sb.appendLine("  Carbon Cut    : -${result.totalActiveSavingsKg.roundToInt()} kg CO2e / yr")
            sb.appendLine("  Earths Saved  : -${formatOneDecimal(result.totalActiveSavingsEarths)} Earths (${formatOneDecimal(result.baselineEarths)} -> ${formatOneDecimal(result.effectiveEarths)})")
            result.conservationCards.filter { it.isApplied }.forEach { card ->
                sb.appendLine("  * ${card.categoryTitle}: ${card.ecoMethod} (-${card.actualAppliedSavingsKg.roundToInt()} kg/yr)")
            }
        }
        sb.appendLine()
        sb.appendLine("Generated with EcoMeter • 1.5°C Target: 2.0 t CO2e/person/yr")
        return sb.toString()
    }

    fun formatOneDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)
    fun formatTwoDecimals(value: Double): String = String.format(Locale.US, "%.2f", value)
    fun formatThreeDecimals(value: Double): String = String.format(Locale.US, "%.3f", value)
    fun formatKg(value: Double): String = String.format(Locale.US, "%,d", value.roundToInt())
}
