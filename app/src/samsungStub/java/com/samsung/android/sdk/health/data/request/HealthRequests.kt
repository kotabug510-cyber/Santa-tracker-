package com.samsung.android.sdk.health.data.request

import com.samsung.android.sdk.health.data.data.AggregateOperation
import com.samsung.android.sdk.health.data.data.DataPoint
import com.samsung.android.sdk.health.data.data.Field
import com.samsung.android.sdk.health.data.data.HealthDataPoint
import com.samsung.android.sdk.health.data.data.UserDataPoint
import com.samsung.android.sdk.health.data.data.entries.BloodGlucose
import com.samsung.android.sdk.health.data.data.entries.ExerciseSession
import com.samsung.android.sdk.health.data.data.entries.HeartRate
import com.samsung.android.sdk.health.data.data.entries.SkinTemperature
import com.samsung.android.sdk.health.data.data.entries.SleepSession
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

enum class Ordering {
    ASC,
    DESC
}

enum class LocalTimeGroupUnit {
    MINUTELY,
    HOURLY,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

class LocalTimeGroup private constructor(
    val unit: LocalTimeGroupUnit,
    val multiplier: Int
) {
    companion object {
        @JvmStatic
        fun of(unit: LocalTimeGroupUnit, multiplier: Int): LocalTimeGroup =
            LocalTimeGroup(unit, multiplier)
    }
}

class LocalTimeFilter private constructor(
    val startTime: LocalDateTime,
    val endTime: LocalDateTime
) {
    companion object {
        @JvmStatic
        fun of(startTime: LocalDateTime, endTime: LocalDateTime): LocalTimeFilter =
            LocalTimeFilter(startTime, endTime)
    }
}

class LocalDateFilter private constructor(
    val startDate: LocalDate,
    val endDate: LocalDate
) {
    companion object {
        @JvmStatic
        fun of(startDate: LocalDate, endDate: LocalDate): LocalDateFilter =
            LocalDateFilter(startDate, endDate)
    }
}

class ReadDataRequest<T : DataPoint>(val dataTypeName: String) {
    open class DualTimeBuilder<T : DataPoint>(private val name: String) {
        fun setLocalTimeFilter(filter: LocalTimeFilter): DualTimeBuilder<T> = this
        fun setOrdering(ordering: Ordering): DualTimeBuilder<T> = this
        fun setPageSize(pageSize: Int): DualTimeBuilder<T> = this
        fun setPageToken(pageToken: String?): DualTimeBuilder<T> = this
        fun build(): ReadDataRequest<T> = ReadDataRequest(name)
    }

    open class LocalDateBuilder<T : DataPoint>(private val name: String) {
        fun setLocalDateFilter(filter: LocalDateFilter): LocalDateBuilder<T> = this
        fun setOrdering(ordering: Ordering): LocalDateBuilder<T> = this
        fun setPageSize(pageSize: Int): LocalDateBuilder<T> = this
        fun setPageToken(pageToken: String?): LocalDateBuilder<T> = this
        fun build(): ReadDataRequest<T> = ReadDataRequest(name)
    }

    open class BasicBuilder<T : DataPoint>(private val name: String) {
        fun build(): ReadDataRequest<T> = ReadDataRequest(name)
    }
}

class AggregateRequest<T : Any>(val operationName: String) {
    open class LocalTimeBuilder<T : Any>(private val name: String) {
        fun setLocalTimeFilter(filter: LocalTimeFilter): LocalTimeBuilder<T> = this
        fun setLocalTimeFilterWithGroup(
            filter: LocalTimeFilter,
            group: LocalTimeGroup
        ): LocalTimeBuilder<T> = this
        fun setOrdering(ordering: Ordering): LocalTimeBuilder<T> = this
        fun build(): AggregateRequest<T> = AggregateRequest(name)
    }
}

abstract class DataType(val name: String) {

    class StepsType : DataType("steps") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val TOTAL = AggregateOperation<Long, AggregateRequest.LocalTimeBuilder<Long>>("steps_total")
        }
    }

    class ActivitySummaryType : DataType("activity_summary") {
        companion object {
            @JvmField
            val TOTAL_DISTANCE = AggregateOperation<Float, AggregateRequest.LocalTimeBuilder<Float>>("total_distance")
            @JvmField
            val TOTAL_ACTIVE_CALORIES_BURNED = AggregateOperation<Float, AggregateRequest.LocalTimeBuilder<Float>>("total_active_calories_burned")
            @JvmField
            val TOTAL_CALORIES_BURNED = AggregateOperation<Float, AggregateRequest.LocalTimeBuilder<Float>>("total_calories_burned")
            @JvmField
            val TOTAL_ACTIVE_TIME = AggregateOperation<Duration, AggregateRequest.LocalTimeBuilder<Duration>>("total_active_time")
        }
    }

    class ExerciseType : DataType("exercise") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        enum class PredefinedExerciseType {
            CUSTOM, WALKING, RUNNING, CYCLING, SWIMMING, HIKING, YOGA, PILATES,
            ELLIPTICAL, ROWING_MACHINE, TREADMILL, WEIGHT_MACHINES, CIRCUIT_TRAINING,
            STRENGTH_TRAINING, HIGH_INTENSITY_INTERVAL_TRAINING, TENNIS, BASKETBALL,
            SOCCER, GOLF, SKIING, SNOWBOARDING, DANCING, MARTIAL_ARTS, BOXING
        }

        companion object {
            @JvmField
            val EXERCISE_TYPE = Field<PredefinedExerciseType>("exercise_type")
            @JvmField
            val SESSIONS = Field<List<ExerciseSession>>("sessions")
            @JvmField
            val CUSTOM_TITLE = Field<String>("custom_title")
        }
    }

    class ExerciseLocationType : DataType("exercise_location")

    class FloorsClimbedType : DataType("floors_climbed") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val FLOOR = Field<Float>("floor")
        }
    }

    class SleepType : DataType("sleep") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        enum class StageType {
            UNDEFINED, AWAKE, LIGHT, DEEP, REM
        }

        companion object {
            @JvmField
            val SESSIONS = Field<List<SleepSession>>("sessions")
            @JvmField
            val DURATION = Field<Duration>("duration")
        }
    }

    class SkinTemperatureType : DataType("skin_temperature") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val SKIN_TEMPERATURE = Field<Float>("skin_temperature")
            @JvmField
            val MIN_SKIN_TEMPERATURE = Field<Float>("min_skin_temperature")
            @JvmField
            val MAX_SKIN_TEMPERATURE = Field<Float>("max_skin_temperature")
            @JvmField
            val SERIES_DATA = Field<List<SkinTemperature>>("series_data")
        }
    }

    class HeartRateType : DataType("heart_rate") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val HEART_RATE = Field<Float>("heart_rate")
            @JvmField
            val MIN_HEART_RATE = Field<Float>("min_heart_rate")
            @JvmField
            val MAX_HEART_RATE = Field<Float>("max_heart_rate")
            @JvmField
            val SERIES_DATA = Field<List<HeartRate>>("series_data")
        }
    }

    class BloodOxygenType : DataType("blood_oxygen") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val OXYGEN_SATURATION = Field<Float>("oxygen_saturation")
        }
    }

    class BodyTemperatureType : DataType("body_temperature") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val BODY_TEMPERATURE = Field<Float>("body_temperature")
        }
    }

    class BloodPressureType : DataType("blood_pressure") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val SYSTOLIC = Field<Float>("systolic")
            @JvmField
            val DIASTOLIC = Field<Float>("diastolic")
            @JvmField
            val PULSE_RATE = Field<Int>("pulse_rate")
        }
    }

    class BloodGlucoseType : DataType("blood_glucose") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        enum class MealStatus {
            UNDEFINED, FASTING, BEFORE_MEAL, AFTER_MEAL, GENERAL
        }

        enum class MeasurementType {
            UNDEFINED, WHOLE_BLOOD, PLASMA, SERUM
        }

        companion object {
            @JvmField
            val GLUCOSE_LEVEL = Field<Float>("glucose_level")
            @JvmField
            val MEAL_STATUS = Field<MealStatus>("meal_status")
            @JvmField
            val MEASUREMENT_TYPE = Field<MeasurementType>("measurement_type")
            @JvmField
            val SERIES_DATA = Field<List<BloodGlucose>>("series_data")
        }
    }

    class BodyCompositionType : DataType("body_composition") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val WEIGHT = Field<Float>("weight")
            @JvmField
            val HEIGHT = Field<Float>("height")
            @JvmField
            val BODY_FAT = Field<Float>("body_fat")
            @JvmField
            val BODY_FAT_MASS = Field<Float>("body_fat_mass")
            @JvmField
            val SKELETAL_MUSCLE_MASS = Field<Float>("skeletal_muscle_mass")
            @JvmField
            val FAT_FREE_MASS = Field<Float>("fat_free_mass")
            @JvmField
            val BASAL_METABOLIC_RATE = Field<Int>("basal_metabolic_rate")
        }
    }

    class UserProfileDataType : DataType("user_profile") {
        val readDataRequestBuilder: ReadDataRequest.BasicBuilder<UserDataPoint>
            get() = ReadDataRequest.BasicBuilder(name)

        companion object {
            @JvmField
            val HEIGHT = Field<Float>("height")
            @JvmField
            val WEIGHT = Field<Float>("weight")
        }
    }

    class WaterIntakeType : DataType("water_intake") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        companion object {
            @JvmField
            val AMOUNT = Field<Float>("amount")
        }
    }

    class NutritionType : DataType("nutrition") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        enum class MealType {
            UNDEFINED, BREAKFAST, LUNCH, DINNER, MORNING_SNACK, AFTERNOON_SNACK, EVENING_SNACK
        }

        companion object {
            @JvmField
            val TITLE = Field<String>("title")
            @JvmField
            val MEAL_TYPE = Field<MealType>("meal_type")
            @JvmField
            val CALORIES = Field<Float>("calories")
            @JvmField
            val PROTEIN = Field<Float>("protein")
            @JvmField
            val CARBOHYDRATE = Field<Float>("carbohydrate")
            @JvmField
            val TOTAL_FAT = Field<Float>("total_fat")
            @JvmField
            val SATURATED_FAT = Field<Float>("saturated_fat")
            @JvmField
            val SUGAR = Field<Float>("sugar")
            @JvmField
            val DIETARY_FIBER = Field<Float>("dietary_fiber")
            @JvmField
            val SODIUM = Field<Float>("sodium")
            @JvmField
            val CHOLESTEROL = Field<Float>("cholesterol")
            @JvmField
            val CAFFEINE = Field<Float>("caffeine")
        }
    }

    class EnergyScoreType : DataType("energy_score") {
        val readDataRequestBuilder: ReadDataRequest.LocalDateBuilder<HealthDataPoint>
            get() = ReadDataRequest.LocalDateBuilder(name)

        companion object {
            @JvmField
            val ENERGY_SCORE = Field<Int>("energy_score")
        }
    }

    class SleepApneaType : DataType("sleep_apnea") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        enum class DetectedSign {
            UNDEFINED, NOT_DETECTED, DETECTED
        }

        companion object {
            @JvmField
            val DETECTED_SIGN = Field<DetectedSign>("detected_sign")
        }
    }

    class IrregularHeartRhythmNotificationType : DataType("irregular_heart_rhythm_notification") {
        val readDataRequestBuilder: ReadDataRequest.DualTimeBuilder<HealthDataPoint>
            get() = ReadDataRequest.DualTimeBuilder(name)

        enum class IrregularHeartRhythmStatus {
            UNDEFINED, DETECTED
        }

        companion object {
            @JvmField
            val STATUS = Field<IrregularHeartRhythmStatus>("status")
        }
    }
}

object DataTypes {
    @JvmField val STEPS = DataType.StepsType()
    @JvmField val ACTIVITY_SUMMARY = DataType.ActivitySummaryType()
    @JvmField val EXERCISE = DataType.ExerciseType()
    @JvmField val EXERCISE_LOCATION = DataType.ExerciseLocationType()
    @JvmField val FLOORS_CLIMBED = DataType.FloorsClimbedType()
    @JvmField val SLEEP = DataType.SleepType()
    @JvmField val SKIN_TEMPERATURE = DataType.SkinTemperatureType()
    @JvmField val HEART_RATE = DataType.HeartRateType()
    @JvmField val BLOOD_OXYGEN = DataType.BloodOxygenType()
    @JvmField val BODY_TEMPERATURE = DataType.BodyTemperatureType()
    @JvmField val BLOOD_PRESSURE = DataType.BloodPressureType()
    @JvmField val BLOOD_GLUCOSE = DataType.BloodGlucoseType()
    @JvmField val BODY_COMPOSITION = DataType.BodyCompositionType()
    @JvmField val USER_PROFILE = DataType.UserProfileDataType()
    @JvmField val WATER_INTAKE = DataType.WaterIntakeType()
    @JvmField val NUTRITION = DataType.NutritionType()
    @JvmField val ENERGY_SCORE = DataType.EnergyScoreType()
    @JvmField val SLEEP_APNEA = DataType.SleepApneaType()
    @JvmField val IRREGULAR_HEART_RHYTHM_NOTIFICATION = DataType.IrregularHeartRhythmNotificationType()
}
