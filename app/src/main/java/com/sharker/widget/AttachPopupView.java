package com.sharker.widget;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.LinkedList;

/**
 * Description: 依附于某个View的弹窗，弹窗会出现在目标的下方
 */
public abstract class AttachPopupView extends FrameLayout {
    protected FrameLayout attachPopupContainer;
    protected View contentView;

    @PopupStatus
    public int popupStatus = PopupStatus.DISMISS;
    private boolean isCreated = false;
    private static final LinkedList<AttachPopupView> stack = new LinkedList<>(); //静态存储所有弹窗对象
    private final int touchSlop;

    public ViewGroup decorView;
    public XPopupCallback callback;
    public View anchor;
    private boolean isDismissOnTouchOutside = true;

    public void setCallback(XPopupCallback callback) {
        this.callback = callback;
    }

    public void setAnchor(View anchor) {
        this.anchor = anchor;
    }

    public void setDismissOnTouchOutside(boolean dismissOnTouchOutside) {
        isDismissOnTouchOutside = dismissOnTouchOutside;
    }

    public AttachPopupView(@NonNull Context context) {
        super(context);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        attachPopupContainer = new FrameLayout(context);
        // 事先隐藏，等测量完毕恢复，避免View影子跳动现象。
        attachPopupContainer.setAlpha(0f);
        addView(attachPopupContainer);

        contentView = LayoutInflater.from(context).inflate(getImplLayoutId(),
                attachPopupContainer, false);
        attachPopupContainer.addView(contentView);
    }

    public void show() {
        if (getParent() != null) return;
        final Activity activity = (Activity) getContext();
        decorView = (ViewGroup) activity.getWindow().getDecorView();
        // 1. add PopupView to its decorView after measured.
        decorView.post(() -> {
            if (getParent() != null) {
                ((ViewGroup) getParent()).removeView(AttachPopupView.this);
            }
            decorView.addView(AttachPopupView.this,
                    new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
            //2. do init，game start.
            init();
        });
    }

    protected void init() {
        if (popupStatus == PopupStatus.SHOWING) return;
        popupStatus = PopupStatus.SHOWING;
        //1. 初始化Popup
        if (!isCreated) {
            initPopupContent();
        }

        if (!isCreated) {
            isCreated = true;
            onCreate();
            if (callback != null) callback.onCreated();
        }
        onBeforeShow();
        post(() -> {

            attachPopupContainer.setAlpha(1f);
            //3. 执行动画
            doShowAnimation();
            doAfterShow();
        });
    }

    protected void initPopupContent() {
        if (anchor == null)
            throw new IllegalArgumentException("anchor must not be null for AttachPopupView ！");
        attachPopupContainer.post(() -> {
            MarginLayoutParams params = (MarginLayoutParams) attachPopupContainer.getLayoutParams();
            params.width = getMeasuredWidth(); // 满宽
            //1. 获取atView在屏幕上的位置
            int[] locations = new int[2];
            anchor.getLocationOnScreen(locations);
            Rect rect = new Rect(locations[0], locations[1], locations[0] + anchor.getMeasuredWidth(),
                    locations[1] + anchor.getMeasuredHeight());

            // atView在上半部分，PartShadow应该显示在它下方，计算atView之下的高度
            params.height = getMeasuredHeight() - rect.bottom;
            params.topMargin = rect.bottom;

            attachPopupContainer.setLayoutParams(params);
        });

    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stack.clear();
        removeCallbacks(doAfterShowTask);
        removeCallbacks(doAfterDismissTask);
        popupStatus = PopupStatus.DISMISS;
    }

    private float x, y;

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // 如果自己接触到了点击，并且不在PopupContentView范围内点击，则进行判断是否是点击事件,如果是，则dismiss
        Rect rect = new Rect();
        contentView.getGlobalVisibleRect(rect);
        if (event.getX() < rect.left
                || event.getX() > rect.right
                || event.getY() < rect.top
                || event.getY() > rect.bottom) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    x = event.getX();
                    y = event.getY();
                    break;
                case MotionEvent.ACTION_UP:
                    float dx = event.getX() - x;
                    float dy = event.getY() - y;
                    float distance = (float) Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
                    if (distance < touchSlop && isDismissOnTouchOutside) {
                        dismiss();
                    }
                    x = 0;
                    y = 0;
                    break;
            }
        }
        return true;
    }

    /**
     * 消失
     */
    public void dismiss() {
        if (popupStatus == PopupStatus.DISMISSING) return;
        popupStatus = PopupStatus.DISMISSING;
        doDismissAnimation();
        doAfterDismiss();
    }

    /**
     * 执行消失动画：动画由2部分组成，一个是背景渐变动画，一个是Content的动画；
     * 背景动画由父类实现，Content由子类实现
     */
    protected void doDismissAnimation() {
        shadowDismissAnimator(attachPopupContainer);
        contentDismissAnimator(contentView);
    }

    protected void doAfterDismiss() {
        removeCallbacks(doAfterDismissTask);
        postDelayed(doAfterDismissTask, getAnimationDuration());
    }

    private final Runnable doAfterDismissTask = new Runnable() {
        @Override
        public void run() {
            onDismiss();
            if (callback != null) {
                callback.onDismiss();
            }
            popupStatus = PopupStatus.DISMISS;
            if (!stack.isEmpty()) stack.pop();
            // 移除弹窗，GameOver
            if (decorView != null) {
                decorView.removeView(AttachPopupView.this);
            }
        }
    };

    /**
     * 执行显示动画：动画由2部分组成，一个是背景渐变动画，一个是Content的动画；
     */
    protected void doShowAnimation() {
        shadowShowAnimator(attachPopupContainer);
        contentShowAnimator(contentView);
    }

    protected void doAfterShow() {
        removeCallbacks(doAfterShowTask);
        postDelayed(doAfterShowTask, getAnimationDuration());
    }

    private final Runnable doAfterShowTask = new Runnable() {
        @Override
        public void run() {
            popupStatus = PopupStatus.SHOW;
            onShow();
            if (callback != null)
                callback.onShow();
        }
    };

    public int getAnimationDuration() {
        return 360;
    }

    /**
     * 阴影显示动画
     *
     * @param shadow 阴影view
     */
    public void shadowShowAnimator(final View shadow) {
        shadow.setBackgroundColor(Color.TRANSPARENT);
        ValueAnimator animator = ValueAnimator.ofObject(new ArgbEvaluator(),
                Color.TRANSPARENT, Color.parseColor("#60000000"));
        animator.addUpdateListener(animation ->
                shadow.setBackgroundColor((Integer) animation.getAnimatedValue()));
        animator.setInterpolator(new FastOutSlowInInterpolator());
        animator.setDuration(getAnimationDuration()).start();
    }

    /**
     * 阴影消失动画
     *
     * @param shadow 阴影view
     */
    public void shadowDismissAnimator(final View shadow) {
        ValueAnimator animator = ValueAnimator.ofObject(new ArgbEvaluator(),
                Color.parseColor("#60000000"), Color.TRANSPARENT);
        animator.addUpdateListener(animation ->
                shadow.setBackgroundColor((Integer) animation.getAnimatedValue()));
        animator.setInterpolator(new FastOutSlowInInterpolator());
        animator.setDuration(getAnimationDuration()).start();
    }

    public void contentShowAnimator(View content) {
        content.setTranslationY(-content.getBottom());
        content.animate().translationY(0)
                .setInterpolator(new FastOutSlowInInterpolator())
                .setDuration(getAnimationDuration()).start();
    }

    public void contentDismissAnimator(View content) {
        content.animate().translationY(-content.getBottom())
                .setInterpolator(new FastOutSlowInInterpolator())
                .setDuration(getAnimationDuration()).start();
    }

    protected int getImplLayoutId() {
        return -1;
    }

    /**
     * do init.
     */
    protected void onCreate() {
    }

    protected void onBeforeShow() {

    }

    /**
     * 消失动画执行完毕后执行
     */
    protected void onDismiss() {
    }

    /**
     * 显示动画执行完毕后执行
     */
    protected void onShow() {
    }

    @IntDef({PopupStatus.SHOW, PopupStatus.SHOWING,
            PopupStatus.DISMISS, PopupStatus.DISMISSING})
    @Retention(RetentionPolicy.SOURCE)
    public @interface PopupStatus {
        int SHOW = 0; // 显示
        int SHOWING = 1; // 正在执行显示动画
        int DISMISS = 2;  // 隐藏
        int DISMISSING = 3;//正在执行消失动画
    }

    public interface XPopupCallback {
        /**
         * 弹窗的onCreate方法执行完调用
         */
        void onCreated();

        /**
         * 完全显示的时候执行
         */
        void onShow();

        /**
         * 完全消失的时候执行
         */
        void onDismiss();

    }

    public static class SimpleCallback implements XPopupCallback {

        @Override
        public void onCreated() {

        }

        @Override
        public void onShow() {

        }

        @Override
        public void onDismiss() {

        }
    }
}
