package com.sisindia.ai.android.uimodels.vnc

import com.google.gson.annotations.SerializedName
import org.threeten.bp.LocalDateTime

data class VNCMetaDataBodyMO(
    @SerializedName("questionId")
    var questionId: Int? = 0,
    @SerializedName("questionTypeId")
    var questionTypeId: Int? = 0,
    @SerializedName("employeeId")
    var employeeId: Int? = 0,
    @SerializedName("siteId")
    var siteId: Int? = 0,
    @SerializedName("taskId")
    var taskId: Int? = 0,
    @SerializedName("isCallRecived")
    var isCallReceived: Boolean? = false,
    @SerializedName("imageURL")
    var imageURL: String? = null,
    @SerializedName("createdDateTime")
    var createdDateTime: String? = LocalDateTime.now().toString(),
    @SerializedName("updatedDateTime")
    var updatedDateTime: String? = LocalDateTime.now().toString(),
)