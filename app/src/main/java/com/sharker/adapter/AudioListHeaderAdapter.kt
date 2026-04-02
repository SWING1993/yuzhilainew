package com.sharker.adapter

import android.graphics.Typeface
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.span_format
import com.sharker.bean.AlbumData
import com.sharker.bean.Type_Text
import com.sharker.databinding.CellAudioListHeaderBinding

/**
 * @description:
 * @author:  79120
 * @date :   2022/3/14 16:29
 */
class AudioListHeaderAdapter : RecyclerView.Adapter<AudioListHeaderAdapter.Vh>() {
    private var data: AlbumData? = null

    inner class Vh(val vb: CellAudioListHeaderBinding) : RecyclerView.ViewHolder(vb.root)

    fun submitData(data: AlbumData) {
        this.data = data
        notifyItemChanged(0)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AudioListHeaderAdapter.Vh {
        val inflater = LayoutInflater.from(parent.context)
        return Vh(CellAudioListHeaderBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: Vh, position: Int) {
        holder.vb.lectureInfo.takeIf {
            !data?.lecturerName.isNullOrEmpty() || !data?.lecturerIntro.isNullOrEmpty()
        }?.text = formatSpan(data!!.lecturerName, data!!.lecturerIntro, 15, 12)

        val desc = data?.albumDesc
            ?.filter { it.type == Type_Text }
            ?.joinToString(separator = "\n", transform = { it.body })
        if (desc.isNullOrEmpty()) {
            holder.vb.courseInfo.visibility = View.GONE
        } else {
            holder.vb.courseInfo.visibility = View.VISIBLE
            holder.vb.courseInfo.text = formatSpan("课程介绍", desc, 16, 13)
        }
    }

    private fun formatSpan(
        title: String?,
        subtitle: String?,
        titleTextSize: Int,
        subtitleTextSize: Int,
    ): SpannableString {
        val string = SpannableString(String.format("%s\n%s", title, subtitle))
        title?.let {
            val titleSizeSpan = AbsoluteSizeSpan(titleTextSize, true)
            val titleStyleSpan = StyleSpan(Typeface.BOLD)
            string.setSpan(titleSizeSpan, 0, it.length, span_format)
            string.setSpan(titleStyleSpan, 0, it.length, span_format)
        }
        subtitle?.let {
            val subSizeSpan = AbsoluteSizeSpan(subtitleTextSize, true)
            string.setSpan(subSizeSpan, title?.length ?: 0, string.length, span_format)
        }
        return string
    }

    override fun getItemCount() = 1
}