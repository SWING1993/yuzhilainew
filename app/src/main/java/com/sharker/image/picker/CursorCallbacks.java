package com.sharker.image.picker;

import android.database.Cursor;

public interface CursorCallbacks {

        void onCursorLoad(int type,Cursor cursor);

        void onCursorReset(int type);
    }