package com.common.view

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.ContextWrapper
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.IntDef
import androidx.appcompat.app.AppCompatDialog
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import com.common.R
import com.common.anko.dp
import com.common.anko.wrap_content


class TipDialog @JvmOverloads constructor(
    context: Context,
    themeResId: Int = R.style.TipDialog
) : AppCompatDialog(context, themeResId) {

    @IntDef(
        ICON_TYPE_NOTHING,
        ICON_TYPE_LOADING,
        ICON_TYPE_SUCCESS,
        ICON_TYPE_FAIL,
        ICON_TYPE_INFO
    )
    @Retention(AnnotationRetention.SOURCE)
    internal annotation class IconType

    init {
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE)
        setCanceledOnTouchOutside(false)
    }

    fun show(delay: Long) {
        super.show()
        window?.decorView?.postDelayed({ dismiss() }, delay)
    }

    override fun dismiss() {
        var context: Context? = context
        if (context is ContextWrapper) {
            context = context.baseContext
        }
        if (context is Activity) {
            if (context.isDestroyed || context.isFinishing) {
                return
            }
            super.dismiss()
        } else {
            try {
                super.dismiss()
            } catch (ignore: Throwable) {
            }
        }
    }

    companion object {
        /**
         * 不显示任何icon
         */
        const val ICON_TYPE_NOTHING = 0

        /**
         * 显示 Loading 图标
         */
        const val ICON_TYPE_LOADING = 1

        /**
         * 显示成功图标
         */
        const val ICON_TYPE_SUCCESS = 2

        /**
         * 显示失败图标
         */
        const val ICON_TYPE_FAIL = 3

        /**
         * 显示信息图标
         */
        const val ICON_TYPE_INFO = 4

    }

    /**
     * 生成默认的 [TipDialog]
     *
     * 提供了一个图标和一行文字的样式, 其中图标有几种类型可选。见 [IconType]
     */
    class Builder(private val mContext: Context) {
        @IconType
        private var mCurrentIconType = ICON_TYPE_NOTHING

        private var mTipWord: CharSequence? = null

        /**
         * 设置 icon 显示的内容
         *
         * @see IconType
         */
        fun setIconType(@IconType iconType: Int): Builder {
            mCurrentIconType = iconType
            return this
        }

        /**
         * 设置显示的文案
         */
        fun setTipWord(tipWord: CharSequence?): Builder {
            mTipWord = tipWord
            return this
        }

        /**
         * 创建 Dialog, 但没有弹出来, 如果要弹出来, 请调用返回值的 [Dialog.show] 方法
         *
         * @param cancelable 按系统返回键是否可以取消
         * @return 创建的 Dialog
         */
        @JvmOverloads
        fun create(cancelable: Boolean = true): TipDialog {
            val dialog = TipDialog(mContext)
            dialog.setCancelable(cancelable)
            dialog.setContentView(R.layout.dialog_tip)
            val contentWrap = dialog.findViewById<LinearLayout>(R.id.wrap_content)
            when (mCurrentIconType) {
                ICON_TYPE_LOADING -> {
                    val loadingView = LoadingView(mContext)
                    loadingView.layoutParams =
                        LinearLayout.LayoutParams(wrap_content, wrap_content)
                    contentWrap?.addView(loadingView)
                }
                ICON_TYPE_SUCCESS, ICON_TYPE_FAIL, ICON_TYPE_INFO -> {
                    val imageView = AppCompatImageView(mContext)
                    imageView.layoutParams =
                        LinearLayout.LayoutParams(wrap_content, wrap_content)
                    val res = when (mCurrentIconType) {
                        ICON_TYPE_SUCCESS -> R.drawable.icon_notify_done
                        ICON_TYPE_FAIL -> R.drawable.icon_notify_error
                        else -> R.drawable.icon_notify_info
                    }
                    imageView.setImageResource(res)
                    contentWrap?.addView(imageView)
                }
            }
            if (!mTipWord.isNullOrEmpty()) {
                val tipView = TextView(mContext)
                val tipViewLP: LinearLayout.LayoutParams =
                    LinearLayout.LayoutParams(wrap_content, wrap_content)
                if (mCurrentIconType != ICON_TYPE_NOTHING) {
                    tipViewLP.topMargin = 12.dp
                }
                tipView.layoutParams = tipViewLP
                tipView.ellipsize = TextUtils.TruncateAt.END
                tipView.gravity = Gravity.CENTER
                tipView.maxLines = 2
                tipView.setTextColor(ContextCompat.getColor(mContext, android.R.color.white))
                tipView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                tipView.text = mTipWord
                contentWrap?.addView(tipView)
            }
            return dialog
        }
    }
}