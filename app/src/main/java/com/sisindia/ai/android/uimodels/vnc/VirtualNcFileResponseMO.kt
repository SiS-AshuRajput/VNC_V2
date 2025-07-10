package com.sisindia.ai.android.uimodels.vnc

import com.google.gson.annotations.SerializedName
import com.sisindia.ai.android.base.BaseNetworkResponse

data class VirtualNcFileResponseMO(
    @SerializedName("data")
    val data: String? = null) : BaseNetworkResponse()