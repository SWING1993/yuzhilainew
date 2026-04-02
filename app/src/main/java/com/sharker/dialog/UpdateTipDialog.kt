package com.sharker.dialog

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.common.FlowBus
import com.common.anko.gone
import com.common.anko.onClick
import com.common.anko.visible
import com.common.property.Property.viewBinding
import com.sharker.R
import com.sharker.bean.UpdateState
import com.sharker.bean.VersionData
import com.sharker.databinding.FragmentDialogUpdateTipBinding
import com.sharker.service.AppUpdateService

/**
 * @description:
 * @author:  79120
 * @date :   2021/11/24 14:38
 */
class UpdateTipDialog : DialogFragment(R.layout.fragment_dialog_update_tip) {
    private val binding by viewBinding(FragmentDialogUpdateTipBinding::bind)
    private var versionData: VersionData? = null

    override fun onStart() {
        super.onStart()
        requireDialog().setCanceledOnTouchOutside(false)
        val window = requireDialog().window
        window?.setBackgroundDrawableResource(R.drawable.bg_dialog_radius_5)

        val lp = window?.attributes?.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            gravity = Gravity.CENTER
        }
        window?.attributes = lp
    }

    fun setData(param: VersionData) {
        arguments = Bundle().also { it.putParcelable(VERSION_DATA, param) }
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        versionData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(VERSION_DATA, VersionData::class.java)
        } else {
            arguments?.getParcelable(VERSION_DATA)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.tvVersion.text = versionData?.latestVersionId
        binding.tvDesc.text = versionData?.latestVersionDesc
        binding.bnSure.onClick = {
            startService()
        }
        binding.bnCancel.onClick = {
            dismiss()
        }
        FlowBus.with<UpdateState>("update").register(viewLifecycleOwner) {
            when (it.state) {
                UpdateState.Started -> {
                    binding.llButtons.visibility = gone
                    binding.llProgress.visibility = gone
                    binding.pbLoad.visibility = visible
                }
                UpdateState.Flushing -> {
                    binding.llButtons.visibility = gone
                    binding.llProgress.visibility = visible
                    binding.pbLoad.visibility = gone
                    val ratio = (it.progress * 100.0 / it.max).toInt()
                    binding.tvProgress.text = String.format("已更新%d%", ratio)
                    binding.pbProgress.progress = ratio
                }
                UpdateState.Finished -> {
                    binding.llProgress.visibility = gone
                }
                UpdateState.Failed -> {
                }
                UpdateState.None -> {
                }
            }
        }
    }

    private fun startService() {
        versionData?.let {
            context?.startService(
                Intent(requireContext(), AppUpdateService::class.java)
                    .putExtra("apk_url", it.apkUrlCreate())
            )
        }
    }

    fun show(manager: FragmentManager) {
        this.show(manager, TAG)
    }

    companion object {
        const val TAG = "com.sharker.updateDialog"
        const val VERSION_DATA = "com.sharker.version"
    }
}