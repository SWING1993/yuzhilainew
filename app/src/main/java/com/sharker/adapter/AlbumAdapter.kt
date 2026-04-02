package com.sharker.adapter

import android.view.ViewGroup
import android.widget.TextView
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.AlbumData
import com.sharker.databinding.CellAlbumBinding
import com.sharker.util.AppUtil
import com.sharker.util.DateUtils
import com.sharker.view.RoundBackgroundSpan2
import splitties.dimensions.dp
import splitties.init.appCtx
import splitties.resources.color
import splitties.systemservices.layoutInflater

class AlbumAdapter(private val event: ((AlbumData) -> Unit)? = null) :
    ListAdapter<AlbumData, AlbumAdapter.Vh>(AlbumDifferCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(CellAlbumBinding.inflate(parent.layoutInflater, parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val data = getItem(position) ?: return
        holder.currentData = data
        Glide.with(appCtx)
            .load(AppUtil.unitUrl(data.albumCover))
            .placeholder(R.mipmap.icon_default_album)
            .error(R.mipmap.icon_default_album)
            .transform(RoundedCorners(4.dp))
            .into(holder.vb.ivCover)
        holder.vb.tvType.text=data.requireCollege(appCtx)
        holder.vb.tvNew.isVisible = DateUtils.isLatestWeek(data.albumCreateTime)
        holder.vb.tvLook.text = String.format(appCtx.getString(R.string.person_num), data.albumViews)
        holder.vb.tvTitle.text = data.albumTitle
        "${data.lecturerName}   ${data.lecturerIntro}".also { holder.vb.tvSubtitle.text = it }
        holder.vb.tvTag.setText(buildSpannedString {
            var currentWidth = 0
            for (txt in data.albumLabels) {
                val span = RoundBackgroundSpan2(appCtx.dp(3F), appCtx.dp(5), appCtx.color(R.color.colorFFEAE7))
                val size = span.getSize( holder.vb.tvTag.paint, txt, 0, txt.length, null)
                if (currentWidth + size <=  holder.vb.tvTag.maxWidth) {
                    inSpans(span) { append(txt) }
                    currentWidth += size
                } else {
                    break
                }
            }
        }, TextView.BufferType.SPANNABLE)
    }

    override fun getItemViewType(position: Int): Int {
        return RvType_Album
    }

    inner class Vh(val vb: CellAlbumBinding) : RecyclerView.ViewHolder(vb.root) {
        var currentData: AlbumData? = null

        init {
            vb.tvNew.corner= appCtx.dp(3F)
            itemView.onClick = {
                currentData?.let {
                    event?.invoke(it)
                }
            }
        }
    }

    companion object {
        const val RvType_Album = 1000
    }
}