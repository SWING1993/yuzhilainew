package com.sharker.ui.main;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.microquation.linkedme.android.LinkedME;

/**
 * UriSchemeProcessActivity不继承基类，
 * 继承AppCompatActivity或者Activity（你的基类继承哪个Activity，此处也同基类一样继承相同的Activity）
 */
public class UriSchemeProcessActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(null);
        // 唤起自身
        Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
        assert intent != null;
        intent.setFlags(getIntent().getFlags());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (LinkedME.getInstance()!=null) {
            LinkedME.getInstance().setImmediate(true);
        }
        finish();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        // 请重写改方法并且设置该Activity的launchmode为singleTask
        super.onNewIntent(intent);
        setIntent(intent);
    }

}