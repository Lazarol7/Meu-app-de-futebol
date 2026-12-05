package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BeLwezerDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnGold,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldBright,
    secondary = EmeraldLive,
    onSecondary = PitchObsidian,
    secondaryContainer = EmeraldLiveContainer,
    onSecondaryContainer = EmeraldLive,
    tertiary = GoldBright,
    onTertiary = OnGold,
    background = PitchObsidian,
    onBackground = IvoryText,
    surface = PitchDeep,
    onSurface = IvoryText,
    surfaceVariant = PitchCard,
    onSurfaceVariant = SageText,
    surfaceContainerLowest = PitchObsidian,
    surfaceContainerLow = PitchDeep,
    surfaceContainer = PitchSurface,
    surfaceContainerHigh = PitchCard,
    surfaceContainerHighest = PitchCardElevated,
    outline = PitchOutline,
    outlineVariant = PitchOutlineSoft,
    error = AlertCrimson,
    onError = PitchObsidian,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = AlertCrimson
)

val BeLwezerShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BeLwezerTheme(
    content: @Composable () -> Unit
) {
    // Intentional dark emerald & gold identity as requested by the user.
    MaterialTheme(
        colorScheme = BeLwezerDarkColorScheme,
        typography = Typography,
        shapes = BeLwezerShapes,
        content = content
    )
}
