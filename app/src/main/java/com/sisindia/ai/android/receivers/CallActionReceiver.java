package com.sisindia.ai.android.receivers;

import static com.sisindia.ai.android.constants.IntentConstants.IS_CALL_ACCEPTED;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.sisindia.ai.android.features.videocall.VideoCallActivityV2;
import com.sisindia.ai.android.firebase.IopsMessagingService;

public class CallActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (IopsMessagingService.ACTION_ACCEPT.equals(intent.getAction())) {
            Intent i = new Intent(context, VideoCallActivityV2.class)
                    .putExtra(IS_CALL_ACCEPTED, true);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(i);
        } else {
            Intent i = new Intent(context, VideoCallActivityV2.class)
                    .putExtra(IS_CALL_ACCEPTED, false);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            context.startActivity(i);
        }
    }
}

