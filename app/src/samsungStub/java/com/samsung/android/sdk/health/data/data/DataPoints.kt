package com.samsung.android.sdk.health.data.data

import com.samsung.android.sdk.health.data.request.AggregateRequest
import java.time.Instant
import java.time.ZoneOffset

open class Field<T>(val name: String)

open class AggregateOperation<T : Any, B>(val name: String) {
    open val requestBuilder: AggregateRequest.LocalTimeBuilder<T>
        get() = AggregateRequest.LocalTimeBuilder(name)
}

interface DataPoint {
    fun <T> getValue(field: Field<T>): T?
    fun <T> getValueOrDefault(field: Field<T>, defaultValue: T): T =
        getValue(field) ?: defaultValue
}

open class HealthDataPoint(
    val uid: String = "",
    val startTime: Instant = Instant.EPOCH,
    val endTime: Instant? = null,
    val zoneOffset: ZoneOffset? = null,
    private val values: Map<String, Any?> = emptyMap()
) : DataPoint {
    @Suppress("UNCHECKED_CAST")
    override fun <T> getValue(field: Field<T>): T? = values[field.name] as? T
}

open class UserDataPoint(
    private val values: Map<String, Any?> = emptyMap()
) : DataPoint {
    @Suppress("UNCHECKED_CAST")
    override fun <T> getValue(field: Field<T>): T? = values[field.name] as? T
}

open class AggregatedData<T : Any>(
    val startTime: Instant = Instant.EPOCH,
    val endTime: Instant = Instant.EPOCH,
    val value: T? = null
)
