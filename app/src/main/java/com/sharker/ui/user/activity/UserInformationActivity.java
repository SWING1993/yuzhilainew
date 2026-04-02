package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.util.AppUtil;
import com.sharker.widget.TopBar;

import butterknife.BindView;
import butterknife.OnClick;

public class UserInformationActivity extends BaseActivity {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.iv_head)
    ImageView ivHead;
    @BindView(R.id.tv_name)
    TextView tvName;
    @BindView(R.id.tv_phone)
    TextView tvPhone;
//    @BindView(R.id.tv_label)
//    TextView tvLabel;

    public static void launch(Context context, String userId,
                              String userNickname,
                              String userAvatar,
                              String userTel) {
//                              int vipLevel) {
        Intent intent = new Intent(context, UserInformationActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("userNickname", userNickname);
        intent.putExtra("userAvatar", userAvatar);
        intent.putExtra("userTel", userTel);
//        intent.putExtra("vipLevel", vipLevel);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_user_information;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.person_info))
                .setNavigationOnClickListener(v -> finish());
        tvName.setText(getIntent().getStringExtra("userNickname"));
        tvPhone.setText(getIntent().getStringExtra("userTel"));
        new ImageLoaderImpl().loadImage(this,
                AppUtil.unitUrl(getIntent().getStringExtra("userAvatar")),
                new ImageLoaderOptions.Builder()
                        .placeholder(R.mipmap.icon_default_avatar)
                        .error(R.mipmap.icon_default_avatar)
                        .circle()
                        .build())
                .into(ivHead);
//        int vipLevel = getIntent().getIntExtra("vipLevel", 0);
//        if (vipLevel == 1) {
//            tvLabel.setVisibility(View.VISIBLE);
//            tvLabel.setText(getString(R.string.skill_card));
//        } else if (vipLevel == 2) {
//            tvLabel.setVisibility(View.VISIBLE);
//            tvLabel.setText(getString(R.string.big_card));
//        } else {
//            tvLabel.setVisibility(View.GONE);
//        }
    }

    @OnClick({R.id.tv_order_card, R.id.tv_order_book, R.id.tv_order_live,
            R.id.tv_user_history, R.id.tv_consumption_statistics, R.id.tv_test_history,
    R.id.tv_test_lecture})
    public void onClick(View view) {
        String userId = getIntent().getStringExtra("userId");
        switch (view.getId()) {
            case R.id.tv_order_card:
                OrderTypesActivity.launch(this, userId, 1);
                break;
            case R.id.tv_order_book:
                OrderTypesActivity.launch(this, userId, 2);
                break;
            case R.id.tv_order_live:
                OrderTypesActivity.launch(this, userId, 4);
                break;
            case R.id.tv_user_history:
                UserHistoryActivity.launch(this, userId);
                break;
            case R.id.tv_consumption_statistics:
                ConsumptionStatisticsActivity.launch(this, userId);
                break;
            case R.id.tv_test_lecture:
                OrderTypesActivity.launch(this, userId, 11);
                break;
            case R.id.tv_test_history:
                TestHistoryActivity.launch(this, userId);
                break;
        }
    }
}
