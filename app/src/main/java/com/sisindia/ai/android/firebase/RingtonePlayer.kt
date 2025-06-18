package com.sisindia.ai.android.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.sisindia.ai.android.R

object RingtonePlayer {

    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var stopRunnable: Runnable? = null
    private const val TIMEOUT_MS = 30_000L // 30 seconds

    private var notifId: Int? = null
    private var missedCallTitle: String? = null

    fun play(context: Context, notificationId: Int, title: String) {
        stop() // Cleanup if already playing

        notifId = notificationId
        missedCallTitle = title

        val ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        mediaPlayer = MediaPlayer.create(context.applicationContext, ringtoneUri)
        mediaPlayer?.apply {
            isLooping = true
            start()
        }

        stopRunnable = Runnable {
            stop()
            notifId?.let {
                showMissedCallNotification(context, it, missedCallTitle ?: "Missed Call")
            }
        }
        handler.postDelayed(stopRunnable!!, TIMEOUT_MS)
    }

    fun stop() {
        stopRunnable?.let {
            handler.removeCallbacks(it)
        }

        mediaPlayer?.apply {
            try {
                if (isPlaying) stop()
            } catch (_: Exception) {
            } finally {
                release()
            }
        }
        mediaPlayer = null
    }

   /* private fun showMissedCallNotification(context: Context, notificationId: Int, title: String) {
        val builder = NotificationCompat.Builder(context, "call_channel")
            .setSmallIcon(R.drawable.ic_app_notification)
            .setContentTitle("Missed Video Call")
            .setContentText("You missed a call from $title")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "call_channel", "Call Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(notificationId, builder.build())
    }*/

    private fun showMissedCallNotification(context: Context, notificationId: Int, title: String) {
        val missedCallIcon = R.drawable.ic_missed_call
        val largeIcon = BitmapFactory.decodeResource(context.resources, R.drawable.logo_sis_splash)

        val builder = NotificationCompat.Builder(context, "call_channel")
            .setSmallIcon(missedCallIcon)
            .setLargeIcon(largeIcon)
            .setContentTitle("Missed Video Call")
            .setContentText("You missed a call from $title")
            .setStyle(NotificationCompat.BigTextStyle().bigText("You missed a call from $title"))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MISSED_CALL)
            .setColor(ContextCompat.getColor(context, R.color.colorRed_30opct))

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "call_channel", "Call Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                enableLights(true)
                lightColor = Color.RED
                description = "Call notifications"
            }
            notificationManager.createNotificationChannel(channel)
        }
        notificationManager.notify(notificationId, builder.build())
    }
}

