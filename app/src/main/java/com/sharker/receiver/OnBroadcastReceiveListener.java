package com.sharker.receiver;

import android.os.Bundle;

public interface OnBroadcastReceiveListener {
    void receive(String action, Bundle b);
}
