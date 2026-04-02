package com.sharker.ui.user.fragment;

import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.sharker.R;
import com.sharker.base.BaseFragment;
import com.sharker.bean.ShortCourseData;
import com.sharker.ui.lesson.activity.VideoCourseActivity;
import com.sharker.ui.lesson.adapter.ShortPlayAdapter;
import com.sharker.util.ToastUtils;
import com.sharker.video.controller.ShortController;

import java.util.List;

import butterknife.BindView;
import xyz.doikki.videoplayer.player.VideoView;

public class ShortCollectFragment extends BaseFragment implements ShortCollectContract.View {

    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;

    private VideoView videoView;
    private ShortCollectPresenter presenter;
    private ShortPlayAdapter adapter;
    private View noServerView, noDataView, noNetView;
    /**
     * 当前播放的位置
     */
    private int mCurPos = -1;
    /**
     * 上次播放的位置，用于页面切回来之后恢复播放
     */
    private int mLastPos = mCurPos;

    public static ShortCollectFragment newInstance() {
        return new ShortCollectFragment();
    }

    public ShortCollectFragment() {
        // Required empty public constructor
    }

    @Override
    public int layout() {
        return R.layout.fragment_collect;
    }

    @Override
    protected void init() {
        presenter = new ShortCollectPresenter(this);
        initRecyclerView();
        initPlayer();
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        noDataView = getLayoutInflater().inflate(R.layout.layout_no_data1, (ViewGroup) rv.getParent(), false);
        noNetView = getLayoutInflater().inflate(R.layout.layout_no_data2, (ViewGroup) rv.getParent(), false);
        noServerView = getLayoutInflater().inflate(R.layout.layout_no_data3, (ViewGroup) rv.getParent(), false);
        noNetView.setOnClickListener(v -> getData());
        noServerView.setOnClickListener(v -> getData());
        getData();
    }

    private void initRecyclerView() {
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new ShortPlayAdapter();
        rv.setAdapter(adapter);
        adapter.setOnItemChildClickListener((adapter, view, position) -> {
            ShortCourseData course = (ShortCourseData) adapter.getItem(position);
            if (course == null) {
                return;
            }
            switch (view.getId()) {
                case R.id.collect:
                    presenter.collect(this, course.getShortVideoId(), position);
                    break;
                case R.id.tv_title:
                    VideoCourseActivity.launch(supportActivity, course.getAlbumId());
                    break;
            }
        });
        rv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(@NonNull View view) {

            }

            @Override
            public void onChildViewDetachedFromWindow(@NonNull View view) {
                FrameLayout playerContainer = view.findViewById(R.id.player_container);
                if (playerContainer == null) {
                    return;
                }
                View v = playerContainer.getChildAt(0);
                if (v != null && v == videoView) {
                    videoView.release();
                    mCurPos = -1;
                }
            }
        });
        rv.addOnScrollListener(new RecyclerView.OnScrollListener() {

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == SCROLL_STATE_IDLE) { //滚动停止
                    autoPlayVideo(recyclerView);
                }
            }

            private void autoPlayVideo(RecyclerView view) {
                if (view == null) return;
                //遍历RecyclerView子控件,如果mPlayerContainer完全可见就开始播放
                int count = view.getChildCount();
                for (int i = 0; i < count; i++) {
                    View itemView = view.getChildAt(i);
                    if (itemView == null) continue;
                    int pos = rv.getChildAdapterPosition(itemView);
                    Rect rect = new Rect();
                    itemView.getLocalVisibleRect(rect);
                    if (rect.top == 0 && rect.bottom == itemView.getHeight()) {
                        startPlay(pos);
                        break;
                    }
                }
            }
        });
    }

    private void initPlayer() {
        videoView = new VideoView(supportActivity);
        videoView.setOnStateChangeListener(new VideoView.SimpleOnStateChangeListener() {
            @Override
            public void onPlayStateChanged(int playState) {
                //监听VideoViewManager释放，重置状态
                if (playState == VideoView.STATE_IDLE) {
                    ViewParent parent = videoView.getParent();
                    if (parent instanceof FrameLayout) {
                        ((FrameLayout) parent).removeView(videoView);
                    }
                    FrameLayout mask = (FrameLayout) adapter.getViewByPosition(rv, mCurPos, R.id.mask);
                    if (mask != null) {
                        mask.setVisibility(View.VISIBLE);
                    }
                    mLastPos = mCurPos;
                    mCurPos = -1;
                }
            }
        });
        videoView.setScreenScaleType(VideoView.SCREEN_SCALE_16_9);
        ShortController controller = new ShortController(supportActivity);
        videoView.setVideoController(controller);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mLastPos == -1)
            return;
        startPlay(mLastPos);
    }

    @Override
    public void onPause() {
        super.onPause();
        videoView.release();
        mCurPos = -1;
    }

    /**
     * 开始播放
     *
     * @param position 列表位置
     */
    private void startPlay(int position) {
        if (mCurPos == position) {
            return;
        }
        if (mCurPos != -1) {
            videoView.release();
            mCurPos = -1;
        }
        ShortCourseData course = adapter.getItem(position);
        if (course == null) {
            return;
        }
        videoView.setUrl(course.getShortVideoUrl());
        FrameLayout playerContainer = (FrameLayout) adapter.getViewByPosition(rv, position, R.id.player_container);
        FrameLayout mask = (FrameLayout) adapter.getViewByPosition(rv, position, R.id.mask);
        if (mask != null) {
            mask.setVisibility(View.GONE);
        }
        ViewParent parent = videoView.getParent();
        if (parent instanceof FrameLayout) {
            ((FrameLayout) parent).removeView(videoView);
        }
        if (playerContainer != null) {
            playerContainer.addView(videoView, 1);
        }
        videoView.start();
        mCurPos = position;
    }

    private void getData() {
        adapter.setEmptyView(R.layout.layout_no_data, (ViewGroup) rv.getParent());
        presenter.getCollect(this);
    }

    @Override
    public void getDataSuccess(List<ShortCourseData> shortCourseList) {
        swipe.setRefreshing(false);
        adapter.setEmptyView(noDataView);
        for (ShortCourseData course : shortCourseList) {
            if (course != null) {
                course.setCollectStatus(true);
            }
        }
        adapter.setNewData(shortCourseList);
        adapter.disableLoadMoreIfNotFullPage(rv);
    }

    @Override
    public void getDataFailure(int code, String message) {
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
    public void collectSuccess(String msg, int position) {
        ToastUtils.show(supportActivity, msg);
        ShortCourseData course = adapter.getItem(position);
        if (course != null && course.getCollectStatus()) {
            adapter.getData().remove(position);
            adapter.notifyItemRemoved(position);
        }
    }

    @Override
    public void collectFail(String msg) {
        ToastUtils.show(supportActivity, msg);
    }

    @Override
    public void onDestroyView() {
        presenter.detach();
        super.onDestroyView();
    }
}
