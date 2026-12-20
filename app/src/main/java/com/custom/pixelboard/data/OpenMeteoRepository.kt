package com.custom.pixelboard.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Keyless Open-Meteo Forecast API client with in-memory rounded-coordinate caching.
 * Caches by ("%.1f,%.1f") so rapid scrubbing or 10x/60x fast-forwarding never spams the API.
 */
class OpenMeteoRepository {

    private val cache = ConcurrentHashMap<String, WeatherObservation>()

    fun cacheKey(lat: Double, lon: Double): String =
        String.format(Locale.US, "%.1f,%.1f", lat, lon)

    fun getCached(lat: Double, lon: Double): WeatherObservation? =
        cache[cacheKey(lat, lon)]

    suspend fun fetchCurrentWeather(lat: Double, lon: Double): Result<WeatherObservation> {
        val key = cacheKey(lat, lon)
        cache[key]?.let { return Result.success(it) }

        return withContext(Dispatchers.IO) {
            runCatching {
                val urlString = String.format(
                    Locale.US,
                    "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,is_day&temperature_unit=fahrenheit&wind_speed_unit=mph&timezone=auto",
                    lat,
                    lon
                )
                val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "NorthPoleDispatch/1.0")
                }

                try {
                    val responseCode = connection.responseCode
                    if (responseCode !in 200..299) {
                        error("HTTP $responseCode from Open-Meteo")
                    }
                    val body = BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                        reader.readText()
                    }
                    val root = JSONObject(body)
                    val current = root.getJSONObject("current")
                    val tempF = current.getDouble("temperature_2m")
                    val wmoCode = current.getInt("weather_code")
                    val windMph = current.getDouble("wind_speed_10m")
                    val windDir = current.optDouble("wind_direction_10m", 0.0)
                    val isDay = current.optInt("is_day", 1) == 1

                    val observation = WeatherObservation(
                        latitude = lat,
                        longitude = lon,
                        temperatureFahrenheit = tempF,
                        weatherCode = wmoCode,
                        windSpeedMph = windMph,
                        windDirectionDegrees = windDir,
                        isDay = isDay,
                        conditionLabel = WmoWeatherMapper.toDispatchLabel(wmoCode),
                        windCompass = WmoWeatherMapper.degreesToCompass(windDir),
                        fetchedAtEpochMillis = System.currentTimeMillis()
                    )
                    cache[key] = observation
                    observation
                } finally {
                    connection.disconnect()
                }
            }
        }
    }
}
