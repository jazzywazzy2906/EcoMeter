package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Toys
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.CarbonCalculatorEngine
import com.example.model.CarbonCalculationResult
import com.example.model.ConservationCardData
import com.example.model.ConservationHabitId
import com.example.ui.theme.LocalEcoColors
import com.example.ui.theme.MetricMediumStyle
import com.example.ui.theme.MetricSmallStyle

@Composable
fun ConservationContent(
    result: CarbonCalculationResult,
    onToggleHabit: (ConservationHabitId) -> Unit,
    onApplyAll: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ecoColors = LocalEcoColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Header + Active Conservation Summary Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("conservation_summary_banner"),
            shape = RoundedCornerShape(22.dp),
            color = ecoColors.sustainableContainer.copy(alpha = if (ecoColors.isDark) 0.78f else 0.9f),
            border = BorderStroke(1.dp, ecoColors.sustainableAccent.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ecoColors.sustainableAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.conserve_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = stringResource(R.string.conserve_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )

                // Live Active Savings Readout Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ACTIVE SAVINGS (${result.appliedHabitsCount}/6)",
                            style = MaterialTheme.typography.labelSmall,
                            color = ecoColors.sustainableAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "-${CarbonCalculatorEngine.formatKg(result.totalActiveSavingsKg)} kg CO₂/yr",
                            style = MetricMediumStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (result.totalActiveSavingsEarths > 0.01) {
                            Text(
                                text = "Earths: ${CarbonCalculatorEngine.formatOneDecimal(result.baselineEarths)} → ${CarbonCalculatorEngine.formatOneDecimal(result.effectiveEarths)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ecoColors.sustainableAccent
                            )
                        }
                    }

                    val allApplied = result.appliedHabitsCount == result.conservationCards.size
                    OutlinedButton(
                        onClick = { if (allApplied) onClearAll() else onApplyAll() },
                        border = BorderStroke(1.dp, ecoColors.sustainableAccent.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ecoColors.sustainableAccent
                        ),
                        modifier = Modifier.testTag("toggle_all_habits_button")
                    ) {
                        Text(
                            text = if (allApplied) "Clear All" else "Try All 6",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // All 6 Side-by-Side Comparison Cards
        result.conservationCards.forEach { card ->
            ConservationComparisonCard(
                card = card,
                onToggle = { onToggleHabit(card.id) }
            )
        }
    }
}

@Composable
private fun ConservationComparisonCard(
    card: ConservationCardData,
    onToggle: () -> Unit
) {
    val ecoColors = LocalEcoColors.current
    val borderColor by animateColorAsState(
        targetValue = if (card.isApplied) ecoColors.sustainableAccent else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(250),
        label = "cardBorder"
    )
    val cardBg by animateColorAsState(
        targetValue = if (card.isApplied) {
            ecoColors.sustainableContainer.copy(alpha = if (ecoColors.isDark) 0.45f else 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(250),
        label = "cardBg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("conservation_card_${card.id.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(if (card.isApplied) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (card.isApplied) 4.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Icon + Category Title + % Saved Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ecoColors.sustainableAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = habitIcon(card.id),
                            contentDescription = null,
                            tint = ecoColors.sustainableAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = card.categoryTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = card.scaleLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = ecoColors.textMuted
                        )
                    }
                }

                // Percentage Saved Badge
                Surface(
                    shape = CircleShape,
                    color = ecoColors.sustainableAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, ecoColors.sustainableAccent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "-${card.savedPercent}% CO₂",
                        style = MaterialTheme.typography.labelMedium,
                        color = ecoColors.sustainableAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Side-by-Side Comparison Panels: Conventional vs Eco-Friendly
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Conventional Box
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = ecoColors.highOvershootContainer.copy(alpha = if (ecoColors.isDark) 0.45f else 0.65f),
                    border = BorderStroke(1.dp, ecoColors.highOvershootAccent.copy(alpha = 0.30f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.conserve_conventional).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ecoColors.highOvershootAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = card.conventionalMethod,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            minLines = 2
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${CarbonCalculatorEngine.formatKg(card.conventionalAnnualKg)} kg/yr",
                            style = MetricSmallStyle,
                            color = ecoColors.highOvershootAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Eco Method Box
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = ecoColors.sustainableContainer.copy(alpha = if (ecoColors.isDark) 0.55f else 0.72f),
                    border = BorderStroke(1.dp, ecoColors.sustainableAccent.copy(alpha = 0.40f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.conserve_eco_method).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ecoColors.sustainableAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = card.ecoMethod,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            minLines = 2
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${CarbonCalculatorEngine.formatKg(card.ecoAnnualKg)} kg/yr",
                            style = MetricSmallStyle,
                            color = ecoColors.sustainableAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Carbon Saved Bar + Interactive "Apply This Habit" Toggle
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggle)
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = null,
                            tint = ecoColors.sustainableAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Saves ${CarbonCalculatorEngine.formatKg(card.potentialSavedKg)} kg CO₂/yr",
                            style = MaterialTheme.typography.titleSmall,
                            color = ecoColors.sustainableAccent
                        )
                    }
                    Text(
                        text = if (card.isApplied) {
                            if (card.actualAppliedSavingsKg > 0.5) {
                                "Applied! Cutting ${CarbonCalculatorEngine.formatKg(card.actualAppliedSavingsKg)} kg/yr from your score"
                            } else {
                                "Already optimized in your current inputs"
                            }
                        } else {
                            stringResource(R.string.conserve_apply_habit)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = ecoColors.textMuted
                    )
                }

                Switch(
                    checked = card.isApplied,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = ecoColors.sustainableAccent
                    ),
                    modifier = Modifier.testTag("apply_habit_switch_${card.id.name.lowercase()}")
                )
            }
        }
    }
}

private fun habitIcon(id: ConservationHabitId): ImageVector {
    return when (id) {
        ConservationHabitId.COOLING_SMART -> Icons.Rounded.AcUnit
        ConservationHabitId.BLDC_FANS -> Icons.Rounded.Toys
        ConservationHabitId.LED_DAYLIGHT -> Icons.Rounded.Lightbulb
        ConservationHabitId.TRANSIT_COMMUTE -> Icons.Rounded.DirectionsTransit
        ConservationHabitId.RAIL_TRAVEL -> Icons.Rounded.Train
        ConservationHabitId.MINDFUL_WARDROBE -> Icons.Rounded.Checkroom
    }
}
