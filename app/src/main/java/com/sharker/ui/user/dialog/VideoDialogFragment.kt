package com.sharker.ui.user.dialog

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.databinding.DialogVideoPasswordBinding


class VideoDialogFragment : DialogFragment(R.layout.dialog_video_password) {
    private val binding by viewBinding(DialogVideoPasswordBinding::bind)


    override fun onStart() {
        super.onStart()
        requireDialog().setCancelable(false)
        requireDialog().setCanceledOnTouchOutside(false)
        val window = requireDialog().window
        window?.setBackgroundDrawableResource(R.drawable.bg_dialog_000000)
        val lp = window?.attributes?.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
        }
        window?.attributes = lp
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvSubmit.setOnClickListener {
            var password = binding.etPassword.text.toString().trim()
            mPasswordListener?.invoke(password)
        }
        binding.ivVideoClose.setOnClickListener {
            dismiss()
            mCloseListener?.invoke()
        }

    }

    var mPasswordListener: ((password: String) -> Unit)? = null

    fun setPasswordListener(block: (password: String) -> Unit): VideoDialogFragment {
        mPasswordListener = block
        return this@VideoDialogFragment
    }

    var mCloseListener: (() -> Unit)? = null

    fun setCloseListener(block: () -> Unit): VideoDialogFragment {
        mCloseListener = block
        return this@VideoDialogFragment
    }

    fun show(manager: FragmentManager) {
        super.show(manager, "action")
    }
}