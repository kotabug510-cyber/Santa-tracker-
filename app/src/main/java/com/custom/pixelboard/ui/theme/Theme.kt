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
 * Material 3 Expressive festive holiday palette for S.O.A.R. (Santa Orbital & Airspace Relay):
 * Deep Evergreen tonal containers (#1B4D3E / #0E241D), Candy Cane Red primary (#D42426),
 * Warm Gold starlight secondary (#FFD700), and crisp Snow White typography (#FAFAFA).
 */
object ExpressiveColors {
    val Surface = Color(0xFF0E241D)
    val ContainerLow = Color(0xFF133228)
    val Container = Color(0xFF1B4D3E)
    val ContainerHigh = Color(0xFF225E4C)
    val Primary = Color(0xFFD42426)
    val OnPrimary = Color(0xFFFAFAFA)
    val PrimaryContainer = Color(0xFF8B0000)
    val OnPrimaryContainer = Color(0xFFFFEBEA)
    val Secondary = Color(0xFFFFD700)
    val OnSecondary = Color(0xFF2B1F00)
    val SecondaryContainer = Color(0xFF5C4600)
    val OnSecondaryContainer = Color(0xFFFFF3B0)
    val Tertiary = Color(0xFF84DFB8)
    val OnTertiary = Color(0xFF063322)
    val TertiaryContainer = Color(0xFF144333)
    val OnTertiaryContainer = Color(0xFFD8F8E8)
    val OnSurface = Color(0xFFFAFAFA)
    val OnSurfaceVariant = Color(0xFFC4DDD2)
    val Outline = Color(0xFF487868)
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
    val AdvisoryAmber = Color(0xFFFFD700)
    val AdvisoryAmberBg = Color(0xFF5C4600)
    val MapLand = Color(0xFF1B4D3E)
    val MapCoastline = Color(0xFF487868)
    val MapGraticule = Color(0xFF163D31)
    val RemainingRoute = Color(0xFF5C8B7A)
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
