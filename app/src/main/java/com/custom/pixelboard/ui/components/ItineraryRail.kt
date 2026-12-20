package com.custom.pixelboard.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Thunderstorm
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.custom.pixelboard.R
import com.custom.pixelboard.data.Checkpoint
import com.custom.pixelboard.data.CheckpointStatus
import com.custom.pixelboard.data.GeoMath
import com.custom.pixelboard.data.RegionId
import com.custom.pixelboard.data.WeatherAdvisory
import com.custom.pixelboard.ui.theme.DispatchColors
import com.custom.pixelboard.ui.theme.JetBrainsMono
import com.custom.pixelboard.viewmodel.DispatchUiState

/**
 * Sticky Regional Itinerary & Route Inspector Rail.
 * Flat hairline-separated layout on #F8F7F4 canvas with Dynamic Weather rerouting toggle,
 * bookmarked Kingston NY local ETA strip, search bar, 11-region filter tabs, and
 * hairline-divided 282-checkpoint list.
 */
@Composable
fun ItineraryRail(
    state: DispatchUiState,
    onSearchQueryChange: (String) -> Unit,
    onRegionSelected: (RegionId?) -> Unit,
    onToggleDynamicWeather: (Boolean) -> Unit,
    onJumpToCheckpoint: (Int) -> Unit,
    onJumpToKingston: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = state.filteredCheckpoints
    val kingstonIndex = state.bookmarkedKingstonIndex
    val kingston = state.bookmarkedKingston
    val kingstonEtaUtc = state.estimatedArrivalUtcFor(kingstonIndex)
    val kingstonEtaLocal = GeoMath.formatLocalDateTime(kingstonEtaUtc, kingston.utcOffsetMinutes)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DispatchColors.Canvas)
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.itinerary_title),
                style = MaterialTheme.typography.titleMedium,
                color = DispatchColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${filtered.size} / ${state.totalCheckpoints}",
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                color = DispatchColors.SecondaryInk
            )
        }

        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

        // Dynamic Weather Rerouting Toggle + Dispatch Advisory Note
        DynamicWeatherRow(
            enabled = state.dynamicWeatherEnabled,
            advisory = state.activeAdvisory,
            onToggle = onToggleDynamicWeather
        )

        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

        // Bookmarked Local Checkpoint: Kingston, NY
        KingstonBookmarkStrip(
            checkpoint = kingston,
            etaLocalFormatted = kingstonEtaLocal,
            status = statusFor(kingstonIndex, state.activeIndex),
            onClick = onJumpToKingston
        )

        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

        // Editorial Flat Search Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(4.dp))
                .background(DispatchColors.Canvas, RoundedCornerShape(4.dp))
                .padding(start = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = DispatchColors.SecondaryInk,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp)
            ) {
                if (state.searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DispatchColors.SecondaryInk
                    )
                }
                BasicTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = DispatchColors.Ink),
                    cursorBrush = SolidColor(DispatchColors.ForestAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("itinerary_search_input")
                )
            }
            if (state.searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier.testTag("clear_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        tint = DispatchColors.SecondaryInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 11-Tab Region Filter Strip (All + 10 Westward Regions)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "region_all") {
                RegionFilterChip(
                    label = "All",
                    selected = state.selectedRegionFilter == null,
                    onClick = { onRegionSelected(null) },
                    testTag = "region_tab_all"
                )
            }
            items(RegionId.entries, key = { it.name }) { region ->
                RegionFilterChip(
                    label = region.shortLabel,
                    selected = state.selectedRegionFilter == region,
                    onClick = { onRegionSelected(region) },
                    testTag = "region_tab_${region.name.lowercase()}"
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

        // Hairline-divided Checkpoint List or Clean Empty State
        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.empty_search_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = DispatchColors.Ink
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.empty_search_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DispatchColors.SecondaryInk
                )
                Spacer(modifier = Modifier.height(14.dp))
                TextButton(
                    onClick = onClearFilters,
                    modifier = Modifier.testTag("clear_filters_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_clear_filters),
                        color = DispatchColors.ForestAccent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("checkpoint_list")
            ) {
                items(
                    items = filtered,
                    key = { (_, cp) -> cp.id }
                ) { (routeIdx, cp) ->
                    val status = statusFor(routeIdx, state.activeIndex)
                    val etaUtc = state.estimatedArrivalUtcFor(routeIdx)
                    val localEta = GeoMath.formatLocalEta(etaUtc, cp.utcOffsetMinutes)
                    val utcOffset = GeoMath.formatUtcOffset(cp.utcOffsetMinutes)

                    CheckpointRow(
                        sequenceNumber = routeIdx + 1,
                        checkpoint = cp,
                        status = status,
                        localEta = localEta,
                        utcOffset = utcOffset,
                        onClick = { onJumpToCheckpoint(routeIdx) }
                    )
                    HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)
                }
            }
        }
    }
}

@Composable
private fun DynamicWeatherRow(
    enabled: Boolean,
    advisory: WeatherAdvisory?,
    onToggle: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Thunderstorm,
                    contentDescription = null,
                    tint = if (enabled) DispatchColors.ForestAccent else DispatchColors.SecondaryInk,
                    modifier = Modifier.size(16.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.weather_toggle_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = DispatchColors.Ink
                    )
                    Text(
                        text = if (enabled) "Active corridor weather routing" else "Nominal clear-sky corridor",
                        style = MaterialTheme.typography.bodySmall,
                        color = DispatchColors.SecondaryInk
                    )
                }
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DispatchColors.OnForestAccent,
                    checkedTrackColor = DispatchColors.ForestAccent,
                    uncheckedThumbColor = DispatchColors.SecondaryInk,
                    uncheckedTrackColor = DispatchColors.SurfaceMuted,
                    uncheckedBorderColor = DispatchColors.Hairline
                ),
                modifier = Modifier.testTag("dynamic_weather_switch")
            )
        }

        AnimatedVisibility(
            visible = enabled && advisory != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (advisory != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp)
                        .background(DispatchColors.AdvisoryAmberBg, RoundedCornerShape(4.dp))
                        .border(1.dp, DispatchColors.AdvisoryAmber.copy(alpha = 0.28f), RoundedCornerShape(4.dp))
                        .padding(10.dp)
                        .testTag("weather_advisory_banner")
                ) {
                    Text(
                        text = advisory.headline.uppercase(),
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = DispatchColors.AdvisoryAmber
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = advisory.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = DispatchColors.Ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${advisory.rerouteNote} · FL${advisory.altitudeFeet / 100} / ${advisory.speedKnots} kt",
                        fontFamily = JetBrainsMono,
                        fontSize = 10.sp,
                        color = DispatchColors.AdvisoryAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun KingstonBookmarkStrip(
    checkpoint: Checkpoint,
    etaLocalFormatted: String,
    status: CheckpointStatus,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DispatchColors.ForestAccentTint)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("kingston_bookmark_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Outlined.BookmarkBorder,
                contentDescription = stringResource(R.string.bookmarked_local_badge),
                tint = DispatchColors.ForestAccent,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = stringResource(R.string.bookmarked_local_badge).uppercase(),
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = DispatchColors.ForestAccent
                )
                Text(
                    text = "${checkpoint.name}, ${checkpoint.country}",
                    style = MaterialTheme.typography.titleSmall,
                    color = DispatchColors.Ink
                )
                Text(
                    text = "Est. local arrival: $etaLocalFormatted (${GeoMath.formatUtcOffset(checkpoint.utcOffsetMinutes)})",
                    fontFamily = JetBrainsMono,
                    fontSize = 11.sp,
                    color = DispatchColors.SecondaryInk
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Icon(
                imageVector = Icons.Outlined.MyLocation,
                contentDescription = "Jump to Kingston, NY",
                tint = DispatchColors.ForestAccent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = status.name.lowercase().replaceFirstChar { it.uppercase() },
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                color = DispatchColors.ForestAccent
            )
        }
    }
}

@Composable
private fun RegionFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bg = if (selected) DispatchColors.ForestAccent else DispatchColors.Canvas
    val fg = if (selected) DispatchColors.OnForestAccent else DispatchColors.SecondaryInk
    val border = if (selected) DispatchColors.ForestAccent else DispatchColors.Hairline

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .background(bg, RoundedCornerShape(4.dp))
            .border(1.dp, border, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun CheckpointRow(
    sequenceNumber: Int,
    checkpoint: Checkpoint,
    status: CheckpointStatus,
    localEta: String,
    utcOffset: String,
    onClick: () -> Unit
) {
    val rowBg = when {
        status == CheckpointStatus.ACTIVE -> DispatchColors.ForestAccentTint.copy(alpha = 0.7f)
        checkpoint.isBookmarkedLocal -> DispatchColors.SurfaceMuted.copy(alpha = 0.5f)
        else -> DispatchColors.Canvas
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp)
            .testTag("checkpoint_row_${checkpoint.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sequence Number
        Text(
            text = sequenceNumber.toString().padStart(3, '0'),
            fontFamily = JetBrainsMono,
            fontSize = 11.sp,
            color = if (status == CheckpointStatus.ACTIVE) DispatchColors.ForestAccent else DispatchColors.SecondaryInk,
            modifier = Modifier.width(26.dp)
        )

        // Status Indicator Dot
        Box(
            modifier = Modifier.size(12.dp),
            contentAlignment = Alignment.Center
        ) {
            when (status) {
                CheckpointStatus.ACTIVE -> {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .border(1.5.dp, DispatchColors.ForestAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(DispatchColors.ForestAccent, CircleShape)
                        )
                    }
                }
                CheckpointStatus.PASSED -> {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(DispatchColors.ForestAccent, CircleShape)
                    )
                }
                CheckpointStatus.UPCOMING -> {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(DispatchColors.RemainingRoute, CircleShape)
                    )
                }
            }
        }

        // City / Country / Region
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = checkpoint.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = DispatchColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (checkpoint.isBookmarkedLocal) {
                    Text(
                        text = "LOCAL",
                        fontFamily = JetBrainsMono,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = DispatchColors.ForestAccent,
                        modifier = Modifier
                            .border(1.dp, DispatchColors.ForestAccent.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
            Text(
                text = "${checkpoint.country} · ${checkpoint.region.shortLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = DispatchColors.SecondaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Status label & Local ETA
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = localEta,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                fontWeight = if (status == CheckpointStatus.ACTIVE) FontWeight.Bold else FontWeight.Medium,
                color = if (status == CheckpointStatus.ACTIVE) DispatchColors.ForestAccent else DispatchColors.Ink
            )
            Text(
                text = "${statusLabel(status)} · $utcOffset",
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                color = if (status == CheckpointStatus.ACTIVE) DispatchColors.ForestAccent else DispatchColors.SecondaryInk
            )
        }
    }
}

private fun statusFor(index: Int, activeIndex: Int): CheckpointStatus = when {
    index < activeIndex -> CheckpointStatus.PASSED
    index == activeIndex -> CheckpointStatus.ACTIVE
    else -> CheckpointStatus.UPCOMING
}

private fun statusLabel(status: CheckpointStatus): String = when (status) {
    CheckpointStatus.PASSED -> "Passed"
    CheckpointStatus.ACTIVE -> "Active"
    CheckpointStatus.UPCOMING -> "Upcoming"
}
