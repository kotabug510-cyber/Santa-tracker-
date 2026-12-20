package com.samsung.android.sdk.health.data.response

class DataResponse<T>(
    val dataList: List<T> = emptyList(),
    val pageToken: String? = null
)
