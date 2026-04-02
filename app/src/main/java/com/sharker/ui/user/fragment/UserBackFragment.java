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
import com.sharker.bean.PageData;
import com.sharker.bean.user.InviteRecord;
import com.sharker.ui.user.activity.InviteRecordContract;
import com.sharker.ui.user.activity.InviteRecordPresenter;
import com.sharker.ui.user.activity.UserInformationActivity;
import com.sharker.ui.user.adapter.InviteRecordAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.view.ScreenPopupView;
import com.sharker.widget.AttachPopupView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import butterknife.BindView;

/**
 * A simple {@link Fragment} subclass.
 */
public class UserBackFragment extends BaseFragment implements
        InviteRecordContract.View, BaseQuickAdapter.OnItemClickListener, BaseQuickAdapter.RequestLoadMoreListener {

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

    private InviteRecordPresenter presenter;
    private InviteRecordAdapter adapter;
    private View noServerView, noDataView, noNetView;
    //    private ListPopupView mListPopupView;
    private ScreenPopupView mScreenPopupView;
//    /**
//     * 年卡类型
//     */
//    private String cardType = "-1";
    /**
     * 开始与结束时间
     */
    private String start, end;
    /**
     * 手机号码
     */
    private String phone;
    private final int pageSize = 10;
    private int pageNo = 1;
    private SimpleDateFormat dateFormat;

    public UserBackFragment() {
        // Required empty public constructor
    }

    public static UserBackFragment newInstance() {
        return new UserBackFragment();
    }

    @Override
    public int layout() {
        return R.layout.fragment_back;
    }

    @Override
    protected void init() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
//        tab1.setText(getString(R.string.total));
        tab1.setVisibility(View.GONE);
        tab2.setVisibility(View.GONE);
        tab3.setText(getString(R.string.screen));
//        setTab1();
        setTab2();
        presenter = new InviteRecordPresenter(this);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(() -> {
            pageNo = 1;
            getData();
        });
        setRecyclerView();

        getData();
    }

    private void setRecyclerView() {
        adapter = new InviteRecordAdapter();
        adapter.setOnItemClickListener(this);
        adapter.setOnLoadMoreListener(this, rv);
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

//    private void setTab1() {
//        mListPopupView = new ListPopupView(supportActivity);
//        mListPopupView.setAnchor(llTab);
//        mListPopupView.setOnItemClickListener(description -> {
//            tab1.setText(description);
//            if (getString(R.string.normal_user).equals(description)) {
//                cardType = "0";
//            } else if (getString(R.string.skill_card).equals(description)) {
//                cardType = "1";
//            } else if (getString(R.string.big_card).equals(description)) {
//                cardType = "2";
//            } else {
//                cardType = "-1";
//            }
//            getData();
//        });
//        mListPopupView.setCallback(new AttachPopupView.SimpleCallback() {
//            @Override
//            public void onShow() {
//                tab1.setSelected(true);
//            }
//
//            @Override
//            public void onDismiss() {
//                tab1.setSelected(false);
//            }
//        });
//        tab1.setOnClickListener(v -> {
//            if (tab3.isSelected()) {
//                mScreenPopupView.dismiss();
//            }
//            if (tab1.isSelected()) {
//                mListPopupView.dismiss();
//            } else {
//                mListPopupView.setUIData(-1,
//                        new String[]{getString(R.string.total),
//                                getString(R.string.normal_user),
//                                getString(R.string.skill_card),
//                                getString(R.string.big_card)},
//                        tab1.getText().toString().trim());
//                mListPopupView.show();
//            }
//        });
//    }

    private void setTab2() {
        mScreenPopupView = new ScreenPopupView(supportActivity);
        mScreenPopupView.setAnchor(llTab);
        mScreenPopupView.setOnScreenListener((start, end, phone) -> {
            pageNo = 1;
            try {
                Date dateStart = dateFormat.parse(start);
                UserBackFragment.this.start = dateFormat.format(Objects.requireNonNull(dateStart));
                Date endStart = dateFormat.parse(start);
                UserBackFragment.this.end = dateFormat.format(Objects.requireNonNull(endStart));
            } catch (ParseException | NullPointerException e) {
                UserBackFragment.this.start = null;
                UserBackFragment.this.end = null;
            }
            UserBackFragment.this.phone = phone;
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
//            if (tab1.isSelected()) {
//                mListPopupView.dismiss();
//            }
            if (tab3.isSelected()) {
                mScreenPopupView.dismiss();
            } else {
                mScreenPopupView.show();
            }
        });
    }

    private void getData() {
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getData(this, pageNo, pageSize, start, end, phone);
    }

    @Override
    public void getSuccess(PageData<InviteRecord> obj) {
        if (pageNo == 1) {
            adapter.setNewData(obj.getRecords());
            swipe.setRefreshing(false);
            adapter.setEmptyView(noDataView);
        } else {
            adapter.addData(obj.getRecords());
            if (obj.getCurrent() < obj.getTotal()) {
                adapter.loadMoreComplete();
            } else {
                adapter.loadMoreEnd(false);
            }
        }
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
        InviteRecord record = adapter.getItem(position);
        if (record == null) {
            return;
        }
        UserInformationActivity.launch(supportActivity, record.getNewUserId(),
                record.getNewUserNickname(),
                record.getNewUserAvatar(),
                record.getNewUserTel());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        presenter.detach();
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getData(this, pageNo, pageSize, start, end, phone);
    }
}
