package com.sharker.ui.user.fragment;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.UserData;
import com.sharker.bean.user.Order;
import com.sharker.ui.user.activity.UserInformationActivity;
import com.sharker.ui.user.adapter.UserOrderAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.view.ListPopupView;
import com.sharker.view.ScreenPopupView;
import com.sharker.widget.AttachPopupView;

import java.util.Arrays;
import java.util.List;

import butterknife.BindView;

/**
 * A simple {@link Fragment} subclass.
 */
public class OrderBackFragment extends BaseFragment implements
        OrderBackContract.View, BaseQuickAdapter.OnItemClickListener {

    @BindView(R.id.count)
    TextView count;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;
    @BindView(R.id.ll_tab)
    LinearLayout llTab;
    @BindView(R.id.tab1)
    TextView tab1;
    @BindView(R.id.tab2)
    TextView tab2;
    @BindView(R.id.tab3)
    TextView tab3;

    private OrderBackPresenter presenter;
    private UserOrderAdapter adapter;
    private View noServerView, noDataView, noNetView;
    private ListPopupView mListPopupView1;
    private ListPopupView mListPopupView2;
    private ScreenPopupView mScreenPopupView;
    /**
     * 订单类型
     */
    private String orderType = "1";
    /**
     * 年卡类型
     */
    private String cardType = "-1";
    /**
     * 开始与结束时间
     */
    private String start, end;
    /**
     * 手机号码
     */
    private String phone;

    public OrderBackFragment() {
        // Required empty public constructor
    }

    public static OrderBackFragment newInstance() {
        return new OrderBackFragment();
    }

    @Override
    public int layout() {
        return R.layout.fragment_back;
    }

    @Override
    protected void init() {
        tab1.setText(getString(R.string.card_order));
        tab2.setText(getString(R.string.total));
        tab3.setText(getString(R.string.screen));
        setTab12();
        setTab3();
        presenter = new OrderBackPresenter(this);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        setRecyclerView();
        getData();
    }

    private void setTab12() {
        mListPopupView1 = new ListPopupView(supportActivity);
        mListPopupView1.setAnchor(llTab);
        mListPopupView1.setUIData(
                Arrays.asList(getString(R.string.card_order), getString(R.string.book_order), getString(R.string.live_order),getString(R.string.lecture_order)));
        mListPopupView1.setOnItemClickListener(description -> {
            tab1.setText(description);
            if (getString(R.string.card_order).equals(description)) {
                orderType = "1";
                cardType = "-1";
                tab2.setText(getString(R.string.total));
                tab2.setVisibility(View.VISIBLE);
            } else if (getString(R.string.book_order).equals(description)) {
                orderType = "2";
                tab2.setVisibility(View.GONE);
            } else if (getString(R.string.live_order).equals(description)) {
                orderType = "3";
                tab2.setVisibility(View.GONE);
            } else if (getString(R.string.lecture_order).equals(description)) {
                orderType = "11";
                tab2.setVisibility(View.GONE);
            }
            getData();
        });
        mListPopupView1.setCallback(new AttachPopupView.SimpleCallback() {
            @Override
            public void onShow() {
                tab1.setSelected(true);
            }

            @Override
            public void onDismiss() {
                tab1.setSelected(false);
            }
        });
        mListPopupView2 = new ListPopupView(supportActivity);
        mListPopupView2.setAnchor(llTab);
        mListPopupView2.setUIData(
                Arrays.asList(getString(R.string.total),
                        getString(R.string.skill_card),
                        getString(R.string.big_card)));
        mListPopupView2.setOnItemClickListener(description -> {
            tab2.setText(description);
            if (getString(R.string.skill_card).equals(description)) {
                cardType = "1";
            } else if (getString(R.string.big_card).equals(description)) {
                cardType = "2";
            } else {
                cardType = "-1";
            }
            getData();
        });
        mListPopupView2.setCallback(new AttachPopupView.SimpleCallback() {
            @Override
            public void onShow() {
                tab2.setSelected(true);
            }

            @Override
            public void onDismiss() {
                tab2.setSelected(false);
            }
        });
        tab1.setOnClickListener(v -> {
            if (tab3.isSelected()) {
                mScreenPopupView.dismiss();
            }
            if (tab2.isSelected()) {
                mListPopupView2.dismiss();
            }
            if (tab1.isSelected()) {
                mListPopupView1.dismiss();
            } else {
                mListPopupView1.show();
            }
        });
        tab2.setOnClickListener(v -> {
            if (tab3.isSelected()) {
                mScreenPopupView.dismiss();
            }
            if (tab1.isSelected()) {
                mListPopupView1.dismiss();
            }
            if (tab2.isSelected()) {
                mListPopupView2.dismiss();
            } else {
                mListPopupView2.clearSelect();
                mListPopupView2.show();
            }
        });
    }

    private void setTab3() {
        mScreenPopupView = new ScreenPopupView(supportActivity);
        mScreenPopupView.setAnchor(llTab);
        mScreenPopupView.setOnScreenListener((start, end, phone) -> {
            OrderBackFragment.this.start = start;
            OrderBackFragment.this.end = end;
            OrderBackFragment.this.phone = phone;
            getData();
        });
        mScreenPopupView.setCallback(new AttachPopupView.SimpleCallback() {
            @Override
            public void onShow() {
                tab3.setSelected(true);
            }

            @Override
            public void onDismiss() {
                tab3.setSelected(false);
            }
        });
        tab3.setOnClickListener(v -> {
            if (tab1.isSelected()) {
                mListPopupView1.dismiss();
            }
            if (tab2.isSelected()){
                mListPopupView2.dismiss();
            }
            if (tab3.isSelected()) {
                mScreenPopupView.dismiss();
            } else {
                mScreenPopupView.show();
            }
        });
    }

    private void setRecyclerView() {
        adapter = new UserOrderAdapter();
        adapter.setOnItemClickListener(this);
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1,
                (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2,
                (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3,
                (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        rv.setAdapter(adapter);
    }

    private void getData() {
        adapter.setNewData(null);
        count.setVisibility(View.GONE);
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getOrderBack(this, orderType, cardType,
                start, end, phone);
    }

    @Override
    public void getSuccess(List<Order> item) {
        if (item != null && item.size() != 0) {
            count.setVisibility(View.VISIBLE);
            count.setText(String.format("%s个订单", item.size()));
        } else {
            count.setVisibility(View.GONE);
        }
        swipe.setRefreshing(false);
        adapter.setEmptyView(noDataView);
        adapter.setNewData(item);
    }

    @Override
    public void getFailure(int code, String message) {
        swipe.setRefreshing(false);
        adapter.setNewData(null);
        ToastUtils.show(supportActivity, message);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
    }

    @Override
    public void onItemClick(BaseQuickAdapter mAdapter, View view, int position) {
        Order orderType = adapter.getItem(position);
        if (orderType == null) {
            return;
        }
        UserData info = orderType.getUser();
        UserInformationActivity.launch(supportActivity, info.getUserId(),
                info.getUserNickname(), info.getUserAvatar(),
                info.getUserTel());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        presenter.detach();
    }
}
