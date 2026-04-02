package com.sharker.image.picker;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.view.CutterView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import butterknife.BindView;


public class ImageCropActivity extends BaseActivity {

    @BindView(R.id.cutter_view)
    CutterView cutterView;
    @BindView(R.id.ib_navigation)
    ImageButton ibNavigation;
    @BindView(R.id.ib_sure)
    ImageButton ibSure;
    @BindView(R.id.ib_rotate)
    ImageButton ibRotate;
    @BindView(R.id.ib_reset)
    ImageButton ibReset;

    private int currRotate = 0;

    @Override
    public int layout() {
        return R.layout.activity_image_crop;
    }

    protected void setStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.getDecorView()
                    .setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
    }

    @Override
    protected void init() {
        ibNavigation.setOnClickListener(v -> finish());
        cutterView.setSrc(getIntent().getStringExtra("uri"));
        ibSure.setOnClickListener(v -> {
            Bitmap result = cutterView.shutter();
            if (result == null) {
                return;
            }
            try {
                File file = File.createTempFile("cutter_result", ".jpg", getCacheDir());
                FileOutputStream fileStream = new FileOutputStream(file);
                result.compress(Bitmap.CompressFormat.JPEG, 100, fileStream);
                fileStream.flush();
                fileStream.close();
                Intent intent = getIntent();
                intent.putExtra("payload", file.getAbsolutePath());
                setResult(Activity.RESULT_OK, intent);
                finish();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        ibReset.setOnClickListener(v -> cutterView.reset());
        ibRotate.setOnClickListener(v -> {
            currRotate = (currRotate + 90) % 360;
            cutterView.rotate(currRotate);
        });
    }

}
