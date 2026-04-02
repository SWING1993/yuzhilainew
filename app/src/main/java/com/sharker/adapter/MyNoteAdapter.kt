package com.sharker.adapter

import android.content.Context
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.NoteByAlbum
import com.sharker.util.AppUtil
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/2 13:43
 */
class MyNoteAdapter(private val event: ((View, NoteByAlbum) -> Unit)? = null) :
    RecyclerView.Adapter<MyNoteAdapter.Vh>() {
    private val mData: MutableList<NoteByAlbum> = mutableListOf()
    private var contextRef: WeakReference<Context>? = null

    //笔记数量
    private val noteCount: MutableList<Int> = mutableListOf()

    inner class Vh(root: ConstraintLayout) : RecyclerView.ViewHolder(root) {
        var currentData: NoteByAlbum? = null
        val ivCover = root.ImageView {
            id = View.generateViewId()
            layoutParams = ConstraintLayout.LayoutParams(66.dp, 87.dp).also { lp ->
                lp.startToStart = ConstraintSet.PARENT_ID
                lp.topToTop = ConstraintSet.PARENT_ID
                lp.bottomToBottom = ConstraintSet.PARENT_ID
            }
            src = R.mipmap.icon_default_album
            scaleType = scale_center_crop
            corner = 2F.dp
        }
        val tvTitle = root.TextView {
            id = View.generateViewId()
            layoutParams = ConstraintLayout.LayoutParams(0, wrap_content).also { lp ->
                lp.topToTop = ivCover.id
                lp.startToEnd = ivCover.id
                lp.endToEnd = ConstraintSet.PARENT_ID
                lp.marginStart = 10.dp
                lp.topMargin = 8.dp
            }
            textSize = 14F
            text_color_res = R.color.mine_shaft
            textStyle = bold
            maxLines = 1
            ellipsize = ellipsize_end
        }
        val tvSubtitle = root.TextView {
            layoutParams = ConstraintLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                lp.topToBottom = tvTitle.id
                lp.startToStart = tvTitle.id
                lp.topMargin = 6.dp
            }
            textSize = 12F
            text_color_res = R.color.color666666
        }
        val tvCount = root.TextView {
            layoutParams = ConstraintLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                lp.bottomToBottom = ivCover.id
                lp.startToStart = tvTitle.id
                lp.bottomMargin = 8.dp
            }
            textSize = 12F
            text_color_res = R.color.color909090
        }

        init {
            itemView.onClick = {
                currentData?.let { data ->
                    event?.invoke(it, data)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.ConstraintLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, 117.dp)
            setBackgroundColor(Color.WHITE)
            corner = 4F.dp
            padding_horizontal = 15
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = mData[position]
        holder.currentData = item
        holder.itemView.transitionName = "detail${item.albumId}"
        Glide.with(contextRef?.get() ?: holder.ivCover.context)
            .load(AppUtil.unitUrl(item.albumCover))
            .placeholder(R.mipmap.icon_default_album)
            .error(R.mipmap.icon_default_album)
            .into(holder.ivCover)
        holder.tvTitle.text = item.albumTitle
        holder.tvSubtitle.text = item.albumSubtitle
        val count = item.courseList?.flatMap { it.noteList }?.count() ?: 0
        noteCount.add(position, count)
        holder.tvCount.text = "$count 条笔记"
    }

    override fun onBindViewHolder(holder: Vh, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            holder.tvCount.text = "${noteCount[position]} 条笔记"
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        contextRef = WeakReference(recyclerView.context)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    fun submit(data: List<NoteByAlbum>) {
        val count = itemCount
        mData.clear()
        if (count != 0) {
            notifyItemRangeRemoved(0, count)
        }
        mData.addAll(data)
        notifyItemRangeInserted(0, data.size)
    }

    fun notifyRemoved(album: NoteByAlbum) {
        val index = mData.indexOf(album)
        if (mData.remove(album) && index in 0..itemCount) {
            noteCount.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun notifyReduced(albumId: String) {
        val index = mData.indexOfFirst { it.albumId == albumId }
        if (index in 0..itemCount) {
            noteCount[index] -= 1
            notifyItemChanged(index, 1)
        }
    }
}