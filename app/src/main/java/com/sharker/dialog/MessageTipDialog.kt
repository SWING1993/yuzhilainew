package com.sharker.dialog

import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.common.anko.*
import com.sharker.R
import com.sharker.databinding.FragmentDialogMessageTipBinding

/**
 * @description:
 * @author:  79120
 * @date :   2021/11/26 9:20
 */
class MessageTipDialog : DialogFragment() {
    private var _binding: FragmentDialogMessageTipBinding? = null
    private var titleTxt: String? = null
    private var contentTxt: String? = null
    private var okTxt: String? = null
    private var showCancel: Boolean = false
    private var listener: OnDialogButtonClickListener? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentDialogMessageTipBinding.inflate(inflater, container, false)
        return _binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val attr = dialog?.window?.attributes ?: WindowManager.LayoutParams()
        attr.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            dimAmount = 0.4f
            gravity = Gravity.CENTER
        }
        /**必须设置，否则可能不会生效*/
        dialog?.window?.attributes = attr
        dialog?.window?.setBackgroundDrawableResource(R.drawable.bg_dialog_radius_5)

        _binding?.tvTitle?.text = titleTxt
        _binding?.tvDesc?.text = contentTxt
        _binding?.bnOk?.text = okTxt ?: getString(R.string.sure)
        if (showCancel) {
            _binding?.bnOk?.text_color_res = R.color.roman
            _binding?.bnCancel?.visibility = visible
        } else {
            _binding?.bnOk?.textColor = "#2196F3"
            _binding?.bnCancel?.visibility = gone
        }

        _binding?.bnOk?.onClick = {
            listener?.onDialogButtonClick()
            dismiss()
        }
        _binding?.bnCancel?.onClick = { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun setTitleText(txt: String) {
        this.titleTxt = txt
    }

    fun setContentText(txt: String) {
        this.contentTxt = txt
    }

    fun setBtnText(txt: String) {
        this.okTxt = txt
    }

    fun setShowCancel(show: Boolean) {
        this.showCancel = show
    }

    fun setOnDialogButtonClickListener(listener: OnDialogButtonClickListener) {
        this.listener = listener
    }

    fun interface OnDialogButtonClickListener {
        fun onDialogButtonClick()
    }
}