package com.sharker.ui.lesson.activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.sharker.R;
import com.sharker.base.BaseActivity;
import com.sharker.bean.ShortCourseData;
import com.sharker.bean.other.ShareItem;
import com.sharker.ui.common.dialog.ShareDialogFragment;
import com.sharker.ui.lesson.adapter.VideoRecyclerViewAdapter;
import com.sharker.util.AppUtil;
import com.sharker.util.StatusBarUtil;
import com.sharker.util.ToastUtils;
import com.sharker.video.controller.ShortController;
import com.umeng.socialize.UMShareAPI;

import java.util.List;
import java.util.Objects;

import butterknife.BindView;
import timber.log.Timber;
import xyz.doikki.videoplayer.player.VideoView;

public class HotKnowledgeActivity extends BaseActivity implements ShortCourseContract.View, BaseQuickAdapter.RequestLoadMoreListener {
    @BindView(R.id.rv)
    RecyclerView rv;
    @BindView(R.id.ib_navigation)
    ImageButton ibNavigation;
    @BindView(R.id.tv_title)
    TextView tvTitle;

    private VideoView videoView;
    private VideoRecyclerViewAdapter adapter;
    private ShortCoursePresenter presenter;
    private ShareDialogFragment mShareDialogFragment;
    /**
     * 当前播放的位置
     */
    private int mCurPos = -1;
    /**
     * 上次播放的位置，用于页面切回来之后恢复播放
     */
    private int mLastPos = mCurPos;
    private final int pageSize = 10;
    private int pageNo = 1;

    public static void launch(Context context, int shortVideoId) {
        Intent intent = new Intent(context, HotKnowledgeActivity.class);
        intent.putExtra("id", shortVideoId);
        context.startActivity(intent);
    }

    @Override
    public int layout() {
        return R.layout.activity_hot_knowledge;
    }

    @Override
    protected void setStatusBar() {
        StatusBarUtil.setColor(this, Color.BLACK, 0);
        StatusBarUtil.setDarkMode(this);
    }

    @Override
    protected void init() {
        presenter = new ShortCoursePresenter(this);
        tvTitle.setText(getString(R.string.hot_knowledge_points));
        ibNavigation.setOnClickListener(v -> onBackPressed());
        mShareDialogFragment = ShareDialogFragment.getInstance();
        initRecyclerView();
        initPlayer();
        getData();
    }

    private void getData() {
        pageNo = 1;
        presenter.getCourseData(this, pageNo, pageSize);
    }

    private void initRecyclerView() {
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setHasFixedSize(true);
        adapter = new VideoRecyclerViewAdapter();
        adapter.setOnItemChildClickListener((adapter, view, position) -> {
            ShortCourseData course = (ShortCourseData) adapter.getItem(position);
            if (course == null) {
                return;
            }
            switch (view.getId()) {
                case R.id.collect:
                    presenter.collect(this, course.getShortVideoId(), position);
                    break;
                case R.id.share:
                    share(course);
                    break;
                case R.id.tv_title:
                    VideoCourseActivity.launch(HotKnowledgeActivity.this, course.getAlbumId());
                    break;
                case R.id.mask:
                    LinearLayoutManager layoutManager = (LinearLayoutManager) rv.getLayoutManager();
                    if (layoutManager != null) {
                        int first = layoutManager.findFirstVisibleItemPosition();
                        rv.smoothScrollBy(0, rv.getChildAt(position - first).getTop());
                    }
                    rv.post(() -> {
                        if (mCurPos != position) {
                            playPositionVideo(position);
                        }
                    });
                    break;
            }
        });
        adapter.setOnLoadMoreListener(this, rv);
        rv.setAdapter(adapter);
        rv.addOnChildAttachStateChangeListener(new RecyclerView.OnChildAttachStateChangeListener() {
            @Override
            public void onChildViewAttachedToWindow(@NonNull View view) {

            }

            @Override
            public void onChildViewDetachedFromWindow(@NonNull View view) {
                FrameLayout playerContainer = view.findViewById(R.id.player_container);
                FrameLayout mask = view.findViewById(R.id.mask);
                if (playerContainer != null) {
                    View v = playerContainer.getChildAt(1);
                    if (v != null && v == videoView) {
                        videoView.release();
                        mCurPos = -1;
                    }
                }
                if (mask != null) {
                    mask.setVisibility(View.VISIBLE);
                }
            }
        });
        rv.addOnScrollListener(new RecyclerView.OnScrollListener() {
            boolean mScrolled = false;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE && mScrolled) {
                    mScrolled = false;
                    try {
                        final LinearLayoutManager manager = (LinearLayoutManager) recyclerView.getLayoutManager();
                        final int current = Objects.requireNonNull(manager).findFirstCompletelyVisibleItemPosition();
                        playPositionVideo(current);
                    } catch (NullPointerException e) {
                        Timber.e(e);
                    }
                }
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dx != 0 || dy != 0) {
                    mScrolled = true;
                }
            }
        });
    }

    private void initPlayer() {
        videoView = new VideoView(this);
        videoView.setOnStateChangeListener(new VideoView.SimpleOnStateChangeListener() {
            @Override
            public void onPlayStateChanged(int playState) {
                //监听VideoViewManager释放，重置状态
                if (playState == VideoView.STATE_IDLE) {
                    ViewParent parent = videoView.getParent();
                    if (parent != null) {
                        ((ViewGroup) parent).removeView(videoView);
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
        ShortController controller = new ShortController(this);
        videoView.setVideoController(controller);
    }

    /**
     * 播放相关位置的视频
     */
    private void playPositionVideo(int position) {
        if (mCurPos == position) {
            return;
        }
        if (mCurPos != -1) {
            videoView.release();
            mCurPos = -1;
        }
        try {
            ShortCourseData course = adapter.getItem(position);
            videoView.setUrl(Objects.requireNonNull(course).getShortVideoUrl());
            FrameLayout playerContainer = (FrameLayout) adapter.getViewByPosition(rv, position, R.id.player_container);
            FrameLayout mask = (FrameLayout) adapter.getViewByPosition(rv, position, R.id.mask);
            ViewParent parent = videoView.getParent();
            if (parent != null) {
                ((ViewGroup) parent).removeView(videoView);
            }
            Objects.requireNonNull(playerContainer).addView(videoView, 1);
            Objects.requireNonNull(mask).setVisibility(View.GONE);
            videoView.start();
            mCurPos = position;
            presenter.report(this, course.getShortVideoId());
        } catch (NullPointerException e) {
            Timber.e(e);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mLastPos == -1)
            return;
        playPositionVideo(mLastPos);
    }

    @Override
    public void onPause() {
        super.onPause();
        videoView.release();
        mCurPos = -1;
    }

    @Override
    public void getDataSuccess(List<ShortCourseData> detail) {
        if (pageNo == 1) {
            adapter.setNewData(detail);
            int shortVideoId = getIntent().getIntExtra("id", 0);
            int pos = getExist(shortVideoId, detail);
            rv.post(() -> {
                LinearLayoutManager mLayoutManager =
                        (LinearLayoutManager) rv.getLayoutManager();
                if (mLayoutManager != null) {
                    mLayoutManager.scrollToPositionWithOffset(pos, 0);
                }
                rv.post(() -> playPositionVideo(pos));
            });
        } else {
            adapter.addData(detail);
            if (detail.size() < pageSize) {
                adapter.loadMoreEnd(false);
            } else {
                adapter.loadMoreComplete();
            }
        }
    }

    private int getExist(int shortVideoId, List<ShortCourseData> data) {
        for (int i = 0; i < data.size(); i++) {
            ShortCourseData course = data.get(i);
            if (course != null && shortVideoId == course.getShortVideoId()) {
                return i;
            }
        }
        return 0;
    }

    @Override
    public void getFail() {
        adapter.setNewData(null);
    }

    @Override
    public void collectSuccess(String msg, int position) {
        ToastUtils.show(this, msg);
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
        ToastUtils.show(this, msg);
    }

    @Override
    public void onLoadMoreRequested() {
        pageNo++;
        presenter.getCourseData(this, pageNo, pageSize);
    }

    /**
     * 分享
     */
    private void share(ShortCourseData course) {
        mShareDialogFragment.setShareItem(new ShareItem(
                course.getAlbumTitle(),
                course.getShortVideoTitle(),
                course.getShareUrl(),
                AppUtil.unitUrl(course.getShortVideoMediaCover())));
        mShareDialogFragment.show(getSupportFragmentManager());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        UMShareAPI.get(this).onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void onDestroy() {
        presenter.detach();
        UMShareAPI.get(this).release();
        videoView.release();
        mCurPos = -1;
        super.onDestroy();
    }


}
