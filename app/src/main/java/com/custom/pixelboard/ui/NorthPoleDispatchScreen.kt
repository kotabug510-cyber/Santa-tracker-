package com.custom.pixelboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.custom.pixelboard.R
import com.custom.pixelboard.data.CountdownPreviewStage
import com.custom.pixelboard.data.PlaybackSpeed
import com.custom.pixelboard.data.PreFlightStatus
import com.custom.pixelboard.data.TrackerMode
import com.custom.pixelboard.ui.components.ItineraryRail
import com.custom.pixelboard.ui.components.TelemetryStrip
import com.custom.pixelboard.ui.components.WorldFlightMap
import com.custom.pixelboard.ui.theme.DispatchColors
import com.custom.pixelboard.ui.theme.JetBrainsMono
import com.custom.pixelboard.viewmodel.CountdownParts
import com.custom.pixelboard.viewmodel.DispatchUiState
import com.custom.pixelboard.viewmodel.DispatchViewModel
import java.util.Locale

/**
 * 100% Native Jetpack Compose North Pole Dispatch screen (zero WebView / zero API keys).
 * Defaults to live Countdown Mode before Dec 24, 2026 11:00:00 UTC with automatic transition
 * into live tracking at launch, plus instant Simulate Live Flight preview.
 */
@Composable
fun NorthPoleDispatchScreen(
    viewModel: DispatchViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var compactTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Radar & Weather, 1 = Itinerary

    Scaffold(
        containerColor = DispatchColors.Canvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DispatchColors.Canvas)
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val isWide = maxWidth >= 840.dp
            val availableHeight = maxHeight

            Column(modifier = Modifier.fillMaxSize()) {
                DispatchHeaderBar(
                    mode = state.mode,
                    isWide = isWide,
                    onModeSelected = viewModel::setMode
                )
                HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                if (isWide) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(0.65f)
                                .fillMaxHeight()
                        ) {
                            ModeControlStrip(
                                state = state,
                                isWide = true,
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSpeedSelected = viewModel::setPlaybackSpeed,
                                onScrubProgress = viewModel::scrubProgress,
                                onSwitchToSimulate = { viewModel.setMode(TrackerMode.SIMULATE_LIVE) },
                                onSelectPreviewStage = viewModel::setCountdownPreviewStage
                            )
                            HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                            WorldFlightMap(
                                route = state.route,
                                activeIndex = state.activeIndex,
                                sleighPosition = state.sleighPosition,
                                sleighBearingDegrees = state.sleighBearingDegrees,
                                flightUtcInstant = state.activeFlightUtcInstant,
                                focusTarget = state.mapFocusTarget,
                                focusNonce = state.mapFocusNonce,
                                onCheckpointSelected = { idx -> viewModel.jumpToCheckpoint(idx, focusMap = true) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                            HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                            TelemetryStrip(
                                state = state,
                                isWideLayout = true,
                                onToggleDistanceUnit = viewModel::toggleDistanceUnit,
                                onToggleWeatherUnit = viewModel::toggleWeatherUnit
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(DispatchColors.Hairline)
                        )

                        ItineraryRail(
                            state = state,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onRegionSelected = viewModel::setRegionFilter,
                            onToggleDynamicWeather = viewModel::toggleDynamicWeather,
                            onJumpToCheckpoint = { idx -> viewModel.jumpToCheckpoint(idx, focusMap = true) },
                            onJumpToKingston = viewModel::jumpToBookmarkedKingston,
                            onClearFilters = viewModel::clearFilters,
                            modifier = Modifier
                                .weight(0.35f)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    if (state.mode == TrackerMode.SIMULATE_LIVE) {
                        PlaybackControlBar(
                            isPlaying = state.isPlaying,
                            speed = state.playbackSpeed,
                            progress = state.progress,
                            activeIndex = state.activeIndex,
                            totalStops = state.totalCheckpoints,
                            isRealTimeLiveLocked = state.isRealTimeLiveLocked,
                            isWide = false,
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSpeedSelected = viewModel::setPlaybackSpeed,
                            onScrubProgress = viewModel::scrubProgress
                        )
                        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)
                    }

                    WorldFlightMap(
                        route = state.route,
                        activeIndex = state.activeIndex,
                        sleighPosition = state.sleighPosition,
                        sleighBearingDegrees = state.sleighBearingDegrees,
                        flightUtcInstant = state.activeFlightUtcInstant,
                        focusTarget = state.mapFocusTarget,
                        focusNonce = state.mapFocusNonce,
                        onCheckpointSelected = { idx -> viewModel.jumpToCheckpoint(idx, focusMap = true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(
                                if (state.mode == TrackerMode.COUNTDOWN) {
                                    (availableHeight * 0.28f).coerceIn(180.dp, 240.dp)
                                } else {
                                    (availableHeight * 0.34f).coerceIn(205.dp, 285.dp)
                                }
                            )
                    )
                    HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                    if (state.mode == TrackerMode.COUNTDOWN) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            CountdownAndPreFlightPanel(
                                countdown = state.countdown,
                                preFlightStatus = state.preFlightStatus,
                                previewStage = state.countdownPreviewStage,
                                isWide = false,
                                onSelectPreviewStage = viewModel::setCountdownPreviewStage,
                                onLaunchSimulation = { viewModel.setMode(TrackerMode.SIMULATE_LIVE) }
                            )
                            HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)
                            TelemetryStrip(
                                state = state,
                                isWideLayout = false,
                                onToggleDistanceUnit = viewModel::toggleDistanceUnit,
                                onToggleWeatherUnit = viewModel::toggleWeatherUnit
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DispatchColors.Canvas)
                        ) {
                            CompactSectionTab(
                                label = "Radar & Weather",
                                selected = compactTab == 0,
                                onClick = { compactTab = 0 },
                                testTag = "compact_tab_telemetry",
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(48.dp)
                                    .background(DispatchColors.Hairline)
                            )
                            CompactSectionTab(
                                label = "Itinerary (${state.totalCheckpoints})",
                                selected = compactTab == 1,
                                onClick = { compactTab = 1 },
                                testTag = "compact_tab_itinerary",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = DispatchColors.Hairline)

                        if (compactTab == 0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                TelemetryStrip(
                                    state = state,
                                    isWideLayout = false,
                                    onToggleDistanceUnit = viewModel::toggleDistanceUnit,
                                    onToggleWeatherUnit = viewModel::toggleWeatherUnit
                                )
                            }
                        } else {
                            ItineraryRail(
                                state = state,
                                onSearchQueryChange = viewModel::setSearchQuery,
                                onRegionSelected = viewModel::setRegionFilter,
                                onToggleDynamicWeather = viewModel::toggleDynamicWeather,
                                onJumpToCheckpoint = { idx -> viewModel.jumpToCheckpoint(idx, focusMap = true) },
                                onJumpToKingston = viewModel::jumpToBookmarkedKingston,
                                onClearFilters = viewModel::clearFilters,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DispatchHeaderBar(
    mode: TrackerMode,
    isWide: Boolean,
    onModeSelected: (TrackerMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DispatchColors.Canvas)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(DispatchColors.ForestAccent, RoundedCornerShape(99.dp))
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = if (isWide) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall,
                    color = DispatchColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = stringResource(R.string.dispatch_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = DispatchColors.SecondaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Row(
            modifier = Modifier
                .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(4.dp))
                .background(DispatchColors.SurfaceMuted, RoundedCornerShape(4.dp))
                .padding(2.dp)
        ) {
            ModeSegmentButton(
                label = stringResource(R.string.mode_countdown),
                selected = mode == TrackerMode.COUNTDOWN,
                onClick = { onModeSelected(TrackerMode.COUNTDOWN) },
                testTag = "mode_countdown_button"
            )
            ModeSegmentButton(
                label = if (isWide) stringResource(R.string.mode_simulate) else "Simulate",
                selected = mode == TrackerMode.SIMULATE_LIVE,
                onClick = { onModeSelected(TrackerMode.SIMULATE_LIVE) },
                testTag = "mode_simulate_button"
            )
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .background(
                if (selected) DispatchColors.ForestAccent else DispatchColors.SurfaceMuted,
                RoundedCornerShape(3.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) DispatchColors.OnForestAccent else DispatchColors.SecondaryInk,
            maxLines = 1
        )
    }
}

@Composable
private fun ModeControlStrip(
    state: DispatchUiState,
    isWide: Boolean,
    onTogglePlayPause: () -> Unit,
    onSpeedSelected: (PlaybackSpeed) -> Unit,
    onScrubProgress: (Double) -> Unit,
    onSwitchToSimulate: () -> Unit,
    onSelectPreviewStage: (CountdownPreviewStage) -> Unit
) {
    if (state.mode == TrackerMode.COUNTDOWN) {
        CountdownAndPreFlightPanel(
            countdown = state.countdown,
            preFlightStatus = state.preFlightStatus,
            previewStage = state.countdownPreviewStage,
            isWide = isWide,
            onSelectPreviewStage = onSelectPreviewStage,
            onLaunchSimulation = onSwitchToSimulate
        )
    } else {
        PlaybackControlBar(
            isPlaying = state.isPlaying,
            speed = state.playbackSpeed,
            progress = state.progress,
            activeIndex = state.activeIndex,
            totalStops = state.totalCheckpoints,
            isRealTimeLiveLocked = state.isRealTimeLiveLocked,
            isWide = isWide,
            onTogglePlayPause = onTogglePlayPause,
            onSpeedSelected = onSpeedSelected,
            onScrubProgress = onScrubProgress
        )
    }
}

@Composable
private fun CountdownAndPreFlightPanel(
    countdown: CountdownParts,
    preFlightStatus: PreFlightStatus,
    previewStage: CountdownPreviewStage,
    isWide: Boolean,
    onSelectPreviewStage: (CountdownPreviewStage) -> Unit,
    onLaunchSimulation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DispatchColors.Canvas)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("countdown_strip"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SANTA AT NORTH POLE — LAUNCH COUNTDOWN",
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = DispatchColors.ForestAccent
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${stringResource(R.string.countdown_heading)} · ${stringResource(R.string.countdown_launch_strip)}",
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    color = DispatchColors.SecondaryInk
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .background(DispatchColors.ForestAccent, RoundedCornerShape(4.dp))
                    .clickable(onClick = onLaunchSimulation)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
                    .testTag("launch_simulation_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Simulate",
                    style = MaterialTheme.typography.labelLarge,
                    color = DispatchColors.OnForestAccent
                )
            }
        }

        // Prominent 4-Unit Countdown Grid (DAYS · HOURS · MINS · SECS)
        if (countdown.hasDeparted) {
            Text(
                text = stringResource(R.string.countdown_active_note),
                style = MaterialTheme.typography.titleSmall,
                color = DispatchColors.ForestAccent
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("countdown_timer_value"),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CountdownUnitBox(
                    value = String.format(Locale.US, "%02d", countdown.days),
                    label = "DAYS",
                    modifier = Modifier.weight(1f)
                )
                CountdownUnitBox(
                    value = String.format(Locale.US, "%02d", countdown.hours),
                    label = "HOURS",
                    modifier = Modifier.weight(1f)
                )
                CountdownUnitBox(
                    value = String.format(Locale.US, "%02d", countdown.minutes),
                    label = "MINS",
                    modifier = Modifier.weight(1f)
                )
                CountdownUnitBox(
                    value = String.format(Locale.US, "%02d", countdown.seconds),
                    label = "SECS",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 1px Hairline-Bordered Pre-Flight Status Module directly beneath the countdown
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DispatchColors.SurfaceMuted.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(4.dp))
                .padding(12.dp)
                .testTag("preflight_status_module"),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(DispatchColors.ForestAccent, RoundedCornerShape(99.dp))
                    )
                    Text(
                        text = "${preFlightStatus.code} · ${preFlightStatus.phaseLabel}",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = DispatchColors.ForestAccent,
                        modifier = Modifier.testTag("preflight_stage_code")
                    )
                }
                Text(
                    text = stringResource(R.string.preflight_status_label).uppercase(),
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    letterSpacing = 0.5.sp,
                    color = DispatchColors.SecondaryInk
                )
            }

            Text(
                text = preFlightStatus.summary,
                style = MaterialTheme.typography.titleSmall,
                color = DispatchColors.Ink
            )
            Text(
                text = preFlightStatus.detail,
                style = MaterialTheme.typography.bodySmall,
                color = DispatchColors.SecondaryInk
            )

            HorizontalDivider(
                thickness = 1.dp,
                color = DispatchColors.Hairline,
                modifier = Modifier.padding(vertical = 3.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.preview_stage_label).uppercase(),
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp,
                    color = DispatchColors.SecondaryInk
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CountdownPreviewStage.entries.forEach { stage ->
                        val selected = stage == previewStage
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .background(
                                    if (selected) DispatchColors.ForestAccent else DispatchColors.Canvas,
                                    RoundedCornerShape(3.dp)
                                )
                                .border(
                                    1.dp,
                                    if (selected) DispatchColors.ForestAccent else DispatchColors.Hairline,
                                    RoundedCornerShape(3.dp)
                                )
                                .clickable { onSelectPreviewStage(stage) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("preview_stage_${stage.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stage.label,
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) DispatchColors.OnForestAccent else DispatchColors.SecondaryInk,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownUnitBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(DispatchColors.SurfaceMuted.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(4.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = DispatchColors.Ink
        )
        Text(
            text = label,
            fontFamily = JetBrainsMono,
            fontSize = 9.sp,
            letterSpacing = 0.7.sp,
            color = DispatchColors.SecondaryInk
        )
    }
}

@Composable
private fun PlaybackControlBar(
    isPlaying: Boolean,
    speed: PlaybackSpeed,
    progress: Double,
    activeIndex: Int,
    totalStops: Int,
    isRealTimeLiveLocked: Boolean,
    isWide: Boolean,
    onTogglePlayPause: () -> Unit,
    onSpeedSelected: (PlaybackSpeed) -> Unit,
    onScrubProgress: (Double) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(DispatchColors.Canvas)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .background(DispatchColors.ForestAccent, RoundedCornerShape(4.dp))
                    .clickable(onClick = onTogglePlayPause)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("play_pause_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = stringResource(if (isPlaying) R.string.action_pause else R.string.action_play),
                        tint = DispatchColors.OnForestAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(if (isPlaying) R.string.action_pause else R.string.action_play),
                        style = MaterialTheme.typography.labelLarge,
                        color = DispatchColors.OnForestAccent
                    )
                }
            }

            Row(
                modifier = Modifier
                    .border(1.dp, DispatchColors.Hairline, RoundedCornerShape(4.dp))
                    .background(DispatchColors.Canvas, RoundedCornerShape(4.dp))
            ) {
                PlaybackSpeed.entries.forEachIndexed { idx, sp ->
                    val isSelected = !isRealTimeLiveLocked && speed == sp
                    if (idx > 0) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(30.dp)
                                .background(DispatchColors.Hairline)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .background(
                                if (isSelected) DispatchColors.ForestAccentTint else DispatchColors.Canvas
                            )
                            .clickable { onSpeedSelected(sp) }
                            .padding(horizontal = 9.dp, vertical = 6.dp)
                            .testTag("speed_button_${sp.label}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sp.label,
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DispatchColors.ForestAccent else DispatchColors.SecondaryInk
                        )
                    }
                }
            }

            if (isWide) {
                Slider(
                    value = progress.toFloat(),
                    onValueChange = { onScrubProgress(it.toDouble()) },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = DispatchColors.ForestAccent,
                        activeTrackColor = DispatchColors.ForestAccent,
                        inactiveTrackColor = DispatchColors.RemainingRoute
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flight_progress_slider")
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Text(
                text = if (isRealTimeLiveLocked) "LIVE" else "${activeIndex + 1}/$totalStops",
                fontFamily = JetBrainsMono,
                fontSize = 11.sp,
                fontWeight = if (isRealTimeLiveLocked) FontWeight.Bold else FontWeight.Normal,
                color = if (isRealTimeLiveLocked) DispatchColors.ForestAccent else DispatchColors.SecondaryInk
            )
        }

        if (!isWide) {
            Slider(
                value = progress.toFloat(),
                onValueChange = { onScrubProgress(it.toDouble()) },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = DispatchColors.ForestAccent,
                    activeTrackColor = DispatchColors.ForestAccent,
                    inactiveTrackColor = DispatchColors.RemainingRoute
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .testTag("flight_progress_slider")
            )
        }
    }
}

@Composable
private fun CompactSectionTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) DispatchColors.ForestAccent else DispatchColors.SecondaryInk
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) DispatchColors.ForestAccent else DispatchColors.Canvas)
        )
    }
}
