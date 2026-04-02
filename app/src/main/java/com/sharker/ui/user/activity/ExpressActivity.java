package com.sharker.ui.user.activity;

import android.content.Context;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sharker.R;
import com.sharker.app.PersistentStorage;
import com.sharker.base.BaseActivity;
import com.sharker.bean.UserData;
import com.sharker.bean.other.KD;
import com.sharker.ui.LoginInActivity;
import com.sharker.ui.user.adapter.ExpressAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import butterknife.BindView;

public class ExpressActivity extends BaseActivity implements ExpressContract.View {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.code)
    TextView code;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private ExpressAdapter adapter;
    private ExpressPresenter presenter;
    private View noServerView, noDataView;

    public static void launch(Context context, String expressNo) {
        Intent intent = new Intent(context, ExpressActivity.class);
        intent.putExtra("expressNo", expressNo);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_express;
    }

    @Override
    protected void init() {
        UserData userInfo = PersistentStorage.INSTANCE.getUserInfo();
        if (userInfo == null || TextUtils.isEmpty(userInfo.getUserTel())) {
            startActivity(new Intent(this, LoginInActivity.class));
            return;
        }
        topBar.setTitle(getString(R.string.express_info))
                .setNavigationOnClickListener(v -> onBackPressed());
        String expressNo = getIntent().getStringExtra("expressNo");
        String userTel = userInfo.getUserTel();
        if (TextUtils.isEmpty(expressNo)) {
            code.setText("暂无订单物流信息");
        } else {
            code.setText(String.format("物流单号：%s", expressNo));
        }
        presenter = new ExpressPresenter(this);
        adapter = new ExpressAdapter();
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(() -> getData(expressNo, userTel));
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noServerView.setOnClickListener(v -> getData(expressNo, userTel));
        getData(expressNo, userTel);
    }

    private void getData(String tradeNo, String userTel) {
        if (TextUtils.isEmpty(tradeNo)) {
            adapter.setEmptyView(noDataView);
            swipe.setRefreshing(false);
        } else {
            adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
            presenter.getExpress(this, tradeNo, userTel);
        }
    }

    @Override
    public void getSuccess(KD.Trace dataInfo) {
        adapter.setEmptyView(noDataView);
        swipe.setRefreshing(false);
        adapter.setNewData(dataInfo == null ? null : dataInfo.getList());
    }

    @Override
    public void getFailure(String msg) {
        swipe.setRefreshing(false);
        adapter.setEmptyView(noServerView);
        adapter.setNewData(null);
        ToastUtils.show(this, msg);
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
