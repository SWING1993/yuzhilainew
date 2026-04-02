package com.sharker.ui.lesson.fragment;

import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.chad.library.adapter.base.BaseQuickAdapter;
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

/**
 * 短视频观看历史
 */
public class ShortPlayFragment extends BaseFragment implements ShortPlayContract.View, BaseQuickAdapter.RequestLoadMoreListener {
    @BindView(R.id.swipe)
    SwipeRefreshLayout swipe;
    @BindView(R.id.rv)
    RecyclerView rv;

    public ShortPlayFragment() {
        // Required empty public constructor
    }

    public static ShortPlayFragment newInstance() {
        return new ShortPlayFragment();
    }

    private VideoView videoView;
    private ShortPlayPresenter presenter;
    private ShortPlayAdapter adapter;
    private int pageNo = 1;
    private final int pageSize = 10;
    /**
     * 当前播放的位置
     */
    private int mCurPos = 0;
    /**
     * 上次播放的位置，用于页面切回来之后恢复播放
     */
    private int mLastPos = mCurPos;

    @Override
    public int layout() {
        return R.layout.fragment_short_history;
    }

    @Override
    protected void init() {
        presenter = new ShortPlayPresenter(this);
        initRecyclerView();
        initPlayer();
        swipe.setColorSchemeResources(R.color.main_color);
        swipe.setOnRefreshListener(this::getData);
        getData();
    }

    private void initRecyclerView() {
        rv.setLayoutManager(new LinearLayoutManager(supportActivity));
        adapter = new ShortPlayAdapter();
        rv.setAdapter(adapter);
        adapter.setOnLoadMoreListener(this, rv);
        adapter.setOnItemChildClickListener((adapter, view, position) -> {
            ShortCourseData course = (ShortCourseData) adapter.getItem(position);
            if (course == null) {
                return;
            }
            switch (view.getId()) {
                case R.id.collect:
                    presenter.collect(ShortPlayFragment.this, course.getShortVideoId(), position);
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
                    mCurPos = 0;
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
        startPlay(mLastPos);
    }

    @Override
    public void onPause() {
        super.onPause();
        videoView.release();
        mCurPos = 0;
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
        if (mCurPos != 0) {
            videoView.release();
            mCurPos = 0;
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

    public void getData() {
        pageNo = 1;
        presenter.getHistory(this, pageNo, pageSize);
    }

    @Override
    public void getDataSuccess(List<ShortCourseData> data) {
        if (pageNo == 1) {
            if (swipe != null && swipe.isRefreshing()) {
                swipe.setRefreshing(false);
            }
            adapter.setNewData(data);
            adapter.disableLoadMoreIfNotFullPage(rv);
        } else {
            adapter.addData(data);
            if (data.size() < pageSize) {
                adapter.loadMoreEnd(true);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    @Override
    public void getFail() {
        if (swipe != null && swipe.isRefreshing()) {
            swipe.setRefreshing(false);
        }
        adapter.setNewData(null);
    }

    @Override
    public void collectSuccess(String msg, int position) {
        ToastUtils.show(supportActivity, msg);
        ShortCourseData course = adapter.getItem(position);
        if (course != null) {
            course.setCollectStatus(!course.getCollectStatus());
        }
        ImageButton ibCollect = (ImageButton) adapter.getViewByPosition(rv, position, R.id.collect);
        if (ibCollect != null) {
            ibCollect.setSelected(!ibCollect.isSelected());
        }
    }

    @Override
    public void collectFail(String msg) {
        ToastUtils.show(supportActivity, msg);
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getHistory(this, pageNo, pageSize);
    }

    @Override
    public void onDestroyView() {
        presenter.detach();
        super.onDestroyView();
    }
}
