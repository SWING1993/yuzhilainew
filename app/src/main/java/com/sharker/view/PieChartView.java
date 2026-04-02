package com.sharker.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.Animation;
import android.view.animation.Transformation;

import com.sharker.bean.other.PieChartEntity;
import com.sharker.util.DensityUtils;

import java.util.List;

public class PieChartView extends View {
    private static final float PIE_ANIMATION_VALUE = 100;
    private static final int ANIMATION_DURATION = 800;
    //初始画弧所在的角度
    private static final int START_DEGREE = -90;
    //第一象限
    private static final int PART_ONE = 1;
    //第二象限
    private static final int PART_TWO = 2;
    //第三象限
    private static final int PART_THREE = 3;
    //第四象限
    private static final int PART_FOUR = 4;
    //饼图白色轮廓画笔
    private Paint mOuterLinePaint;
    //饼状图画笔
    private Paint mPiePaint;
    //内圆画笔
    private Paint mInnerPaint;
    //指示点画笔
    private Paint pointPaint;
    //指示线画笔
    private Paint linePaint;
    //文字画笔
    private Paint textPaint;
    //饼状图外圆半径
    private float mRadius;
    //构成饼状图的数据集合
    private List<PieChartEntity> mPieDataList;
    //绘制弧形的sweep数组
    private float[] mPieSweep;
    //饼状图动画效果
    private PieChartAnimation mAnimation;
    //轮廓线宽度
    private final float outerLineWidth = DensityUtils.dp2px(getContext(), 2f);
    //中心点坐标
    private float centerX, centerY;

    private final RectF mRectF = new RectF();

    private float eventX, eventY;

    private OnQuadrantClickListener mListener;

    public void setOnQuadrantClickListener(OnQuadrantClickListener mListener) {
        this.mListener = mListener;
    }

    public PieChartView(Context context) {
        this(context, null);
    }

    public PieChartView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public PieChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    //初始化画笔和效果动画
    private void init() {
        mOuterLinePaint = new Paint();
        mOuterLinePaint.setAntiAlias(true);
        mOuterLinePaint.setStyle(Paint.Style.STROKE);
        mOuterLinePaint.setStrokeWidth(outerLineWidth);
        mOuterLinePaint.setColor(Color.WHITE);

        mPiePaint = new Paint();
        mPiePaint.setAntiAlias(true);
        mPiePaint.setStyle(Paint.Style.FILL);
        //设置动画
        mAnimation = new PieChartAnimation();
        mAnimation.setDuration(ANIMATION_DURATION);

        mInnerPaint = new Paint();
        mInnerPaint.setColor(Color.WHITE);
        mInnerPaint.setStyle(Paint.Style.FILL);
        mInnerPaint.setAntiAlias(true);

        pointPaint = new Paint();
        pointPaint.setStyle(Paint.Style.FILL);
        pointPaint.setAntiAlias(true);

        linePaint = new Paint();
        linePaint.setAntiAlias(true);
        linePaint.setStrokeWidth(DensityUtils.dp2px(getContext(), 1f));

        textPaint = new Paint();
        textPaint.setAntiAlias(true);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        mRadius = Math.min(getMeasuredWidth(), getMeasuredHeight()) / 4f;
        centerX = getMeasuredWidth() / 2f;
        centerY = getMeasuredHeight() / 2f;
        mRectF.set(centerX - mRadius,
                centerY - mRadius,
                centerX + mRadius,
                centerY + mRadius);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mPieDataList != null && !mPieDataList.isEmpty()) {
            float pieStart = START_DEGREE;
            for (int i = 0; i < mPieDataList.size(); i++) {
                mPiePaint.setColor(mPieDataList.get(i).getColor());
                float pieSweep = mPieDataList.get(i).getPercent() * 360;
                canvas.drawArc(mRectF, pieStart, mPieSweep[i], true, mPiePaint);
                canvas.drawArc(mRectF, pieStart, mPieSweep[i], true, mOuterLinePaint);
                drawLineAndText(canvas, pieStart, mPieSweep[i],
                        mPieDataList.get(i).getColor(),
                        mPieDataList.get(i).getTitle(),
                        mPieDataList.get(i).getDescription());
                pieStart += pieSweep;
            }
        } else {
            mPiePaint.setColor(Color.parseColor("#dadada"));//灰色
            canvas.drawCircle(centerX, centerY, mRadius, mPiePaint);
        }
        canvas.drawCircle(centerX, centerY, (float) (mRadius * 0.5), mInnerPaint);
    }

    /**
     * 画指示线 和文字
     */
    private void drawLineAndText(Canvas canvas, float startAngle,
                                 float sweepAngle, int color, String title,
                                 String description) {
        float cosX = (float) Math.cos((2 * startAngle + sweepAngle) / 2 * Math.PI / 180);
        float sinY = (float) Math.sin((2 * startAngle + sweepAngle) / 2 * Math.PI / 180);
        float stopX = (mRadius + DensityUtils.dp2px(getContext(), 12f)) * cosX;
        float stopY = (mRadius + DensityUtils.dp2px(getContext(), 12f)) * sinY;
        pointPaint.setColor(color);
        canvas.drawCircle(centerX + (mRadius + DensityUtils.dp2px(getContext(), 5f)) * cosX,
                centerY + (mRadius + DensityUtils.dp2px(getContext(), 5f)) * sinY,
                DensityUtils.dp2px(getContext(), 2f),
                pointPaint);
        linePaint.setColor(color);
        canvas.drawLine(centerX + (mRadius + DensityUtils.dp2px(getContext(), 5f)) * cosX,
                centerY + (mRadius + DensityUtils.dp2px(getContext(), 5f)) * sinY,
                stopX + centerX,
                stopY + centerY, linePaint);

        if (stopX > 0) {
            canvas.drawLine(centerX + stopX,
                    centerY + stopY,
                    centerX * 2 - getPaddingEnd() - DensityUtils.dp2px(getContext(), 14),
                    centerY + stopY, linePaint);

            textPaint.setTextSize(DensityUtils.sp2px(getContext(), 13f));
            textPaint.setFakeBoldText(true);
            textPaint.setColor(Color.parseColor("#333333"));
            canvas.drawText(title, 0, title.length(),
                    centerX * 2 - getPaddingEnd() - DensityUtils.dp2px(getContext(), 14) - textPaint.measureText(title),
                    centerY + stopY - DensityUtils.dp2px(getContext(), 5f), textPaint);

            textPaint.setTextSize(DensityUtils.sp2px(getContext(), 12f));
            textPaint.setFakeBoldText(false);
            textPaint.setColor(Color.parseColor("#666666"));
            canvas.drawText(description, 0, description.length(),
                    centerX * 2 - getPaddingEnd() - DensityUtils.dp2px(getContext(), 14) - textPaint.measureText(description),
                    centerY + stopY + DensityUtils.dp2px(getContext(), 17f), textPaint);
        } else {
            canvas.drawLine(centerX + stopX,
                    centerY + stopY,
                    getPaddingStart() + DensityUtils.dp2px(getContext(), 14f),
                    centerY + stopY, linePaint);

            textPaint.setTextSize(DensityUtils.sp2px(getContext(), 13f));
            textPaint.setFakeBoldText(true);
            textPaint.setColor(Color.parseColor("#333333"));
            canvas.drawText(title, 0, title.length(),
                    getPaddingStart() + DensityUtils.dp2px(getContext(), 14f),
                    centerY + stopY - DensityUtils.dp2px(getContext(), 5f), textPaint);

            textPaint.setTextSize(DensityUtils.sp2px(getContext(), 12f));
            textPaint.setFakeBoldText(false);
            textPaint.setColor(Color.parseColor("#666666"));
            canvas.drawText(description, 0, description.length(),
                    getPaddingStart() + DensityUtils.dp2px(getContext(), 14f),
                    centerY + stopY + DensityUtils.dp2px(getContext(), 17f), textPaint);
        }
    }

    /**
     * 设置需要绘制的数据集合
     */
    public void setData(List<PieChartEntity> pieDataList) {
        if (pieDataList == null) {
            invalidate();
        } else {
            this.mPieDataList = pieDataList;
            if (mPieSweep == null) {
                mPieSweep = new float[mPieDataList.size()];
            }
            startAnimation(mAnimation);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        clearAnimation();
    }

    private class PieChartAnimation extends Animation {
        @Override
        protected void applyTransformation(float interpolatedTime, Transformation t) {
            super.applyTransformation(interpolatedTime, t);
            mPieSweep = new float[mPieDataList.size()];
            if (interpolatedTime < 1.0f) {
                for (int i = 0; i < mPieDataList.size(); i++) {
                    mPieSweep[i] = (mPieDataList.get(i).getPercent() * PIE_ANIMATION_VALUE) * interpolatedTime / PIE_ANIMATION_VALUE * 360;
                }
            } else {
                for (int i = 0; i < mPieDataList.size(); i++) {
                    mPieSweep[i] = mPieDataList.get(i).getPercent() * 360;
                }
            }
            invalidate();
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                eventX = event.getX();
                eventY = event.getY();
                break;
            case MotionEvent.ACTION_UP:
                float dx = event.getX() - eventX;
                float dy = event.getY() - eventY;
                float distance = (float) Math.sqrt(Math.pow(dx, 2) + Math.pow(dy, 2));
                if (distance < ViewConfiguration.get(getContext()).getScaledTouchSlop()) {
                    doOnSpecialTypeClick();
                }
                eventX = 0;
                eventY = 0;
                break;
        }
        return true;
    }

    private void doOnSpecialTypeClick() {
        if (mPieDataList == null || mPieDataList.isEmpty()) {
            return;
        }
        double alfa = 0;
        float startArc = 0;
        int which = touchOnWhichPart();
        switch (which) {
            case PART_ONE:
                alfa = Math.atan2(eventX - centerX, centerY - eventY) * 180 / Math.PI;
                break;
            case PART_TWO:
                alfa = Math.atan2(eventY - centerY, eventX - centerX) * 180 / Math.PI + 90;
                break;
            case PART_THREE:
                alfa = Math.atan2(centerX - eventX, eventY - centerY) * 180 / Math.PI + 180;
                break;
            case PART_FOUR:
                alfa = Math.atan2(centerY - eventY, centerX - eventX) * 180 / Math.PI + 270;
                break;
        }
        for (PieChartEntity data : mPieDataList) {
            startArc += data.getPercent() * 360;
            if (alfa != 0 && alfa < startArc) {
                if (mListener != null) mListener.onQuadrantClick(data.getDescription());
                break;
            }
        }
    }

    /**
     * 4      |     1
     * -----|-----
     * 3     |      2
     * 圆被分成四等份，判断点击在园的哪一部分
     */
    private int touchOnWhichPart() {
        if (eventX > centerX) {
            if (eventY > centerY) return PART_TWO;
            else return PART_ONE;
        } else {
            if (eventY > centerY) return PART_THREE;
            else return PART_FOUR;
        }
    }

    public interface OnQuadrantClickListener {
        void onQuadrantClick(String type);
    }
}