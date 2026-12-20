package com.custom.pixelboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.custom.pixelboard.R

/**
 * Editorial Dispatch Palette for North Pole Dispatch.
 * Strictly restrained: warm off-white canvas, charcoal ink, muted warm gray secondary ink,
 * crisp 1px hairline borders, and a single muted forest green accent.
 */
object DispatchColors {
    val Canvas = Color(0xFFF8F7F4)
    val SurfaceMuted = Color(0xFFF1EFE9)
    val MapLand = Color(0xFFEBE8E0)
    val MapCoastline = Color(0xFFC8C5BC)
    val MapGraticule = Color(0xFFE7E5DF)
    val Ink = Color(0xFF18181B)
    val SecondaryInk = Color(0xFF6E6D68)
    val Hairline = Color(0xFFE5E4DF)
    val RemainingRoute = Color(0xFFD4D2CB)
    val ForestAccent = Color(0xFF2D5A43)
    val ForestAccentTint = Color(0xFFEBF2EE)
    val OnForestAccent = Color(0xFFF8F7F4)
    val AdvisoryAmber = Color(0xFF9A5B13)
    val AdvisoryAmberBg = Color(0xFFF7F0E4)
}

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val JetBrainsMono = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

private val NorthPoleDispatchColorScheme = lightColorScheme(
    primary = DispatchColors.ForestAccent,
    onPrimary = DispatchColors.OnForestAccent,
    primaryContainer = DispatchColors.ForestAccentTint,
    onPrimaryContainer = DispatchColors.ForestAccent,
    secondary = DispatchColors.Ink,
    onSecondary = DispatchColors.Canvas,
    secondaryContainer = DispatchColors.SurfaceMuted,
    onSecondaryContainer = DispatchColors.Ink,
    tertiary = DispatchColors.AdvisoryAmber,
    onTertiary = DispatchColors.Canvas,
    tertiaryContainer = DispatchColors.AdvisoryAmberBg,
    onTertiaryContainer = DispatchColors.AdvisoryAmber,
    background = DispatchColors.Canvas,
    onBackground = DispatchColors.Ink,
    surface = DispatchColors.Canvas,
    onSurface = DispatchColors.Ink,
    surfaceVariant = DispatchColors.SurfaceMuted,
    onSurfaceVariant = DispatchColors.SecondaryInk,
    outline = DispatchColors.Hairline,
    outlineVariant = DispatchColors.RemainingRoute
)

val DispatchTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.35).sp
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp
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
        fontSize = 13.sp,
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
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

val DispatchShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp)
)

@Composable
fun SantaTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NorthPoleDispatchColorScheme,
        typography = DispatchTypography,
        shapes = DispatchShapes,
        content = content
    )
}
