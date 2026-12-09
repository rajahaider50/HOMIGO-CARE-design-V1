/**
 * HOMIGO CARE — Material 3 Light Premium Theme & Shapes (Master PDF v6.0 Section 3)
 * Technology: Kotlin / Jetpack Compose MaterialTheme
 */
package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HomigoLightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = PureWhite,
    primaryContainer = LightTealBg,
    onPrimaryContainer = DeepTeal,
    secondary = GoldAccent,
    onSecondary = InkText,
    secondaryContainer = SoftGoldBg,
    onSecondaryContainer = InkText,
    tertiary = DeepTeal,
    onTertiary = PureWhite,
    background = SectionSurface,
    onBackground = InkText,
    surface = PureWhite,
    onSurface = InkText,
    surfaceVariant = LightTealBg,
    onSurfaceVariant = GreyText,
    outline = BorderTeal,
    error = DangerRed,
    onError = PureWhite,
    errorContainer = SoftDangerBg,
    onErrorContainer = DangerRed
)

val HomigoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),   // Inputs
    medium = RoundedCornerShape(14.dp),  // Buttons
    large = RoundedCornerShape(16.dp),   // Cards
    extraLarge = RoundedCornerShape(20.dp) // Chips / Modals
)

@Composable
fun HomigoCareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HomigoLightColorScheme,
        typography = HomigoTypography,
        shapes = HomigoShapes,
        content = content
    )
}
