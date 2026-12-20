package com.custom.pixelboard.data

enum class RegionId(
    val shortLabel: String,
    val fullTitle: String,
    val order: Int
) {
    PACIFIC("Pacific", "North Pole Departure & South Pacific", 1),
    OCEANIA("Oceania", "New Zealand & Australia", 2),
    EAST_ASIA("East Asia", "East Asia", 3),
    SE_ASIA("SE Asia", "Southeast Asia", 4),
    SOUTH_ASIA("South Asia", "South Asia", 5),
    MIDDLE_EAST("Middle East", "Central Asia & Middle East", 6),
    AFRICA("Africa", "Africa", 7),
    EUROPE("Europe", "Europe", 8),
    NORTH_AMERICA("North America", "North America, Central America & Caribbean", 9),
    SOUTH_AMERICA("South America", "South America & Polar Return", 10)
}

enum class TrackerMode {
    COUNTDOWN,
    SIMULATE_LIVE
}

enum class DistanceUnit(val label: String) {
    MILES("mi"),
    KILOMETERS("km")
}

enum class WeatherUnit(val label: String) {
    IMPERIAL("°F / mph"),
    METRIC("°C / km/h")
}

enum class CheckpointStatus {
    PASSED,
    ACTIVE,
    UPCOMING
}

enum class PlaybackSpeed(val multiplier: Double, val label: String) {
    X1(1.0, "1x"),
    X10(10.0, "10x"),
    X60(60.0, "60x")
}

enum class AdsbSignalSource(val badgeLabel: String, val detail: String) {
    ADSB_LOCK("ADS-B LOCK", "1090ES terrestrial receiver"),
    SATCOM_RELAY("SATCOM RELAY", "Oceanic satellite link"),
    MLAT_EST("MLAT EST.", "High-Arctic multilateration")
}

enum class CountdownPreviewStage(val label: String, val previewRemainingSec: Long?) {
    LIVE("Live", null),
    MINUS_24H("-24h", 24L * 3600L),
    MINUS_6H("-6h", 6L * 3600L),
    MINUS_1H("-1h", 3600L),
    MINUS_10M("-10m", 10L * 60L),
    MINUS_2M("-2m", 2L * 60L)
}

data class PreFlightStatus(
    val code: String,
    val phaseLabel: String,
    val summary: String,
    val detail: String
)

object PreFlightStatusResolver {
    fun resolve(remainingSeconds: Long): PreFlightStatus = when {
        remainingSeconds > 48L * 3600L -> PreFlightStatus(
            code = "PREP-1",
            phaseLabel = "LOGISTICS",
            summary = "Global manifest & regional waypoint lock",
            detail = "Validating 282 corridor checkpoints, regional gift allocation, and primary westward slot clearances."
        )
        remainingSeconds > 24L * 3600L -> PreFlightStatus(
            code = "PREP-2",
            phaseLabel = "AIRFRAME",
            summary = "Sleigh airframe & avionics inspection",
            detail = "Runner alignment verified; ADS-B transponder NOEL-01 (squawk 1225) and SATCOM relay testing nominal."
        )
        remainingSeconds > 12L * 3600L -> PreFlightStatus(
            code = "PREP-3",
            phaseLabel = "WEATHER",
            summary = "Trans-Pacific & Atlantic corridor briefing",
            detail = "Monitoring upper-level jet shear over East Asia, marine fog off UK coast, and Hudson Valley snow bands."
        )
        remainingSeconds > 6L * 3600L -> PreFlightStatus(
            code = "PREP-4",
            phaseLabel = "LOADING",
            summary = "Primary cargo stowage & trim check",
            detail = "Loading Pacific and Oceania dispatch containers first; center-of-gravity and payload balance within limits."
        )
        remainingSeconds > 2L * 3600L -> PreFlightStatus(
            code = "PREP-5",
            phaseLabel = "HARNESSING",
            summary = "Flight team coupling & cabin warm-up",
            detail = "Nine-reindeer harness check underway; inertial navigation synced to Dec 24 11:00:00 UTC master clock."
        )
        remainingSeconds > 30L * 60L -> PreFlightStatus(
            code = "LAUNCH-1",
            phaseLabel = "PRE-FLIGHT",
            summary = "IFR clearance & transponder active",
            detail = "North Pole Dispatch departure clearance received; squawk 1225 broadcasting on high-Arctic MLAT receivers."
        )
        remainingSeconds > 5L * 60L -> PreFlightStatus(
            code = "LAUNCH-2",
            phaseLabel = "TAXI",
            summary = "Positioning on Runway 01 North",
            detail = "Final anti-ice sweep complete; heading aligned toward International Date Line entry gate."
        )
        else -> PreFlightStatus(
            code = "LAUNCH-3",
            phaseLabel = "STANDBY",
            summary = "Holding short at departure threshold",
            detail = "All systems green; awaiting 11:00:00 UTC automatic release into westward night corridor."
        )
    }
}

data class Checkpoint(
    val id: String,
    val name: String,
    val country: String,
    val region: RegionId,
    val lat: Double,
    val lon: Double,
    val utcOffsetMinutes: Int,
    val isBookmarkedLocal: Boolean = false,
    val isMajorHub: Boolean = false
)

data class WeatherObservation(
    val latitude: Double,
    val longitude: Double,
    val temperatureFahrenheit: Double,
    val weatherCode: Int,
    val windSpeedMph: Double,
    val windDirectionDegrees: Double,
    val isDay: Boolean,
    val conditionLabel: String,
    val windCompass: String,
    val fetchedAtEpochMillis: Long
) {
    val temperatureCelsius: Double
        get() = (temperatureFahrenheit - 32.0) * 5.0 / 9.0

    val windSpeedKmh: Double
        get() = windSpeedMph * 1.60934
}

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data class Loading(val checkpointName: String) : WeatherUiState
    data class Ready(
        val checkpointName: String,
        val observation: WeatherObservation
    ) : WeatherUiState
    data class Unavailable(
        val checkpointName: String,
        val reason: String
    ) : WeatherUiState
}

data class WeatherAdvisory(
    val id: String,
    val checkpointId: String,
    val checkpointName: String,
    val region: RegionId,
    val headline: String,
    val detail: String,
    val altitudeFeet: Int,
    val speedKnots: Int,
    val rerouteNote: String
)

object WmoWeatherMapper {
    fun toDispatchLabel(code: Int): String = when (code) {
        0 -> "Clear sky"
        1 -> "Mainly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog"
        51, 53 -> "Light drizzle"
        55 -> "Dense drizzle"
        56, 57 -> "Freezing drizzle"
        61 -> "Light rain"
        63 -> "Rain"
        65 -> "Heavy rain"
        66, 67 -> "Freezing rain"
        71 -> "Light snowfall"
        73 -> "Snowfall"
        75 -> "Heavy snowfall"
        77 -> "Snow grains"
        80, 81 -> "Showers"
        82 -> "Heavy showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Severe thunderstorm"
        else -> "Variable cloud"
    }

    fun degreesToCompass(degrees: Double): String {
        val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        val idx = ((normalized + 22.5) / 45.0).toInt() % 8
        return dirs[idx]
    }
}
