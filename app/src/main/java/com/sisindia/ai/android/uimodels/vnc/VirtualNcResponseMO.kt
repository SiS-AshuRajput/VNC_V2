package com.sisindia.ai.android.uimodels.vnc

import com.google.gson.annotations.SerializedName
import com.sisindia.ai.android.base.BaseNetworkResponse
import com.sisindia.ai.android.room.entities.NotificationDataEntity
import com.sisindia.ai.android.room.entities.VirtualNcMasterEntity

data class VirtualNcResponseMO(
    @SerializedName("data")
    val data: List<VirtualNcMasterEntity>? = null) : BaseNetworkResponse()
