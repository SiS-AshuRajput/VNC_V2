package com.sisindia.ai.android.features.videocall

import android.os.Message
import androidx.core.app.NotificationManagerCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import com.droidcommons.base.BaseActivity
import com.droidcommons.preference.Prefs
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseActivity
import com.sisindia.ai.android.constants.IntentConstants
import com.sisindia.ai.android.constants.NavigationConstants
import com.sisindia.ai.android.constants.PrefConstants
import com.sisindia.ai.android.databinding.ActivityVideoCallV2Binding
import com.sisindia.ai.android.features.imagecapture.CaptureVideoFragmentV1
import com.sisindia.ai.android.firebase.RingtonePlayer
import timber.log.Timber

/**
 * Created by Ashu Rajput on 06/17/2025.
 */
class VideoCallActivityV2 : IopsBaseActivity() {

    private var isComingAfterLogin: Boolean = false
    private var isCallAccepted: Boolean = false
    private lateinit var binding: ActivityVideoCallV2Binding
    private lateinit var viewModel: VideoCallViewModel

    override fun getLayoutResource(): Int {
        return R.layout.activity_video_call_v2
    }

    override fun initViewModel() {
        viewModel = getAndroidViewModel(VideoCallViewModel::class.java) as VideoCallViewModel
    }

    override fun initViewBinding() {
        binding = DataBindingUtil.setContentView(this, layoutResource) as ActivityVideoCallV2Binding
        binding.vm = viewModel
        binding.executePendingBindings()
    }

    override fun onCreated() {

        Timber.e(Prefs.getString(PrefConstants.FCM_TOKEN))

        if (isComingAfterLogin) {

            /*window.setFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND,
                WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            val layoutParams = window.attributes
            layoutParams.dimAmount = 0.5f
            window.attributes = layoutParams

            window.setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL)*/

            viewModel.needToShowButtons.set(false)
        } else if (!isCallAccepted) {
            viewModel.callApiToUpdateQuestionStatus(false)
        } else {
            viewModel.getQuestionViaId()
        }
    }

    override fun extractBundle() {
        intent.extras?.let { bundle ->
            if (bundle.containsKey(IntentConstants.IS_COMING_AFTER_LOGIN)) {
                isComingAfterLogin = bundle.getBoolean(IntentConstants.IS_COMING_AFTER_LOGIN)
            }
            if (bundle.containsKey(IntentConstants.QUESTION_MASTER_ID)) {
                val masterId = bundle.getString(IntentConstants.QUESTION_MASTER_ID)
                masterId?.toInt().let { id ->
                    viewModel.obsQuestionId.set(id!!)
                }
            }
            if (bundle.containsKey(IntentConstants.VIDEO_CALL_TASK_ID)) {
                val taskId = bundle.getString(IntentConstants.VIDEO_CALL_TASK_ID)
                taskId?.toInt().let { id ->
                    viewModel.obsTaskId.set(id!!)
                }
            }
            if (bundle.containsKey(IntentConstants.VIDEO_CALL_SITE_ID)) {
                val siteId = bundle.getString(IntentConstants.VIDEO_CALL_SITE_ID)
                siteId?.toInt().let { id ->
                    viewModel.obsSideId.set(id!!)
                }
            }
            if (bundle.containsKey(IntentConstants.IS_CALL_ACCEPTED)) {
                isCallAccepted = bundle.getBoolean(IntentConstants.IS_CALL_ACCEPTED)

                if (bundle.containsKey(IntentConstants.NOTIFICATION_ID)) {
                    val notificationManager = NotificationManagerCompat.from(this)
                    val id = bundle.getString(IntentConstants.NOTIFICATION_ID)
                    id?.toInt()?.let {
                        notificationManager.cancel(it)
                    }
                }
                RingtonePlayer.stop()
            }
        }
    }

    override fun initViewState() {
        liveData.observe(this) { message: Message ->
            when (message.what) {
//                NavigationConstants.OPEN_VIRTUAL_NC_TASK_CAMERA -> openCamera()
                NavigationConstants.OPEN_VIRTUAL_NC_TASK_CAMERA -> openCameraForVideoNightCheck()
                NavigationConstants.ON_SELFIE_IMAGE_CAPTURED_V2 -> viewModel.uploadPhotoToServer()
                NavigationConstants.OPEN_VIRTUAL_NC_TASK_REJECT -> {
                    supportFragmentManager.popBackStackImmediate(null,
                        FragmentManager.POP_BACK_STACK_INCLUSIVE)
                    finish()
                }
            }
        }
    }

    /*private fun openCamera() {
        val intent = CaptureImageActivityV2.newIntent(this,
            viewModel.obsAttachment.get()!!)
        resultLauncher.launch(intent)
    }

    private var resultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.apply {
                    viewModel.obsAttachment.set(Parcels.unwrap(this.extras!!.getParcelable(
                        AttachmentEntity::class.java.simpleName)))
                    viewModel.uploadPhotoToServer()
                }
            }
        }*/

    private fun openCameraForVideoNightCheck() {
        loadFragment(R.id.flCaptureVideo,
            CaptureVideoFragmentV1.newInstanceForVideo(viewModel.obsAttachment.get()!!,
                viewModel.vncQuestion.get(),
                viewModel.obsQuestionId.get(),
                viewModel.obsTaskId.get(),
                viewModel.obsSideId.get()),
            BaseActivity.FRAGMENT_REPLACE,
            false)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (isComingAfterLogin || !viewModel.needToShowButtons.get())
            super.onBackPressed()
    }
}