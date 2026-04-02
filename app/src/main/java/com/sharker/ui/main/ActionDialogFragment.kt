package com.sharker.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.bumptech.glide.Glide
import com.common.anko.onClick
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.databinding.DialogFragmentActionBinding
import com.sharker.util.AppUtil
import com.sharker.viewmodel.ActionViewModel
import com.sharker.viewmodel.RecommendViewModel
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class ActionDialogFragment : DialogFragment(R.layout.dialog_fragment_action) {
    private val binding by viewBinding(DialogFragmentActionBinding::bind)
    private val viewModel by sharedViewModel<ActionViewModel>()

    override fun onStart() {
        super.onStart()
        requireDialog().setCanceledOnTouchOutside(false)
        val window = requireDialog().window
       // window?.setBackgroundDrawableResource(R.drawable.bg_dialog_radius_5)
        window?.setBackgroundDrawableResource(R.drawable.bg_dialog_000000)
        val lp = window?.attributes?.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            gravity = Gravity.CENTER
        }
        window?.attributes = lp
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.noticeObserver.observe(viewLifecycleOwner) { result ->
            result.doOnSuccessWithValue { data ->
                Glide.with(this)
                    .load(AppUtil.unitUrl(data.dialogImage))
                    .placeholder(R.mipmap.icon_default_popup)
                    .error(R.mipmap.icon_default_popup)
                    .into(binding.ivNotice)
                binding.ivNotice.onClick = {
                    println("yuzhilaiCourse/dialoggggggggggggggggg"+PersistentStorage.userInfo)
                    if (PersistentStorage.userInfo == null) {
                        val intent = Intent(context, MainActivity::class.java)
                            .putExtra(Constant.KEY_LOG, Constant.LOGOUT)
                        startActivity(intent)
                    } else {
                        val redirect = data.dialogRedirect
                        redirect.jump(requireContext()) { columnId ->
                            println("yuzhilaiCourse/dialoaaaaaaaaaaaaa"+columnId)
                            viewModel.getLiveStatus(columnId)
                        }
                    }
                    dismiss()
                }
            }
        }
//        viewModel.liveState.observe(this) { result ->
//            result.doOnSuccessWithValue {
//                println("yuzhilaiCourse/dialobbbbbbbbbbb")
//
//                it.jump(requireContext())
//            }
//        }
        binding.ivClose.setOnClickListener { dismiss() }
    }

    fun show(manager: FragmentManager) {
        super.show(manager, "action")
    }
}