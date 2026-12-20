package com.samsung.android.sdk.health.data

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import com.samsung.android.sdk.health.data.data.AggregatedData
import com.samsung.android.sdk.health.data.data.DataPoint
import com.samsung.android.sdk.health.data.error.AuthorizationException
import com.samsung.android.sdk.health.data.error.ErrorCode
import com.samsung.android.sdk.health.data.error.HealthDataException
import com.samsung.android.sdk.health.data.error.ResolvablePlatformException
import com.samsung.android.sdk.health.data.permission.Permission
import com.samsung.android.sdk.health.data.request.AggregateRequest
import com.samsung.android.sdk.health.data.request.ReadDataRequest
import com.samsung.android.sdk.health.data.response.DataResponse

/**
 * Compile-time fallback stub for Samsung Health Data SDK 1.1.0.
 * Automatically excluded by app/build.gradle.kts whenever samsung-health-data-api-1.1.0.aar
 * (or samsung-health-data-1.1.0.aar) is placed in app/libs/.
 */
interface HealthDataStore {
    suspend fun getGrantedPermissions(permissions: Set<Permission>): Set<Permission>
    suspend fun requestPermissions(permissions: Set<Permission>, activity: Activity): Set<Permission>
    suspend fun <T : DataPoint> readData(request: ReadDataRequest<T>): DataResponse<T>
    suspend fun <T : Any> aggregateData(request: AggregateRequest<T>): DataResponse<AggregatedData<T>>
}

object HealthDataService {
    @JvmStatic
    fun getStore(context: Context): HealthDataStore = StubHealthDataStore(context.applicationContext)
}

private class StubHealthDataStore(private val context: Context) : HealthDataStore {

    private fun isSamsungHealthInstalled(): Boolean {
        return try {
            context.packageManager.getPackageInfo("com.sec.android.app.shealth", 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    private fun buildUnavailableException(): HealthDataException {
        return if (!isSamsungHealthInstalled()) {
            ResolvablePlatformException(
                errorCode = ErrorCode.ERR_PLATFORM_NOT_INSTALLED,
                message = "Samsung Health is not installed on this device, and samsung-health-data-api-1.1.0.aar is not yet bundled in app/libs/."
            )
        } else {
            AuthorizationException(
                errorCode = ErrorCode.ERR_ACCESS_CONTROL,
                message = "Compile-time SDK stub active. Add samsung-health-data-api-1.1.0.aar to app/libs/ and enable Samsung Health Developer Mode to read live Samsung Health data."
            )
        }
    }

    override suspend fun getGrantedPermissions(permissions: Set<Permission>): Set<Permission> {
        throw buildUnavailableException()
    }

    override suspend fun requestPermissions(
        permissions: Set<Permission>,
        activity: Activity
    ): Set<Permission> {
        throw buildUnavailableException()
    }

    override suspend fun <T : DataPoint> readData(request: ReadDataRequest<T>): DataResponse<T> {
        throw buildUnavailableException()
    }

    override suspend fun <T : Any> aggregateData(
        request: AggregateRequest<T>
    ): DataResponse<AggregatedData<T>> {
        throw buildUnavailableException()
    }
}
