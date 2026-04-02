package com.sharker.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.common.anko.onClick
import com.sharker.R

class NewDescDialogFragment : DialogFragment(R.layout.dialog_fragment_new_desc) {

    override fun onStart() {
        super.onStart()
        requireDialog().setCanceledOnTouchOutside(true)
        val window = requireDialog().window
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val lp = window?.attributes?.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            gravity = Gravity.CENTER
        }
        window?.attributes = lp
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.onClick = {
            dismiss()
        }
    }

    fun show(manager: FragmentManager) {
        super.show(manager, "update")
    }
}