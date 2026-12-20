package com.custom.pixelboard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.pixelboard.R
import com.custom.pixelboard.data.AdsbSignalSource
import com.custom.pixelboard.data.DistanceUnit
import com.custom.pixelboard.data.GeoMath
import com.custom.pixelboard.data.WeatherUiState
import com.custom.pixelboard.data.WeatherUnit
import com.custom.pixelboard.ui.theme.DispatchColors
import com.custom.pixelboard.ui.theme.JetBrainsMono
import com.custom.pixelboard.viewmodel.DispatchUiState
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

/**
 * Civil-aviation / ADS-B telemetry strip & immediate Open-Meteo surface weather line.
 * - Consistent 16dp horizontal padding and tightened 10sp uppercase micro-labels (0.6sp tracking)
 *   to eliminate right-edge clipping across narrow mobile viewports.
 * - Open-Meteo "Local Weather at Sleigh" line placed directly beneath the Active Corridor header
 *   so it is immediately visible without scrolling on mobile.
 */
@Composable
fun TelemetryStrip(
    state: DispatchUiState,
    isWideLayout: Boolean,
    onToggleDistanceUnit: () -> Unit,
    onToggleWeatherUnit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numberFmt = NumberFormat.getNumberInstance(Locale.US)
    val active = state.activeCheckpoint
    val next = state.nextCheckpoint

    val traveledValue = if (state.distanceUnit == DistanceUnit.MILES) {
        GeoMath.kmToMiles(state.distanceTraveledKm)
    } else {
        state.distanceTraveledKm
    }
    val remainingValue = if (state.distanceUnit == DistanceUnit.MILES) {
        GeoMath.kmToMiles(state.distanceToNextKm)
    } else {
        state.distanceToNextKm
    }
    val unitSuffix = state.distanceUnit.label

    val localClock = GeoMath.formatLocalClock(
        state.activeFlightUtcInstant,
        active.utcOffsetMinutes
    )
    val utcOffsetStr = GeoMath.formatUtcOffset(active.utcOffsetMinutes)
    val headingStr = GeoMath.formatHeading(state.sleighBearingDegrees)
    val flightLevelStr = "FL${state.barometricFlightLevel}"

    val windDelta = state.windDeltaKnots
    val windDeltaText = when {
        windDelta > 0 -> "+$windDelta kt tailwind"
        windDelta < 0 -> "-${abs(windDelta)} kt headwind"
        else -> "0 kt crosswind"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DispatchColors.Canvas)
    ) {
        // 1. Civil Aviation ADS-B Identity Strip (Callsign · Type · Squawk | Signal Lock Badge)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DispatchColors.SurfaceMuted.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 7.dp)
                .testTag("adsb_identity_bar"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.adsb_callsign_line),
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                color = DispatchColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            SignalSourceBadge(source = state.signalSource)
        }

        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

        // 2. Active Corridor Header (City, Country + Coordinates)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                MicroLabel(
                    text = stringResource(R.string.corridor_label),
                    accent = true
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${active.name}, ${active.country}",
                    style = MaterialTheme.typography.titleMedium,
                    color = DispatchColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = GeoMath.formatCoordinates(state.sleighPosition.lat, state.sleighPosition.lon),
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    color = DispatchColors.SecondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isWideLayout) {
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.End) {
                    MicroLabel(text = "UTC MASTER CLOCK", accent = false)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = GeoMath.formatUtcClock(state.activeFlightUtcInstant),
                        fontFamily = JetBrainsMono,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DispatchColors.Ink
                    )
                    Text(
                        text = if (state.isRealTimeLiveLocked) "LIVE UTC LOCK" else "SIMULATED UTC",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = DispatchColors.ForestAccent
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

        // 3. Open-Meteo "Local Weather at Sleigh" line immediately beneath Active Corridor header
        LocalWeatherLine(
            weatherState = state.weatherState,
            weatherUnit = state.weatherUnit,
            onToggleWeatherUnit = onToggleWeatherUnit
        )

        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

        // 4. Clean 1px Hairline-Divided Aviation & Telemetry Grid (zero right-edge clipping)
        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                TelemetryCell(
                    label = stringResource(R.string.next_checkpoint_label),
                    value = "${next.name}, ${next.country}",
                    subtext = "${numberFmt.format(remainingValue.toLong())} $unitSuffix remaining",
                    useMonoValue = false,
                    modifier = Modifier.weight(1.15f)
                )
                VerticalHairline(height = 46.dp)
                TelemetryCell(
                    label = stringResource(R.string.local_time_label),
                    value = localClock,
                    subtext = "$utcOffsetStr · ${active.region.shortLabel}",
                    modifier = Modifier.weight(0.95f)
                )
                VerticalHairline(height = 46.dp)
                TelemetryCell(
                    label = stringResource(R.string.heading_altitude_label),
                    value = "$headingStr · $flightLevelStr",
                    subtext = "${numberFmt.format(state.barometricFlightLevel * 100)} ft baro",
                    modifier = Modifier.weight(0.95f)
                )
                VerticalHairline(height = 46.dp)
                TelemetryCell(
                    label = stringResource(R.string.groundspeed_label),
                    value = "${numberFmt.format(state.windAdjustedGroundSpeedKnots)} kt",
                    subtext = windDeltaText,
                    modifier = Modifier.weight(1.0f)
                )
            }

            HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                DistanceMetricCell(
                    label = stringResource(R.string.distance_traveled_label),
                    value = "${numberFmt.format(traveledValue.toLong())} $unitSuffix",
                    unitLabel = unitSuffix.uppercase(),
                    onToggleUnit = onToggleDistanceUnit,
                    modifier = Modifier.weight(1.1f)
                )
                VerticalHairline(height = 42.dp)
                TelemetryCell(
                    label = stringResource(R.string.checkpoints_visited_label),
                    value = "${state.checkpointsVisited} / ${state.totalCheckpoints}",
                    subtext = "${state.countriesVisited} countries & territories",
                    modifier = Modifier.weight(1.0f)
                )
                VerticalHairline(height = 42.dp)
                TelemetryCell(
                    label = stringResource(R.string.gifts_delivered_label),
                    value = numberFmt.format(state.giftsDelivered),
                    subtext = "${String.format(Locale.US, "%.1f", state.progress * 100.0)}% corridor complete",
                    modifier = Modifier.weight(1.25f)
                )
            }
        } else {
            // Mobile 2-Column Hairline Grid with consistent 16dp horizontal padding & clean wrapping
            Column(modifier = Modifier.fillMaxWidth()) {
                // Row 1: Next Checkpoint | Local Time at Sleigh
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryCell(
                        label = stringResource(R.string.next_checkpoint_label),
                        value = next.name,
                        subtext = "${next.country} · ${numberFmt.format(remainingValue.toLong())} $unitSuffix",
                        useMonoValue = false,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalHairline(height = 48.dp)
                    TelemetryCell(
                        label = stringResource(R.string.local_time_label),
                        value = localClock,
                        subtext = utcOffsetStr,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                // Row 2: Heading / Altitude | Wind-Adjusted Groundspeed
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryCell(
                        label = stringResource(R.string.heading_altitude_label),
                        value = "$headingStr · $flightLevelStr",
                        subtext = "${numberFmt.format(state.barometricFlightLevel * 100)} ft baro",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalHairline(height = 48.dp)
                    TelemetryCell(
                        label = stringResource(R.string.groundspeed_label),
                        value = "${numberFmt.format(state.windAdjustedGroundSpeedKnots)} kt",
                        subtext = windDeltaText,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                // Row 3: Distance Traveled (mi/km toggle) | Checkpoints Visited
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DistanceMetricCell(
                        label = stringResource(R.string.distance_traveled_label),
                        value = "${numberFmt.format(traveledValue.toLong())} $unitSuffix",
                        unitLabel = unitSuffix.uppercase(),
                        onToggleUnit = onToggleDistanceUnit,
                        modifier = Modifier.weight(1f)
                    )
                    VerticalHairline(height = 48.dp)
                    TelemetryCell(
                        label = stringResource(R.string.checkpoints_visited_label),
                        value = "${state.checkpointsVisited} / ${state.totalCheckpoints}",
                        subtext = "${state.countriesVisited} territories",
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                // Row 4: Gifts Delivered (time-driven) | UTC Master Clock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryCell(
                        label = stringResource(R.string.gifts_delivered_label),
                        value = numberFmt.format(state.giftsDelivered),
                        subtext = "${String.format(Locale.US, "%.1f", state.progress * 100.0)}% complete",
                        modifier = Modifier.weight(1.15f)
                    )
                    VerticalHairline(height = 48.dp)
                    TelemetryCell(
                        label = "UTC CLOCK",
                        value = GeoMath.formatUtcClock(state.activeFlightUtcInstant).removeSuffix(" UTC"),
                        subtext = if (state.isRealTimeLiveLocked) "LIVE LOCK" else "SIM UTC",
                        modifier = Modifier.weight(0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SignalSourceBadge(source: AdsbSignalSource) {
    val isPrimaryLock = source == AdsbSignalSource.ADSB_LOCK
    val bg = if (isPrimaryLock) DispatchColors.ForestAccentTint else DispatchColors.Canvas
    val borderColor = if (isPrimaryLock) DispatchColors.ForestAccent.copy(alpha = 0.45f) else DispatchColors.Hairline
    val textColor = if (isPrimaryLock) DispatchColors.ForestAccent else DispatchColors.SecondaryInk

    Row(
        modifier = Modifier
            .background(bg, RoundedCornerShape(3.dp))
            .border(1.dp, borderColor, RoundedCornerShape(3.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
            .testTag("adsb_signal_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .background(textColor, RoundedCornerShape(99.dp))
        )
        Text(
            text = source.badgeLabel,
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun LocalWeatherLine(
    weatherState: WeatherUiState,
    weatherUnit: WeatherUnit,
    onToggleWeatherUnit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DispatchColors.SurfaceMuted.copy(alpha = 0.4f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("live_weather_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            MicroLabel(
                text = stringResource(R.string.weather_conditions_label),
                accent = false
            )
            Spacer(modifier = Modifier.height(2.dp))
            val weatherLine = when (weatherState) {
                is WeatherUiState.Idle,
                is WeatherUiState.Loading -> stringResource(R.string.weather_loading)
                is WeatherUiState.Unavailable -> stringResource(R.string.weather_unavailable)
                is WeatherUiState.Ready -> {
                    val obs = weatherState.observation
                    val tempStr = if (weatherUnit == WeatherUnit.IMPERIAL) {
                        String.format(Locale.US, "%.0f°F", obs.temperatureFahrenheit)
                    } else {
                        String.format(Locale.US, "%.0f°C", obs.temperatureCelsius)
                    }
                    val windStr = if (weatherUnit == WeatherUnit.IMPERIAL) {
                        String.format(Locale.US, "%.0f mph %s", obs.windSpeedMph, obs.windCompass)
                    } else {
                        String.format(Locale.US, "%.0f km/h %s", obs.windSpeedKmh, obs.windCompass)
                    }
                    "$tempStr · $windStr · ${obs.conditionLabel}"
                }
            }
            Text(
                text = weatherLine,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = DispatchColors.Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .background(DispatchColors.Canvas, RoundedCornerShape(3.dp))
                .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(3.dp))
                .clickable(onClick = onToggleWeatherUnit)
                .padding(horizontal = 8.dp, vertical = 5.dp)
                .testTag("weather_unit_toggle"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = weatherUnit.label,
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = DispatchColors.Ink,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MicroLabel(
    text: String,
    accent: Boolean,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(),
        fontFamily = JetBrainsMono,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.6.sp,
        fontWeight = FontWeight.Medium,
        color = if (accent) DispatchColors.ForestAccent else DispatchColors.SecondaryInk,
        softWrap = true,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
private fun TelemetryCell(
    label: String,
    value: String,
    subtext: String,
    useMonoValue: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        MicroLabel(text = label, accent = false)
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = if (useMonoValue) {
                MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            },
            color = DispatchColors.Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtext,
            fontFamily = JetBrainsMono,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            color = DispatchColors.SecondaryInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DistanceMetricCell(
    label: String,
    value: String,
    unitLabel: String,
    onToggleUnit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        MicroLabel(text = label, accent = false)
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMono,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DispatchColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(3.dp))
                    .clickable(onClick = onToggleUnit)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
                    .testTag("distance_unit_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SwapHoriz,
                        contentDescription = "Switch distance unit",
                        tint = DispatchColors.ForestAccent,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = unitLabel,
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DispatchColors.ForestAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalHairline(height: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(height)
            .background(DispatchColors.Hairline)
    )
}
