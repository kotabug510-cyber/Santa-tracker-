package com.samsung.android.sdk.health.data.error

import android.app.Activity

object ErrorCode {
    const val ERR_UNKNOWN = 9000
    const val ERR_PLATFORM_NOT_INSTALLED = 9001
    const val ERR_OLD_VERSION_PLATFORM = 9002
    const val ERR_PLATFORM_DISABLED = 9003
    const val ERR_PLATFORM_NOT_INITIALIZED = 9004
    const val ERR_ACCESS_CONTROL = 2000
    const val ERR_PERMISSION_DENIED = 2003
}

open class HealthDataException(
    val errorCode: Int,
    override val message: String? = null,
    override val cause: Throwable? = null
) : Exception(message, cause)

class ResolvablePlatformException(
    errorCode: Int,
    message: String? = null,
    val hasResolution: Boolean = false
) : HealthDataException(errorCode, message) {
    fun resolve(activity: Activity) {
        // Handled by real Samsung Health Data SDK AAR
    }
}

class AuthorizationException(
    errorCode: Int,
    message: String? = null
) : HealthDataException(errorCode, message)

class InvalidRequestException(
    errorCode: Int,
    message: String? = null
) : HealthDataException(errorCode, message)

class PlatformInternalException(
    errorCode: Int,
    message: String? = null
) : HealthDataException(errorCode, message)
