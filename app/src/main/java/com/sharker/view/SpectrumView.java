package com.sharker.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.sharker.R;
import com.sharker.util.DensityUtils;

import java.util.Timer;
import java.util.TimerTask;

/**
 * 自定义频谱
 */
public class SpectrumView extends View {
    //画笔
    private Paint paint;
    private int[] spectrum;
    //跳动指针的数量
    private int columnNum;
    private float columnWidth;
    //指针的颜色
    private int columnColor;
    //指针波动速率
    private int rate;

    private Timer timer;
    private TimerTask timerTask;
    private float i = 0;

    public SpectrumView(Context context) {
        this(context, null);
    }

    public SpectrumView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SpectrumView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        //取出自定义属性
        TypedArray ta = context.obtainStyledAttributes(attrs, R.styleable.SpectrumView);
        columnColor = ta.getColor(R.styleable.SpectrumView_color, ContextCompat.getColor(context, R.color.main_color));
        columnNum = ta.getInt(R.styleable.SpectrumView_columnNum, 4);
        columnWidth = ta.getDimensionPixelSize(R.styleable.SpectrumView_columnWidth, DensityUtils.dp2px(context, 3f));
        rate = ta.getInt(R.styleable.SpectrumView_rate, 30);
        ta.recycle();
        init();
    }

    /**
     * 初始化画笔与指针的集合
     */
    private void init() {
        spectrum = new int[columnNum];

        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(columnColor);

        for (int i = 0; i < spectrum.length; i++) {
            if (i % 3 == 0) {
                spectrum[i] = (int) (columnWidth * 2);
            } else if (i % 3 == 1) {
                spectrum[i] = (int) (columnWidth * 6);
            } else {
                spectrum[i] = (int) (columnWidth * 4);
            }
        }
    }

    public void setColumnNum(int columnNum) {
        this.columnNum = columnNum;
        spectrum = new int[columnNum];
    }

    public void setColumnWidth(float columnWidth) {
        this.columnWidth = columnWidth;
    }

    public void setColumnColor(int columnColor) {
        this.columnColor = columnColor;
    }

    public void setRate(int rate) {
        this.rate = rate;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        // 获取宽-测量规则的模式和大小
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        // 获取高-测量规则的模式和大小
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);
        // 设置wrap_content的默认宽 / 高值
        // 默认宽/高的设定并无固定依据,根据需要灵活设置
        // 类似TextView,ImageView等针对wrap_content均在onMeasure()对设置默认宽 / 高值有特殊处理,具体读者可以自行查看
        int mWidth = (int) (6 * columnWidth);
        int mHeight = (int) (6 * columnWidth);
        // 当布局参数设置为wrap_content时，设置默认值
        if (getLayoutParams().width == ViewGroup.LayoutParams.WRAP_CONTENT && getLayoutParams().height == ViewGroup.LayoutParams.WRAP_CONTENT) {
            setMeasuredDimension(mWidth, mHeight);
            // 宽 / 高任意一个布局参数为= wrap_content时，都设置默认值
        } else if (getLayoutParams().width == ViewGroup.LayoutParams.WRAP_CONTENT) {
            setMeasuredDimension(mWidth, heightSize);
        } else if (getLayoutParams().height == ViewGroup.LayoutParams.WRAP_CONTENT) {
            setMeasuredDimension(widthSize, mHeight);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        //将x坐标移动到逻辑原点，也就是左下角
        float basePointX = getPaddingLeft();
        float basePointY = 6 * columnWidth - getPaddingBottom();
        //循环绘制每一个指针。
        for (int i1 : spectrum) {
            //绘制指针，也就是绘制矩形
            canvas.drawRect(basePointX,
                    basePointY - i1,
                    basePointX + columnWidth,
                    basePointY,
                    paint);
            basePointX += columnWidth * 5 / 3;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        //cursorFlashTime为光标闪动的间隔时间
        timer = new Timer();
        timerTask = new TimerTask() {
            @Override
            public void run() {
                for (int j = 0; j < spectrum.length; j++) {
                    double r = Math.abs(Math.sin(i + j));
                    spectrum[j] = (int) ((6 * columnWidth - getPaddingTop() - getPaddingBottom()) * r);
                }
                i += 0.1;
                postInvalidate();
            }
        };
        timer.scheduleAtFixedRate(timerTask, 0, rate);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        timer.cancel();
        timer = null;
        timerTask.cancel();
        timerTask = null;
    }
}
