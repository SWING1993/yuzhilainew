package com.sharker.ui.live.adapter

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.live.Ppt
import com.sharker.image.loader.GlideApp
import com.sharker.image.loader.GlideRequests
import com.sharker.image.loader.tranform.BlurBitmapTransformation
import com.sharker.util.AppUtil
import com.sharker.util.ContextExt.width
import splitties.dimensions.dp
import splitties.views.padding


class PptItemAdapter(
    fragment: Fragment,
    private val event: (Ppt) -> Unit
) : ListAdapter<Ppt, PptItemAdapter.Vh>(Ppt.diffCallback) {
    private val requests: GlideRequests = GlideApp.with(fragment)
    private val mWidth: Int = fragment.requireContext().width() - 26.dp
    private val mHeight: Int = (mWidth * 9 / 16f).toInt()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.FrameLayout(autoAdd = false) {
            layoutParams = FrameLayout.LayoutParams(mWidth, mHeight)
            margin_top = 6
        })
    }

    override fun onBindViewHolder(helper: Vh, position: Int) {
        val item = getItem(position) ?: return
        helper.currentItem = item
        if (item.pptStatus != 2) {
            helper.ivLock.visibility = visible
            requests.load(AppUtil.unitUrl(item.pptUrl))
                .override(mWidth, mHeight)
                .fitCenter()
                .transform(BlurBitmapTransformation(100))
                .into(helper.ivCover)
        } else {
            helper.ivLock.visibility = gone
            requests.load(AppUtil.unitUrl(item.pptUrl))
                .override(mWidth, mHeight)
                .fitCenter()
                .into(helper.ivCover)
        }
    }

    val pptUrls: ArrayList<String>
        get() {
            val images = ArrayList<String>()
            var item: Ppt?
            for (i in 0 until itemCount) {
                item = getItem(i)
                if (item!!.pptStatus == 2) images.add(AppUtil.unitUrl(item.pptUrl))
            }
            return images
        }

    inner class Vh(root: FrameLayout) : RecyclerView.ViewHolder(root) {
        var currentItem: Ppt? = null
        val ivCover = root.ImageView {
            layoutParams = ViewGroup.LayoutParams(match_parent, match_parent)
            adjustViewBounds = true
            contentDescription = null
            scaleType = scale_center_crop
            transitionName = this.context.getString(R.string.share_anim_transition1)
        }

        val ivLock = root.ImageView {
            layoutParams = FrameLayout.LayoutParams(30.dp, 30.dp).also {
                it.gravity = gravity_center
            }
            padding = dp(2)
            scaleType = scale_fit_center
            vector_src = R.drawable.ic_lock
            visibility = View.GONE
            contentDescription = null
        }

        init {
            itemView.onClick = {
                if (currentItem != null) {
                    if (currentItem!!.pptStatus != 2) {
                        event.invoke(currentItem!!)
                    } else {
                        ivLock.visibility = gone
                        event.invoke(currentItem!!)
                    }
                }
            }
        }
    }
}