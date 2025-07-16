package com.sisindia.ai.android.firebase;

import static com.sisindia.ai.android.constants.IntentConstants.IS_CALL_ACCEPTED;
import static com.sisindia.ai.android.constants.IntentConstants.NOTIFICATION_ID;
import static com.sisindia.ai.android.constants.IntentConstants.QUESTION_MASTER_ID;
import static com.sisindia.ai.android.constants.IntentConstants.VIDEO_CALL_SITE_ID;
import static com.sisindia.ai.android.constants.IntentConstants.VIDEO_CALL_TASK_ID;
import static com.sisindia.ai.android.constants.PrefConstants.FCM_TOKEN;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.droidcommons.preference.Prefs;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.google.gson.Gson;
import com.sisindia.ai.android.R;
import com.sisindia.ai.android.commons.NotificationMode;
import com.sisindia.ai.android.features.videocall.VncFullScreenActivity;
import com.sisindia.ai.android.room.dao.NotificationsDao;
import com.sisindia.ai.android.room.entities.NotificationDataEntity;

import javax.inject.Inject;
import javax.inject.Named;

import dagger.android.AndroidInjection;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class IopsMessagingService extends FirebaseMessagingService {

    private static final String channelId = "com.sisindia.ai.android.iops2.0";

    protected CompositeDisposable compositeDisposable = new CompositeDisposable();

    protected void addDisposable(Disposable disposable) {
        compositeDisposable.add(disposable);
    }

    public static final String ACTION_ACCEPT = "com.sisindia.ai.android.ACTION_ACCEPT";
    public static final String ACTION_REJECT = "com.sisindia.ai.android.ACTION_REJECT";

    @Inject
    @Named("@NotificationHandler")
    NotificationHandler notificationHandler;

    @Inject
    NotificationsDao notificationsDao;

    @Override
    public void onCreate() {
        AndroidInjection.inject(this);
        super.onCreate();
    }

    @Override
    public void handleIntent(@NonNull Intent intent) {
        super.handleIntent(intent);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        try {
            String notificationData = new Gson().toJson(remoteMessage.getData());
            Timber.e("Notification DATA %s", notificationData);
            NotificationDataEntity model = new Gson().fromJson(notificationData, NotificationDataEntity.class);

            if (model.getMode() != null && !model.getMode().isEmpty()) {
                if (Integer.parseInt(model.getMode()) == NotificationMode.VIDEO_CALL.getMode()) {
                    showIncomingCallNotification(this, model.getNotificationId(), model.getMessage(),
                            model.getNotificationMasterId(), model.getTaskId(), model.getSiteId());
                }
                insertNotificationToDB(model);
            }
            Timber.d("Notification DATA %s", notificationData);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onNewToken(@NonNull String s) {
        super.onNewToken(s);
        Prefs.putString(FCM_TOKEN, s);
    }

    private void insertNotificationToDB(NotificationDataEntity notificationMO) {
        addDisposable(notificationsDao.insert(notificationMO)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(i -> Timber.e("Notification is inserted successfully"), Timber::e));
    }

    private void showIncomingCallNotification(Context context, String id, String title, String masterId, String taskId, String siteId) {

        Intent acceptIntent = new Intent(this, VncFullScreenActivity.class)
                .putExtra(IS_CALL_ACCEPTED, true)
                .putExtra(QUESTION_MASTER_ID, masterId)
                .putExtra(VIDEO_CALL_TASK_ID, taskId)
                .putExtra(VIDEO_CALL_SITE_ID, siteId)
                .putExtra(NOTIFICATION_ID, id);
        acceptIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        Intent rejectIntent = new Intent(this, VncFullScreenActivity.class)
                .putExtra(IS_CALL_ACCEPTED, false)
                .putExtra(QUESTION_MASTER_ID, masterId)
                .putExtra(VIDEO_CALL_TASK_ID, taskId)
                .putExtra(VIDEO_CALL_SITE_ID, siteId)
                .putExtra(NOTIFICATION_ID, id);
        rejectIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent acceptPendingIntent = PendingIntent.getActivity(
                this, 1, acceptIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        PendingIntent rejectPendingIntent = PendingIntent.getActivity(
                this, 2, rejectIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent fullScreenIntent = new Intent(context, VncFullScreenActivity.class)
                .putExtra(IS_CALL_ACCEPTED, true)
                .putExtra(QUESTION_MASTER_ID, masterId)
                .putExtra(VIDEO_CALL_TASK_ID, taskId)
                .putExtra(VIDEO_CALL_SITE_ID, siteId)
                .putExtra(NOTIFICATION_ID, id);

        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, 3, fullScreenIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "call_channel")
                .setSmallIcon(R.drawable.ic_incoming_call)
                .setContentTitle("Incoming Video Call")
                .setContentText(title)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .addAction(R.drawable.ic_tick_mark, "Accept", acceptPendingIntent)
                .addAction(R.drawable.ic_cross, "Reject", rejectPendingIntent)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(false)
                .setOngoing(true)
                .setSound(null);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("call_channel", "Call Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Incoming call alerts");
//            channel.setImportance(NotificationManager.IMPORTANCE_HIGH);
            channel.setSound(null, null);
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            manager.createNotificationChannel(channel);
        }

        int notificationId = Integer.parseInt(id);
        manager.notify(notificationId, builder.build());
        RingtonePlayer.INSTANCE.play(this, notificationId, "NQC");
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (compositeDisposable.isDisposed()) {
            compositeDisposable.dispose();
            compositeDisposable.clear();
        }
    }

   /* private int getNotificationColor() {
        try {
            int[] colors = {getResources().getColor(R.color.colorChatBG),
                    getResources().getColor(R.color.colorStatusPending),
                    getResources().getColor(R.color.colorRed_30opct)};
            return colors[new Random().nextInt(3) - 1];
        } catch (Exception ignored) {
        }
        return 0;
    }*/
}