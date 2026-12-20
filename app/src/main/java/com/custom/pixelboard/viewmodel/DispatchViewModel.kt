package com.custom.pixelboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.custom.pixelboard.data.AdsbSignalSource
import com.custom.pixelboard.data.Checkpoint
import com.custom.pixelboard.data.CountdownPreviewStage
import com.custom.pixelboard.data.DistanceUnit
import com.custom.pixelboard.data.GeoMath
import com.custom.pixelboard.data.LatLon
import com.custom.pixelboard.data.OpenMeteoRepository
import com.custom.pixelboard.data.PlaybackSpeed
import com.custom.pixelboard.data.PreFlightStatus
import com.custom.pixelboard.data.PreFlightStatusResolver
import com.custom.pixelboard.data.RegionId
import com.custom.pixelboard.data.RouteDatabase
import com.custom.pixelboard.data.TrackerMode
import com.custom.pixelboard.data.WeatherAdvisory
import com.custom.pixelboard.data.WeatherUiState
import com.custom.pixelboard.data.WeatherUnit
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

data class CountdownParts(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val totalRemainingSeconds: Long,
    val hasDeparted: Boolean
)

data class DispatchUiState(
    val mode: TrackerMode = if (Instant.now().isBefore(DEPARTURE_UTC.toInstant())) {
        TrackerMode.COUNTDOWN
    } else {
        TrackerMode.SIMULATE_LIVE
    },
    val isRealTimeLiveLocked: Boolean = !Instant.now().isBefore(DEPARTURE_UTC.toInstant()),
    val isPlaying: Boolean = true,
    val playbackSpeed: PlaybackSpeed = PlaybackSpeed.X1,
    /**
     * Elapsed seconds since master departure (2026-12-24T11:00:00Z), in 0.0..86400.0.
     * Starts at 0.0 (North Pole staging) while in Countdown Mode before launch.
     */
    val elapsedFlightSec: Double = if (Instant.now().isBefore(DEPARTURE_UTC.toInstant())) 0.0 else {
        Duration.between(DEPARTURE_UTC.toInstant(), Instant.now()).seconds.toDouble()
            .coerceIn(0.0, TOTAL_FLIGHT_DURATION_SEC)
    },
    val route: List<Checkpoint> = RouteDatabase.baseCheckpoints,
    val cumulativeDistancesKm: List<Double> = RouteDatabase.computeCumulativeDistancesKm(RouteDatabase.baseCheckpoints),
    val timetableOffsetsSec: List<Double> = RouteDatabase.computeTimetableOffsetsSec(RouteDatabase.baseCheckpoints),
    val dynamicWeatherEnabled: Boolean = false,
    val activeAdvisory: WeatherAdvisory? = null,
    val distanceUnit: DistanceUnit = DistanceUnit.MILES,
    val weatherUnit: WeatherUnit = WeatherUnit.IMPERIAL,
    val selectedRegionFilter: RegionId? = null,
    val searchQuery: String = "",
    val inspectedCheckpointId: String? = null,
    val weatherState: WeatherUiState = WeatherUiState.Idle,
    val currentUtcEpochMillis: Long = System.currentTimeMillis(),
    val countdownPreviewStage: CountdownPreviewStage = CountdownPreviewStage.LIVE,
    val liveCountdownRemainingSec: Long = 0L,
    val mapFocusNonce: Int = 0,
    val mapFocusTarget: LatLon? = null
) {
    val totalCheckpoints: Int get() = route.size

    val progress: Double
        get() = (elapsedFlightSec / TOTAL_FLIGHT_DURATION_SEC).coerceIn(0.0, 1.0)

    /**
     * Active flight UTC clock: locked to real UTC when live departure has started,
     * otherwise driven by master departure + simulated elapsed flight seconds.
     */
    val activeFlightUtcInstant: Instant
        get() = Instant.ofEpochSecond(
            DEPARTURE_UTC.toEpochSecond() + elapsedFlightSec.toLong().coerceIn(0L, TOTAL_FLIGHT_DURATION_SEC.toLong())
        )

    /**
     * Resolved leg position from the master pre-scheduled UTC timetable.
     */
    private val timetablePosition: Triple<Int, Int, Double>
        get() {
            val n = route.size
            if (n <= 1) return Triple(0, 0, 0.0)
            val t = elapsedFlightSec.coerceIn(0.0, TOTAL_FLIGHT_DURATION_SEC)
            var lo = 0
            var hi = n - 2
            while (lo < hi) {
                val mid = (lo + hi + 1) ushr 1
                if (timetableOffsetsSec[mid] <= t) lo = mid else hi = mid - 1
            }
            val startSec = timetableOffsetsSec[lo]
            val endSec = timetableOffsetsSec[lo + 1]
            val frac = if (endSec > startSec) ((t - startSec) / (endSec - startSec)).coerceIn(0.0, 1.0) else 0.0
            return Triple(lo, (lo + 1).coerceAtMost(n - 1), frac)
        }

    val activeIndex: Int get() = timetablePosition.first
    val nextIndex: Int get() = timetablePosition.second
    val segmentFraction: Double get() = timetablePosition.third

    val activeCheckpoint: Checkpoint get() = route[activeIndex]
    val nextCheckpoint: Checkpoint get() = route[nextIndex]

    val sleighPosition: LatLon
        get() {
            val a = activeCheckpoint
            val b = nextCheckpoint
            return GeoMath.slerp(LatLon(a.lat, a.lon), LatLon(b.lat, b.lon), segmentFraction)
        }

    val sleighBearingDegrees: Double
        get() {
            val a = activeCheckpoint
            val b = nextCheckpoint
            return if (a.id == b.id) 270.0
            else GeoMath.bearingDegrees(sleighPosition, LatLon(b.lat, b.lon))
        }

    val currentLegDistanceKm: Double
        get() = if (nextIndex > activeIndex) {
            (cumulativeDistancesKm[nextIndex] - cumulativeDistancesKm[activeIndex]).coerceAtLeast(0.0)
        } else 0.0

    val distanceTraveledKm: Double
        get() {
            val base = cumulativeDistancesKm[activeIndex]
            return base + currentLegDistanceKm * segmentFraction
        }

    val distanceToNextKm: Double
        get() = (currentLegDistanceKm * (1.0 - segmentFraction)).coerceAtLeast(0.0)

    val checkpointsVisited: Int
        get() = (activeIndex + 1).coerceAtMost(route.size)

    val countriesVisited: Int
        get() = route.take(checkpointsVisited).map { it.country }.distinct().size

    /**
     * Time-driven Gifts Delivered counter tied directly to elapsed UTC flight time
     * and checkpoint corridor progression (realistic smooth S-curve + city density weighting).
     */
    val giftsDelivered: Long
        get() {
            val p = progress
            val stopFrac = activeIndex.toDouble() / (route.size - 1).coerceAtLeast(1).toDouble()
            // Blend elapsed time progression with regional density curve (Asia/Europe/Americas peaks)
            val blended = (p * 0.72 + stopFrac * 0.28).coerceIn(0.0, 1.0)
            val densityCurve = blended - 0.035 * sin(2.0 * PI * blended)
            return (densityCurve.coerceIn(0.0, 1.0) * 7_845_000_000.0).toLong()
        }

    /**
     * Dynamic civil aviation signal source badge:
     * - MLAT EST. in high Arctic / polar latitudes
     * - SATCOM RELAY over long oceanic legs away from terminals
     * - ADS-B LOCK near land and metropolitan corridors
     */
    val signalSource: AdsbSignalSource
        get() {
            val pos = sleighPosition
            if (abs(pos.lat) >= 66.5) return AdsbSignalSource.MLAT_EST
            val isMidOcean = currentLegDistanceKm >= 1100.0 && segmentFraction in 0.16..0.84
            val isPacificAtollTransit = activeCheckpoint.region == RegionId.PACIFIC && currentLegDistanceKm >= 650.0 && segmentFraction in 0.2..0.8
            return if (isMidOcean || isPacificAtollTransit) AdsbSignalSource.SATCOM_RELAY
            else AdsbSignalSource.ADSB_LOCK
        }

    /**
     * Barometric altitude in Flight Levels:
     * - FL380 / FL400 over ocean or long transits
     * - Stepping down to FL180–FL260 near cities/checkpoints
     * - Overridden by Dynamic Weather advisories when active
     */
    val barometricFlightLevel: Int
        get() {
            activeAdvisory?.let { return it.altitudeFeet / 100 }
            val nearTerminal = segmentFraction < 0.12 || segmentFraction > 0.88
            return when {
                nearTerminal && activeCheckpoint.isMajorHub -> 180
                nearTerminal -> 240
                signalSource == AdsbSignalSource.SATCOM_RELAY -> 400
                currentLegDistanceKm >= 900.0 -> 380
                else -> 340
            }
        }

    /**
     * Wind component in knots (+ tailwind / - headwind) computed from live Open-Meteo
     * wind speed & direction against sleigh True Heading.
     */
    val windDeltaKnots: Int
        get() {
            val ready = weatherState as? WeatherUiState.Ready ?: return 0
            return GeoMath.windComponentKnots(
                windSpeedMph = ready.observation.windSpeedMph,
                windFromDegrees = ready.observation.windDirectionDegrees,
                sleighHeadingDegrees = sleighBearingDegrees
            )
        }

    val baseTrueAirspeedKnots: Int
        get() = activeAdvisory?.speedKnots ?: if (barometricFlightLevel >= 380) 1_960 else 1_840

    val windAdjustedGroundSpeedKnots: Int
        get() = (baseTrueAirspeedKnots + windDeltaKnots).coerceAtLeast(1_200)

    val effectiveCountdownRemainingSec: Long
        get() = countdownPreviewStage.previewRemainingSec ?: liveCountdownRemainingSec

    val countdown: CountdownParts
        get() {
            val sec = effectiveCountdownRemainingSec
            return if (sec <= 0L) {
                CountdownParts(0, 0, 0, 0, 0L, hasDeparted = true)
            } else {
                CountdownParts(
                    days = sec / 86_400L,
                    hours = (sec % 86_400L) / 3_600L,
                    minutes = (sec % 3_600L) / 60L,
                    seconds = sec % 60L,
                    totalRemainingSeconds = sec,
                    hasDeparted = false
                )
            }
        }

    val preFlightStatus: PreFlightStatus
        get() = PreFlightStatusResolver.resolve(effectiveCountdownRemainingSec)

    fun estimatedArrivalUtcFor(index: Int): Instant {
        val offset = timetableOffsetsSec.getOrElse(index) { 0.0 }.toLong()
        return Instant.ofEpochSecond(DEPARTURE_UTC.toEpochSecond() + offset)
    }

    val bookmarkedKingstonIndex: Int
        get() = route.indexOfFirst { it.isBookmarkedLocal }.coerceAtLeast(0)

    val bookmarkedKingston: Checkpoint
        get() = route[bookmarkedKingstonIndex]

    val filteredCheckpoints: List<Pair<Int, Checkpoint>>
        get() {
            val q = searchQuery.trim().lowercase()
            return route.mapIndexedNotNull { idx, cp ->
                val matchesRegion = selectedRegionFilter == null || cp.region == selectedRegionFilter
                val matchesQuery = q.isEmpty() ||
                    cp.name.lowercase().contains(q) ||
                    cp.country.lowercase().contains(q) ||
                    cp.region.shortLabel.lowercase().contains(q) ||
                    cp.region.fullTitle.lowercase().contains(q)
                if (matchesRegion && matchesQuery) idx to cp else null
            }
        }

    companion object {
        // Master NORAD-style schedule locked to Dec 24, 2026 at 11:00:00 UTC (06:00 EST / 04:00 MST)
        val DEPARTURE_UTC: ZonedDateTime = ZonedDateTime.of(2026, 12, 24, 11, 0, 0, 0, ZoneOffset.UTC)
        const val TOTAL_FLIGHT_DURATION_SEC = 86_400.0
    }
}

class DispatchViewModel(
    private val weatherRepository: OpenMeteoRepository = OpenMeteoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DispatchUiState())
    val uiState: StateFlow<DispatchUiState> = _uiState.asStateFlow()

    private var weatherDebounceJob: Job? = null
    private var lastRequestedWeatherKey: String? = null

    init {
        refreshClockAndAutoTransition()
        startSimulationLoop()
        startClockLoop()
        scheduleWeatherFetch(_uiState.value.activeCheckpoint, immediate = true)
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            var lastTickNs = System.nanoTime()
            while (true) {
                delay(33L)
                val nowNs = System.nanoTime()
                val dtSec = ((nowNs - lastTickNs) / 1_000_000_000.0).coerceIn(0.0, 0.25)
                lastTickNs = nowNs

                val s = _uiState.value
                if (s.mode == TrackerMode.SIMULATE_LIVE && s.isPlaying) {
                    val prevActiveId = s.activeCheckpoint.id
                    val nextElapsed = if (s.isRealTimeLiveLocked) {
                        val liveDiff = (System.currentTimeMillis() / 1000.0) - DispatchUiState.DEPARTURE_UTC.toEpochSecond()
                        liveDiff.coerceIn(0.0, DispatchUiState.TOTAL_FLIGHT_DURATION_SEC)
                    } else {
                        // Smooth simulated UTC progression: 1x = 36 sim-sec/sec (~40m full globe), 10x, 60x
                        val baseSimSecPerRealSec = 36.0
                        val weatherDamping = if (s.dynamicWeatherEnabled && s.activeAdvisory != null) 0.92 else 1.0
                        val candidate = s.elapsedFlightSec + dtSec * baseSimSecPerRealSec * s.playbackSpeed.multiplier * weatherDamping
                        if (candidate >= DispatchUiState.TOTAL_FLIGHT_DURATION_SEC) 0.0 else candidate
                    }

                    _uiState.update { state ->
                        val updated = state.copy(elapsedFlightSec = nextElapsed)
                        updated.copy(activeAdvisory = computeActiveAdvisory(updated))
                    }

                    val newState = _uiState.value
                    val newActive = newState.activeCheckpoint
                    if (newActive.id != prevActiveId && newState.inspectedCheckpointId == null) {
                        scheduleWeatherFetch(newActive, immediate = false)
                    }
                }
            }
        }
    }

    private fun startClockLoop() {
        viewModelScope.launch {
            while (true) {
                refreshClockAndAutoTransition()
                delay(1000L)
            }
        }
    }

    private fun refreshClockAndAutoTransition() {
        val now = Instant.now()
        val departureInstant = DispatchUiState.DEPARTURE_UTC.toInstant()
        val diffSec = Duration.between(now, departureInstant).seconds

        _uiState.update { state ->
            val hasDepartedRealTime = diffSec <= 0L
            // Automatically transition from Countdown Mode into real-time UTC-locked Live Tracking
            // when the real UTC clock hits 2026-12-24T11:00:00Z!
            val shouldAutoLaunch = hasDepartedRealTime &&
                state.mode == TrackerMode.COUNTDOWN &&
                state.countdownPreviewStage == CountdownPreviewStage.LIVE

            val nextMode = if (shouldAutoLaunch) TrackerMode.SIMULATE_LIVE else state.mode
            val nextLiveLock = if (shouldAutoLaunch) true else state.isRealTimeLiveLocked
            val nextElapsed = if (nextLiveLock) {
                Duration.between(departureInstant, now).seconds.toDouble()
                    .coerceIn(0.0, DispatchUiState.TOTAL_FLIGHT_DURATION_SEC)
            } else {
                state.elapsedFlightSec
            }

            state.copy(
                mode = nextMode,
                isRealTimeLiveLocked = nextLiveLock,
                isPlaying = if (shouldAutoLaunch) true else state.isPlaying,
                elapsedFlightSec = nextElapsed,
                currentUtcEpochMillis = now.toEpochMilli(),
                liveCountdownRemainingSec = diffSec.coerceAtLeast(0L)
            )
        }
    }

    fun setMode(mode: TrackerMode) {
        _uiState.update { state ->
            val nextElapsed = when {
                mode == TrackerMode.COUNTDOWN -> 0.0
                state.elapsedFlightSec < 60.0 -> 6_840.0
                else -> state.elapsedFlightSec
            }
            val updated = state.copy(
                mode = mode,
                isRealTimeLiveLocked = false,
                isPlaying = true,
                elapsedFlightSec = nextElapsed
            )
            updated.copy(activeAdvisory = computeActiveAdvisory(updated))
        }
        scheduleWeatherFetch(_uiState.value.activeCheckpoint, immediate = true)
    }

    fun setCountdownPreviewStage(stage: CountdownPreviewStage) {
        _uiState.update { it.copy(countdownPreviewStage = stage) }
    }

    fun togglePlayPause() {
        _uiState.update {
            it.copy(
                mode = TrackerMode.SIMULATE_LIVE,
                isRealTimeLiveLocked = false,
                isPlaying = !it.isPlaying
            )
        }
    }

    fun setPlaybackSpeed(speed: PlaybackSpeed) {
        _uiState.update {
            it.copy(
                mode = TrackerMode.SIMULATE_LIVE,
                isRealTimeLiveLocked = false,
                playbackSpeed = speed
            )
        }
    }

    fun scrubProgress(newProgress: Double) {
        val clampedSec = newProgress.coerceIn(0.0, 1.0) * DispatchUiState.TOTAL_FLIGHT_DURATION_SEC
        _uiState.update { state ->
            val updated = state.copy(
                mode = TrackerMode.SIMULATE_LIVE,
                isRealTimeLiveLocked = false,
                elapsedFlightSec = clampedSec,
                inspectedCheckpointId = null
            )
            updated.copy(activeAdvisory = computeActiveAdvisory(updated))
        }
        scheduleWeatherFetch(_uiState.value.activeCheckpoint, immediate = false)
    }

    fun jumpToCheckpoint(index: Int, focusMap: Boolean = true) {
        val state = _uiState.value
        val clampedIdx = index.coerceIn(0, (state.route.size - 1).coerceAtLeast(0))
        val targetSec = state.timetableOffsetsSec.getOrElse(clampedIdx) { 0.0 }
        val targetCp = state.route[clampedIdx]

        _uiState.update { current ->
            val updated = current.copy(
                mode = TrackerMode.SIMULATE_LIVE,
                isRealTimeLiveLocked = false,
                elapsedFlightSec = targetSec,
                inspectedCheckpointId = targetCp.id,
                mapFocusTarget = if (focusMap) LatLon(targetCp.lat, targetCp.lon) else current.mapFocusTarget,
                mapFocusNonce = if (focusMap) current.mapFocusNonce + 1 else current.mapFocusNonce
            )
            updated.copy(activeAdvisory = computeActiveAdvisory(updated))
        }
        scheduleWeatherFetch(targetCp, immediate = true)
    }

    fun jumpToBookmarkedKingston() {
        jumpToCheckpoint(_uiState.value.bookmarkedKingstonIndex, focusMap = true)
    }

    fun toggleDynamicWeather(enabled: Boolean) {
        _uiState.update { current ->
            val newRoute = RouteDatabase.buildActiveRoute(enabled)
            val newCum = RouteDatabase.computeCumulativeDistancesKm(newRoute)
            val newTimetable = RouteDatabase.computeTimetableOffsetsSec(newRoute)
            val updated = current.copy(
                dynamicWeatherEnabled = enabled,
                route = newRoute,
                cumulativeDistancesKm = newCum,
                timetableOffsetsSec = newTimetable
            )
            updated.copy(activeAdvisory = computeActiveAdvisory(updated))
        }
        scheduleWeatherFetch(_uiState.value.activeCheckpoint, immediate = true)
    }

    fun toggleDistanceUnit() {
        _uiState.update {
            it.copy(
                distanceUnit = if (it.distanceUnit == DistanceUnit.MILES) {
                    DistanceUnit.KILOMETERS
                } else {
                    DistanceUnit.MILES
                }
            )
        }
    }

    fun toggleWeatherUnit() {
        _uiState.update {
            it.copy(
                weatherUnit = if (it.weatherUnit == WeatherUnit.IMPERIAL) {
                    WeatherUnit.METRIC
                } else {
                    WeatherUnit.IMPERIAL
                }
            )
        }
    }

    fun setRegionFilter(region: RegionId?) {
        _uiState.update { it.copy(selectedRegionFilter = region) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        _uiState.update { it.copy(selectedRegionFilter = null, searchQuery = "") }
    }

    private fun computeActiveAdvisory(state: DispatchUiState): WeatherAdvisory? {
        if (!state.dynamicWeatherEnabled) return null
        val activeRegion = state.activeCheckpoint.region
        return RouteDatabase.dynamicWeatherAdvisories.firstOrNull { it.region == activeRegion }
            ?: RouteDatabase.dynamicWeatherAdvisories.first()
    }

    private fun scheduleWeatherFetch(checkpoint: Checkpoint, immediate: Boolean) {
        val key = weatherRepository.cacheKey(checkpoint.lat, checkpoint.lon)
        val cached = weatherRepository.getCached(checkpoint.lat, checkpoint.lon)
        if (cached != null) {
            weatherDebounceJob?.cancel()
            lastRequestedWeatherKey = key
            _uiState.update {
                it.copy(weatherState = WeatherUiState.Ready(checkpoint.name, cached))
            }
            return
        }

        if (key == lastRequestedWeatherKey && weatherDebounceJob?.isActive == true) {
            return
        }

        weatherDebounceJob?.cancel()
        lastRequestedWeatherKey = key
        weatherDebounceJob = viewModelScope.launch {
            if (!immediate) {
                delay(400L)
            }
            _uiState.update {
                it.copy(weatherState = WeatherUiState.Loading(checkpoint.name))
            }
            val result = weatherRepository.fetchCurrentWeather(checkpoint.lat, checkpoint.lon)
            result.fold(
                onSuccess = { obs ->
                    _uiState.update {
                        it.copy(weatherState = WeatherUiState.Ready(checkpoint.name, obs))
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            weatherState = WeatherUiState.Unavailable(
                                checkpointName = checkpoint.name,
                                reason = err.message ?: "Observation unavailable"
                            )
                        )
                    }
                }
            )
        }
    }
}
