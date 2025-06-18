package com.sisindia.ai.android.features.videocall

import android.app.Activity
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.databinding.DataBindingUtil
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseActivity
import com.sisindia.ai.android.constants.IntentConstants
import com.sisindia.ai.android.databinding.ActivityVideoCallBinding
import com.sisindia.ai.android.features.imagecapture.CaptureImageActivityV2
import com.sisindia.ai.android.firebase.RingtonePlayer
import com.sisindia.ai.android.room.entities.AttachmentEntity
import org.parceler.Parcels

/**
 * Created by Ashu Rajput on 06/17/2025.
 */
class VideoCallActivity : IopsBaseActivity() {

    private var isComingAfterLogin: Boolean = false
    private var isCallAccepted: Boolean = false
    private lateinit var binding: ActivityVideoCallBinding
    private lateinit var viewModel: VideoCallViewModel

    override fun getLayoutResource(): Int {
        return R.layout.activity_video_call
    }

    override fun initViewModel() {
        viewModel = getAndroidViewModel(VideoCallViewModel::class.java) as VideoCallViewModel
    }

    override fun initViewBinding() {
        binding = DataBindingUtil.setContentView(this, layoutResource) as ActivityVideoCallBinding
        binding.vm = viewModel
        binding.executePendingBindings()
    }

    override fun onCreated() {

//        Timber.e(Prefs.getString(PrefConstants.FCM_TOKEN))

        window.setFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND,
            WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        val layoutParams = window.attributes
        layoutParams.dimAmount = 0.5f
        window.attributes = layoutParams

        window.setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL)

        if (isComingAfterLogin) {
            binding.dialogMessage.text = resources.getString(R.string.string_welcome_msg)
            binding.dialogNoButton.visibility = View.GONE
            binding.dialogYesButton.visibility = View.GONE
        } else if (!isCallAccepted) {
            binding.dialogNoButton.visibility = View.GONE
            binding.dialogYesButton.visibility = View.GONE
            Toast.makeText(this, "Call rejected by employee", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            binding.dialogMessage.text = "Please take selfie with complete uniform"
        }

        binding.dialogNoButton.setOnClickListener {
            Toast.makeText(this, "Call API to update question status", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.dialogYesButton.setOnClickListener {
            openCamera()
        }
    }

    override fun extractBundle() {
        intent.extras?.let { bundle ->
            if (bundle.containsKey(IntentConstants.IS_COMING_AFTER_LOGIN)) {
                isComingAfterLogin = bundle.getBoolean(IntentConstants.IS_COMING_AFTER_LOGIN)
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
    }

    private fun openCamera() {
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
                }
            }
        }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (isComingAfterLogin)
            super.onBackPressed()
    }
}