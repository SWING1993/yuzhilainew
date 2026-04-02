package com.sharker.ui.user.activity;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.HomeData;
import com.sharker.bean.LiveColumnData;
import com.sharker.bean.ShortCourseData;
import com.sharker.bean.user.Message;
import com.sharker.bean.user.PushMessage;
import com.sharker.ui.LiveTopicActivity;
import com.sharker.ui.lesson.activity.VideoCourseActivity;
import com.sharker.ui.live.action.LiveBrowseActivity;
import com.sharker.ui.main.H5Activity;
import com.sharker.ui.shop.activity.AddressDetailActivity;
import com.sharker.ui.user.adapter.MessageAdapter;
import com.sharker.util.AppUtil;
import com.sharker.util.DateUtils;
import com.sharker.util.ToastUtils;
import com.sharker.widget.TopBar;

import java.util.List;

import butterknife.BindView;

public class MessageActivity extends BaseActivity implements MessageContract.View, BaseQuickAdapter.RequestLoadMoreListener {

    @BindView(R.id.top_bar)
    TopBar topBar;
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private MessagePresenter presenter;
    private final int pageSize = 10;
    private int pageNo = 1;
    private MessageAdapter adapter;
    private View noServerView, noDataView, noNetView;

    @Override
    public int layout() {
        return R.layout.activity_message;
    }

    @Override
    protected void init() {
        presenter = new MessagePresenter(this);
        topBar.setTitle(getString(R.string.message_notification)).setNavigationOnClickListener(v -> onBackPressed());
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MessageAdapter();
        adapter.setOnLoadMoreListener(this, rv);
        rv.setAdapter(adapter);
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getDataRefresh);
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        getData();
        adapter.setOnItemChildClickListener((adapter, view, position) -> {
            PushMessage course = (PushMessage) adapter.getItem(position);
            if (course == null) {
                return;
            }
            switch (view.getId()) {
                case R.id.ll_message:
                    if (course.getExtParameters()!=null&&!course.getExtParameters().isEmpty()){
                        Gson gson = new Gson();
                        PushMessage.ExtParameters extParameters = gson.fromJson(course.getExtParameters(),PushMessage.ExtParameters.class);
//                        如果redirectType=1，那个redirectId的值就是目标专辑的albumId
//                        如果redirectType=2，那么redirectId的值就是一个http开头的超链接
//                        如果redirectType=3，那么redirectId的值就是目标直播专栏的columnId

                        //3判断单课

                        // 4本地的

                        if (extParameters.getRedirectType()==1){
                            VideoCourseActivity.launch(this, extParameters.getRedirectId());
                        }else if (extParameters.getRedirectType()==2){
                            H5Activity.launch(this, extParameters.getRedirectId());
                        }else if (extParameters.getRedirectType()==3||extParameters.getRedirectType()==4){
                            //LiveBrowseActivity.launch(this, extParameters.getRedirectId());
//                            Intent intent = new Intent(this, LiveTopicActivity.class);
//                            intent.putExtra(            LiveTopicActivity.ExtrasSpec.INSTANCE =extParameters.getRedirectId());
//                            startActivity(intent);
                            presenter.getLive(this, extParameters.getRedirectId());

                        }
                    }
                    break;
            }
        });

    }

    private void getData() {

        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getMessage(this, pageNo, pageSize);
    }

    private void getDataRefresh() {
        adapter.getData().clear();
        pageNo=1;
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getMessage(this, pageNo, pageSize);
    }

    @Override
    public void getSuccess(List<PushMessage> list) {
        if (pageNo == 1) {
            adapter.setEmptyView(noDataView);
            swipe.setRefreshing(false);
            adapter.setNewData(list);
            adapter.disableLoadMoreIfNotFullPage(rv);
        } else {
            swipe.setRefreshing(false);
            adapter.addData(list);
            if (list.size() < pageSize) {
                adapter.loadMoreEnd(true);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    @Override
    public void getFailure(int code, String msg) {
        swipe.setRefreshing(false);
        adapter.setNewData(null);
        ToastUtils.show(this, msg);
        if (code == 0) {
            adapter.setEmptyView(noServerView);
        } else {
            adapter.setEmptyView(noNetView);
        }
    }

    @Override
    public void getSuccessLive(LiveColumnData liveColumnData) {
        DateUtils.jumpToLive(this, liveColumnData);
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getMessage(this, pageNo, pageSize);
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        super.onDestroy();
    }
}
