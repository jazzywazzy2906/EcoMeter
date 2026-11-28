package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class EcoExtendedColors(
    val isDark: Boolean,
    val surfaceElevated: Color,
    val textMuted: Color,
    val sustainableAccent: Color,
    val sustainableContainer: Color,
    val moderateAccent: Color,
    val moderateContainer: Color,
    val highOvershootAccent: Color,
    val highOvershootContainer: Color,
    val chartAc: Color,
    val chartFans: Color,
    val chartBulbs: Color,
    val chartVehicles: Color,
    val chartTransit: Color,
    val chartFlights: Color,
    val chartClothes: Color,
    val chartDiet: Color
)

val LocalEcoColors = staticCompositionLocalOf {
    DarkEcoExtendedColors
}

private val DarkEcoExtendedColors = EcoExtendedColors(
    isDark = true,
    surfaceElevated = DarkSurfaceElevated,
    textMuted = DarkOnSurfaceMuted,
    sustainableAccent = ZoneSustainable,
    sustainableContainer = ZoneSustainableDarkBg,
    moderateAccent = ZoneModerate,
    moderateContainer = ZoneModerateDarkBg,
    highOvershootAccent = ZoneHigh,
    highOvershootContainer = ZoneHighDarkBg,
    chartAc = ChartAcColor,
    chartFans = ChartFansColor,
    chartBulbs = ChartBulbsColor,
    chartVehicles = ChartVehiclesColor,
    chartTransit = ChartTransitColor,
    chartFlights = ChartFlightsColor,
    chartClothes = ChartClothesColor,
    chartDiet = ChartDietColor
)

private val LightEcoExtendedColors = EcoExtendedColors(
    isDark = false,
    surfaceElevated = LightSurfaceElevated,
    textMuted = LightOnSurfaceMuted,
    sustainableAccent = EmeraldDeep,
    sustainableContainer = ZoneSustainableLightBg,
    moderateAccent = Color(0xFFD97706),
    moderateContainer = ZoneModerateLightBg,
    highOvershootAccent = Color(0xFFDC2626),
    highOvershootContainer = ZoneHighLightBg,
    chartAc = Color(0xFF0284C7),
    chartFans = Color(0xFF0D9488),
    chartBulbs = Color(0xFFD97706),
    chartVehicles = Color(0xFFE11D48),
    chartTransit = Color(0xFF059669),
    chartFlights = Color(0xFF7C3AED),
    chartClothes = Color(0xFFEA580C),
    chartDiet = Color(0xFF65A30D)
)

private val EcoDarkColorScheme = darkColorScheme(
    primary = EmeraldBright,
    onPrimary = Color(0xFF042218),
    primaryContainer = Color(0xFF0C3B2D),
    onPrimaryContainer = Color(0xFF9DF5D1),
    secondary = TealAccent,
    onSecondary = Color(0xFF032320),
    secondaryContainer = Color(0xFF103835),
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = ZoneModerate,
    onTertiary = Color(0xFF2B1B03),
    tertiaryContainer = ZoneModerateDarkBg,
    onTertiaryContainer = Color(0xFFFDE68A),
    error = ZoneHigh,
    onError = Color(0xFFFFFFFF),
    errorContainer = ZoneHighDarkBg,
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1D352E)
)

private val EcoLightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = TealDeep,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF115E59),
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = ZoneModerateLightBg,
    onTertiaryContainer = Color(0xFF78350F),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = ZoneHighLightBg,
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    outlineVariant = Color(0xFFD9E6E0)
)

val EcoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EcoMeterTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EcoDarkColorScheme else EcoLightColorScheme
    val extendedColors = if (darkTheme) DarkEcoExtendedColors else LightEcoExtendedColors

    CompositionLocalProvider(LocalEcoColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EcoTypography,
            shapes = EcoShapes,
            content = content
        )
    }
}
