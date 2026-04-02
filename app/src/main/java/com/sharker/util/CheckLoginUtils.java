package com.sharker.util;

import android.content.Context;
import android.content.Intent;

import com.sharker.app.PersistentStorage;
import com.sharker.ui.LoginInActivity;

public class CheckLoginUtils {

    public static boolean isLogout(Context context) {
        if (PersistentStorage.INSTANCE.getUserToken().isEmpty()) {
            context.startActivity(new Intent(context, LoginInActivity.class));
            return true;
        }
        return false;
    }
}
