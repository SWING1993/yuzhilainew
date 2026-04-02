package com.sharker.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

public class AppReceiver {
    private Context context;
    private OnBroadcastReceiveListener onBroadcastReceiveListener;
    private BroadcastReceiver receiver;

    public AppReceiver() {
    }

    public AppReceiver(Context ctx, String... actions) {
        this.context = ctx;
        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                Bundle bundle = intent.getExtras();
                if (onBroadcastReceiveListener != null) {
                    onBroadcastReceiveListener.receive(action, bundle);
                }
            }
        };
        IntentFilter filter = new IntentFilter();
        for (String action : actions) {
            filter.addAction(action);
        }
        LocalBroadcastManager.getInstance(ctx).registerReceiver(receiver, filter);
    }

    public void setOnReceiverListener(OnBroadcastReceiveListener listener) {
        this.onBroadcastReceiveListener = listener;
    }

    public static void sendToBroadcast(Context ctx, String action, Bundle bundle) {
        Intent intent = new Intent();
        intent.setAction(action);
        if (bundle != null) {
            intent.putExtras(bundle);
        }
        LocalBroadcastManager.getInstance(ctx).sendBroadcast(intent);
    }

    public void onDestroy() {
        if (context != null && receiver != null) {
            LocalBroadcastManager.getInstance(context).unregisterReceiver(receiver);
        }
        onBroadcastReceiveListener = null;
    }

}
