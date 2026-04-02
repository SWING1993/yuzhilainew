package com.sharker.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.Note
import com.sharker.bean.Section
import com.sharker.databinding.ItemCourseNoteBinding
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/2 16:25
 */
class NoteDetailAdapter(private val event: (Note) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mData: MutableList<Section<Note>> = mutableListOf()
    private var inflaterRef: WeakReference<LayoutInflater>? = null

    inner class VhContent(val vb: ItemCourseNoteBinding) : RecyclerView.ViewHolder(vb.root) {
        var currentNote: Note? = null

        init {
            vb.llContent.corner = 8F.dp
            vb.ivDel.onClick = { currentNote?.let { event.invoke(it) } }
            itemView.transitionName="detail_note"
        }
    }

    inner class VhHeader(val root: TextView) : RecyclerView.ViewHolder(root){
        init {
            itemView.transitionName="detail_note"
        }
    }

    override fun getItemViewType(position: Int): Int {
        val item = mData[position]
        return if (item.isHeader) {
            TYPE_HEADER
        } else {
            TYPE_CONTENT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_CONTENT) {
            val inflater = inflaterRef?.get() ?: LayoutInflater.from(parent.context)
            VhContent(ItemCourseNoteBinding.inflate(inflater, parent, false))
        } else {
            VhHeader(parent.TextView(autoAdd = false) {
                layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
                drawable_start = R.drawable.ic_note_catalog
                textSize = 13F
                padding_horizontal = 15
                textStyle = bold
                padding_top = 10
                text_color_res = R.color.color666666
                setBackgroundColor(Color.WHITE)
            })
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mData[position]
        if (holder is VhHeader) {
            if (item.isHeader) {
                holder.root.text = item.headerText
            }
        } else if (holder is VhContent) {
            if (!item.isHeader) {
                holder.currentNote = item.data
                holder.vb.tvContent.text = item.data?.noteContent
                holder.vb.tvTime.text = "发表于${item.data?.createTime}"
            }
        }
    }

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        inflaterRef = WeakReference(LayoutInflater.from(recyclerView.context))
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    fun submit(data: List<Section<Note>>) {
        val count = itemCount
        mData.clear()
        if (count != 0) {
            notifyItemRangeRemoved(0, count)
        }
        mData.addAll(data)
        notifyItemRangeInserted(0, data.size)
    }

    fun notifyRemoved(noteId: String) {
        val index = mData.indexOfFirst { it.data?.noteId == noteId }
        if (index in 0..itemCount) {
            mData.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    companion object {
        const val TYPE_HEADER = 0x010
        const val TYPE_CONTENT = 0x011
    }
}