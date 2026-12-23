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
 * Material 3 Expressive dark palette for NorthMesh Santa Tracker:
 * tonal slate containers, luminous pine primary, festive berry secondary,
 * warm sleigh-gold tertiary, paired with playful rounded Fredoka display
 * typography and clean Plus Jakarta Sans body text.
 */
object ExpressiveColors {
    val Surface = Color(0xFF121316)
    val ContainerLow = Color(0xFF17191D)
    val Container = Color(0xFF1C1F24)
    val ContainerHigh = Color(0xFF262A31)
    val Primary = Color(0xFF8BE4B5)
    val OnPrimary = Color(0xFF003820)
    val PrimaryContainer = Color(0xFF0B5234)
    val OnPrimaryContainer = Color(0xFFB5F8D2)
    val Secondary = Color(0xFFFFB3AE)
    val OnSecondary = Color(0xFF680008)
    val SecondaryContainer = Color(0xFF7D1B20)
    val OnSecondaryContainer = Color(0xFFFFDAD7)
    val Tertiary = Color(0xFFFFD166)
    val OnTertiary = Color(0xFF412D00)
    val TertiaryContainer = Color(0xFF5E4200)
    val OnTertiaryContainer = Color(0xFFFFE6A8)
    val OnSurface = Color(0xFFE6E8EC)
    val OnSurfaceVariant = Color(0xFFB8BEC8)
    val Outline = Color(0xFF474D57)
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
    val MapLand = Color(0xFF1D262B)
    val MapCoastline = Color(0xFF3A4952)
    val MapGraticule = Color(0xFF232B30)
    val RemainingRoute = Color(0xFF5A6572)
}

val JetBrainsMono: FontFamily = FontFamily.Monospace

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
        fontFamily = FredokaDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FredokaDisplay,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FredokaDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FredokaDisplay,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSans,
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
