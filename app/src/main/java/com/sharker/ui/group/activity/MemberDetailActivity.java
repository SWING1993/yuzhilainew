package com.sharker.ui.group.activity;

import android.content.Context;
import android.content.Intent;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.app.Constant;
import com.sharker.base.BaseActivity;
import com.sharker.bean.group.GroupMember;
import com.sharker.bean.pay.AlipayInfo;
import com.sharker.bean.pay.PayParams;
import com.sharker.bean.pay.WXpayInfo;
import com.sharker.image.loader.ImageLoaderImpl;
import com.sharker.image.loader.ImageLoaderOptions;
import com.sharker.receiver.AppReceiver;
import com.sharker.ui.common.pay.OrderContract;
import com.sharker.ui.common.pay.OrderPresenter;
import com.sharker.ui.lesson.adapter.CoursePlayAdapter;
import com.sharker.ui.shop.activity.PaySuccessActivity;
import com.sharker.util.AliPayUtils;
import com.sharker.util.AppUtil;
import com.sharker.util.CheckLoginUtils;
import com.sharker.util.ToastUtils;
import com.sharker.util.WxPayUtils;
import com.sharker.view.ChoosePayTypeDialog;
import com.sharker.widget.TopBar;

import butterknife.BindView;
import butterknife.OnClick;

public class MemberDetailActivity extends BaseActivity implements OrderContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.avatar)
    ImageView avatar;
    @BindView(R.id.name)
    TextView name;
    @BindView(R.id.tel)
    TextView tel;
    @BindView(R.id.tv_buy)
    TextView tvBuy;
    @BindView(R.id.rv)
    RecyclerView rv;

    private OrderPresenter orderPresenter;
    private AppReceiver receiver;
    private PayParams params;

    public static void launch(Context context, GroupMember member) {
        Intent intent = new Intent(context, MemberDetailActivity.class);
        intent.putExtra("member", member);
//        intent.putExtra("groupLeaderId", groupLeaderId);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_member_detail;
    }

    @Override
    protected void init() {
        topBar.setTitle(getString(R.string.member_info))
                .setNavigationOnClickListener(v -> onBackPressed());
        GroupMember member = getIntent().getParcelableExtra("member");
//        String groupLeaderId = getIntent().getStringExtra("groupLeaderId");
        if (member == null) {
            return;
        }
        new ImageLoaderImpl().loadImage(this,
                AppUtil.unitUrl(member.getGroupMemberAvatar()),
                new ImageLoaderOptions.Builder()
                        .circle().build())
                .into(avatar);
        name.setText(member.getGroupMemberNickname());
        tel.setText(member.getGroupMemberTel());
        rv.setLayoutManager(new LinearLayoutManager(this));
        CoursePlayAdapter adapter = new CoursePlayAdapter();
        rv.setAdapter(adapter);
        adapter.setNewData(member.getAlbumPlayHistoryList());

        //如果被查看者是会员、是查看者自己，或者查看者不是小组管理员---->隐藏
//        if (member.getGroupMemberVipType() != 0 || TextUtils.equals(member.getGroupMemberId(), userInfo == null ? "" : userInfo.getUserId()) || !TextUtils.equals(groupLeaderId, userInfo == null ? "" : userInfo.getUserId())) {
//            tvBuy.setVisibility(View.GONE);
//        } else {
//            tvBuy.setVisibility(View.VISIBLE);
//        }

        orderPresenter = new OrderPresenter(this);
        receiver = new AppReceiver(this, Constant.ACTION_WX_PAY_SUCCESS);
        receiver.setOnReceiverListener((action, b) -> {
            if (Constant.ACTION_WX_PAY_SUCCESS.equals(action)) {
                PaySuccessActivity.launch(MemberDetailActivity.this, params.getProductType());
            }
        });
    }

    @OnClick(R.id.tv_buy)
    public void onClick() {
        if (CheckLoginUtils.isLogout(this)) {
            return;
        }
        GroupMember member = getIntent().getParcelableExtra("member");
        if (member == null) {
            return;
        }
        params = new PayParams("1", "1", member.getGroupMemberId());
        ChoosePayTypeDialog dialog = new ChoosePayTypeDialog(this);
        dialog.setAliPaySelected(v -> {
            orderPresenter.order(this, "alipay_APP", params);
            dialog.dismiss();
        }).setWxPaySelected(v -> {
            orderPresenter.order(this, "wxPay_APP", params);
            dialog.dismiss();
        }).show();
    }

    @Override
    public void orderSuccess(AlipayInfo order) {
        if (order == null) {
            return;
        }
        AliPayUtils.toPay(this, order.getPayParam(), new AliPayUtils.AliPayCallback() {
            @Override
            public void onSuccess() {
                ToastUtils.show(MemberDetailActivity.this, "支付成功");
                PaySuccessActivity.launch(MemberDetailActivity.this, params.getProductType());
                finish();
            }

            @Override
            public void onError(String error) {
                ToastUtils.show(MemberDetailActivity.this, error);
            }
        });
    }

    @Override
    public void orderSuccess(WXpayInfo order) {
        if (order != null) {
            WxPayUtils.toWXPayNotSign(this, order.getPayParam());
        }
    }

    @Override
    public void orderFail(String msg) {
        ToastUtils.show(this, msg);
    }

    @Override
    protected void onDestroy() {
        orderPresenter.detach();
        receiver.onDestroy();
        super.onDestroy();
    }
}
