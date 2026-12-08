package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val VyaparCommercialColorScheme = lightColorScheme(
    primary = VyaparBrandRed,
    onPrimary = Color.White,
    primaryContainer = VyaparRedSoftBg,
    onPrimaryContainer = VyaparBrandRedPressed,
    secondary = ActionBlue,
    onSecondary = Color.White,
    secondaryContainer = ActionBlueSoftBg,
    onSecondaryContainer = ActionBlueOnSoft,
    tertiary = EmeraldMoneyIn,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoftBg,
    onTertiaryContainer = EmeraldDarkText,
    error = AlertCrimsonRed,
    onError = Color.White,
    errorContainer = AlertRedSoftBg,
    onErrorContainer = AlertRedDarkText,
    background = AppCanvasGray,
    onBackground = TextPrimaryCharcoal,
    surface = CrispWhiteCard,
    onSurface = TextPrimaryCharcoal,
    surfaceVariant = SubtleSurface,
    onSurfaceVariant = TextSecondarySlate,
    surfaceContainerLowest = CrispWhiteCard,
    surfaceContainerLow = CrispWhiteCard,
    surfaceContainer = SubtleSurface,
    surfaceContainerHigh = HairlineBorder,
    outline = StrongHairline,
    outlineVariant = HairlineBorder
)

val VyaparShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun VyaparProTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = VyaparCommercialColorScheme,
        typography = VyaparTypography,
        shapes = VyaparShapes,
        content = content
    )
}
