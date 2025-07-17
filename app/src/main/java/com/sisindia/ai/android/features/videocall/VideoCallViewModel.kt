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
import com.sisindia.ai.android.constants.NavigationConstants.ON_STOP_RING_VNC_DECLINED
import com.sisindia.ai.android.constants.NavigationConstants.ON_VIRTUAL_NC_TASK_ACCEPTED
import com.sisindia.ai.android.constants.PrefConstants
import com.sisindia.ai.android.features.uar.dialog.DialogListener
import com.sisindia.ai.android.room.dao.VirtualNcDao
import com.sisindia.ai.android.room.entities.AttachmentEntity
import com.sisindia.ai.android.room.entities.VirtualNcMasterEntity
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
    private var isSyncing = false
    val obsShowAcceptDeclineButtons = ObservableBoolean(true)
    val obsCallStatus = ObservableInt(0)

    var obsAttachment =
        ObservableField(AttachmentEntity(AttachmentEntity.AttachmentSourceType.VIDEO_CALL))

    val dialogListener = object : DialogListener {

        override fun onCrossButtonClick() {
        }

        override fun onViewAllPOAClick() {
        }

        override fun onYesButtonClicked() {
        }

        override fun onNoButtonClicked() {
        }

        override fun onHindiButtonClicked() {
            openVideoCaptureActivity(true)
        }

        override fun onEnglishButtonClicked() {
            openVideoCaptureActivity(false)
        }
    }

    fun onViewClicks(view: View) {

        when (view.id) {
            R.id.dialogNoButton -> {
                callApiToUpdateQuestionStatus(false, "")
            }
            R.id.dialogYesButton -> {
                message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_CAMERA
                liveData.postValue(message)
            }
            R.id.vncQuesRefreshIcon -> {
                getVirtualNcQuestionsFromAPI()
            }

            R.id.callAcceptButton -> {
                obsShowAcceptDeclineButtons.set(false)
                message.what = NavigationConstants.OPEN_LANGUAGE_CHOOSE_DIALOG
                liveData.postValue(message)
            }

            R.id.callRejectButton -> {
                message.what = ON_STOP_RING_VNC_DECLINED
                liveData.postValue(message)
                obsShowAcceptDeclineButtons.set(false)
                obsCallStatus.set(1)
                callApiToUpdateQuestionStatus(false, "")
            }
        }
    }

    private fun openVideoCaptureActivity(isHindiLanguage: Boolean) {
        obsShowAcceptDeclineButtons.set(false)
        obsCallStatus.set(3)
        Prefs.putBoolean(PrefConstants.IS_HINDI_SELECTED, isHindiLanguage)
        message.what = ON_VIRTUAL_NC_TASK_ACCEPTED
        liveData.postValue(message)
    }

    fun getQuestionViaId() {
        addDisposable(virtualNcDao.fetchVNcQuestion(obsQuestionId.get())
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ entity ->
                if (entity != null) {
                    showNoRecordIcon.set(false)
//                    needToShowButtons.set(true)
                    if (Prefs.getBoolean(PrefConstants.IS_HINDI_SELECTED))
                        vncQuestion.set(entity.questionHindi)
                    else
                        vncQuestion.set(entity.questionEnglish)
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
        body.questionTypeId = if (Prefs.getBoolean(PrefConstants.IS_HINDI_SELECTED)) 1 else 2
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
                        getQuestionViaId()
                    } else {
                        thankYouMessage()
                    }
                } else {
                    eitherCallRejectedOrDenied()
                }
            }, { throwable: Throwable? ->
                throwable?.printStackTrace()
                isLoading.set(View.GONE)
                showToast("Internal server error")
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

    private fun getVirtualNcQuestionsFromAPI() {

        if (isSyncing) {
            showToast("Syncing in progress, please wait!!!")
            return
        }
        isSyncing = true
        isLoading.set(View.VISIBLE)

        addDisposable(
            coreApi.getVirtualNCQuestion()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({ response ->
                    response.data?.takeIf { it.isNotEmpty() }?.let { data ->
                        deleteAndInsertVNCData(data)
                    }
                }, { _ ->
                    showToast("Internal sever error")
                    setDefaultState()
                })
        )
    }

    private fun deleteAndInsertVNCData(data: List<VirtualNcMasterEntity>) {

        addDisposable(
            virtualNcDao.deleteVNCEntity()
                .subscribeOn(Schedulers.newThread())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe({
                    addDisposable(
                        virtualNcDao.insertAll(data)
                            .subscribeOn(Schedulers.newThread())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(
                                {
                                    setDefaultState()
                                },
                                { _ ->
                                    setDefaultState()
                                }
                            )
                    )
                },
                    { _ -> setDefaultState() }
                )
        )

    }

    private fun setDefaultState() {
        isLoading.set(View.GONE)
        isSyncing = false
    }
}