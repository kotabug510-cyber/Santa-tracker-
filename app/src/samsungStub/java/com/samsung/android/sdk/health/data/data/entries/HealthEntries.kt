package com.samsung.android.sdk.health.data.data.entries

import com.samsung.android.sdk.health.data.request.DataType
import java.time.Duration
import java.time.Instant

class SleepSession(
    val startTime: Instant = Instant.EPOCH,
    val endTime: Instant = Instant.EPOCH,
    val duration: Duration = Duration.ZERO,
    val stages: List<SleepStage>? = null
) {
    class SleepStage(
        val startTime: Instant = Instant.EPOCH,
        val endTime: Instant = Instant.EPOCH,
        val stage: DataType.SleepType.StageType = DataType.SleepType.StageType.UNDEFINED
    )
}

class ExerciseLocation(
    val timestamp: Instant = Instant.EPOCH,
    val latitude: Float = 0f,
    val longitude: Float = 0f,
    val altitude: Float? = null,
    val accuracy: Float? = null
)

class ExerciseLog(
    val timestamp: Instant = Instant.EPOCH,
    val heartRate: Float? = null,
    val speed: Float? = null,
    val cadence: Float? = null
)

class ExerciseSession(
    val startTime: Instant = Instant.EPOCH,
    val endTime: Instant = Instant.EPOCH,
    val duration: Duration = Duration.ZERO,
    val exerciseType: DataType.ExerciseType.PredefinedExerciseType = DataType.ExerciseType.PredefinedExerciseType.CUSTOM,
    val calories: Float = 0f,
    val distance: Float? = null,
    val meanSpeed: Float? = null,
    val maxSpeed: Float? = null,
    val altitudeGain: Float? = null,
    val vo2Max: Float? = null,
    val route: List<ExerciseLocation>? = null,
    val log: List<ExerciseLog>? = null
)

class HeartRate(
    val startTime: Instant = Instant.EPOCH,
    val endTime: Instant = Instant.EPOCH,
    val heartRate: Float = 0f,
    val min: Float = 0f,
    val max: Float = 0f
)

class SkinTemperature(
    val startTime: Instant = Instant.EPOCH,
    val endTime: Instant = Instant.EPOCH,
    val temperature: Float = 0f
)

class BloodGlucose(
    val timestamp: Instant = Instant.EPOCH,
    val glucose: Float = 0f
)
