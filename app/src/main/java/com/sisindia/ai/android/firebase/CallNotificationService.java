package com.sisindia.ai.android.firebase;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.sisindia.ai.android.R;
import com.sisindia.ai.android.features.videocall.VideoCallActivityV2;
import com.sisindia.ai.android.receivers.CallActionReceiver;

public class CallNotificationService extends Service {

    public static final String ACTION_ACCEPT = "com.yourapp.ACTION_ACCEPT";
    public static final String ACTION_REJECT = "com.yourapp.ACTION_REJECT";
    private Ringtone ringtone;
    private MediaPlayer mediaPlayer;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String notificationId = intent.getStringExtra("NOTIF_ID");
        String callerName = intent.getStringExtra("CALLER_NAME");
//        String videoUrl = intent.getStringExtra("VIDEO_URL");
//        String meetingRoom = intent.getStringExtra("MEETING_ROOM");

        showCallNotification(notificationId, callerName);
//        startRinging();
        stopSelfAfterTimeout(); // Stop after 60 seconds

        return START_NOT_STICKY;
    }

    /*private void showCallNotification(String id, String title) {
        Intent acceptIntent = new Intent(this, CallActionReceiver.class)
                .setAction(ACTION_ACCEPT);
//                .putExtra("VIDEO_URL", videoUrl)
//                .putExtra("MEETING_ROOM", meetingRoom);

        Intent rejectIntent = new Intent(this, CallActionReceiver.class)
                .setAction(ACTION_REJECT);

        @SuppressLint("LaunchActivityFromNotification")
        PendingIntent acceptPendingIntent = PendingIntent.getBroadcast(this, 1, acceptIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent rejectPendingIntent = PendingIntent.getBroadcast(this, 2, rejectIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        @SuppressLint("LaunchActivityFromNotification")
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "call_channel")
                .setSmallIcon(R.drawable.ic_app_notification)
                .setContentTitle("Incoming Call")
                .setContentText(title)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .addAction(R.drawable.ic_tick_mark, "Accept", acceptPendingIntent)
                .addAction(R.drawable.ic_cross, "Reject", rejectPendingIntent)
                .setFullScreenIntent(acceptPendingIntent, true)
                .setAutoCancel(false)
                .setOngoing(true);

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("call_channel", "Call Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(null, null); // handled by ringtone
            manager.createNotificationChannel(channel);
        }

        startForeground(Integer.parseInt(id), builder.build());
    }*/

    private void showCallNotification(String id, String title) {
        Intent acceptIntent = new Intent(this, CallActionReceiver.class)
                .setAction(ACTION_ACCEPT);

        Intent rejectIntent = new Intent(this, CallActionReceiver.class)
                .setAction(ACTION_REJECT);

        PendingIntent acceptPendingIntent = PendingIntent.getBroadcast(this, 1, acceptIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent rejectPendingIntent = PendingIntent.getBroadcast(this, 2, rejectIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // This intent opens your activity when user taps notification or Accept button
//        Intent fullScreenIntent = new Intent(this, VideoCallActivity.class);
        Intent fullScreenIntent = new Intent(this, VideoCallActivityV2.class);
        fullScreenIntent.putExtra("CALL_ID", id);
        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(this, 3, fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "call_channel")
                .setSmallIcon(R.drawable.ic_app_notification)
                .setContentTitle("Incoming Call")
                .setContentText(title)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .addAction(R.drawable.ic_tick_mark, "Accept", acceptPendingIntent)
                .addAction(R.drawable.ic_cross, "Reject", rejectPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(false)
                .setOngoing(true)
                .setSound(null); // We will handle ringtone manually

        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("call_channel", "Call Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(null, null); // Disable default sound - we play ringtone separately
            manager.createNotificationChannel(channel);
        }

        manager.notify(Integer.parseInt(id), builder.build());

        // Play ringtone manually (looping)
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE));
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        }
    }


    private void startRinging() {
        Uri ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        ringtone = RingtoneManager.getRingtone(this, ringtoneUri);
        ringtone.play();
    }

    private void stopRinging() {
        /*if (ringtone != null && ringtone.isPlaying()) {
            ringtone.stop();
        }*/


        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void stopSelfAfterTimeout() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            stopRinging();
            stopSelf();
        }, 60 * 1000L);
    }

    @Override
    public void onDestroy() {
        stopRinging();
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
