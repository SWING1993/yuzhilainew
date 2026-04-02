package com.sharker.view;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import com.sharker.util.DensityUtils;

public class CircularProgressView extends View {
    private static final int MAX_PROGRESS = 100;        //最大进度值
    private int width;                                  //控件宽度(高度与宽一样)
    private int progressWidth;                          //进度条宽度
    private int progressColor;                          //进度条颜色
    private int mProgress = 0;                          //进度
    private int mAngle;                                 //进度圆弧的角度
    private int ballRadius;                             //末端小球的半径
    private Paint progressPaint;                        //进度条画笔
    private Paint ballPaint;                            //小球画笔
    private RectF rectF;
    private ValueAnimator mAnimator;
    private OnAnimProgressListener mOnAnimProgressListener;
    private final ValueAnimator.AnimatorUpdateListener mUpdateListener = animation -> {
        int current = (int) animation.getAnimatedValue();
        if (mProgress != current) {
            mProgress = current;
            mAngle = 360 * current / MAX_PROGRESS;
            invalidate();
            if (mOnAnimProgressListener != null)
                mOnAnimProgressListener.valueUpdate(current);
        }
    };

    public CircularProgressView(Context context) {
        this(context, null);
    }

    public CircularProgressView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CircularProgressView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    @TargetApi(21)
    public CircularProgressView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(context);
    }

    public void setProgressWidth(int progressWidth) {
        this.progressWidth = progressWidth;
    }

    public void setProgressColor(int progressColor) {
        this.progressColor = progressColor;
    }

    /**
     * 监听进度条进度
     */
    public void setOnAnimProgressListener(OnAnimProgressListener onAnimProgressListener) {
        mOnAnimProgressListener = onAnimProgressListener;
    }

    public void init(Context context) {
        progressWidth = DensityUtils.dp2px(context, 2f);          //默认是2dp
        progressColor = Color.WHITE;                                    //默认是白色
        ballRadius = progressWidth;                                //设置小球半径

        progressPaint = new Paint();
        progressPaint.setAntiAlias(true);                               //消除锯齿
        progressPaint.setStyle(Paint.Style.STROKE);                     //描边
        progressPaint.setStrokeWidth(progressWidth);                    //设置绘制描边宽度
        progressPaint.setColor(progressColor);                          //绘制颜色
        progressPaint.setStrokeCap(Paint.Cap.ROUND);                    //两边设置圆帽

        ballPaint = new Paint();
        ballPaint.setAntiAlias(true);                                   //消除锯齿
        ballPaint.setStyle(Paint.Style.FILL);                           //填充
        ballPaint.setColor(progressColor);                              //绘制颜色
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        width = w;
        rectF = new RectF(ballRadius, ballRadius, w - ballRadius, h - ballRadius);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        //绘制圆弧
        canvas.drawArc(rectF, -90, mAngle, false, progressPaint);
        //将画布坐标原点平移到进度圆弧圆心
        canvas.translate(width >> 1, width >> 1);
        //将画布坐标原点旋转和圆弧旋转相同的角度
        canvas.rotate(mAngle - 90);
        canvas.drawCircle((width >> 1) - ballRadius, 0, ballRadius, ballPaint);
    }

    /**
     * 设置进度
     */
    public void setProgress(int progress) {
        if (progress > MAX_PROGRESS) {
            mProgress = MAX_PROGRESS;
            mAngle = 360;
        } else {
            mProgress = progress;
            mAngle = 360 * progress / MAX_PROGRESS;
        }
        //更新画布
        invalidate();
    }

    /**
     * 动画效果
     */
    public void setProgress(int progress, int duration) {
        if (progress > MAX_PROGRESS) {
            progress = MAX_PROGRESS;
        }
        mAnimator = ValueAnimator.ofInt(0, progress);
        mAnimator.addUpdateListener(mUpdateListener);
        mAnimator.setDuration(duration);
        mAnimator.setInterpolator(new LinearInterpolator());
        mAnimator.start();
    }

    public interface OnAnimProgressListener {
        void valueUpdate(int progress);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (mAnimator != null) {
            mAnimator.removeUpdateListener(mUpdateListener);
            mAnimator.removeAllUpdateListeners();
            mAnimator.cancel();
            mAnimator = null;
        }
    }
}