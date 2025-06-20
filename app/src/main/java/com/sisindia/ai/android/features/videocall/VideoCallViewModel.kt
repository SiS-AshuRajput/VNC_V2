package com.sisindia.ai.android.features.videocall

import android.app.Application
import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseViewModel
import com.sisindia.ai.android.constants.NavigationConstants
import com.sisindia.ai.android.room.dao.VirtualNcDao
import com.sisindia.ai.android.room.entities.AttachmentEntity
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject

/**
 * Created by Ashu Rajput on 17-16-2025
 */
class VideoCallViewModel @Inject constructor(val app: Application) : IopsBaseViewModel(app) {

    @Inject
    lateinit var virtualNcDao: VirtualNcDao

    val vncQuestion = ObservableField("Welcome!\nNo video call notification has been received from NQC")
    val obsQuestionId = ObservableInt(0)
    val needToShowButtons = ObservableBoolean(false)

    var obsAttachment =
        ObservableField(AttachmentEntity(AttachmentEntity.AttachmentSourceType.VIDEO_CALL))

    fun onViewClicks(view: View) {

        when (view.id) {
            R.id.dialogNoButton -> {
                eitherCallRejectedOrDenied()
            }
            R.id.dialogYesButton -> {
                message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_CAMERA
                liveData.postValue(message)
            }
        }
    }

    fun getQuestionViaId() {
        addDisposable(virtualNcDao.fetchVNcQuestion(obsQuestionId.get())
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ entity ->
                if (entity != null) {
                    needToShowButtons.set(true)
                    vncQuestion.set(entity.questionName)
                } else {
                    vncQuestion.set("Sorry, No question found to answer")
                }
            }, { throwable: Throwable? ->
                throwable!!.printStackTrace()
            }))
    }

    fun callApiToUpdateQuestionStatus(isCallAccepted: Boolean) {
        if (isCallAccepted) {

        } else {
            eitherCallRejectedOrDenied()
        }
    }

    private fun eitherCallRejectedOrDenied() {
        showToast("Call API to update question status")
        message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_REJECT
        liveData.postValue(message)
    }
}