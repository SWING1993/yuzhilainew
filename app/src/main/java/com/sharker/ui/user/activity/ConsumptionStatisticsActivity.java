package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.widget.TextView;

import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.other.PieChartEntity;
import com.sharker.bean.user.Consumption;
import com.sharker.ui.common.dialog.MonthSelectFragment;
import com.sharker.util.AmountUtils;
import com.sharker.util.DateUtils;
import com.sharker.view.PieChartView;
import com.sharker.widget.TopBar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

public class ConsumptionStatisticsActivity extends BaseActivity implements
        ConsumptionContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.tv_time)
    TextView tvTime;
    @BindView(R.id.tv_desc_total)
    TextView tvDescTotal;
    @BindView(R.id.tv_total)
    TextView tvTotal;
    @BindView(R.id.chart)
    PieChartView chart;

    private String userId;
    private int year, month;
    private MonthSelectFragment monthSelectFragment;
    private ConsumptionPresenter presenter;

    public static void launch(Context context, String userId) {
        context.startActivity(new Intent(context, ConsumptionStatisticsActivity.class)
                .putExtra("userId", userId));
    }

    @Override
    public int layout() {
        return R.layout.activity_consumption_statistics;
    }

    @Override
    protected void init() {
        presenter = new ConsumptionPresenter(this);
        topBar.setTitle(getString(R.string.consumption_statistics))
                .setNavigationOnClickListener(v -> onBackPressed());

        monthSelectFragment = MonthSelectFragment.getInstance(false);
        monthSelectFragment.setOnEventComingListener(new MonthSelectFragment.OnEventComingListener() {
            @Override
            public void onDismiss() {
                tvTime.setSelected(false);
            }

            @Override
            public void onDateConfirm(int year, Integer month) {
                ConsumptionStatisticsActivity.this.year = year;
                ConsumptionStatisticsActivity.this.month = month;
                tvTime.setText(String.format("%s年%s月", year, month));
                getData();
            }
        });
        Calendar calendar = Calendar.getInstance();
        year = calendar.get(Calendar.YEAR);
        month = calendar.get(Calendar.MONTH) + 1;
        tvTime.setText(String.format("%s年%s月", year, month));
        tvDescTotal.setText(getString(R.string.total_sales));

        userId = getIntent().getStringExtra("userId");
        getData();
    }

    private void getData() {
        presenter.getData(this, userId, year + "-" + DateUtils.formatTime(month));
    }

    @OnClick(R.id.tv_time)
    void selectTime() {
        tvTime.setSelected(true);
        monthSelectFragment.show(getSupportFragmentManager(), year, month);
    }

    @Override
    public void getSuccess(Consumption consumption) {
        tvTotal.setText(String.format("￥%s", AmountUtils.changeF2Y(consumption.getMonthlyTotalAmount())));

        List<PieChartEntity> mData = new ArrayList<>(4);
        if (consumption.getMonthlyVipAmount() != 0) {
            PieChartEntity entity = new PieChartEntity(getString(R.string.card_order),
                    String.format("￥%s", AmountUtils.changeF2Y(consumption.getMonthlyVipAmount())),
                    (float) consumption.getMonthlyVipAmount() / consumption.getMonthlyTotalAmount(),
                    Color.parseColor("#f2aa1c"));
            mData.add(entity);
        }
        if (consumption.getMonthlyBookAmount() != 0) {
            PieChartEntity entity = new PieChartEntity(getString(R.string.book_order),
                    String.format("￥%s", AmountUtils.changeF2Y(consumption.getMonthlyBookAmount())),
                    (float) consumption.getMonthlyBookAmount() / consumption.getMonthlyTotalAmount(),
                    Color.parseColor("#4bb25c"));
            mData.add(entity);
        }
        if (consumption.getMonthlyLiveAmount() != 0) {
            PieChartEntity entity = new PieChartEntity(getString(R.string.live_order),
                    String.format("￥%s", AmountUtils.changeF2Y(consumption.getMonthlyLiveAmount())),
                    (float) consumption.getMonthlyLiveAmount() / consumption.getMonthlyTotalAmount(),
                    Color.parseColor("#1da1a4"));
            mData.add(entity);
        }
        if (consumption.getMonthlyOtherAmount() != 0) {
            PieChartEntity entity = new PieChartEntity(getString(R.string.other_order),
                    String.format("￥%s", AmountUtils.changeF2Y(consumption.getMonthlyOtherAmount())),
                    (float) consumption.getMonthlyOtherAmount() / consumption.getMonthlyTotalAmount(),
                    Color.parseColor("#dadada"));
            mData.add(entity);
        }
        chart.setData(mData);
    }

    @Override
    public void getFailure(int code, String message) {
        tvTotal.setText("--");
        chart.setData(null);
    }

    @Override
    public void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
