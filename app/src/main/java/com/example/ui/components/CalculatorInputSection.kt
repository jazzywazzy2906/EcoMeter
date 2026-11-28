package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CarbonCalculatorEngine
import com.example.model.AcType
import com.example.model.BikeFuelType
import com.example.model.BulbType
import com.example.model.CarFuelType
import com.example.model.CarbonCalculationResult
import com.example.model.DietType
import com.example.model.FanType
import com.example.model.HabitInputState
import com.example.ui.theme.LocalEcoColors
import com.example.ui.theme.MetricSmallStyle
import com.example.viewmodel.InputSectionId
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorInputContent(
    input: HabitInputState,
    result: CarbonCalculationResult,
    expandedSections: Set<InputSectionId>,
    activeFilterTab: InputSectionId?,
    onSelectFilterTab: (InputSectionId?) -> Unit,
    onToggleSection: (InputSectionId) -> Unit,
    onOpenGridSettings: () -> Unit,
    onAcCountChange: (Int) -> Unit,
    onAcHoursChange: (Float) -> Unit,
    onAcTypeChange: (AcType) -> Unit,
    onFanCountChange: (Int) -> Unit,
    onFanHoursChange: (Float) -> Unit,
    onFanTypeChange: (FanType) -> Unit,
    onBulbCountChange: (Int) -> Unit,
    onBulbHoursChange: (Float) -> Unit,
    onBulbTypeChange: (BulbType) -> Unit,
    onCarCountChange: (Int) -> Unit,
    onCarKmChange: (Float) -> Unit,
    onCarFuelChange: (CarFuelType) -> Unit,
    onBikeCountChange: (Int) -> Unit,
    onBikeKmChange: (Float) -> Unit,
    onBikeFuelChange: (BikeFuelType) -> Unit,
    onPublicWeeklyToggle: (Boolean) -> Unit,
    onBusKmChange: (Float) -> Unit,
    onMetroKmChange: (Float) -> Unit,
    onFlightHoursChange: (Float) -> Unit,
    onAddFlightHours: (Float) -> Unit,
    onTShirtsChange: (Int) -> Unit,
    onJeansChange: (Int) -> Unit,
    onJacketsShoesChange: (Int) -> Unit,
    onDietTypeChange: (DietType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick Category Filter Pills
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InputCategoryFilterChip(
                label = "All",
                selected = activeFilterTab == null,
                onClick = { onSelectFilterTab(null) },
                tag = "filter_tab_all"
            )
            InputCategoryFilterChip(
                label = "Electricity",
                selected = activeFilterTab == InputSectionId.ELECTRICITY,
                onClick = { onSelectFilterTab(InputSectionId.ELECTRICITY) },
                tag = "filter_tab_electricity"
            )
            InputCategoryFilterChip(
                label = "Transport",
                selected = activeFilterTab == InputSectionId.TRANSPORT,
                onClick = { onSelectFilterTab(InputSectionId.TRANSPORT) },
                tag = "filter_tab_transport"
            )
            InputCategoryFilterChip(
                label = "Lifestyle",
                selected = activeFilterTab == InputSectionId.LIFESTYLE,
                onClick = { onSelectFilterTab(InputSectionId.LIFESTYLE) },
                tag = "filter_tab_lifestyle"
            )
        }

        // A. Home Electricity
        if (activeFilterTab == null || activeFilterTab == InputSectionId.ELECTRICITY) {
            CollapsibleInputCard(
                title = stringResource(R.string.section_electricity),
                subtitle = "Grid: ${CarbonCalculatorEngine.formatThreeDecimals(input.gridEmissionFactor)} kg CO₂/kWh",
                subtotalKg = result.electricityAnnualKg,
                icon = Icons.Rounded.Bolt,
                accentColor = LocalEcoColors.current.chartAc,
                expanded = InputSectionId.ELECTRICITY in expandedSections,
                onToggle = { onToggleSection(InputSectionId.ELECTRICITY) },
                testTag = "section_electricity_card"
            ) {
                // Quick grid factor link
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .clickable(onClick = onOpenGridSettings)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("grid_factor_quick_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Grid emission factor: ${CarbonCalculatorEngine.formatThreeDecimals(input.gridEmissionFactor)} kg/kWh",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // 1. Air Conditioners
                SubSectionHeader(
                    icon = Icons.Rounded.AcUnit,
                    title = "Air Conditioners (ACs)",
                    accent = LocalEcoColors.current.chartAc
                )
                StepperRow(
                    label = "Number of ACs used",
                    value = input.acCount,
                    unit = if (input.acCount == 1) "unit" else "units",
                    onDecrement = { onAcCountChange(input.acCount - 1) },
                    onIncrement = { onAcCountChange(input.acCount + 1) },
                    minVal = 0,
                    maxVal = 6,
                    testTagPrefix = "ac_count"
                )
                MetricSliderRow(
                    label = "Average hours run per day",
                    value = input.acHoursPerDay,
                    valueRange = 0f..24f,
                    steps = 47,
                    valueDisplay = "${CarbonCalculatorEngine.formatOneDecimal(input.acHoursPerDay.toDouble())} hrs/day",
                    onValueChange = onAcHoursChange,
                    testTag = "ac_hours_slider"
                )
                OptionSelectorGrid(
                    title = "AC Type / Setting",
                    options = AcType.entries,
                    selected = input.acType,
                    labelOf = { it.label },
                    subtitleOf = { it.subtitle },
                    onSelect = onAcTypeChange,
                    testTagPrefix = "ac_type"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 2. Ceiling / Room Fans
                SubSectionHeader(
                    icon = Icons.Rounded.Toys,
                    title = "Ceiling / Room Fans",
                    accent = LocalEcoColors.current.chartFans
                )
                StepperRow(
                    label = "Number of fans running",
                    value = input.fanCount,
                    unit = if (input.fanCount == 1) "fan" else "fans",
                    onDecrement = { onFanCountChange(input.fanCount - 1) },
                    onIncrement = { onFanCountChange(input.fanCount + 1) },
                    minVal = 0,
                    maxVal = 10,
                    testTagPrefix = "fan_count"
                )
                MetricSliderRow(
                    label = "Average hours run per day",
                    value = input.fanHoursPerDay,
                    valueRange = 0f..24f,
                    steps = 47,
                    valueDisplay = "${CarbonCalculatorEngine.formatOneDecimal(input.fanHoursPerDay.toDouble())} hrs/day",
                    onValueChange = onFanHoursChange,
                    testTag = "fan_hours_slider"
                )
                OptionSelectorGrid(
                    title = "Fan Motor Type",
                    options = FanType.entries,
                    selected = input.fanType,
                    labelOf = { it.label },
                    subtitleOf = { it.subtitle },
                    onSelect = onFanTypeChange,
                    testTagPrefix = "fan_type"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 3. LED Bulbs
                SubSectionHeader(
                    icon = Icons.Rounded.Lightbulb,
                    title = "LED Bulbs",
                    accent = LocalEcoColors.current.chartBulbs
                )
                StepperRow(
                    label = "Number of bulbs used",
                    value = input.bulbCount,
                    unit = if (input.bulbCount == 1) "bulb" else "bulbs",
                    onDecrement = { onBulbCountChange(input.bulbCount - 1) },
                    onIncrement = { onBulbCountChange(input.bulbCount + 1) },
                    minVal = 0,
                    maxVal = 30,
                    testTagPrefix = "bulb_count"
                )
                MetricSliderRow(
                    label = "Average hours run per day",
                    value = input.bulbHoursPerDay,
                    valueRange = 0f..24f,
                    steps = 47,
                    valueDisplay = "${CarbonCalculatorEngine.formatOneDecimal(input.bulbHoursPerDay.toDouble())} hrs/day",
                    onValueChange = onBulbHoursChange,
                    testTag = "bulb_hours_slider"
                )
                SegmentedOptionRow(
                    title = "Bulb Wattage",
                    options = BulbType.entries,
                    selected = input.bulbType,
                    labelOf = { it.label },
                    onSelect = onBulbTypeChange,
                    testTagPrefix = "bulb_type"
                )
            }
        }

        // B. Transportation & Travel
        if (activeFilterTab == null || activeFilterTab == InputSectionId.TRANSPORT) {
            CollapsibleInputCard(
                title = stringResource(R.string.section_transport),
                subtitle = "Vehicles, transit & flights",
                subtotalKg = result.transportAnnualKg,
                icon = Icons.Rounded.DirectionsCar,
                accentColor = LocalEcoColors.current.chartVehicles,
                expanded = InputSectionId.TRANSPORT in expandedSections,
                onToggle = { onToggleSection(InputSectionId.TRANSPORT) },
                testTag = "section_transport_card"
            ) {
                // 1. Cars
                SubSectionHeader(
                    icon = Icons.Rounded.DirectionsCar,
                    title = "Personal Cars",
                    accent = LocalEcoColors.current.chartVehicles
                )
                StepperRow(
                    label = "Cars owned",
                    value = input.carCount,
                    unit = if (input.carCount == 1) "car" else "cars",
                    onDecrement = { onCarCountChange(input.carCount - 1) },
                    onIncrement = { onCarCountChange(input.carCount + 1) },
                    minVal = 0,
                    maxVal = 4,
                    testTagPrefix = "car_count"
                )
                if (input.carCount > 0) {
                    Text(
                        text = "Includes amortized manufacturing: +${CarbonCalculatorEngine.formatKg(result.carManufacturingAnnualKg)} kg CO₂/yr (8,000 kg / 10 yrs per car)",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalEcoColors.current.textMuted
                    )
                    MetricSliderRow(
                        label = "Regular distance driven",
                        value = input.carKmPerDay,
                        valueRange = 0f..150f,
                        steps = 149,
                        valueDisplay = "${input.carKmPerDay.roundToInt()} km/day",
                        onValueChange = onCarKmChange,
                        testTag = "car_km_slider"
                    )
                    SegmentedOptionRow(
                        title = "Car Fuel Type",
                        options = CarFuelType.entries,
                        selected = input.carFuelType,
                        labelOf = { "${it.label} (${it.kgPerKm})" },
                        onSelect = onCarFuelChange,
                        testTagPrefix = "car_fuel"
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 2. Bikes / Scooters
                SubSectionHeader(
                    icon = Icons.Rounded.TwoWheeler,
                    title = "Bikes & Scooters",
                    accent = LocalEcoColors.current.chartVehicles
                )
                StepperRow(
                    label = "Bikes / scooters owned",
                    value = input.bikeCount,
                    unit = if (input.bikeCount == 1) "bike" else "bikes",
                    onDecrement = { onBikeCountChange(input.bikeCount - 1) },
                    onIncrement = { onBikeCountChange(input.bikeCount + 1) },
                    minVal = 0,
                    maxVal = 4,
                    testTagPrefix = "bike_count"
                )
                if (input.bikeCount > 0) {
                    Text(
                        text = "Includes amortized manufacturing: +${CarbonCalculatorEngine.formatKg(result.bikeManufacturingAnnualKg)} kg CO₂/yr (750 kg / 10 yrs per bike)",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalEcoColors.current.textMuted
                    )
                    MetricSliderRow(
                        label = "Regular distance ridden",
                        value = input.bikeKmPerDay,
                        valueRange = 0f..100f,
                        steps = 99,
                        valueDisplay = "${input.bikeKmPerDay.roundToInt()} km/day",
                        onValueChange = onBikeKmChange,
                        testTag = "bike_km_slider"
                    )
                    SegmentedOptionRow(
                        title = "Bike Fuel Type",
                        options = BikeFuelType.entries,
                        selected = input.bikeFuelType,
                        labelOf = { "${it.label} (${it.kgPerKm})" },
                        onSelect = onBikeFuelChange,
                        testTagPrefix = "bike_fuel"
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 3. Public Transport
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SubSectionHeader(
                        icon = Icons.Rounded.DirectionsTransit,
                        title = "Public Transport",
                        accent = LocalEcoColors.current.chartTransit
                    )
                    // Daily / Weekly distance display toggle
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onPublicWeeklyToggle(!input.publicTransportWeeklyMode) }
                            .testTag("public_transport_unit_toggle")
                    ) {
                        Text(
                            text = if (input.publicTransportWeeklyMode) "Weekly km" else "Daily km",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                val busMultiplier = if (input.publicTransportWeeklyMode) 7f else 1f
                val unitSuffix = if (input.publicTransportWeeklyMode) "km/wk" else "km/day"
                MetricSliderRow(
                    label = "Public Bus (0.04 kg/km)",
                    value = input.busKmPerDay,
                    valueRange = 0f..80f,
                    steps = 79,
                    valueDisplay = "${(input.busKmPerDay * busMultiplier).roundToInt()} $unitSuffix",
                    onValueChange = onBusKmChange,
                    testTag = "bus_km_slider"
                )
                MetricSliderRow(
                    label = "Metro / Train (0.02 kg/km)",
                    value = input.metroKmPerDay,
                    valueRange = 0f..100f,
                    steps = 99,
                    valueDisplay = "${(input.metroKmPerDay * busMultiplier).roundToInt()} $unitSuffix",
                    onValueChange = onMetroKmChange,
                    testTag = "metro_km_slider"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // 4. Flights
                SubSectionHeader(
                    icon = Icons.Rounded.Flight,
                    title = "Flight Transportation",
                    accent = LocalEcoColors.current.chartFlights
                )
                MetricSliderRow(
                    label = "Flight hours per year (~200 kg/hr)",
                    value = input.flightHoursPerYear,
                    valueRange = 0f..80f,
                    steps = 79,
                    valueDisplay = "${input.flightHoursPerYear.roundToInt()} hrs/yr",
                    onValueChange = onFlightHoursChange,
                    testTag = "flight_hours_slider"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickFlightChip(
                        label = "+ Short-Haul (2h)",
                        onClick = { onAddFlightHours(2f) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_short_flight_button")
                    )
                    QuickFlightChip(
                        label = "+ Long-Haul (8h)",
                        onClick = { onAddFlightHours(8f) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_long_flight_button")
                    )
                }
            }
        }

        // C. Lifestyle & Clothes
        if (activeFilterTab == null || activeFilterTab == InputSectionId.LIFESTYLE) {
            CollapsibleInputCard(
                title = stringResource(R.string.section_lifestyle),
                subtitle = "Annual apparel & optional diet",
                subtotalKg = result.lifestyleAnnualKg,
                icon = Icons.Rounded.Checkroom,
                accentColor = LocalEcoColors.current.chartClothes,
                expanded = InputSectionId.LIFESTYLE in expandedSections,
                onToggle = { onToggleSection(InputSectionId.LIFESTYLE) },
                testTag = "section_lifestyle_card"
            ) {
                SubSectionHeader(
                    icon = Icons.Rounded.Checkroom,
                    title = "New Clothes Purchased / Year",
                    accent = LocalEcoColors.current.chartClothes
                )
                StepperRow(
                    label = "T-Shirts & Tops (~6 kg CO₂ each)",
                    value = input.tShirtsPerYear,
                    unit = "/yr",
                    onDecrement = { onTShirtsChange(input.tShirtsPerYear - 1) },
                    onIncrement = { onTShirtsChange(input.tShirtsPerYear + 1) },
                    minVal = 0,
                    maxVal = 50,
                    testTagPrefix = "tshirts_count"
                )
                StepperRow(
                    label = "Jeans & Trousers (~33 kg CO₂ each)",
                    value = input.jeansPerYear,
                    unit = "/yr",
                    onDecrement = { onJeansChange(input.jeansPerYear - 1) },
                    onIncrement = { onJeansChange(input.jeansPerYear + 1) },
                    minVal = 0,
                    maxVal = 20,
                    testTagPrefix = "jeans_count"
                )
                StepperRow(
                    label = "Jackets & Shoes (~25 kg CO₂ each)",
                    value = input.jacketsShoesPerYear,
                    unit = "/yr",
                    onDecrement = { onJacketsShoesChange(input.jacketsShoesPerYear - 1) },
                    onIncrement = { onJacketsShoesChange(input.jacketsShoesPerYear + 1) },
                    minVal = 0,
                    maxVal = 15,
                    testTagPrefix = "jackets_count"
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SubSectionHeader(
                    icon = Icons.Rounded.Restaurant,
                    title = "Diet Type (Optional)",
                    accent = LocalEcoColors.current.chartDiet
                )
                SegmentedOptionRow(
                    title = "Include annual diet footprint",
                    options = DietType.entries,
                    selected = input.dietType,
                    labelOf = { it.label },
                    onSelect = onDietTypeChange,
                    testTagPrefix = "diet_type"
                )
                if (input.dietType != DietType.EXCLUDED) {
                    Text(
                        text = "${input.dietType.label} adds ~${CarbonCalculatorEngine.formatKg(input.dietType.annualKgCo2)} kg CO₂e/yr to your total.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalEcoColors.current.chartDiet
                    )
                }
            }
        }
    }
}

@Composable
private fun InputCategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier.testTag(tag)
    )
}

@Composable
private fun CollapsibleInputCard(
    title: String,
    subtitle: String,
    subtotalKg: Double,
    icon: ImageVector,
    accentColor: Color,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    val ecoColors = LocalEcoColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = ecoColors.textMuted
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${CarbonCalculatorEngine.formatKg(subtotalKg)} kg",
                            style = MetricSmallStyle,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                        tint = ecoColors.textMuted
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    content()
                }
            }
        }
    }
}

@Composable
private fun SubSectionHeader(
    icon: ImageVector,
    title: String,
    accent: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    unit: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    minVal: Int,
    maxVal: Int,
    testTagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onDecrement,
                enabled = value > minVal,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_dec")
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease $label",
                            tint = if (value > minVal) MaterialTheme.colorScheme.onSurface else LocalEcoColors.current.textMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = "$value $unit",
                style = MetricSmallStyle,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            IconButton(
                onClick = onIncrement,
                enabled = value < maxVal,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_inc")
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase $label",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueDisplay: String,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueDisplay,
                style = MetricSmallStyle,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
private fun <T> OptionSelectorGrid(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    subtitleOf: (T) -> String,
    onSelect: (T) -> Unit,
    testTagPrefix: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = LocalEcoColors.current.textMuted
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEachIndexed { idx, option ->
                val isSelected = option == selected
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(option) }
                        .testTag("${testTagPrefix}_$idx"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = labelOf(option),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = subtitleOf(option),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else LocalEcoColors.current.textMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else Color.Transparent
                                )
                                .padding(4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> SegmentedOptionRow(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    testTagPrefix: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = LocalEcoColors.current.textMuted
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEachIndexed { idx, option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    label = {
                        Text(
                            text = labelOf(option),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("${testTagPrefix}_$idx")
                )
            }
        }
    }
}

@Composable
private fun QuickFlightChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = LocalEcoColors.current.chartFlights.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, LocalEcoColors.current.chartFlights.copy(alpha = 0.4f))
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = LocalEcoColors.current.chartFlights
            )
        }
    }
}
