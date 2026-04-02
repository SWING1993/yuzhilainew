package com.sharker.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.text.InputType
import android.util.AttributeSet
import android.util.TypedValue
import android.view.*
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.appcompat.widget.AppCompatEditText
import com.sharker.R
import com.sharker.util.DensityUtils
import java.util.*

class PasswordEdit @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatEditText(context, attrs, defStyleAttr) {
    //保存当前输入的密码
    var content: CharSequence? = null
        private set

    //密码长度
    private var pswBit = 0

    //密码框颜色
    private var borderColor = 0

    //密码框宽度
    private var borderWidth = 0f

    //密码框高度
    private var borderHeight = 0f

    //密码颜色
    private var txtColor = 0

    //密码字体大小
    private var txtSize = 0
    //输入时密码边框颜色
    private var inputBorderColor = 0
    //密码画笔
    private var textPaint: Paint? = null
    //边框画笔
    private var borderPaint: Paint? = null
    //输入时边框画笔
    private var inputBorderPaint: Paint? = null
    private var cursorPaint: Paint? = null
    //整个view的高度
    private var mHeight = 0
    //整个view的高度
    private var mWidth = 0
    //光标闪动间隔
    private var cursorDuration= 0
    //光标颜色
    private var cursorColor = 0
    private var isCursorShowing = false
    private var textChangedListener: TextChangedListener? = null
    private var timer: Timer? = null
    private var timerTask: TimerTask? = null

    init{
        NoPaste()
        val array = context.obtainStyledAttributes(attrs, R.styleable.PasswordEdit)
        pswBit = array.getInt(R.styleable.PasswordEdit_passwordBit, 4)
        borderWidth = array.getDimension(
            R.styleable.PasswordEdit_borderWidth,
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 45f, resources.displayMetrics)
        )
        borderHeight = array.getDimension(
            R.styleable.PasswordEdit_borderHeight,
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 2f, resources.displayMetrics)
        )
        borderColor =
            array.getColor(R.styleable.PasswordEdit_borderColor, Color.parseColor("#ececec"))
        inputBorderColor =
            array.getColor(R.styleable.PasswordEdit_borderColorEnable, Color.parseColor("#333333"))
        txtColor = array.getColor(R.styleable.PasswordEdit_textColor, Color.parseColor("#333333"))
        txtSize = array.getDimension(
            R.styleable.PasswordEdit_textSize,
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 25f, resources.displayMetrics)
        ).toInt()
        cursorDuration = array.getInt(R.styleable.PasswordEdit_cursorDuration, 500)
        cursorColor =
            array.getColor(R.styleable.PasswordEdit_cursorColor, Color.parseColor("#ff654f"))
        array.recycle()
        this.isFocusableInTouchMode = true
        this.isFocusable = true
        this.isCursorVisible = false
        this.filters = arrayOf<InputFilter>(LengthFilter(pswBit))
        initPaint()
    }

    /**
     * 禁止粘贴
     */
    private fun NoPaste() {
        isLongClickable = false
        setTextIsSelectable(false)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return
        }
        customInsertionActionModeCallback = object : ActionMode.Callback {
            override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
                return false
            }

            override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean {
                return false
            }

            override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
                return false
            }

            override fun onDestroyActionMode(mode: ActionMode) {}
        }
    }

    private fun initPaint() {
        //密码画笔初始化
        textPaint = Paint()
        textPaint!!.isAntiAlias = true
        textPaint!!.isFakeBoldText = true
        textPaint!!.color = txtColor
        textPaint!!.textSize = textSize.toFloat()

        //边框画笔初始化
        borderPaint = Paint()
        borderPaint!!.isAntiAlias = true
        borderPaint!!.color = borderColor
        borderPaint!!.style = Paint.Style.STROKE
        borderPaint!!.strokeWidth = borderHeight

        //输入时边框画笔初始化
        inputBorderPaint = Paint()
        inputBorderPaint!!.isAntiAlias = true
        inputBorderPaint!!.color = inputBorderColor
        inputBorderPaint!!.style = Paint.Style.STROKE
        inputBorderPaint!!.strokeWidth = borderHeight
        cursorPaint = Paint()
        cursorPaint!!.isAntiAlias = true
        cursorPaint!!.color = cursorColor
        cursorPaint!!.style = Paint.Style.FILL_AND_STROKE
        cursorPaint!!.strokeWidth = DensityUtils.dp2px(context, 2f).toFloat()
        timerTask = object : TimerTask() {
            override fun run() {
                isCursorShowing = !isCursorShowing
                postInvalidate()
            }
        }
        timer = Timer()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        width = w
        height = h
    }

    override fun onDraw(canvas: Canvas) {
        drawBorder(canvas)
        drawText(canvas)
        drawCursor(canvas)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        //cursorFlashTime为光标闪动的间隔时间
        timer!!.scheduleAtFixedRate(timerTask, 0, cursorDuration.toLong())
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        timer!!.cancel()
    }

    /**
     * 绘制光标
     */
    private fun drawCursor(canvas: Canvas) {
        if (!isCursorShowing && content!!.length < pswBit && hasFocus()) {
            val cursorPosition = content!!.length
            val startX = (width - borderWidth) / (pswBit - 1) * cursorPosition + borderWidth / 2
            val startY = borderWidth / 4
            val endY = borderWidth * 3 / 4
            canvas.drawLine(startX, startY, startX, endY, cursorPaint!!)
        }
    }

    private fun drawBorder(canvas: Canvas) {
        for (i in 0 until pswBit) {
            val startX = (width - borderWidth) / (pswBit - 1) * i
            val endX = startX + borderWidth
            val startY = height.toFloat()
            val endY = height.toFloat()
            if (i < content!!.length) {
                canvas.drawLine(startX, startY, endX, endY, inputBorderPaint!!)
            } else {
                canvas.drawLine(startX, startY, endX, endY, borderPaint!!)
            }
        }
    }

    private fun drawText(canvas: Canvas) {
        for (i in 0 until content!!.length) {
            val startX = (width - borderWidth) / (pswBit - 1) * i
            val startY = 0
            val baseX =
                (startX + borderWidth / 2 - textPaint!!.measureText(content!![i].toString()) / 2).toInt()
            val baseY =
                (startY + borderWidth / 2 - (textPaint!!.descent() + textPaint!!.ascent()) / 2).toInt()
            canvas.drawText(content!![i].toString(), baseX.toFloat(), baseY.toFloat(), textPaint!!)
        }
    }

    override fun onTextChanged(
        text: CharSequence,
        start: Int,
        lengthBefore: Int,
        lengthAfter: Int
    ) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter)
        content = text
        invalidate()
        if (textChangedListener != null) {
            if (text.length == pswBit) {
                textChangedListener!!.textCompleted(text)
            }
            // else textChangedListener.textChanged(text);
        }
    }

    fun setTextChangedListener(listener: TextChangedListener?) {
        textChangedListener = listener
    }

    override fun onSelectionChanged(selStart: Int, selEnd: Int) {
        super.onSelectionChanged(selStart, selEnd)
        val text: CharSequence? = text
        if (text != null) {
            if (selStart != text.length || selEnd != text.length) {
                setSelection(text.length, text.length)
                return
            }
        }
        super.onSelectionChanged(selStart, selEnd)
    }

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
        outAttrs.inputType = InputType.TYPE_CLASS_NUMBER //只允许输入数字
        outAttrs.imeOptions = EditorInfo.IME_ACTION_DONE
        return NumInputConnection(this, false)
    }

    private class NumInputConnection internal constructor(targetView: View?, fullEditor: Boolean) :
        BaseInputConnection(targetView, fullEditor) {
        override fun commitText(text: CharSequence, newCursorPosition: Int): Boolean {
            //这里是接收文本的输入法，我们只允许输入数字，则不做任何处理
            return super.commitText(text, newCursorPosition)
        }

        override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
            //屏蔽返回键，发送自己的删除事件
            return if (beforeLength == 1 && afterLength == 0) {
                (super.sendKeyEvent(
                    KeyEvent(
                        KeyEvent.ACTION_DOWN,
                        KeyEvent.KEYCODE_DEL
                    )
                )
                        && super.sendKeyEvent(
                    KeyEvent(
                        KeyEvent.ACTION_UP,
                        KeyEvent.KEYCODE_DEL
                    )
                ))
            } else super.deleteSurroundingText(
                beforeLength,
                afterLength
            )
        }
    }

    /**
     * 密码监听者
     */
    interface TextChangedListener {
        /**
         * 输入完成
         */
        fun textCompleted(text: CharSequence?)
    }
}