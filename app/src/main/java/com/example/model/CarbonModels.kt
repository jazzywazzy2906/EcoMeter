package com.example.model

enum class AcType(
    val label: String,
    val subtitle: String,
    val kwhPerHour: Double
) {
    STANDARD_1_5_TON("1.5-Ton Standard", "~1.5 kWh/hr (18–22°C)", 1.5),
    INVERTER_5_STAR("5-Star Inverter", "~1.0 kWh/hr (24–26°C)", 1.0),
    ECO_MODE("Eco + Fan Assist", "~0.75 kWh/hr (26°C+)", 0.75)
}

enum class FanType(
    val label: String,
    val subtitle: String,
    val watts: Double
) {
    STANDARD_70W("Standard Fan", "70W AC motor", 70.0),
    BLDC_28W("BLDC Eco Fan", "28W Energy-Saver", 28.0)
}

enum class BulbType(
    val label: String,
    val watts: Double
) {
    LED_10W("10W LED", 10.0),
    ECO_LED_7W("7W Eco LED", 7.0),
    CFL_18W("18W CFL", 18.0)
}

enum class CarFuelType(
    val label: String,
    val kgPerKm: Double
) {
    PETROL("Petrol", 0.15),
    DIESEL("Diesel", 0.17),
    EV("Electric (EV)", 0.08)
}

enum class BikeFuelType(
    val label: String,
    val kgPerKm: Double
) {
    PETROL("Petrol", 0.05),
    EV("Electric (EV)", 0.02)
}

enum class DietType(
    val label: String,
    val annualKgCo2: Double
) {
    EXCLUDED("Off", 0.0),
    VEGETARIAN("Vegetarian", 1100.0),
    MIXED("Mixed", 1800.0),
    HEAVY_MEAT("Heavy Meat", 2800.0)
}

data class GridPreset(
    val region: String,
    val factorKgPerKwh: Double
)

val DefaultGridPresets = listOf(
    GridPreset("India (Default)", 0.675),
    GridPreset("Global Average", 0.475),
    GridPreset("China", 0.555),
    GridPreset("Australia", 0.550),
    GridPreset("United States", 0.386),
    GridPreset("EU Average", 0.251),
    GridPreset("United Kingdom", 0.207),
    GridPreset("France", 0.056)
)

data class HabitInputState(
    val gridEmissionFactor: Double = 0.675,

    // A. Home Electricity
    val acCount: Int = 1,
    val acHoursPerDay: Float = 6f,
    val acType: AcType = AcType.STANDARD_1_5_TON,

    val fanCount: Int = 2,
    val fanHoursPerDay: Float = 10f,
    val fanType: FanType = FanType.STANDARD_70W,

    val bulbCount: Int = 6,
    val bulbHoursPerDay: Float = 6f,
    val bulbType: BulbType = BulbType.LED_10W,

    // B. Transportation & Travel
    val carCount: Int = 1,
    val carKmPerDay: Float = 18f,
    val carFuelType: CarFuelType = CarFuelType.PETROL,

    val bikeCount: Int = 1,
    val bikeKmPerDay: Float = 6f,
    val bikeFuelType: BikeFuelType = BikeFuelType.PETROL,

    val publicTransportWeeklyMode: Boolean = false,
    val busKmPerDay: Float = 4f,
    val metroKmPerDay: Float = 5f,

    val flightHoursPerYear: Float = 4f,

    // C. Lifestyle & Clothes
    val tShirtsPerYear: Int = 8,
    val jeansPerYear: Int = 3,
    val jacketsShoesPerYear: Int = 2,
    val dietType: DietType = DietType.EXCLUDED
) {
    companion object {
        val AverageLifestyle = HabitInputState()
    }
}

enum class EmissionCategory(val key: String) {
    AC("ac"),
    FANS("fans"),
    BULBS("bulbs"),
    VEHICLES("vehicles"),
    PUBLIC_TRANSPORT("public_transport"),
    FLIGHTS("flights"),
    CLOTHES("clothes"),
    DIET("diet")
}

data class CategoryBreakdownItem(
    val category: EmissionCategory,
    val annualKg: Double,
    val shareFraction: Float
)

enum class EarthZone {
    SUSTAINABLE,      // <= 1.0 Earth
    MODERATE,         // 1.01 - 2.5 Earths
    HIGH_OVERSHOOT    // > 2.5 Earths
}

enum class ConservationHabitId {
    COOLING_SMART,
    BLDC_FANS,
    LED_DAYLIGHT,
    TRANSIT_COMMUTE,
    RAIL_TRAVEL,
    MINDFUL_WARDROBE
}

data class ConservationCardData(
    val id: ConservationHabitId,
    val categoryTitle: String,
    val conventionalMethod: String,
    val ecoMethod: String,
    val conventionalAnnualKg: Double,
    val ecoAnnualKg: Double,
    val potentialSavedKg: Double,
    val savedPercent: Int,
    val actualAppliedSavingsKg: Double,
    val isScaledToUser: Boolean,
    val scaleLabel: String,
    val isApplied: Boolean
)

data class CarbonCalculationResult(
    // Effective (after applied conservation habits)
    val effectiveAnnualKg: Double,
    val effectiveDailyKg: Double,
    val effectiveHourlyKg: Double,
    val effectiveAnnualTonnes: Double,
    val effectiveEarths: Double,
    val effectiveZone: EarthZone,

    // Baseline (raw inputs before conservation toggles)
    val baselineAnnualKg: Double,
    val baselineAnnualTonnes: Double,
    val baselineEarths: Double,

    // Conservation totals
    val totalActiveSavingsKg: Double,
    val totalActiveSavingsEarths: Double,
    val appliedHabitsCount: Int,

    // Category breakdown (effective)
    val breakdown: List<CategoryBreakdownItem>,

    // Section subtotals (effective, for input card headers)
    val electricityAnnualKg: Double,
    val transportAnnualKg: Double,
    val lifestyleAnnualKg: Double,

    // Sub-detail numbers
    val carManufacturingAnnualKg: Double,
    val bikeManufacturingAnnualKg: Double,

    // All 6 conservation comparisons
    val conservationCards: List<ConservationCardData>
)
