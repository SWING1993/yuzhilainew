package com.sharker.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

public class NetChangedReceiver extends BroadcastReceiver {

        private NetConnectChangedListener netConnectChangedListener;

        @Override
        public void onReceive(Context context, Intent intent) {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo mobNetInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);
            NetworkInfo wifiNetInfo = connectivityManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            //WIFI和移动网络均未连接
            //WIFI连接或者移动网络连接
            netConnectChangedListener.netConnectChanged(mobNetInfo.isConnected() || wifiNetInfo.isConnected());
        }

        public void setNetConnectedListener(NetConnectChangedListener netConnectChangedListener) {
            this.netConnectChangedListener = netConnectChangedListener;
        }

        public interface NetConnectChangedListener {
            void netConnectChanged(boolean isConnected);
        }
}
