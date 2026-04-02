package com.sharker.video.view;

import android.content.Context;
import android.content.res.Configuration;
import android.util.AttributeSet;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.sharker.R;
import com.sharker.voice.SpeedValue;
import com.sharker.voice.TimerValue;

public class ExtendView extends FrameLayout {
    private ScreenCostView screenCostView = null;
    private MoreChoiceView moreChoiceView = null;
    private OnExtendClickListener mOnExtendClickListener;

    public ExtendView(@NonNull Context context) {
        this(context, null);
    }

    public ExtendView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ExtendView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    /**
     * 显示投屏
     */
    public void showScreenCostView() {
        hideAll();
        if (screenCostView == null) {
            screenCostView = new ScreenCostView(getContext());
            screenCostView.setOnScreenCostClickListener(new ScreenCostView.OnScreenCostClickListener() {
                @Override
                public void hide() {
                    hideScreenCostView();
                }

                @Override
                public void finish() {
                    hideScreenCostView();
                    if (mOnExtendClickListener != null) {
                        mOnExtendClickListener.toBack();
                    }
                }
            });
            addView(screenCostView,
                    new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
        screenCostView.setVisibility(VISIBLE);
    }

    /**
     * 显示定时倍速
     */
    public void showMoreChoiceView(int orientation, @SpeedValue int value1, @TimerValue int value2) {
        hideAll();
        if (moreChoiceView == null) {
            addMoreChoiceView(orientation, value1, value2);
        } else if (moreChoiceView.getOrientation() != orientation) {
            removeView(moreChoiceView);
            addMoreChoiceView(orientation, value1, value2);
        }
        moreChoiceView.setVisibility(VISIBLE);
        moreChoiceView.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.dialog_push_in_end));
    }

    private void addMoreChoiceView(int orientation, @SpeedValue int value1, @TimerValue int value2) {
        moreChoiceView = new MoreChoiceView(getContext(), orientation, value1, value2);
        addView(moreChoiceView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        moreChoiceView.setOnButtonClickListener(new MoreChoiceView.OnButtonClickListener() {
            @Override
            public void onDismiss() {
                hideMoreChoiceView();
            }

            @Override
            public void onSpeedSelected(int value) {
                hideMoreChoiceView();
                if (mOnExtendClickListener != null) {
                    mOnExtendClickListener.updateSpeed(value);
                }
            }

            @Override
            public void onTimingSelected(int value) {
                hideMoreChoiceView();
                if (mOnExtendClickListener != null) {
                    mOnExtendClickListener.updateTiming(value);
                }
            }
        });
    }

    /**
     * 隐藏投屏
     */
    public void hideScreenCostView() {
        if (screenCostView != null && screenCostView.getVisibility() == VISIBLE) {
            screenCostView.setVisibility(GONE);
        }
    }

    /**
     * 隐藏定时倍速
     */
    public void hideMoreChoiceView() {
        if (moreChoiceView != null && moreChoiceView.getVisibility() == VISIBLE) {
            moreChoiceView.setVisibility(GONE);
            moreChoiceView.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.dialog_push_out_end));
        }
    }



    public void restoreMoreView(@SpeedValue int value1, @TimerValue int value2) {
        if (moreChoiceView != null) {
            moreChoiceView.update(value1, value2);
        }
    }

    public void hideAll() {
        hideMoreChoiceView();
        hideScreenCostView();
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        hideMoreChoiceView();
    }

    /**
     * 提示view中的点击操作
     */
    public interface OnExtendClickListener {

        /**
         * 设置倍速
         */
        void updateSpeed(@SpeedValue int value);

        /**
         * 设置定时
         */
        void updateTiming(@TimerValue int value);

        /**
         * 退出
         */
        void toBack();

    }

    /**
     * 设置提示view中的点击操作 监听
     *
     * @param l 监听事件
     */
    public void setOnExtendClickListener(OnExtendClickListener l) {
        mOnExtendClickListener = l;
    }
}
