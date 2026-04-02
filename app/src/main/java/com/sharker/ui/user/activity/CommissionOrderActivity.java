package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.user.Order;
import com.sharker.ui.user.adapter.CommissionOrderAdapter;
import com.sharker.util.AmountUtils;
import com.sharker.view.ListPopupView;
import com.sharker.widget.AttachPopupView;
import com.sharker.widget.TopBar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

public class CommissionOrderActivity extends BaseActivity {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tv_time)
    TextView tvTime;
    @BindView(R.id.tv_screen)
    TextView tvScreen;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.tv_total_num)
    TextView tvTotalNum;
    @BindView(R.id.tv_total_price)
    TextView tvTotalPrice;

    public static void launch(Context context,
                              ArrayList<Order> orders,
                              String time,
                              int type) {
        Intent intent = new Intent(context, CommissionOrderActivity.class);
        intent.putExtra("orders", orders);
        intent.putExtra("time", time);
        intent.putExtra("type", type);
        context.startActivity(intent);
    }

    private CommissionOrderAdapter adapter;
    private ListPopupView mListPopupView;
    private ArrayList<Order> orders;

    @Override
    public int layout() {
        return R.layout.activity_commission_order;
    }

    @Override
    protected void init() {
        orders = getIntent().getParcelableArrayListExtra("orders");
        int type = getIntent().getIntExtra("type", 0);
        String time = getIntent().getStringExtra("time");
        String title = "";
        switch (type) {
            case 0:
            default:
                onBackPressed();
                break;
            case 1:
                title = getString(R.string.card_order);
                tvScreen.setVisibility(View.VISIBLE);
                tvScreen.setText(getString(R.string.total));
                break;
            case 2:
                title = getString(R.string.live_order);
                tvScreen.setVisibility(View.GONE);
                break;
        }
        topBar.setTitle(title)
                .setNavigationOnClickListener(v -> onBackPressed());
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CommissionOrderAdapter();
        adapter.setEmptyView(R.layout.layout_no_data1, (ViewGroup) rv.getParent());
        rv.setAdapter(adapter);

        tvTime.setText(time);
        if (orders != null) {
            tvTotalNum.setText(String.format("共%s单", orders.size()));
            int totalFee = 0;
            for (Order order : orders) {
                totalFee += order.getTotalFee();
            }
            tvTotalPrice.setText(String.format("￥%s", AmountUtils.changeF2Y(totalFee)));
        } else {
            tvTotalNum.setText(String.format("共%s单", 0));
            tvTotalPrice.setText(String.format("￥%s", 0));
        }
        adapter.setNewData(orders);
    }

    @OnClick(R.id.tv_screen)
    void screen(View view) {
        if (mListPopupView == null) {
            mListPopupView = new ListPopupView(this);
            mListPopupView.setAnchor(tvScreen);
            mListPopupView.setOnItemClickListener(description -> {
                tvScreen.setText(description);
                if (getString(R.string.skill_card).equals(description)) {
                    filterData("1");
                } else if (getString(R.string.big_card).equals(description)) {
                    filterData("2");
                } else {
                    filterData("0");
                }
            });
            mListPopupView.setCallback(new AttachPopupView.SimpleCallback() {
                @Override
                public void onShow() {
                    tvScreen.setSelected(true);
                }

                @Override
                public void onDismiss() {
                    tvScreen.setSelected(false);
                }
            });
        }
        if (tvScreen.isSelected()) {
            mListPopupView.dismiss();
        } else {
            mListPopupView.setUIData(
                    Arrays.asList(getString(R.string.total),
                            getString(R.string.skill_card),
                            getString(R.string.big_card)));
            mListPopupView.show();
        }
    }

    private void filterData(String type) {
        if ("0".equals(type)) {
            adapter.setNewData(orders);
            return;
        }
        List<Order> newOrders = new ArrayList<>();
        for (Order order : orders) {
            if (1 == order.getProductType() && type.equals(order.getProductId())) {
                newOrders.add(order);
            }
        }
        adapter.setNewData(newOrders);
    }

}
