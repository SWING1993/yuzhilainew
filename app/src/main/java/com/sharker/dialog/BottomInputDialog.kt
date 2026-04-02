package com.sharker.dialog

import android.os.Bundle
import android.text.InputFilter
import android.text.InputFilter.LengthFilter
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.common.anko.onClick
import com.common.anko.onTextChange
import com.common.anko.textWatcher
import com.sharker.R
import com.sharker.util.ContextExt.hideSoftInput
import com.sharker.util.ContextExt.showSoftInput
import com.sharker.util.ToastUtils


/**
 * @description:
 * @author:  79120
 * @date :   2022/11/1 17:10
 */
class BottomInputDialog : DialogFragment(R.layout.layout_note_input) {
    private var onPublishListener: OnEditPublishListener? = null
    private var etNote: EditText? = null
    private var onDismissListener: OnEditAfterDismissListener? = null
    private var previewText: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        previewText = arguments?.getString("param_arg_text")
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

        val btnCommit = view.findViewById<TextView>(R.id.bn_commit)
        etNote = view.findViewById(R.id.edit_reply_commit)
        val tvTxtLimit = view.findViewById<TextView>(R.id.tv_limit)
        context?.showSoftInput(etNote)
        etNote?.filters = arrayOf<InputFilter>(LengthFilter(100))
        etNote?.onTextChange = textWatcher {
            afterTextChanged = {
                val currentCount = etNote?.text.toString().trim().count()
                tvTxtLimit.text = String.format("%d / 100", currentCount)
            }
        }
        previewText?.let { etNote?.setText(it) }
        btnCommit.onClick = {
            val editTxt = etNote?.text.toString().trim()
            if (editTxt.isBlank()) {
                ToastUtils.show(context, "请输入合适内容")
            } else {
                onPublishListener?.onEditPublish(editTxt)
                etNote?.setText(null)
            }
            dismiss()
        }
    }

    override fun onPause() {
        super.onPause()
        val text = etNote?.text.toString()
        if (text.isNotEmpty()) {
            onDismissListener?.onEditAfterDismiss(text)
        }
        context?.hideSoftInput(etNote)
    }

    fun setOnEditPublishedListener(listener: OnEditPublishListener) {
        this.onPublishListener = listener
    }

    fun setOnEditAfterDismissListener(listener: OnEditAfterDismissListener) {
        this.onDismissListener = listener
    }

    fun interface OnEditPublishListener {
        fun onEditPublish(txt: String)
    }

    fun interface OnEditAfterDismissListener {
        fun onEditAfterDismiss(txt: String)
    }
}