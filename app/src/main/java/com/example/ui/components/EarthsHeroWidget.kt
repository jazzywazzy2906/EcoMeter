package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.CarbonCalculatorEngine
import com.example.model.CarbonCalculationResult
import com.example.model.EarthZone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalEcoColors
import com.example.ui.theme.MetricLargeStyle
import com.example.ui.theme.MetricSmallStyle
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EarthsHeroWidget(
    result: CarbonCalculationResult,
    modifier: Modifier = Modifier
) {
    val ecoColors = LocalEcoColors.current
    val animatedEarths by animateFloatAsState(
        targetValue = result.effectiveEarths.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "animatedEarths"
    )

    val zoneAccentTarget = when (result.effectiveZone) {
        EarthZone.SUSTAINABLE -> ecoColors.sustainableAccent
        EarthZone.MODERATE -> ecoColors.moderateAccent
        EarthZone.HIGH_OVERSHOOT -> ecoColors.highOvershootAccent
    }
    val zoneContainerTarget = when (result.effectiveZone) {
        EarthZone.SUSTAINABLE -> ecoColors.sustainableContainer
        EarthZone.MODERATE -> ecoColors.moderateContainer
        EarthZone.HIGH_OVERSHOOT -> ecoColors.highOvershootContainer
    }
    val zoneAccent by animateColorAsState(
        targetValue = zoneAccentTarget,
        animationSpec = tween(420),
        label = "zoneAccent"
    )
    val zoneContainer by animateColorAsState(
        targetValue = zoneContainerTarget,
        animationSpec = tween(420),
        label = "zoneContainer"
    )

    val statusText = when (result.effectiveZone) {
        EarthZone.SUSTAINABLE -> stringResource(R.string.earths_status_sustainable)
        EarthZone.MODERATE -> stringResource(R.string.earths_status_moderate)
        EarthZone.HIGH_OVERSHOOT -> stringResource(R.string.earths_status_high)
    }
    val statusIcon = when (result.effectiveZone) {
        EarthZone.SUSTAINABLE -> Icons.Rounded.CheckCircle
        EarthZone.MODERATE -> Icons.Rounded.WarningAmber
        EarthZone.HIGH_OVERSHOOT -> Icons.Rounded.WarningAmber
    }

    val earthsDisplay = CarbonCalculatorEngine.formatOneDecimal(animatedEarths.toDouble())
    val maxVisibleGlobes = 8
    val totalSlots = max(1, min(maxVisibleGlobes, ceil(max(animatedEarths, 0.01f)).toInt()))
    val overflowEarths = (animatedEarths - maxVisibleGlobes).coerceAtLeast(0f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("earths_hero_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, zoneAccent.copy(alpha = 0.45f)),
        tonalElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle atmospheric topographic artwork behind hero content
            Image(
                painter = painterResource(id = R.drawable.img_eco_atmosphere_1795838082562),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = if (ecoColors.isDark) 0.34f else 0.12f,
                modifier = Modifier.matchParentSize()
            )

            // Status-reactive gradient wash overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                zoneContainer.copy(alpha = if (ecoColors.isDark) 0.72f else 0.62f),
                                MaterialTheme.colorScheme.surface.copy(alpha = if (ecoColors.isDark) 0.88f else 0.92f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Row: Section Tag + Animated Status Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = zoneAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.earths_hero_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = zoneAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Status Zone Pill Badge
                    Surface(
                        shape = CircleShape,
                        color = zoneAccent.copy(alpha = if (ecoColors.isDark) 0.18f else 0.14f),
                        border = BorderStroke(1.dp, zoneAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("earths_status_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = zoneAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = zoneAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Giant Earths Numeric Display + Active Savings Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = earthsDisplay,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 48.sp,
                                lineHeight = 52.sp
                            ),
                            color = zoneAccent,
                            modifier = Modifier.testTag("earths_count_value")
                        )
                        Text(
                            text = if (result.effectiveEarths in 0.95..1.05) "Earth" else "Earths",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = result.totalActiveSavingsKg > 1.0,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ecoColors.sustainableAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, ecoColors.sustainableAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("earths_savings_delta_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingDown,
                                    contentDescription = null,
                                    tint = ecoColors.sustainableAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "-${CarbonCalculatorEngine.formatOneDecimal(result.totalActiveSavingsEarths)} Earths",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ecoColors.sustainableAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Dynamic Partially-Filled Earth Globes Row
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("earths_globe_row")
                        .semantics {
                            contentDescription = "$earthsDisplay Earth globes needed"
                        },
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (index in 0 until totalSlots) {
                        val fillFraction = (animatedEarths - index).coerceIn(0f, 1f)
                        EarthGlobeCanvas(
                            fillFraction = fillFraction,
                            accentColor = zoneAccent,
                            globeSize = 44.dp
                        )
                    }
                    if (overflowEarths > 0.05f) {
                        Surface(
                            shape = CircleShape,
                            color = zoneAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, zoneAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = "+${CarbonCalculatorEngine.formatOneDecimal(overflowEarths.toDouble())}",
                                    style = MetricSmallStyle,
                                    color = zoneAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Bold Human Readout Sentence
                Text(
                    text = buildAnnotatedString {
                        append("If everyone lived like you, humanity would need ")
                        withStyle(
                            SpanStyle(
                                color = zoneAccent,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        ) {
                            append("$earthsDisplay Earths")
                        }
                        append(" to live comfortably.")
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("earths_readout_text")
                )

                // Sustainable Threshold Reference Footnote
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        tint = ecoColors.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.earths_threshold_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = ecoColors.textMuted
                    )
                }
            }
        }
    }
}

/**
 * Custom Compose Canvas Earth globe with crisp oceans, continents, subtle rim glow,
 * and smooth left-to-right partial fill clipping.
 */
@Composable
fun EarthGlobeCanvas(
    fillFraction: Float,
    accentColor: Color,
    globeSize: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val ecoColors = LocalEcoColors.current
    val animatedFill by animateFloatAsState(
        targetValue = fillFraction.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "globeFill"
    )

    val oceanColor = if (ecoColors.isDark) Color(0xFF0E4F6B) else Color(0xFF1D7AA3)
    val oceanHighlight = if (ecoColors.isDark) Color(0xFF1A799C) else Color(0xFF38A3CC)
    val landColor = when {
        animatedFill >= 0.99f -> Color(0xFF34D399)
        else -> accentColor.copy(alpha = 0.92f)
    }
    val emptyOutline = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    val emptyFill = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)

    Canvas(modifier = modifier.size(globeSize)) {
        val radius = (size.minDimension / 2f) - 2.dp.toPx()
        val center = Offset(size.width / 2f, size.height / 2f)

        // 1. Unfilled translucent globe shell
        drawCircle(
            color = emptyFill,
            radius = radius,
            center = center
        )

        // Subtle unfilled grid lines inside empty portion
        drawCircle(
            color = emptyOutline,
            radius = radius,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // 2. Filled portion clipped to Circle AND left-to-right fillFraction
        if (animatedFill > 0.005f) {
            val circlePath = Path().apply {
                addOval(
                    androidx.compose.ui.geometry.Rect(
                        left = center.x - radius,
                        top = center.y - radius,
                        right = center.x + radius,
                        bottom = center.y + radius
                    )
                )
            }

            clipPath(circlePath) {
                val fillRight = (center.x - radius) + (radius * 2f * animatedFill)
                clipRect(
                    left = center.x - radius,
                    top = center.y - radius,
                    right = fillRight,
                    bottom = center.y + radius
                ) {
                    // Ocean spherical gradient
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(oceanHighlight, oceanColor),
                            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                            radius = radius * 1.6f
                        ),
                        radius = radius,
                        center = center
                    )

                    // Stylized Continent 1 (Americas-inspired left landmass)
                    val landLeft = Path().apply {
                        moveTo(center.x - radius * 0.65f, center.y - radius * 0.48f)
                        cubicTo(
                            center.x - radius * 0.32f, center.y - radius * 0.65f,
                            center.x - radius * 0.12f, center.y - radius * 0.25f,
                            center.x - radius * 0.30f, center.y + radius * 0.05f
                        )
                        cubicTo(
                            center.x - radius * 0.10f, center.y + radius * 0.28f,
                            center.x - radius * 0.25f, center.y + radius * 0.68f,
                            center.x - radius * 0.50f, center.y + radius * 0.55f
                        )
                        cubicTo(
                            center.x - radius * 0.68f, center.y + radius * 0.20f,
                            center.x - radius * 0.78f, center.y - radius * 0.12f,
                            center.x - radius * 0.65f, center.y - radius * 0.48f
                        )
                        close()
                    }
                    drawPath(path = landLeft, color = landColor)

                    // Stylized Continent 2 (Eurasia / Africa-inspired right landmass)
                    val landRight = Path().apply {
                        moveTo(center.x + radius * 0.06f, center.y - radius * 0.58f)
                        cubicTo(
                            center.x + radius * 0.55f, center.y - radius * 0.62f,
                            center.x + radius * 0.85f, center.y - radius * 0.20f,
                            center.x + radius * 0.60f, center.y + radius * 0.12f
                        )
                        cubicTo(
                            center.x + radius * 0.45f, center.y + radius * 0.35f,
                            center.x + radius * 0.42f, center.y + radius * 0.65f,
                            center.x + radius * 0.16f, center.y + radius * 0.52f
                        )
                        cubicTo(
                            center.x + radius * 0.05f, center.y + radius * 0.22f,
                            center.x - radius * 0.05f, center.y - radius * 0.20f,
                            center.x + radius * 0.06f, center.y - radius * 0.58f
                        )
                        close()
                    }
                    drawPath(path = landRight, color = landColor)

                    // Subtle atmospheric specular highlight
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f),
                            radius = radius * 0.85f
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }

            // Crisp partial fill divider line if partially filled
            if (animatedFill in 0.06f..0.94f) {
                val dividerX = (center.x - radius) + (radius * 2f * animatedFill)
                clipPath(circlePath) {
                    drawLine(
                        color = accentColor,
                        start = Offset(dividerX, center.y - radius),
                        end = Offset(dividerX, center.y + radius),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Outer glowing ring for filled/active globe
            drawCircle(
                color = accentColor.copy(alpha = 0.72f),
                radius = radius,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
    }
}

/**
 * Compact sticky Earths banner displayed above Calculator & Conserve tabs on phones
 * so users watch Earths Needed & Annual Tonnes drop live while dragging sliders or toggling habits.
 */
@Composable
fun CompactEarthsBanner(
    result: CarbonCalculationResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ecoColors = LocalEcoColors.current
    val animatedEarths by animateFloatAsState(
        targetValue = result.effectiveEarths.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "compactEarths"
    )
    val animatedTonnes by animateFloatAsState(
        targetValue = result.effectiveAnnualTonnes.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "compactTonnes"
    )
    val zoneAccent by animateColorAsState(
        targetValue = when (result.effectiveZone) {
            EarthZone.SUSTAINABLE -> ecoColors.sustainableAccent
            EarthZone.MODERATE -> ecoColors.moderateAccent
            EarthZone.HIGH_OVERSHOOT -> ecoColors.highOvershootAccent
        },
        animationSpec = tween(350),
        label = "compactZoneAccent"
    )
    val zoneBg by animateColorAsState(
        targetValue = when (result.effectiveZone) {
            EarthZone.SUSTAINABLE -> ecoColors.sustainableContainer
            EarthZone.MODERATE -> ecoColors.moderateContainer
            EarthZone.HIGH_OVERSHOOT -> ecoColors.highOvershootContainer
        },
        animationSpec = tween(350),
        label = "compactZoneBg"
    )

    val visibleMiniGlobes = max(1, min(4, ceil(max(animatedEarths, 0.01f)).toInt()))

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("compact_earths_banner"),
        shape = RoundedCornerShape(16.dp),
        color = zoneBg.copy(alpha = if (ecoColors.isDark) 0.92f else 0.96f),
        border = BorderStroke(1.dp, zoneAccent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 0 until visibleMiniGlobes) {
                        EarthGlobeCanvas(
                            fillFraction = (animatedEarths - i).coerceIn(0f, 1f),
                            accentColor = zoneAccent,
                            globeSize = 24.dp
                        )
                    }
                }
                Column {
                    Text(
                        text = "${CarbonCalculatorEngine.formatOneDecimal(animatedEarths.toDouble())} Earths",
                        style = MetricLargeStyle.copy(fontSize = 18.sp, lineHeight = 20.sp),
                        color = zoneAccent
                    )
                    Text(
                        text = "${CarbonCalculatorEngine.formatTwoDecimals(animatedTonnes.toDouble())} t CO₂e/yr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
            }

            if (result.totalActiveSavingsKg > 1.0) {
                Surface(
                    shape = CircleShape,
                    color = ecoColors.sustainableAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, ecoColors.sustainableAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "-${CarbonCalculatorEngine.formatKg(result.totalActiveSavingsKg)} kg/yr",
                        style = MaterialTheme.typography.labelSmall,
                        color = ecoColors.sustainableAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            } else {
                Text(
                    text = when (result.effectiveZone) {
                        EarthZone.SUSTAINABLE -> "Sustainable"
                        EarthZone.MODERATE -> "Moderate"
                        EarthZone.HIGH_OVERSHOOT -> "Overshoot"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = zoneAccent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
