package com.sisindia.ai.android.features.videocall

import android.app.Application
import android.view.View
import androidx.databinding.ObservableField
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseViewModel
import com.sisindia.ai.android.constants.NavigationConstants
import com.sisindia.ai.android.room.entities.AttachmentEntity
import javax.inject.Inject

/**
 * Created by Ashu Rajput on 17-16-2025
 */
class VideoCallViewModel @Inject constructor(val app: Application) : IopsBaseViewModel(app) {

    var obsAttachment =
        ObservableField(AttachmentEntity(AttachmentEntity.AttachmentSourceType.VIDEO_CALL))

    fun onViewClicks(view: View) {

    }
}