package com.sharker.ui.user.fragment;

import android.graphics.Color;
import android.view.View;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.other.PieChartEntity;
import com.sharker.bean.user.Bonus;
import com.sharker.bean.user.Order;
import com.sharker.ui.common.dialog.MonthSelectFragment;
import com.sharker.ui.user.activity.CommissionOrderActivity;
import com.sharker.ui.user.activity.RulerActivity;
import com.sharker.util.AmountUtils;
import com.sharker.util.DateUtils;
import com.sharker.view.PieChartView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * A simple {@link Fragment} subclass.
 */
public class StatisticsFragment extends BaseFragment implements StatisticsContract.View {
    @BindView(R.id.tv_time)
    TextView tvTime;
    @BindView(R.id.tv_desc_total)
    TextView tvDescTotal;
    @BindView(R.id.tv_total)
    TextView tvTotal;
    @BindView(R.id.tv_desc_order)
    TextView tvDescOrder;
    @BindView(R.id.tv_order)
    TextView tvOrder;
    @BindView(R.id.chart)
    PieChartView chart;
    @BindView(R.id.tv_no_data)
    TextView tvNoData;

    private int year, month;
    private MonthSelectFragment monthSelectFragment;
    private StatisticsPresenter presenter;
    private Bonus bonus;

    public StatisticsFragment() {
        // Required empty public constructor
    }

    public static StatisticsFragment newInstance() {
        return new StatisticsFragment();
    }

    @Override
    public int layout() {
        return R.layout.fragment_statistics;
    }

    @Override
    protected void init() {
        presenter = new StatisticsPresenter(this);
        monthSelectFragment = MonthSelectFragment.getInstance(false);
        monthSelectFragment.setOnEventComingListener(new MonthSelectFragment.OnEventComingListener() {
            @Override
            public void onDismiss() {
                tvTime.setSelected(false);
            }

            @Override
            public void onDateConfirm(int year, Integer month) {
                StatisticsFragment.this.year = year;
                StatisticsFragment.this.month = month;
                tvTime.setText(String.format("%s年%s月", year, month));
                getData();
            }
        });
        Calendar calendar = Calendar.getInstance();
        year = calendar.get(Calendar.YEAR);
        month = calendar.get(Calendar.MONTH) + 1;
        tvTime.setText(String.format("%s年%s月", year, month));
        tvDescTotal.setText(getString(R.string.total_sales));
        tvDescOrder.setText(getString(R.string.commission));
        chart.setOnQuadrantClickListener(type -> {
            if (bonus == null) {
                return;
            }
            if (getString(R.string.card_order).equals(type)) {
                CommissionOrderActivity.launch(supportActivity,
                        (ArrayList<Order>) bonus.getMonthlyVipOrderList(),
                        String.format("%s年%s月", year, month),
                        1);
            } else if (getString(R.string.live_order).equals(type)) {
                CommissionOrderActivity.launch(supportActivity,
                        (ArrayList<Order>) bonus.getMonthlyLiveOrderList(),
                        String.format("%s年%s月", year, month),
                        2);
            }
        });
        getData();
    }

    private void getData() {
        presenter.getBonus(this, year + "-" + DateUtils.formatTime(month));
    }

    @OnClick(R.id.tv_time)
    void selectTime() {
        tvTime.setSelected(true);
        monthSelectFragment.show(getChildFragmentManager(), year, month);
    }

    @OnClick({R.id.tv_desc_order, R.id.tv_ruler})
    void toRuler(View view) {
        RulerActivity.launch(supportActivity, 2);
    }

    @Override
    public void getSuccess(Bonus bonus) {
        this.bonus = bonus;
        tvTotal.setText(String.format("￥%s", AmountUtils.changeF2Y(bonus.getMonthlyPerformance())));
        tvOrder.setText(String.format("￥%s", AmountUtils.changeF2Y(bonus.getTotalBonus())));
        if (bonus.getMonthlyPerformance() <= 0) {
            tvNoData.setVisibility(View.VISIBLE);
        } else {
            tvNoData.setVisibility(View.GONE);
        }
        List<PieChartEntity> mData = new ArrayList<>(2);
        if (bonus.getMonthlyVipPerformance() != 0) {
            PieChartEntity entity = new PieChartEntity(getString(R.string.card_order),
                    String.format("￥%s", AmountUtils.changeF2Y(bonus.getMonthlyVipPerformance())),
                    (float) bonus.getMonthlyVipPerformance() / bonus.getMonthlyPerformance(),
                    Color.parseColor("#f2aa1c"));
            mData.add(entity);
        }
        if (bonus.getMonthlyLivePerformance() != 0) {
            PieChartEntity entity = new PieChartEntity(getString(R.string.live_order),
                    String.format("￥%s", AmountUtils.changeF2Y(bonus.getMonthlyLivePerformance())),
                    (float) bonus.getMonthlyLivePerformance() / bonus.getMonthlyPerformance(),
                    Color.parseColor("#1da1a4"));
            mData.add(entity);
        }
        chart.setData(mData);
    }

    @Override
    public void getFailure(int code, String message) {
        tvTotal.setText("--");
        tvOrder.setText("--");
        chart.setData(null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        presenter.detach();
    }
}
