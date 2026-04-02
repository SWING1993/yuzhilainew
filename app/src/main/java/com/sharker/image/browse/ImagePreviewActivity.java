package com.sharker.image.browse;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.ViewPager;

import com.sharker.R;
import com.sharker.base.BaseActivity;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import timber.log.Timber;

public class ImagePreviewActivity extends BaseActivity {

    @BindView(R.id.viewPager)
    ViewPager viewPager;
    @BindView(R.id.tv_indicator)
    TextView tvIndicator;
    @BindView(R.id.imgCloseButton)
    ImageButton imgCloseButton;
    @BindView(R.id.img_download)
    ImageButton imgDownload;
    @BindView(R.id.rootView)
    RelativeLayout rootView;

    private List<String> imageInfoList;
    private int currentItem;

    public static void launch(@NonNull Activity activity, ArrayList<String> mData, String index) {
        Intent intent = new Intent(activity, ImagePreviewActivity.class);
        intent.putExtra("data", mData);
        intent.putExtra("index", index);
//        intent.putExtra("is_share", view != null);
//        if (view == null) {
        activity.startActivity(intent);
        activity.overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
//        } else {
//        activity.startActivity(intent,
//                ActivityOptionsCompat.makeSceneTransitionAnimation(activity, view,
//                        activity.getString(R.string.share_anim_transition1))
//                        .toBundle());
//        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            //设置坚屏 一定要放到try catch里面，否则会崩溃
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        } catch (Exception e) {
            Timber.e(e);
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    public int layout() {
        return R.layout.activity_image_preview;
    }

    @Override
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
        imageInfoList = getIntent().getStringArrayListExtra("data");
        if (null == imageInfoList || imageInfoList.size() == 0) {
            onBackPressed();
            return;
        }
         String data= getIntent().getStringExtra("index");
        currentItem=imageInfoList.indexOf(data);
        if (imageInfoList.size() > 1) {
            tvIndicator.setVisibility(View.VISIBLE);
        } else {
            tvIndicator.setVisibility(View.GONE);
        }
        //隐藏下载按钮
        imgDownload.setVisibility(View.GONE);
        //显示关闭按钮
        imgCloseButton.setVisibility(View.VISIBLE);
        // 更新进度指示器
        tvIndicator.setText(String.format("%s/%s", currentItem + 1, imageInfoList.size()));

        ImagePreviewAdapter imagePreviewAdapter = new ImagePreviewAdapter(this, imageInfoList);
        viewPager.setAdapter(imagePreviewAdapter);
        viewPager.setCurrentItem(currentItem);
        viewPager.addOnPageChangeListener(callback);
        imagePreviewAdapter.setOnDragAlphaChangedListener(dimen -> {
            int colorId = convertPercentToBlackAlphaColor(dimen);
            if (rootView != null) {
                rootView.setBackgroundColor(colorId);
            }
            if (tvIndicator != null && imgCloseButton != null) {
                if (dimen >= 1) {
                    tvIndicator.setVisibility(View.VISIBLE);
                    imgCloseButton.setVisibility(View.VISIBLE);
                } else {
                    tvIndicator.setVisibility(View.GONE);
                    imgCloseButton.setVisibility(View.GONE);
                }
            }
        });
        imagePreviewAdapter.setOnDragFinishListener(v -> onBackPressed());
    }

    private ViewPager.OnPageChangeListener callback = new ViewPager.OnPageChangeListener() {
        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

        }

        @Override
        public void onPageSelected(int position) {
            currentItem = position;
            // 更新进度指示器
            tvIndicator.setText(String.format("%s/%s", currentItem + 1, imageInfoList.size()));
        }

        @Override
        public void onPageScrollStateChanged(int state) {

        }
    };

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    public int convertPercentToBlackAlphaColor(float percent) {
        percent = Math.min(1, Math.max(0, percent));
        int intAlpha = (int) (percent * 255);
        String stringAlpha = Integer.toHexString(intAlpha).toLowerCase();
        String color = "#" + (stringAlpha.length() < 2 ? "0" : "") + stringAlpha + "000000";
        return Color.parseColor(color);
    }

    @OnClick(R.id.imgCloseButton)
    public void onClick(View v) {
        onBackPressed();
    }

    @Override
    protected void onDestroy() {
        viewPager.removeOnPageChangeListener(callback);
        callback = null;
        super.onDestroy();
    }

}