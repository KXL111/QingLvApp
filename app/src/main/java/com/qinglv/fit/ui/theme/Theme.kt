package com.qinglv.fit.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AppleLightColors = lightColorScheme(
    primary = AppleObsidian,
    onPrimary = AppleCard,
    primaryContainer = AppleGreenSoft,
    onPrimaryContainer = AppleObsidian,
    secondary = AppleGreen,
    onSecondary = AppleCard,
    secondaryContainer = AppleGreenSoft,
    onSecondaryContainer = AppleLabel,
    tertiary = ApplePink,
    onTertiary = AppleCard,
    tertiaryContainer = ApplePinkSoft,
    onTertiaryContainer = AppleLabel,
    background = AppleBg,
    onBackground = AppleLabel,
    surface = AppleCard,
    onSurface = AppleLabel,
    surfaceVariant = AppleFillSoft,
    onSurfaceVariant = AppleSecondary,
    outline = AppleSeparator,
    outlineVariant = AppleFill,
    error = AppleRed,
    onError = AppleCard
)

private val AppleShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QingLvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppleLightColors,
        typography = QingLvTypography,
        shapes = AppleShapes,
        content = content
    )
}
