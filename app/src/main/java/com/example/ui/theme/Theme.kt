package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldSecondary,
    onSecondary = Color(0xFF2B2000),
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = Color(0xFF4A3804),
    tertiary = InfoBlue,
    onTertiary = Color.White,
    tertiaryContainer = InfoBlueLight,
    onTertiaryContainer = InfoBlueDark,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    error = SoftRed,
    onError = Color.White,
    errorContainer = SoftRedLight,
    onErrorContainer = SoftRedDark
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary, // دکمه‌ها همان سبز اصلی #0B6E4F باقی بماند
    onPrimary = Color.White,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = GoldSecondary,
    onSecondary = Color(0xFF241A00),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldLight,
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color(0xFF002B40),
    tertiaryContainer = InfoBlueDark,
    onTertiaryContainer = Color(0xFFBAE6FD),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = SoftRedDark,
    onErrorContainer = Color(0xFFFECACA)
)

object BaghlanGradients {
    val PrimaryEmerald: Brush
        get() = Brush.linearGradient(
            colors = listOf(EmeraldPrimary, EmeraldDeepGradient)
        )

    val LuxuryEmeraldGold: Brush
        get() = Brush.linearGradient(
            colors = listOf(EmeraldDark, EmeraldPrimary, GoldSecondary.copy(alpha = 0.88f))
        )

    val GlassOverlay: Brush
        get() = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.06f))
        )
}

fun Modifier.emeraldCardShadow(
    elevation: Dp = 6.dp,
    shape: Shape = RoundedCornerShape(14.dp)
): Modifier = this.shadow(
    elevation = elevation,
    shape = shape,
    ambientColor = EmeraldPrimary.copy(alpha = 0.14f),
    spotColor = EmeraldPrimary.copy(alpha = 0.18f)
)

private val BaghlanShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun BaghlanPayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        BaghlanExtendedColors(
            gold = GoldSecondary,
            goldText = GoldLight,
            goldContainer = GoldContainerDark,
            onGoldContainer = GoldLight,
            success = EmeraldBright,
            successContainer = SuccessGreenDark,
            onSuccessContainer = Color(0xFFD1FAE5),
            errorSoft = Color(0xFFF87171),
            errorContainerSoft = SoftRedDark,
            warning = AmberWarning,
            warningContainer = AmberWarningDark,
            info = Color(0xFF38BDF8),
            infoContainer = InfoBlueDark,
            purple = Color(0xFFA78BFA),
            purpleContainer = PurpleAccentDark,
            cardBorder = DarkOutline,
            subtleSurface = DarkSurfaceVariant
        )
    } else {
        BaghlanExtendedColors()
    }

    CompositionLocalProvider(LocalBaghlanColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = BaghlanShapes,
            content = content
        )
    }
}
