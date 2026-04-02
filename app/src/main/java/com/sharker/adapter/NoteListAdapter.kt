package com.sharker.adapter

import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.sharker.R
import com.sharker.bean.Note
import com.sharker.bean.NoteForAdapter
import splitties.dimensions.dp
import splitties.views.padding

/**
 * @description:
 * @author:  79120
 * @date :   2022/10/28 17:22
 */
class NoteListAdapter(private val delEvent: (String) -> Unit) :
    RecyclerView.Adapter<NoteListAdapter.Vh>() {
    private val mData: MutableList<NoteForAdapter> = mutableListOf()

    inner class Vh(root: LinearLayout) : RecyclerView.ViewHolder(root) {
        var currentNoteId: String? = null

        val tvContent = root.TextView {
            layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
            textSize = 14F
            text_color_res = R.color.mine_shaft
            line_space_extra = 5F.dp
        }
        val tvTitle = root.TextView {
            layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
            textSize = 13F
            textStyle = bold
            text_color_res = R.color.color666666
            gravity = gravity_center_vertical
            drawable_start = R.drawable.ic_note_catalog
        }
        lateinit var tvTime: TextView

        init {
            root.View(autoAdd = false) {
                layoutParams = LinearLayout.LayoutParams(wrap_content, 1.px).also { lp ->
                    lp.topMargin = 10.dp
                    lp.bottomMargin = 10.dp
                }
                background_res = R.color.colorDDDDDD
                root.addView(this, 1)
            }
            root.LinearLayout {
                layoutParams = LinearLayout.LayoutParams(match_parent, wrap_content).also { lp ->
                    lp.topMargin = 6.dp
                }
                orientation = horizontal
                gravity = gravity_center_vertical

                tvTime = TextView {
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                    textSize = 12F
                    text_color_res = R.color.color909090
                }

                TextView {
                    layoutParams =
                        LinearLayout.LayoutParams(wrap_content, wrap_content).also { lp ->
                            lp.marginStart = 15.dp
                        }
                    textSize = 12F
                    gravity = gravity_center_vertical
                    text_color_res = R.color.colorF66C5E
                    text = context.getString(R.string.delete)
                    onClick = {
                        currentNoteId?.let { delEvent.invoke(it) }
                    }
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
        return Vh(parent.LinearLayout(autoAdd = false) {
            layoutParams = ViewGroup.LayoutParams(match_parent, wrap_content)
            orientation = vertical
            padding = dp(10)
            background_res = R.color.colorF2F2F2
            corner = 4F.dp
        })
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        val item = mData[position]
        holder.currentNoteId = item.noteId
        holder.tvContent.text = item.noteContent
        holder.tvTitle.text = item.courseTitle
        holder.tvTime.text = String.format("发表于%s", item.createTime)
    }

    override fun getItemCount(): Int {
        return mData.count()
    }

    fun addNotes(notes: List<NoteForAdapter>) {
        val originCount = itemCount
        if (originCount != 0) {
            mData.clear()
            notifyItemRangeRemoved(0, originCount)
        }
        mData.addAll(notes)
        notifyItemRangeInserted(0, notes.count())
    }

    fun addNote(note: Note?, courseTitle: String?) {
        mData.add(0, NoteForAdapter(courseTitle, note))
        notifyItemInserted(0)
    }

    fun delNote(noteId: String?) {
        val index = mData.indexOfFirst { it.noteId == noteId }
        mData.removeAt(index)
        notifyItemRemoved(index)
    }
}