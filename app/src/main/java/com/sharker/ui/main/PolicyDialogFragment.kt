package com.sharker.ui.main

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.common.anko.corner
import com.common.anko.dp
import com.common.anko.span_format
import com.microquation.linkedme.android.LinkedME
import com.sharker.R
import com.sharker.app.PersistentStorage.privacyShow
import com.sharker.app.ThirdSdkInitializer.initPrivateLoad
import com.sharker.http.HttpApi
import com.sharker.util.ContextExt.color

class PolicyDialogFragment : DialogFragment(R.layout.dialog_fragment_policy) {

    override fun onStart() {
        super.onStart()
        requireDialog().setCanceledOnTouchOutside(false)
        requireDialog().setOnKeyListener { _, keyCode, _ ->
            return@setOnKeyListener if (keyCode == KeyEvent.KEYCODE_BACK) {
                activity?.finish()
                true
            } else false
        }
        val window = requireDialog().window
        window?.setBackgroundDrawableResource(R.drawable.bg_dialog_radius_10)

        val lp = window?.attributes?.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            gravity = Gravity.CENTER
        }
        window?.attributes = lp
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val tvContent = view.findViewById<TextView>(R.id.tv_content)
        val tvAgree = view.findViewById<TextView>(R.id.tv_agree)
        val tvDisagree = view.findViewById<TextView>(R.id.tv_disagree)
        val builder = SpannableString(getString(R.string.agreement_policy_content))
        builder.setSpan(ClickSpan(0), 35, 41, span_format)
        builder.setSpan(ClickSpan(1), 42, 48, span_format)
        tvContent.text = builder
        tvContent.highlightColor = Color.TRANSPARENT
        tvContent.movementMethod = LinkMovementMethod.getInstance()
        tvAgree.corner = 16F.dp
        tvAgree.setOnClickListener {
            privacyShow = true
            initPrivateLoad(requireContext())
            LinkedME.getInstance().setPrivacyStatus(true)
            dismiss()
            parentFragmentManager.setFragmentResult(RESULT_ADOPT, Bundle())
        }
        tvDisagree.setOnClickListener {
            activity?.finish()
        }
    }

    fun show(manager: FragmentManager) {
        super.show(manager, "agreement")
    }

    private inner class ClickSpan(private val index: Int) : ClickableSpan() {
        override fun onClick(widget: View) {
            if (index == 0) {
                H5Activity.launch(context, HttpApi.SERVICE_COPY)
            } else {
                H5Activity.launch(context, HttpApi.PRIVACY)
            }
        }

        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
            ds.color = requireContext().color(R.color.main_color)
        }
    }

    companion object {
        const val RESULT_ADOPT = "com.sharker.policy_agree"
    }
}