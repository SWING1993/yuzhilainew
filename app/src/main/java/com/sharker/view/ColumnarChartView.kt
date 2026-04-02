package com.sharker.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.ContextCompat
import com.common.anko.dp
import com.common.anko.sp
import com.sharker.R
import kotlin.math.ceil


/**
 * @description:
 * @author: 79120
 * @date :   2021/11/8 15:57
 *
 */
class ColumnarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    @LinearLayoutCompat.OrientationMode
    private var orientation: Int
    private var mPaintBar = Paint()
    private var mPaintLine = Paint()
    private var mPaintText = Paint()

    private var scaleTextSpace: Int //刻度与文字之间的间距
    private var scaleSpace: Int //每个刻度之间的间距 px
    private var itemSpace: Int //柱状条之间的间距(4/5 倍的itemWidth)
    private var itemWidth: Int //柱状条的宽度

    //刻度递增的值
    private var valueSpace: Int = 0

    //绘制柱形图的坐标起点
    private var startX = 0
    private var startY = 0
    private var mTextSize: Float
    private var mTextColor: Int
    private var mLineColor: Int

    //是否要展示柱状条对应的值
    private var isShowValueText: Boolean
    private var mColumnarColor: Int

    private var mTextRect = Rect()

    //y轴上文字宽度
    private var mYTextWidth = 0

    //一般情况下的文字高度
    private var mGeneralTextHeight = 0

    //数据值
    private var mData: MutableList<Int> = ArrayList()
    private var mScaleAxisList: MutableList<Int> = ArrayList()
    private var mDescAxisList: MutableList<String> = ArrayList()

    init {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.ColumnarChartView)
        isShowValueText = typedArray.getBoolean(R.styleable.ColumnarChartView_showValueText, true)
        mColumnarColor = typedArray.getColor(
            R.styleable.ColumnarChartView_columnarColor,
            ContextCompat.getColor(context, R.color.main_color)
        )
        itemWidth = typedArray.getDimensionPixelOffset(R.styleable.ColumnarChartView_itemWidth, 100)
        itemSpace = typedArray.getDimensionPixelOffset(
            R.styleable.ColumnarChartView_itemSpace,
            itemWidth * 4 / 5
        )
        scaleSpace =
            typedArray.getDimensionPixelOffset(R.styleable.ColumnarChartView_scaleSize, 100)
        mTextSize = typedArray.getDimension(R.styleable.ColumnarChartView_textSize, 12F.sp)
        mTextColor = typedArray.getColor(R.styleable.ColumnarChartView_textColor, Color.BLACK)
        scaleTextSpace =
            typedArray.getDimensionPixelOffset(R.styleable.ColumnarChartView_textMargin, 4.dp)
        mLineColor = typedArray.getColor(
            R.styleable.ColumnarChartView_lineColor,
            Color.parseColor("#D3D4D5")
        )
        valueSpace = typedArray.getInt(R.styleable.ColumnarChartView_valueSpace, 20)
        orientation = typedArray.getInt(R.styleable.ColumnarChartView_orientation, HORIZONTAL)
        typedArray.recycle()
        //设置边缘特殊效果
        val paintBGBlur = BlurMaskFilter(1F, BlurMaskFilter.Blur.INNER)
        //绘制柱状图的画笔
        mPaintBar.style = Paint.Style.FILL
        mPaintBar.isAntiAlias = true
        mPaintBar.color = mColumnarColor
        mPaintBar.maskFilter = paintBGBlur
        //绘制直线的画笔
        mPaintLine.color = mLineColor
        mPaintLine.isAntiAlias = true
        mPaintLine.style = Paint.Style.STROKE
        mPaintLine.strokeWidth = 1F

        //绘制文字的画笔
        mPaintText.textSize = mTextSize
        mPaintText.color = mTextColor
        mPaintText.isAntiAlias = true
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        //保存测量结果
        setMeasuredDimension(
            getMeasureWidth(widthMeasureSpec),
            getMeasureHeight(heightMeasureSpec)
        )
    }

    private fun getMeasureWidth(widthMeasureSpec: Int): Int {
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        var widthSize = MeasureSpec.getSize(widthMeasureSpec)
        if (isHorizontal()) {
            if (widthMode == MeasureSpec.EXACTLY) {
                if (mDescAxisList.isNotEmpty()) {
                    itemWidth = (widthSize - startX - paddingEnd) * 5 / (9 * mDescAxisList.size)
                    itemSpace = 4 * itemWidth / 5
                }
            } else {
                widthSize = paddingStart + paddingEnd + mYTextWidth + scaleTextSpace
                widthSize += mData.size * (itemSpace + itemWidth)
            }
        } else {
            if (widthMode == MeasureSpec.EXACTLY) {
                if (mScaleAxisList.isNotEmpty()) {
                    mPaintText.getTextBounds(
                        mScaleAxisList[mScaleAxisList.size - 1].toString(),
                        0,
                        mScaleAxisList[mScaleAxisList.size - 1].toString().length,
                        mTextRect
                    )
                    val endTextWithSpace =
                        mTextRect.width() + if (isShowValueText) scaleTextSpace else 0
                    scaleSpace =
                        (widthSize - paddingStart - paddingEnd - mYTextWidth - scaleTextSpace - endTextWithSpace) / (mScaleAxisList.size - 1)
                }
            } else {
                widthSize =
                    paddingStart + paddingEnd + mYTextWidth + scaleTextSpace + if (mScaleAxisList.isNotEmpty()) {
                        mPaintText.getTextBounds(
                            mScaleAxisList[mScaleAxisList.size - 1].toString(),
                            0,
                            mScaleAxisList[mScaleAxisList.size - 1].toString().length,
                            mTextRect
                        )
                        val endTextWithSpace =
                            mTextRect.width() + if (isShowValueText) scaleTextSpace else 0
                        scaleSpace * (mScaleAxisList.size - 1) + endTextWithSpace
                    } else 0
            }
        }
        return widthSize
    }

    private fun getMeasureHeight(heightMeasureSpec: Int): Int {
        //顶部文字（包含间距），无论是否显示文字都留一个文字的高度
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        var heightSize = MeasureSpec.getSize(heightMeasureSpec)
        if (isHorizontal()) {
            val topTextHeightWithSpace =
                mGeneralTextHeight + if (isShowValueText) scaleTextSpace else 0
            if (heightMode == MeasureSpec.EXACTLY) {
                if (mScaleAxisList.isNotEmpty()) {
                    scaleSpace =
                        (heightSize - paddingTop - paddingBottom - mGeneralTextHeight - scaleTextSpace - topTextHeightWithSpace) / (mScaleAxisList.size - 1)
                }
            } else {
                heightSize = paddingTop + paddingBottom
                //顶部文字和间距
                heightSize += topTextHeightWithSpace
                //刻度间距
                heightSize += if (mScaleAxisList.isNotEmpty()) (mScaleAxisList.size - 1) * scaleSpace else 0
                //底部文字和间距
                heightSize += mGeneralTextHeight + scaleTextSpace
            }
        } else {
            if (heightMode == MeasureSpec.EXACTLY) {
                if (mDescAxisList.isNotEmpty()) {
                    itemWidth =
                        (heightSize - paddingBottom - mGeneralTextHeight - scaleTextSpace) * 5 / (9 * mDescAxisList.size)
                    itemSpace = 4 * itemWidth / 5
                }
            } else {
                heightSize = paddingTop + paddingBottom
                //刻度间距
                heightSize += mDescAxisList.size * (itemWidth + itemSpace)
                //底部文字和间距
                heightSize += mGeneralTextHeight + scaleTextSpace
            }
        }
        //坐标原点 y轴起点
        startY = heightSize - mGeneralTextHeight - scaleTextSpace - paddingBottom
        return heightSize
    }

    override fun onDraw(canvas: Canvas) {
        for (i in mScaleAxisList.indices) {
            drawScaleText(canvas, i)
            drawLine(canvas, i)
        }
        for (j in mDescAxisList.indices) {
            drawDescText(canvas, j)
            drawColumnar(canvas, j)
        }
    }

    //绘制刻度的文字
    private fun drawScaleText(canvas: Canvas, position: Int) {
        val mScaleText = mScaleAxisList[position].toString()
        mPaintText.getTextBounds(mScaleText, 0, mScaleText.length, mTextRect)
        val mTempX: Float
        val mTempY: Float
        if (isHorizontal()) {
            mTempX = paddingStart + (mYTextWidth - mTextRect.width()) / 2F
            mTempY = startY - position * scaleSpace + mTextRect.height() / 2F
        } else {
            mTempX = startX + position * scaleSpace - mTextRect.width() / 2F
            mTempY = startY.toFloat() + scaleTextSpace + mTextRect.height()
        }
        canvas.drawText(mScaleText, mTempX, mTempY, mPaintText)
    }

    //画刻度线
    private fun drawLine(canvas: Canvas, position: Int) {
        val startTempX: Float
        val startTempY: Float
        val stopTempX: Float
        val stopTempY: Float
        if (isHorizontal()) {
            startTempX = startX.toFloat()
            startTempY = startY.toFloat() - scaleSpace * position
            stopTempX = (width - paddingEnd).toFloat()
            stopTempY = startTempY
        } else {
            startTempX = startX.toFloat() + scaleSpace * position
            startTempY = startY.toFloat()
            stopTempX = startTempX
            stopTempY = paddingTop.toFloat()
        }
        canvas.drawLine(startTempX, startTempY, stopTempX, stopTempY, mPaintLine)
    }

    //回执描述文字
    private fun drawDescText(canvas: Canvas, position: Int) {
        val mDescText = mDescAxisList[position]
        mPaintText.getTextBounds(mDescText, 0, mDescText.length, mTextRect)
        val mTempX: Float
        val mTempY: Float
        if (isHorizontal()) {
            mTempX =
                startX.toFloat() + itemSpace / 2 + (itemWidth + itemSpace) * position + (itemWidth - mTextRect.width()) / 2
            mTempY = startY.toFloat() + scaleTextSpace + mTextRect.height()
        } else {
            mTempX = paddingStart.toFloat()
            mTempY =
                paddingTop + (mTextRect.height() + itemWidth) / 2F + (itemWidth + itemSpace) * position
        }
        canvas.drawText(mDescText, mTempX, mTempY, mPaintText)
    }

    //绘制柱状条
    private fun drawColumnar(canvas: Canvas, position: Int) {
        //绘制柱状条上的值
        if (isShowValueText) {
            val valueStr = mData[position].toString()
            mPaintText.getTextBounds(valueStr, 0, valueStr.length, mTextRect)
            val mTempX: Float
            val mTempY: Float
            if (isHorizontal()) {
                mTempX =
                    startX.toFloat() + itemSpace / 2 + (itemWidth + itemSpace) * position + (itemWidth - mTextRect.width()) / 2
                mTempY =
                    startY.toFloat() - scaleTextSpace - mData[position] * (scaleSpace.toFloat() / valueSpace)
            } else {
                mTempX =
                    startX.toFloat() + scaleTextSpace + mData[position] * (scaleSpace.toFloat() / valueSpace)
                mTempY =
                    paddingTop + (itemSpace + itemWidth) * position + (itemWidth + mTextRect.height()) / 2F
            }
            canvas.drawText(valueStr, mTempX, mTempY, mPaintText)
        }
        val left: Float
        val top: Float
        val right: Float
        val bottom: Float
        if (isHorizontal()) {
            left = startX.toFloat() + itemSpace / 2 + position * (itemWidth + itemSpace)
            top = startY.toFloat() - mData[position] * (scaleSpace.toFloat() / valueSpace)
            right = left + itemWidth
            bottom = startY.toFloat()
        } else {
            left = startX.toFloat()
            top = (paddingTop + (itemSpace + itemWidth) * position).toFloat()
            right = startX.toFloat() + mData[position] * (scaleSpace.toFloat() / valueSpace)
            bottom = top + itemWidth
        }
        canvas.drawRect(left, top, right, bottom, mPaintBar)
    }

    /**
     * 根据真实的数据刷新界面
     *
     * @param data
     * @param descList
     */
    fun updateValueData(
        data: MutableList<Int>,
        descList: MutableList<String>
    ) {
        if (descList.isEmpty()) return
        require(data.size == descList.size)
        mData = data
        mDescAxisList = descList
        mScaleAxisList.clear()
        mData.maxOrNull()?.let {
            var i = 0
            while (valueSpace * i <= it) {
                mScaleAxisList.add(valueSpace * i)
                i++
            }
        }
        if (mScaleAxisList.size < 6) {
            for (i in mScaleAxisList.size until 6) {
                mScaleAxisList.add(valueSpace * i)
            }
        }
        val fm = mPaintText.fontMetrics
        mGeneralTextHeight = ceil((fm.descent - fm.ascent).toDouble()).toInt()
        mYTextWidth = if (isHorizontal()) {
            if (mScaleAxisList.size > 0) {
                mPaintText.getTextBounds(
                    mScaleAxisList[mScaleAxisList.size - 1].toString(),
                    0,
                    mScaleAxisList[mScaleAxisList.size - 1].toString().length,
                    mTextRect
                )
                mTextRect.width()
            } else 0
        } else {
            val max = mDescAxisList.maxByOrNull { it.length }?.let {
                mPaintText.getTextBounds(it, 0, it.length, mTextRect)
            }
            if (max != null) mTextRect.width() else 0
        }
        //文字+文字与刻度之间间距
        startX = paddingStart + scaleTextSpace + mYTextWidth
        requestLayout()
        invalidate()
    }

    fun setOrientation(@LinearLayoutCompat.OrientationMode mode: Int) {
        this.orientation = mode
    }

    private fun isHorizontal(): Boolean {
        return orientation == HORIZONTAL
    }

    companion object {
        const val HORIZONTAL = 1
        const val VERTICAL = 2
    }
}
