package com.sisindia.ai.android.features.videocall

import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.CountDownTimer
import android.os.Message
import androidx.core.app.NotificationManagerCompat
import androidx.databinding.DataBindingUtil
import com.droidcommons.preference.Prefs
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseActivity
import com.sisindia.ai.android.commons.YesNoDialogFragment
import com.sisindia.ai.android.constants.IntentConstants.IS_CALL_ACCEPTED
import com.sisindia.ai.android.constants.IntentConstants.NOTIFICATION_ID
import com.sisindia.ai.android.constants.IntentConstants.QUESTION_MASTER_ID
import com.sisindia.ai.android.constants.IntentConstants.VIDEO_CALL_SITE_ID
import com.sisindia.ai.android.constants.IntentConstants.VIDEO_CALL_TASK_ID
import com.sisindia.ai.android.constants.NavigationConstants
import com.sisindia.ai.android.constants.PrefConstants
import com.sisindia.ai.android.databinding.ActivityVncFullScreenBinding
import com.sisindia.ai.android.firebase.RingtonePlayer
import timber.log.Timber

/**
 * Created by Ashu Rajput on 06/17/2025.
 */
class VncFullScreenActivity : IopsBaseActivity() {

    private var isCallAccepted: Boolean = false
    private lateinit var binding: ActivityVncFullScreenBinding
    private lateinit var viewModel: VideoCallViewModel

    private var ringtone: Ringtone? = null
    private var timer: CountDownTimer? = null

    override fun getLayoutResource(): Int {
        return R.layout.activity_vnc_full_screen
    }

    override fun initViewModel() {
        viewModel = getAndroidViewModel(VideoCallViewModel::class.java) as VideoCallViewModel
    }

    override fun initViewBinding() {
        binding = DataBindingUtil.setContentView(this, layoutResource) as ActivityVncFullScreenBinding
        binding.vm = viewModel
        binding.executePendingBindings()
    }

    override fun onCreated() {

        Timber.e(Prefs.getString(PrefConstants.FCM_TOKEN))
        if (!isCallAccepted) {
            viewModel.obsShowAcceptDeclineButtons.set(false)
            viewModel.obsCallStatus.set(1)
            viewModel.callApiToUpdateQuestionStatus(false)
        } else {
            playRingtone()
            startTimeoutTimer()
            viewModel.getQuestionViaId()
        }
    }

    private var strMasterId: String = ""
    private var strTaskId: String = ""
    private var strSiteId: String = ""

    override fun extractBundle() {
        intent.extras?.let { bundle ->
            if (bundle.containsKey(QUESTION_MASTER_ID)) {
                strMasterId = bundle.getString(QUESTION_MASTER_ID) ?: ""
                /*masterId?.toInt().let { id ->
                    viewModel.obsQuestionId.set(id!!)
                }*/
            }
            if (bundle.containsKey(VIDEO_CALL_TASK_ID)) {
                strTaskId = bundle.getString(VIDEO_CALL_TASK_ID) ?: ""
                /*taskId?.toInt().let { id ->
                    viewModel.obsTaskId.set(id!!)
                }*/
            }
            if (bundle.containsKey(VIDEO_CALL_SITE_ID)) {
                strSiteId = bundle.getString(VIDEO_CALL_SITE_ID) ?: ""
                /*siteId?.toInt().let { id ->
                    viewModel.obsSideId.set(id!!)
                }*/
            }
            if (bundle.containsKey(IS_CALL_ACCEPTED)) {
                isCallAccepted = bundle.getBoolean(IS_CALL_ACCEPTED)

                if (bundle.containsKey(NOTIFICATION_ID)) {
                    val notificationManager = NotificationManagerCompat.from(this)
                    val id = bundle.getString(NOTIFICATION_ID)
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
                NavigationConstants.ON_STOP_RING_VNC_DECLINED -> stopRingtoneAndTimer()
                NavigationConstants.OPEN_VIRTUAL_NC_TASK_REJECT -> finish()
                NavigationConstants.ON_VIRTUAL_NC_TASK_ACCEPTED -> {
                    initVideoCallActivity()
                }
                NavigationConstants.OPEN_LANGUAGE_CHOOSE_DIALOG -> {
                    stopRingtoneAndTimer()
                    openConfirmationDialog()
                }
            }
        }
    }

    private fun initVideoCallActivity() {
        startActivity(Intent(this, VideoCallActivityV2::class.java)
            .putExtra(IS_CALL_ACCEPTED, true)
            .putExtra(QUESTION_MASTER_ID, strMasterId)
            .putExtra(VIDEO_CALL_TASK_ID, strTaskId)
            .putExtra(VIDEO_CALL_SITE_ID, strSiteId))
        finish()
    }

    private fun playRingtone() {
        val ringtoneUri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(applicationContext, ringtoneUri)
        ringtone?.let {
            if (!it.isPlaying) {
                it.play()
            }
        }
    }

    private fun startTimeoutTimer() {
        timer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
            }

            override fun onFinish() {
                viewModel.obsShowAcceptDeclineButtons.set(false)
                viewModel.obsCallStatus.set(2)
                stopRingtoneAndTimer()
            }
        }.start()
    }

    private fun stopRingtoneAndTimer() {
        ringtone?.let {
            if (it.isPlaying) {
                it.stop()
            }
        }
        timer?.cancel()
    }

    private fun openConfirmationDialog() {
        val dialog = YesNoDialogFragment.newInstance("Choose your language")
        dialog.show(this.supportFragmentManager, YesNoDialogFragment::class.java.simpleName)
        dialog.initDialogListener(viewModel.dialogListener)
        dialog.isCancelable = false
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRingtoneAndTimer()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (viewModel.obsCallStatus.get() == 2) {
            super.onBackPressed()
        }
    }
}