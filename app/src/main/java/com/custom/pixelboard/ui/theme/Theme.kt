package com.custom.pixelboard.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.pixelboard.R

/**
 * Material 3 Expressive festive natural dark palette for NorthMesh Santa Tracker:
 * deep midnight-spruce / winter-navy tonal containers (avoiding flat pitch-black),
 * soft eye-friendly pine primary, muted berry secondary, and gentle hearth-gold
 * tertiary paired with Roboto Flex variable editorial typography.
 */
object ExpressiveColors {
    val Surface = Color(0xFF0F171B)
    val ContainerLow = Color(0xFF151F24)
    val Container = Color(0xFF1A262C)
    val ContainerHigh = Color(0xFF223037)
    val Primary = Color(0xFF89D9B0)
    val OnPrimary = Color(0xFF033822)
    val PrimaryContainer = Color(0xFF144B34)
    val OnPrimaryContainer = Color(0xFFC2F5D8)
    val Secondary = Color(0xFFEBB0AD)
    val OnSecondary = Color(0xFF56191D)
    val SecondaryContainer = Color(0xFF6B262B)
    val OnSecondaryContainer = Color(0xFFFFDAD7)
    val Tertiary = Color(0xFFE8C276)
    val OnTertiary = Color(0xFF3D2C06)
    val TertiaryContainer = Color(0xFF543F12)
    val OnTertiaryContainer = Color(0xFFFFE7B3)
    val OnSurface = Color(0xFFE6ECEF)
    val OnSurfaceVariant = Color(0xFFAFC0C8)
    val Outline = Color(0xFF42545E)
}

/** Semantic color tokens preserved for native dispatch map/telemetry components. */
object DispatchColors {
    val Canvas = ExpressiveColors.Surface
    val SurfaceMuted = ExpressiveColors.Container
    val Ink = ExpressiveColors.OnSurface
    val SecondaryInk = ExpressiveColors.OnSurfaceVariant
    val Hairline = ExpressiveColors.Outline
    val ForestAccent = ExpressiveColors.Primary
    val OnForestAccent = ExpressiveColors.OnPrimary
    val ForestAccentTint = ExpressiveColors.PrimaryContainer
    val AdvisoryAmber = ExpressiveColors.Tertiary
    val AdvisoryAmberBg = ExpressiveColors.TertiaryContainer
    val MapLand = Color(0xFF1A2830)
    val MapCoastline = Color(0xFF3A525E)
    val MapGraticule = Color(0xFF1F2D35)
    val RemainingRoute = Color(0xFF566B77)
}

val JetBrainsMono: FontFamily = FontFamily.Monospace

val RobotoFlex = FontFamily(
    Font(R.font.roboto_flex, FontWeight.Normal),
    Font(R.font.roboto_flex, FontWeight.Medium),
    Font(R.font.roboto_flex, FontWeight.SemiBold),
    Font(R.font.roboto_flex, FontWeight.Bold)
)

val FredokaDisplay = FontFamily(
    Font(R.font.fredoka, FontWeight.Medium),
    Font(R.font.fredoka, FontWeight.SemiBold),
    Font(R.font.fredoka, FontWeight.Bold)
)

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

private val SantaExpressiveDarkScheme = darkColorScheme(
    primary = ExpressiveColors.Primary,
    onPrimary = ExpressiveColors.OnPrimary,
    primaryContainer = ExpressiveColors.PrimaryContainer,
    onPrimaryContainer = ExpressiveColors.OnPrimaryContainer,
    secondary = ExpressiveColors.Secondary,
    onSecondary = ExpressiveColors.OnSecondary,
    secondaryContainer = ExpressiveColors.SecondaryContainer,
    onSecondaryContainer = ExpressiveColors.OnSecondaryContainer,
    tertiary = ExpressiveColors.Tertiary,
    onTertiary = ExpressiveColors.OnTertiary,
    tertiaryContainer = ExpressiveColors.TertiaryContainer,
    onTertiaryContainer = ExpressiveColors.OnTertiaryContainer,
    background = ExpressiveColors.Surface,
    onBackground = ExpressiveColors.OnSurface,
    surface = ExpressiveColors.Surface,
    onSurface = ExpressiveColors.OnSurface,
    surfaceVariant = ExpressiveColors.ContainerHigh,
    onSurfaceVariant = ExpressiveColors.OnSurfaceVariant,
    outline = ExpressiveColors.Outline
)

val SantaExpressiveTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.35).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = RobotoFlex,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
)

val SantaExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun SantaTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SantaExpressiveDarkScheme,
        typography = SantaExpressiveTypography,
        shapes = SantaExpressiveShapes,
        content = content
    )
}
