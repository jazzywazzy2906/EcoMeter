package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ModeFanOff
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CarbonCalculatorEngine
import com.example.model.CarbonCalculationResult
import com.example.model.CategoryBreakdownItem
import com.example.model.EmissionCategory
import com.example.ui.theme.LocalEcoColors
import com.example.ui.theme.MetricMediumStyle
import com.example.ui.theme.MetricSmallStyle
import kotlin.math.roundToInt

@Composable
fun EmissionsKpiRow(
    result: CarbonCalculationResult,
    modifier: Modifier = Modifier
) {
    val hourly by animateFloatAsState(
        targetValue = result.effectiveHourlyKg.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hourlyKg"
    )
    val daily by animateFloatAsState(
        targetValue = result.effectiveDailyKg.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dailyKg"
    )
    val annualTonnes by animateFloatAsState(
        targetValue = result.effectiveAnnualTonnes.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "annualTonnes"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        KpiMetricCard(
            title = stringResource(R.string.kpi_hourly_label),
            value = CarbonCalculatorEngine.formatTwoDecimals(hourly.toDouble()),
            unit = stringResource(R.string.unit_kg_hr),
            icon = Icons.Rounded.AccessTime,
            accentColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .weight(1f)
                .testTag("kpi_hourly_card")
        )
        KpiMetricCard(
            title = stringResource(R.string.kpi_daily_label),
            value = CarbonCalculatorEngine.formatOneDecimal(daily.toDouble()),
            unit = stringResource(R.string.unit_kg_day),
            icon = Icons.Rounded.Today,
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .testTag("kpi_daily_card")
        )
        KpiMetricCard(
            title = stringResource(R.string.kpi_annual_label),
            value = CarbonCalculatorEngine.formatTwoDecimals(annualTonnes.toDouble()),
            unit = stringResource(R.string.unit_tonnes_yr),
            icon = Icons.Rounded.CalendarMonth,
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .weight(1f)
                .testTag("kpi_annual_card")
        )
    }
}

@Composable
private fun KpiMetricCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val ecoColors = LocalEcoColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = ecoColors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MetricMediumStyle.copy(fontSize = 20.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EmissionsBreakdownCard(
    result: CarbonCalculationResult,
    selectedCategory: EmissionCategory?,
    onSelectCategory: (EmissionCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val ecoColors = LocalEcoColors.current
    val activeItem = result.breakdown.firstOrNull { it.category == selectedCategory }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("emissions_breakdown_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.breakdown_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.breakdown_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = ecoColors.textMuted
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "${CarbonCalculatorEngine.formatKg(result.effectiveAnnualKg)} kg/yr",
                        style = MetricSmallStyle,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (result.effectiveAnnualKg <= 0.1) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Zero emissions recorded. Adjust sliders in the Calculator tab to see your breakdown.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ecoColors.textMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Interactive Donut Chart with Center Readout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmissionsDonutCanvas(
                        items = result.breakdown,
                        selectedCategory = selectedCategory,
                        modifier = Modifier.size(184.dp)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onSelectCategory(null) }
                            .padding(8.dp)
                    ) {
                        if (activeItem != null) {
                            val activeColor = categoryColor(activeItem.category)
                            Text(
                                text = categoryLabel(activeItem.category),
                                style = MaterialTheme.typography.labelSmall,
                                color = activeColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "${(activeItem.shareFraction * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${CarbonCalculatorEngine.formatKg(activeItem.annualKg)} kg/yr",
                                style = MaterialTheme.typography.labelSmall,
                                color = ecoColors.textMuted
                            )
                        } else {
                            Text(
                                text = "TOTAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = ecoColors.textMuted
                            )
                            Text(
                                text = "${CarbonCalculatorEngine.formatTwoDecimals(result.effectiveAnnualTonnes)}t",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "CO₂e / year",
                                style = MaterialTheme.typography.labelSmall,
                                color = ecoColors.textMuted
                            )
                        }
                    }
                }

                // Ranked Interactive Horizontal Bars
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    result.breakdown.forEach { item ->
                        BreakdownCategoryRow(
                            item = item,
                            isSelected = selectedCategory == item.category,
                            onClick = { onSelectCategory(item.category) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmissionsDonutCanvas(
    items: List<CategoryBreakdownItem>,
    selectedCategory: EmissionCategory?,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val coloredShares = items.map { item ->
        val animatedShare by animateFloatAsState(
            targetValue = item.shareFraction,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "donut_${item.category.key}"
        )
        Triple(item.category, animatedShare, categoryColor(item.category))
    }

    Canvas(modifier = modifier) {
        val strokeWidth = 22.dp.toPx()
        val selectedStroke = 26.dp.toPx()
        val inset = selectedStroke / 2f + 2.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        var startAngle = -90f
        val nonZeroCount = coloredShares.count { it.second > 0.004f }
        val gapDegrees = if (nonZeroCount > 1) 2.5f else 0f

        coloredShares.forEach { (category, share, color) ->
            val rawSweep = share * 360f
            if (rawSweep > 0.4f) {
                val isSelected = selectedCategory == category
                val dimmed = selectedCategory != null && !isSelected
                val sweep = (rawSweep - gapDegrees).coerceAtLeast(0.8f)

                drawArc(
                    color = if (dimmed) color.copy(alpha = 0.30f) else color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = if (isSelected) selectedStroke else strokeWidth,
                        cap = StrokeCap.Butt
                    )
                )
            }
            startAngle += rawSweep
        }
    }
}

@Composable
private fun BreakdownCategoryRow(
    item: CategoryBreakdownItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val ecoColors = LocalEcoColors.current
    val accent = categoryColor(item.category)
    val animatedProgress by animateFloatAsState(
        targetValue = item.shareFraction.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bar_${item.category.key}"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("breakdown_row_${item.category.key}"),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = if (isSelected) BorderStroke(1.dp, accent.copy(alpha = 0.6f)) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = categoryIcon(item.category),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = categoryLabel(item.category),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${CarbonCalculatorEngine.formatKg(item.annualKg)} kg",
                        style = MetricSmallStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${(item.shareFraction * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(34.dp),
                        textAlign = TextAlign.End
                    )
                }
            }

            // Horizontal Bar Track
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceAtLeast(if (item.annualKg > 0) 0.02f else 0f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
        }
    }
}

@Composable
fun categoryColor(category: EmissionCategory): Color {
    val c = LocalEcoColors.current
    return when (category) {
        EmissionCategory.AC -> c.chartAc
        EmissionCategory.FANS -> c.chartFans
        EmissionCategory.BULBS -> c.chartBulbs
        EmissionCategory.VEHICLES -> c.chartVehicles
        EmissionCategory.PUBLIC_TRANSPORT -> c.chartTransit
        EmissionCategory.FLIGHTS -> c.chartFlights
        EmissionCategory.CLOTHES -> c.chartClothes
        EmissionCategory.DIET -> c.chartDiet
    }
}

@Composable
fun categoryLabel(category: EmissionCategory): String {
    return when (category) {
        EmissionCategory.AC -> stringResource(R.string.cat_ac)
        EmissionCategory.FANS -> stringResource(R.string.cat_fans)
        EmissionCategory.BULBS -> stringResource(R.string.cat_bulbs)
        EmissionCategory.VEHICLES -> stringResource(R.string.cat_vehicles)
        EmissionCategory.PUBLIC_TRANSPORT -> stringResource(R.string.cat_public_transport)
        EmissionCategory.FLIGHTS -> stringResource(R.string.cat_flights)
        EmissionCategory.CLOTHES -> stringResource(R.string.cat_clothes)
        EmissionCategory.DIET -> stringResource(R.string.cat_diet)
    }
}

fun categoryIcon(category: EmissionCategory): ImageVector {
    return when (category) {
        EmissionCategory.AC -> Icons.Rounded.AcUnit
        EmissionCategory.FANS -> Icons.Rounded.Toys
        EmissionCategory.BULBS -> Icons.Rounded.Lightbulb
        EmissionCategory.VEHICLES -> Icons.Rounded.DirectionsCar
        EmissionCategory.PUBLIC_TRANSPORT -> Icons.Rounded.DirectionsTransit
        EmissionCategory.FLIGHTS -> Icons.Rounded.Flight
        EmissionCategory.CLOTHES -> Icons.Rounded.Checkroom
        EmissionCategory.DIET -> Icons.Rounded.Restaurant
    }
}
