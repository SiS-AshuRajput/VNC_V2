package com.sisindia.ai.android.features.imagecapture

import android.app.Application
import android.content.Context
import android.net.Uri
import android.view.View
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.droidcommons.preference.Prefs
import com.sisindia.ai.android.base.IopsBaseViewModel
import com.sisindia.ai.android.constants.NavigationConstants
import com.sisindia.ai.android.constants.PrefConstants
import com.sisindia.ai.android.room.dao.VirtualNcDao
import com.sisindia.ai.android.room.entities.AttachmentEntity
import com.sisindia.ai.android.uimodels.vnc.VNCMetaDataBodyMO
import com.sisindia.ai.android.utils.FileUtils
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import timber.log.Timber
import java.io.File
import java.util.UUID
import javax.inject.Inject

class CaptureVideoViewModel @Inject constructor(application: Application) :
    IopsBaseViewModel(application) {

    val itemObs = ObservableField(AttachmentEntity())
    val selfieLoader = ObservableInt(View.GONE)

    //    val isFakeGuard = ObservableBoolean(false)
    val obsVNCQuestion = ObservableField("")
    val obsTaskId = ObservableInt(0)
    val obsSideId = ObservableInt(0)

    @Inject
    lateinit var virtualNcDao: VirtualNcDao
    val obsQuestionId = ObservableInt(1)

    fun getTempFileForImageV2(context: Context): File {
        val item = itemObs.get()
        val builder = StringBuilder()
        item?.let {
            builder.append(it.attachmentSourceType)
        }
        return FileUtils.getFileByPath(FileUtils.createTempFileV2(builder.toString(), context))
    }

    fun onImageCaptured(compressedImageFile: File) {
        setIsLoading(false)
        val item = itemObs.get()
        item?.let {
            it.fileSize = compressedImageFile.length() / 1024
            it.localFilePath = Uri.fromFile(compressedImageFile).toString()
        }
        message.what = NavigationConstants.ON_IMAGE_CAPTURED_V2
        liveData.postValue(message)
    }

    fun onSelfieImageCaptured(compressedImageFile: File) {
        val item = itemObs.get()
        item?.let {
            it.fileSize = compressedImageFile.length() / 1024
            it.localFilePath = Uri.fromFile(compressedImageFile).toString()
        }
        /*message.what = NavigationConstants.ON_SELFIE_IMAGE_CAPTURED_V2
        message.obj = item
        liveData.postValue(message)*/

        uploadPhotoToServer()
    }

    //    private fun getQuestionViaId(isFirstCall: Boolean = true) {
    private fun getQuestionViaId() {
        Timber.e("VNC QuestionId ${obsQuestionId.get()}")
        addDisposable(virtualNcDao.fetchVNcQuestion(obsQuestionId.get())
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe({ entity ->
                if (entity != null) {
                    if (Prefs.getBoolean(PrefConstants.IS_HINDI_SELECTED))
                        obsVNCQuestion.set(entity.questionHindi)
                    else
                        obsVNCQuestion.set(entity.questionEnglish)

                    message.what = NavigationConstants.START_AUTO_CAPTURE_TIMER
                    message.obj = entity.questionConfig
                    liveData.postValue(message)

                } else {
                    thankYouMessage()
                }
            }, { throwable: Throwable? ->
                throwable!!.printStackTrace()
                thankYouMessage()
            }))
    }

    private fun uploadPhotoToServer() {

        selfieLoader.set(View.VISIBLE)

        val file = File(Uri.parse(itemObs.get()?.localFilePath!!).path!!)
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

                selfieLoader.set(View.GONE)
                it.data?.let { url ->
                    callApiToUpdateQuestionStatus(true, url)
                }
            }, { throwable: Throwable? ->
                throwable?.printStackTrace()
                selfieLoader.set(View.GONE)
                showToast("Internal server error")
            }))
    }

    private fun callApiToUpdateQuestionStatus(isCallAccepted: Boolean, uploadedImagePath: String = "") {

        selfieLoader.set(View.VISIBLE)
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
                selfieLoader.set(View.GONE)
                if (isCallAccepted) {
                    if (it.data != null && it.data.questionId > 0) {
                        obsQuestionId.set(it.data.questionId)
                        obsTaskId.set(it.data.taskId)
//                        getQuestionViaId(false)
                        getQuestionViaId()
                    } else {
                        thankYouMessage()
                    }
                } else {
                    eitherCallRejectedOrDenied()
                }
            }, { throwable: Throwable? ->
                throwable?.printStackTrace()
                selfieLoader.set(View.GONE)
                showToast("Internal server error")
            }))
    }

    private fun eitherCallRejectedOrDenied() {
        showToast("Thank you for your valuable time")
        message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_REJECT
        liveData.postValue(message)
    }

    private fun thankYouMessage() {
        /*allVNCTaskCompleted.set(true)
        showNoRecordIcon.set(false)
        needToShowButtons.set(false)*/
//        vncQuestion.set("Done\nThank you for your valuable time")

        showToast("Done:) Thank you for your valuable time")
//        message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_REJECT
        obsVNCQuestion.set("ThankYou")
        message.what = NavigationConstants.SAY_THANK_YOU
        liveData.postValue(message)
    }


    /**
     * VALIDATING WHETHER IMAGE CAPTURED IS OF GUARD OR OF ANY OTHER OBJECT
     */
    /*fun validateHumanBodyViaMLKit() {
        try {
            val item = itemObs.get()
            if (item?.attachmentSourceType == AttachmentEntity.AttachmentSourceType.GUARD_FULL_PHOTO.sourceType ||
                item?.attachmentSourceType == AttachmentEntity.AttachmentSourceType.SLEEPING_GUARD.sourceType
            ) {
                val uri = Uri.parse(item.localFilePath)
                val bitmap = MediaStore.Images.Media.getBitmap(getApplication<Application>().contentResolver, uri)
                val image = InputImage.fromBitmap(bitmap, 0)
                val options = PoseDetectorOptions.Builder()
                    .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                    .build()
                val poseDetector = PoseDetection.getClient(options)

                poseDetector.process(image)
                    .addOnSuccessListener { pose ->
                        val hasHumanBody = pose.allPoseLandmarks.isNotEmpty()
                        Timber.e("Has human body in pic %s", hasHumanBody)
                        isFakeGuard.set(!hasHumanBody)
                        itemObs.get()?.isFakeGuardImage = isFakeGuard.get()
                    }
                    .addOnFailureListener {
                        it.printStackTrace()
                    }
            }
        } catch (ignored: IOException) {
        }
    }*/

    /*fun onConfirmClick(view: View) {
        val item = itemObs.get()
        if (item == null) {
            showToast("Error in image capture")
            return
        }
        item.isFileSaved = true
        message.obj = item
        message.what = NavigationConstants.ON_IMAGE_CONFIRM_V2
        liveData.postValue(message)
    }

    fun onRetakeClick(view: View) {
        message.what = NavigationConstants.ON_IMAGE_RETAKE_V2
        liveData.postValue(message)
    }*/
}
