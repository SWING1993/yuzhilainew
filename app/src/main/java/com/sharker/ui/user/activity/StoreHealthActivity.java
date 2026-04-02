package com.sharker.ui.user.activity;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.ListPopupWindow;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.sharker.R;
import com.sharker.bean.user.StoreData;
import com.sharker.ui.common.dialog.MonthSelectFragment;
import com.sharker.ui.user.adapter.StoreHealthAdapter;
import com.sharker.util.DensityUtils;
import com.sharker.util.StatusBarUtil;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

public class StoreHealthActivity extends AppCompatActivity implements StoreHealthContract.View {
    private StoreHealthPresenter presenter;
    private StoreHealthAdapter adapter;
    private ListPopupWindow standardWindow;
    private TextView tvStandard;
    private TextView tvTime;
    private int shopId;
    private int year;
    private int month;
    private int standard = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_health);
        StatusBarUtil.setTransparent(this);
        StatusBarUtil.setLightMode(this);
        shopId = getIntent().getIntExtra("shopId", -1);
        if (shopId == -1) {
            ToastUtils.show(this, "门店数据错误");
            finish();
            return;
        }
        presenter = new StoreHealthPresenter(this);
        TopBar topBar = findViewById(R.id.top_bar);
        topBar.setTitle("数据分析")
                .setNavigationOnClickListener(v -> onBackPressed());
        tvStandard = findViewById(R.id.tv_standard);
        tvTime = findViewById(R.id.tv_time);
        RecyclerView rv = findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StoreHealthAdapter();
        FrameLayout footer = new FrameLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                DensityUtils.dp2px(this, 5));
        footer.setBackgroundResource(R.mipmap.shadows_topbar);
        params.bottomMargin = DensityUtils.dp2px(this, 45);
        footer.setLayoutParams(params);
        adapter.setFooterView(footer);
        rv.setAdapter(adapter);
        Calendar c = Calendar.getInstance();
        month = c.get(Calendar.MONTH) + 1;
        setTime(c.get(Calendar.YEAR), month);
        initStandardSpinner();
    }

    private void getData() {
        if (standard == 0) {
            presenter.getHealth(this, shopId, year, null);
        } else {
            presenter.getHealth(this, shopId, year, month);
        }
    }


    @Override
    public void getSuccess(Map<String, StoreData> map) {
        StoreData standard = map.get("standard");
        StoreData current = map.get("current");
        if (standard != null && current != null) {
            adapter.setNewData(standard.compare(current));
        }
    }

    @Override
    public void getFailure(int code, String msg) {
        ToastUtils.show(this, msg);
    }

    @Override
    protected void onDestroy() {
        if (presenter != null)
            presenter.detach();
        super.onDestroy();
    }

    private void initStandardSpinner() {
        String[] lists = new String[]{"按年", "按月"};
        standardWindow = new ListPopupWindow(this);
        standardWindow.setAdapter(new ArrayAdapter<>(this, R.layout.spinner_dropdown_item, lists));
        standardWindow.setWidth(ViewGroup.LayoutParams.WRAP_CONTENT);
        standardWindow.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        standardWindow.setAnchorView(tvStandard);
        standardWindow.setVerticalOffset(24);
        standardWindow.setModal(true);
        standardWindow.setOnItemClickListener((parent, view, position, id) -> {
            showTimeSelectedDialog(position);
            standardWindow.dismiss();
        });
        tvStandard.setOnClickListener(v -> standardWindow.show());
        tvTime.setOnClickListener(v -> showTimeSelectedDialog(standard));
    }

    private void setTime(int year, Integer month) {
        if (standard == 0 || month == null) {
            tvStandard.setText("按年");
            this.year = year;
            tvTime.setText(String.format(Locale.getDefault(), "%d年", year));
        } else {
            tvStandard.setText("按月");
            this.month = month;
            tvTime.setText(String.format(Locale.getDefault(), "%d年%d月", year, month));
        }
        getData();
    }

    private void showTimeSelectedDialog(int position) {
        MonthSelectFragment.getInstance(position == 0)
                .setOnEventComingListener(new MonthSelectFragment.OnEventComingListener() {
                    @Override
                    public void onDismiss() {
                    }

                    @Override
                    public void onDateConfirm(int year, Integer month) {
                        standard = position;
                        setTime(year, month);
                    }
                })
                .show(getSupportFragmentManager(), year, month);
    }
}