package com.sharker.view;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.sharker.R;

/**
 * @description:
 * @author: 79120
 * @date :   2021/9/26 17:25
 */
public class ScanBorder extends View {
    private final Path path = new Path();
    private final Paint mPaint = new Paint();
    private final int size = 50;
    private final int borderSize = 10;
    private ValueAnimator animator;
    private Drawable scanDrawable;

    public ScanBorder(Context context) {
        super(context);
        initPaint(context);
    }

    public ScanBorder(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initPaint(context);
    }

    public ScanBorder(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaint(context);
    }

    private void initPaint(Context context) {
        scanDrawable = ContextCompat.getDrawable(context, R.mipmap.qrcode_default_scan_line);
        mPaint.setColor(Color.parseColor("#ff654f"));           // 画笔颜色 - 黑色
        mPaint.setStyle(Paint.Style.STROKE);    // 填充模式 - 描边
        mPaint.setStrokeWidth(borderSize);              // 边框宽度 - 10

        animator = ValueAnimator.ofFloat(0F, 1F);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setDuration(5000);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            int middle = (int) (getHeight() * value);
            int division = scanDrawable.getIntrinsicHeight() / 2;
            scanDrawable.setBounds(size, middle - division, getWidth() - size, middle + division);
            invalidate();
        });
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        //左上
        path.moveTo(0, size);
        path.lineTo(0, 0);
        path.lineTo(size, 0);
        //右上
        path.moveTo(w - size, 0);
        path.lineTo(w, 0);
        path.lineTo(w, size);
        //左下
        path.moveTo(0, h - size);
        path.lineTo(0, h);
        path.lineTo(size, h);
        //右下
        path.moveTo(w - size, h);
        path.lineTo(w, h);
        path.lineTo(w, h - size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
            scanDrawable.draw(canvas);
            canvas.drawPath(path, mPaint);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animator.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        animator.cancel();
    }
}
