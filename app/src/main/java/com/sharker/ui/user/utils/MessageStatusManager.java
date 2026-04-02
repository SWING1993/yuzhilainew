package com.sharker.ui.user.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class MessageStatusManager {

    private static final String PREFS_FILE = "message_status_prefs";
    private static final String KEY_LAST_READ_TIME = "last_read_time";

    private Context context;
    private SharedPreferences prefs;

    public MessageStatusManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE);
    }

    public void setMessageRead(String messageId) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong(getMessageKey(messageId), System.currentTimeMillis());
        editor.apply();
    }

    public boolean isMessageUnread(String messageId) {
        long lastReadTime = prefs.getLong(getMessageKey(messageId), 0);
        return lastReadTime == 0 || System.currentTimeMillis() > lastReadTime;
    }

    private String getMessageKey(String messageId) {
        return KEY_LAST_READ_TIME + "." + messageId;
    }
}