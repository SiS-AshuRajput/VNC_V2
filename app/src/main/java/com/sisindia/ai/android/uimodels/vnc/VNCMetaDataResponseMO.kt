package com.sisindia.ai.android.uimodels.vnc

import com.google.gson.annotations.SerializedName
import com.sisindia.ai.android.base.BaseNetworkResponse

data class VNCMetaDataResponseMO(
    @SerializedName("data")
    val data: VNCMetaDataDataMO? = null) : BaseNetworkResponse()

data class VNCMetaDataDataMO(
    @SerializedName("taskId")
    val taskId: Int = 0,
    @SerializedName("questionId")
    val questionId: Int = 0
)
