package com.sharker.view

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import com.common.anko.*
import com.sharker.R
import com.common.view.LoadingView

/**
 * @description:
 * @author:  79120
 * @date :   2022/1/11 15:51
 */
class StatusView(private val parent: ViewGroup) {
    private var loadingView: ViewGroup? = null
    private var emptyView: ViewGroup? = null
    private var errorView: ViewGroup? = null

    fun loading(init: (ViewGroup.() -> Unit)? = null) {
        loadingView ?: initLoadingView(init)
        emptyView?.let { parent.removeView(it) }
        errorView?.let { parent.removeView(it) }
        parent.removeView(loadingView)
        parent.addView(loadingView)
        parent.bringChildToFront(loadingView)
    }

    private fun initLoadingView(init: (ViewGroup.() -> Unit)? = null) {
        loadingView = parent.LinearLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            background = ColorDrawable(Color.WHITE)
            gravity = gravity_center
            orientation = vertical
            init?.invoke(this)

            addView(
                LoadingView(context).apply {
                    layoutParams = FrameLayout.LayoutParams(40.dp, 40.dp).also {
                        it.gravity = gravity_center
                        it.bottomMargin = 40.dp
                    }
                    setSize(28.dp)
                    setColor(ContextCompat.getColor(context, R.color.mine_shaft))
                }
            )

            TextView {
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                text = context.getString(R.string.brvah_loading)
                text_color_res = R.color.color666666
                margin_bottom = 80
                textSize = 13F
            }
        }
    }

    fun empty(text: String? = null, init: (ViewGroup.() -> Unit)? = null) {
        emptyView ?: initEmptyView(text ?: parent.resources.getString(R.string.no_data), init)
        errorView?.let { parent.removeView(it) }
        if (loadingView == null) {
            parent.removeView(emptyView)
            parent.addView(emptyView)
            parent.bringChildToFront(emptyView)
        } else {
            parent.postDelayed({
                parent.removeView(loadingView)
                parent.removeView(emptyView)
                parent.addView(emptyView)
                parent.bringChildToFront(emptyView)
            }, 1000)
        }
    }

    private fun initEmptyView(content: String, init: (ViewGroup.() -> Unit)? = null) {
        emptyView = parent.LinearLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            background = ColorDrawable(Color.WHITE)
            orientation = vertical
            gravity = gravity_center
            init?.invoke(this)

            ImageView {
                layoutParams = ViewGroup.LayoutParams(137.dp, 74.dp)
                src = R.mipmap.icon_no_data
            }

            TextView {
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                margin_top = 30
                margin_bottom = 80
                text = content
                textSize = 13F
                text_color_res = R.color.color666666
            }
        }
    }

    fun error(init: (ViewGroup.() -> Unit)? = null) {
        errorView ?: initErrorView(init)
        emptyView?.let { parent.removeView(it) }
        if (loadingView == null) {
            parent.removeView(errorView)
            parent.addView(errorView)
            parent.bringChildToFront(errorView)
        } else {
            parent.postDelayed({
                parent.removeView(loadingView)
                parent.removeView(errorView)
                parent.addView(errorView)
                parent.bringChildToFront(errorView)
            }, 1000)
        }
    }

    private fun initErrorView(init: (ViewGroup.() -> Unit)? = null) {
        errorView = parent.LinearLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            orientation = vertical
            gravity = gravity_center
            background = ColorDrawable(Color.WHITE)
            init?.invoke(this)

            ImageView {
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                src = R.mipmap.icon_no_net
            }

            TextView {
                layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                margin_top = 30
                margin_bottom = 80
                text = "网络出小差了，请检测后重试"
                textSize = 13F
                text_color_res = R.color.color666666
            }
        }
    }

    fun dismiss() {
        loadingView?.let { parent.removeView(it) }
        emptyView?.let { parent.removeView(it) }
        errorView?.let { parent.removeView(it) }
    }
}