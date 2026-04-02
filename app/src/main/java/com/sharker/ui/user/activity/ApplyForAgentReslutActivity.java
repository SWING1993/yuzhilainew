package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import androidx.constraintlayout.widget.Group;
import androidx.core.content.ContextCompat;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.user.ApplyForAgentResult;
import com.sharker.http.HttpApi;
import com.sharker.ui.main.H5Activity;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import butterknife.BindView;
import butterknife.OnClick;

public class ApplyForAgentReslutActivity extends BaseActivity implements
        ApplyForAgentContract.View, ApplyStatusContract.View {
    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.group1)
    Group group1;
    @BindView(R.id.group2)
    Group group2;
    @BindView(R.id.tv_examine)
    TextView tvExamine;
    @BindView(R.id.tv_submit)
    TextView tvSubmit;
    @BindView(R.id.tv_submit_desc)
    TextView tvSubmitDesc;
    @BindView(R.id.tv_submit_time)
    TextView tvSubmitTime;
    @BindView(R.id.sure)
    TextView sure;

    private ApplyForAgentPresenter applyPresenter;
    private ApplyStatusPresenter applyStatusPresenter;

    /**
     * @param context 上下文
     * @param type    0：申请，1：申请状态
     */
    public static void launch(Context context, int type) {
        context.startActivity(new Intent(context, ApplyForAgentReslutActivity.class)
                .putExtra("type", type));
    }

    @Override
    public int layout() {
        return R.layout.activity_apply_for_agent_reslut;
    }

    @Override
    protected void init() {
        int type = getIntent().getIntExtra("type", 0);
        applyPresenter = new ApplyForAgentPresenter(this);
        if (type == 0) {
            applyPresenter.apply(this);
        } else {
            applyStatusPresenter = new ApplyStatusPresenter(this);
            applyStatusPresenter.getApplyStatus(this);
        }
        topBar.setTitle(getString(R.string.info_status))
                .setNavigationOnClickListener(v -> onBackPressed());
    }

    @OnClick(R.id.sure)
    void onViewClick() {
        applyPresenter.cancelApply(this);
    }

    @Override
    public void applySuccess() {
        tvSubmit.setText(getString(R.string.info_submit_success));
        tvSubmitDesc.setText(getString(R.string.please_wait_examine));
    }

    @Override
    public void applyFailure() {
        tvSubmit.setText(getString(R.string.info_submit_fail));
        tvSubmitDesc.setText(getString(R.string.please_test_again));
    }

    @Override
    public void getSuccess(ApplyForAgentResult result) {
        switch (result.getAgentStatus()) {
            case -2://尚未申请
                H5Activity.launch(this, HttpApi.AGENT_AGREEMENT);
                finish();
                break;
            case -1://已拒绝
                group1.setVisibility(View.VISIBLE);
                group2.setVisibility(View.VISIBLE);
                tvSubmitTime.setText(result.getCreateTime());
                sure.setVisibility(View.VISIBLE);
                break;
            case 0://待审核
                group2.setVisibility(View.VISIBLE);
                tvExamine.setTextColor(ContextCompat.getColor(this, R.color.main_color));
                tvSubmitTime.setText(result.getCreateTime());
                break;
            case 1://申请通过
                startActivity(new Intent(this, PersonalBackActivity.class));
                finish();
                break;
        }
    }

    @Override
    public void getFailure(String msg) {
        tvSubmit.setText(getString(R.string.error_apply_status));
        tvSubmitDesc.setText(getString(R.string.please_test_again));
    }

    @Override
    public void cancelSuccess() {
        H5Activity.launch(this, HttpApi.AGENT_AGREEMENT);
        finish();
    }

    @Override
    public void cancelFailure(String msg) {
        ToastUtils.show(this, msg);
    }

    @Override
    protected void onDestroy() {
        if (applyStatusPresenter != null) {
            applyStatusPresenter.detach();
        }
        if (applyPresenter != null) {
            applyPresenter.detach();
        }
        super.onDestroy();
    }
}