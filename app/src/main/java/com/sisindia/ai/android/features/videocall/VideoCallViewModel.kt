package com.sisindia.ai.android.features.videocall

import android.app.Application
import android.net.Uri
import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.droidcommons.preference.Prefs
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseViewModel
import com.sisindia.ai.android.constants.NavigationConstants
import com.sisindia.ai.android.constants.PrefConstants
import com.sisindia.ai.android.room.dao.VirtualNcDao
import com.sisindia.ai.android.room.entities.AttachmentEntity
import com.sisindia.ai.android.uimodels.vnc.VNCMetaDataBodyMO
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import timber.log.Timber
import java.io.File
import java.util.UUID
import javax.inject.Inject

/**
 * Created by Ashu Rajput on 17-16-2025
 */
class VideoCallViewModel @Inject constructor(val app: Application) : IopsBaseViewModel(app) {

    @Inject
    lateinit var virtualNcDao: VirtualNcDao

    val vncQuestion = ObservableField("Welcome!\nNo video call notification has been received from NQC")
    val obsQuestionId = ObservableInt(0)
    val obsTaskId = ObservableInt(0)
    val obsSideId = ObservableInt(0)
    val needToShowButtons = ObservableBoolean(false)
    val allVNCTaskCompleted = ObservableBoolean(false)
    val showNoRecordIcon = ObservableBoolean(true)

    var obsAttachment =
        ObservableField(AttachmentEntity(AttachmentEntity.AttachmentSourceType.VIDEO_CALL))

    fun onViewClicks(view: View) {

        when (view.id) {
            R.id.dialogNoButton -> {
                callApiToUpdateQuestionStatus(false, "")
            }
            R.id.dialogYesButton -> {
                message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_CAMERA
                liveData.postValue(message)
            }
        }
    }

    fun getQuestionViaId(isFirstCall: Boolean = true) {
        addDisposable(virtualNcDao.fetchVNcQuestion(obsQuestionId.get())
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ entity ->
                if (entity != null) {
                    showNoRecordIcon.set(false)
//                    needToShowButtons.set(true)
                    vncQuestion.set(entity.questionName)

                    /*if (!isFirstCall) {
                        message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_CAMERA
                        liveData.postValue(message)
                    }*/

                    message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_CAMERA
                    liveData.postValue(message)

                } else {
                    thankYouMessage()
                }
            }, { throwable: Throwable? ->
                throwable!!.printStackTrace()
                thankYouMessage()
            }))
    }

    fun uploadPhotoToServer() {

        isLoading.set(View.VISIBLE)

        val file = File(Uri.parse(obsAttachment.get()?.localFilePath!!).path!!)
//        val requestBody = file.asRequestBody("multipart/form-data".toMediaTypeOrNull())
        val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val fileName = "${UUID.randomUUID()}"
        Timber.e("FIleName ### : $fileName")
        val filePart = MultipartBody.Part.createFormData(
            name = "file",
            filename = fileName,
            body = requestBody
        )
        addDisposable(coreApi.uploadFile("VirtualNightCheck", fileName, filePart)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({

                isLoading.set(View.GONE)
                it.data?.let { url ->
                    callApiToUpdateQuestionStatus(true, url)
                }
            }, { throwable: Throwable? ->
                throwable?.printStackTrace()
                isLoading.set(View.GONE)
            }))
    }

    fun callApiToUpdateQuestionStatus(isCallAccepted: Boolean, uploadedImagePath: String = "") {

        isLoading.set(View.VISIBLE)
        val body = VNCMetaDataBodyMO()
        body.questionId = obsQuestionId.get()
        body.employeeId = Prefs.getInt(PrefConstants.AREA_INSPECTOR_ID)
        body.siteId = obsSideId.get()
        body.taskId = obsTaskId.get()
        body.isCallReceived = isCallAccepted
        body.imageURL = uploadedImagePath

        addDisposable(coreApi.updateVNcMetaData(body)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({
                isLoading.set(View.GONE)
                if (isCallAccepted) {
                    if (it.data != null && it.data.questionId > 0) {
                        obsQuestionId.set(it.data.questionId)
                        obsTaskId.set(it.data.taskId)
                        getQuestionViaId(false)
                    } else {
                        thankYouMessage()
                    }
                } else {
                    eitherCallRejectedOrDenied()
                }
            }, { throwable: Throwable? ->
                throwable?.printStackTrace()
                isLoading.set(View.GONE)
            }))
    }

    private fun eitherCallRejectedOrDenied() {
        showToast("Thank you for your valuable time")
        message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_REJECT
        liveData.postValue(message)
    }

    private fun thankYouMessage() {
        allVNCTaskCompleted.set(true)
        showNoRecordIcon.set(false)
        needToShowButtons.set(false)
        vncQuestion.set("Done\nThank you for your valuable time")
    }
}