package com.custom.pixelboard.data

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

data class LatLon(val lat: Double, val lon: Double)

object GeoMath {
    private const val EARTH_RADIUS_KM = 6371.0088
    private const val KM_TO_MILES = 0.62137119
    private const val MPH_TO_KNOTS = 0.86897624

    fun haversineKm(a: LatLon, b: LatLon): Double {
        val lat1 = Math.toRadians(a.lat)
        val lat2 = Math.toRadians(b.lat)
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val sinDLat = sin(dLat / 2.0)
        val sinDLon = sin(dLon / 2.0)
        val h = sinDLat * sinDLat + cos(lat1) * cos(lat2) * sinDLon * sinDLon
        val c = 2.0 * atan2(sqrt(h.coerceIn(0.0, 1.0)), sqrt((1.0 - h).coerceIn(0.0, 1.0)))
        return EARTH_RADIUS_KM * c
    }

    fun kmToMiles(km: Double): Double = km * KM_TO_MILES

    /**
     * Smooth spherical linear interpolation along the shortest great-circle arc.
     * Handles International Date Line crossings seamlessly via 3D unit-sphere interpolation.
     */
    fun slerp(a: LatLon, b: LatLon, tRaw: Double): LatLon {
        val t = tRaw.coerceIn(0.0, 1.0)
        if (t <= 0.0) return a
        if (t >= 1.0) return b

        val lat1 = Math.toRadians(a.lat)
        val lon1 = Math.toRadians(a.lon)
        val lat2 = Math.toRadians(b.lat)
        val lon2 = Math.toRadians(b.lon)

        val x1 = cos(lat1) * cos(lon1)
        val y1 = cos(lat1) * sin(lon1)
        val z1 = sin(lat1)

        val x2 = cos(lat2) * cos(lon2)
        val y2 = cos(lat2) * sin(lon2)
        val z2 = sin(lat2)

        val dot = (x1 * x2 + y1 * y2 + z1 * z2).coerceIn(-1.0, 1.0)
        val omega = kotlin.math.acos(dot)
        if (omega < 1e-6) return a

        val sinOmega = sin(omega)
        val w1 = sin((1.0 - t) * omega) / sinOmega
        val w2 = sin(t * omega) / sinOmega

        val x = w1 * x1 + w2 * x2
        val y = w1 * y1 + w2 * y2
        val z = w1 * z1 + w2 * z2

        val lat = Math.toDegrees(atan2(z, sqrt(x * x + y * y)))
        val lon = Math.toDegrees(atan2(y, x))
        return LatLon(lat.coerceIn(-89.9, 89.9), normalizeLon(lon))
    }

    /**
     * Initial forward azimuth (True Heading in degrees: 000..359).
     */
    fun bearingDegrees(from: LatLon, to: LatLon): Double {
        val lat1 = Math.toRadians(from.lat)
        val lat2 = Math.toRadians(to.lat)
        val dLon = Math.toRadians(to.lon - from.lon)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    /**
     * Computes signed tailwind (+) or headwind (-) component in knots from Open-Meteo
     * meteorological wind (direction wind blows FROM) against sleigh True Heading.
     */
    fun windComponentKnots(
        windSpeedMph: Double,
        windFromDegrees: Double,
        sleighHeadingDegrees: Double
    ): Int {
        val windKnots = windSpeedMph * MPH_TO_KNOTS
        val windTowardDegrees = (windFromDegrees + 180.0) % 360.0
        val angleDeltaRad = Math.toRadians(windTowardDegrees - sleighHeadingDegrees)
        return (windKnots * cos(angleDeltaRad)).roundToInt()
    }

    fun normalizeLon(lon: Double): Double {
        var v = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        if (v == -180.0 && lon > 0) v = 180.0
        return v
    }

    /**
     * Splits a great-circle arc between [a] and [b] into sub-polylines so that
     * International Date Line crossings never draw full-width horizontal lines.
     */
    fun buildGreatCircleSegments(a: LatLon, b: LatLon, steps: Int = 8): List<List<LatLon>> {
        val points = ArrayList<LatLon>(steps + 1)
        for (i in 0..steps) {
            points.add(slerp(a, b, i.toDouble() / steps.toDouble()))
        }
        val segments = mutableListOf<MutableList<LatLon>>()
        var current = mutableListOf(points.first())
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val next = points[i]
            if (abs(next.lon - prev.lon) > 180.0) {
                segments.add(current)
                current = mutableListOf(next)
            } else {
                current.add(next)
            }
        }
        if (current.isNotEmpty()) segments.add(current)
        return segments
    }

    fun formatCoordinates(lat: Double, lon: Double): String {
        val ns = if (lat >= 0) "N" else "S"
        val ew = if (lon >= 0) "E" else "W"
        return String.format(
            Locale.US,
            "%.4f° %s, %.4f° %s",
            abs(lat),
            ns,
            abs(lon),
            ew
        )
    }

    fun formatHeading(bearingDegrees: Double): String {
        val rounded = (bearingDegrees.roundToInt() % 360 + 360) % 360
        return String.format(Locale.US, "%03d°", rounded)
    }

    fun formatUtcOffset(offsetMinutes: Int): String {
        val sign = if (offsetMinutes >= 0) "+" else "-"
        val total = abs(offsetMinutes)
        val hours = total / 60
        val mins = total % 60
        return if (mins == 0) {
            String.format(Locale.US, "UTC%s%d", sign, hours)
        } else {
            String.format(Locale.US, "UTC%s%d:%02d", sign, hours, mins)
        }
    }

    private val localTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US)
    private val utcClockFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss 'UTC'", Locale.US)
    private val etaFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM dd, HH:mm", Locale.US)

    fun formatLocalClock(utcInstant: Instant, offsetMinutes: Int): String {
        val zone = ZoneOffset.ofTotalSeconds(offsetMinutes * 60)
        return utcInstant.atOffset(zone).format(localTimeFormatter)
    }

    fun formatUtcClock(utcInstant: Instant): String =
        utcInstant.atOffset(ZoneOffset.UTC).format(utcClockFormatter)

    fun formatLocalEta(utcInstant: Instant, offsetMinutes: Int): String {
        val zone = ZoneOffset.ofTotalSeconds(offsetMinutes * 60)
        return utcInstant.atOffset(zone).format(etaFormatter)
    }

    fun formatLocalDateTime(utcInstant: Instant, offsetMinutes: Int): String {
        val zone = ZoneOffset.ofTotalSeconds(offsetMinutes * 60)
        return utcInstant.atOffset(zone).format(dateTimeFormatter)
    }

    /**
     * Subsolar point for December solstice solar declination (~ -23.43 deg).
     */
    fun subsolarLatLon(utcInstant: Instant): LatLon {
        val epochSec = utcInstant.epochSecond
        val secondsInDay = ((epochSec % 86400L) + 86400L) % 86400L
        val utcHours = secondsInDay / 3600.0
        val declination = -23.43
        val subsolarLon = normalizeLon((12.0 - utcHours) * 15.0)
        return LatLon(declination, subsolarLon)
    }

    /**
     * Exact December solar night-line terminator latitude curve using principal atan().
     * In northern winter (declination = -23.43 deg), latitudes NORTH of this curve are in darkness,
     * visually illustrating Santa's westward trajectory riding inside the local nighttime window.
     */
    fun terminatorCurve(utcInstant: Instant, samples: Int = 96): List<LatLon> {
        val sun = subsolarLatLon(utcInstant)
        val decRad = Math.toRadians(sun.lat)
        val tanDec = tan(decRad)
        val points = ArrayList<LatLon>(samples + 1)
        for (i in 0..samples) {
            val lon = -180.0 + (360.0 * i / samples)
            val hourAngle = Math.toRadians(lon - sun.lon)
            val lat = Math.toDegrees(atan(-cos(hourAngle) / tanDec))
            points.add(LatLon(lat.coerceIn(-85.0, 85.0), lon))
        }
        return points
    }
}
