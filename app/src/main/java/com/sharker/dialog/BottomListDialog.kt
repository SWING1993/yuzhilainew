package com.sharker.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.common.anko.*
import com.common.tools.bundleOf
import com.sharker.R
import com.sharker.adapter.StringDifferCallback

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/9 10:27
 */
class BottomListDialog : DialogFragment(R.layout.layout_desc_item) {
    private var onDescItemClickListener: OnDescItemClickListener? = null
    private var descItems: Array<String>? = null
    private var titleStr: String? = null

    fun setData(title: String, list: Array<String>) {
        arguments = bundleOf("title" to title, "descList" to list)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        titleStr = arguments?.getString("title")
        descItems = arguments?.getStringArray("descList")
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val attr = dialog?.window?.attributes ?: WindowManager.LayoutParams()
        attr.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            dimAmount = 0.4f
            gravity = Gravity.BOTTOM
            windowAnimations = com.common.R.style.DialogAnim
        }
        /**必须设置，否则可能不会生效*/
        dialog?.window?.attributes = attr
        dialog?.window?.setBackgroundDrawableResource(com.common.R.drawable.bg_dialog_bottom)

        val tvTitle = view.findViewById<TextView>(R.id.tv_title)
        tvTitle?.text = titleStr
        val rv = view.findViewById<RecyclerView>(R.id.rv)
        rv?.layoutManager = LinearLayoutManager(context)
        rv?.adapter = DescAdapter {
            if (it == "取消") dismiss() else onDescItemClickListener?.onDescItemClick(it)
        }.also { it.submitList(descItems?.toList()?.plus("取消")) }
    }

    fun setOnDescItemClickListener(listener: OnDescItemClickListener) {
        this.onDescItemClickListener = listener
    }

    fun interface OnDescItemClickListener {
        fun onDescItemClick(txt: String)
    }

    inner class DescAdapter(private val event: (String) -> Unit) : ListAdapter<String, DescAdapter.Vh>(StringDifferCallback()) {

        inner class Vh(val tv: TextView) : RecyclerView.ViewHolder(tv) {
            init {
                itemView.onClick = { event.invoke(tv.text.toString()) }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Vh {
            return Vh(
                parent.TextView(autoAdd = false) {
                    layoutParams = ViewGroup.LayoutParams(match_parent, 40.dp)
                    textSize = 15F
                    text_color_res = R.color.main_color
                    gravity = gravity_center
                })
        }

        override fun onBindViewHolder(holder: Vh, position: Int) {
            holder.tv.text = getItem(position)
        }
    }
}