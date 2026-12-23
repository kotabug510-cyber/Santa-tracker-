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
 * Material 3 Expressive festive holiday palette for NorthMesh Santa Tracker:
 * deep midnight winter-navy tonal containers (never flat pitch-black),
 * crisp holly green primary, candy-cane red secondary, and winter-sky blue
 * tertiary paired with Roboto Flex variable editorial typography.
 */
object ExpressiveColors {
    val Surface = Color(0xFF111B27)
    val ContainerLow = Color(0xFF162332)
    val Container = Color(0xFF1C2C3D)
    val ContainerHigh = Color(0xFF24364A)
    val Primary = Color(0xFF6DD58C)
    val OnPrimary = Color(0xFF06381B)
    val PrimaryContainer = Color(0xFF144D2B)
    val OnPrimaryContainer = Color(0xFFC8F7D6)
    val Secondary = Color(0xFFFF8A80)
    val OnSecondary = Color(0xFF5C110D)
    val SecondaryContainer = Color(0xFF6E201D)
    val OnSecondaryContainer = Color(0xFFFFDAD6)
    val Tertiary = Color(0xFF8EC5FF)
    val OnTertiary = Color(0xFF062E5C)
    val TertiaryContainer = Color(0xFF184270)
    val OnTertiaryContainer = Color(0xFFD8EBFF)
    val OnSurface = Color(0xFFEEF4FA)
    val OnSurfaceVariant = Color(0xFFADC0D4)
    val Outline = Color(0xFF435A72)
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
    val AdvisoryAmber = Color(0xFFFAD975)
    val AdvisoryAmberBg = Color(0xFF4A3914)
    val MapLand = Color(0xFF1C2C3D)
    val MapCoastline = Color(0xFF3E5973)
    val MapGraticule = Color(0xFF1E3044)
    val RemainingRoute = Color(0xFF5A7490)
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
