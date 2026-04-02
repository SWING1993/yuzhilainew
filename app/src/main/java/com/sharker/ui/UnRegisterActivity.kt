package com.sharker.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.common.anko.*
import com.sharker.bean.UserData
import com.sharker.databinding.ActivityUnRegisterBinding
import com.sharker.databinding.MergeCancelUnregisterBinding
import com.sharker.databinding.MergeToUnregisterBinding
import com.sharker.dialog.MessageTipDialog
import com.sharker.util.NumberUtils
import com.sharker.util.immersive
import com.sharker.viewmodel.UnRegisterViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel

class UnRegisterActivity : AppCompatActivity() {
    private val binding by lazy { ActivityUnRegisterBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<UnRegisterViewModel>()
    private var normalView: View? = null
    private var abnormalView: View? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.toolBar.setNavigationOnClickListener { finish() }

        viewModel.userDataResult.observe(this) {
            binding.pb.visibility = gone
            if (it.isUnRegistered()) {
                inflateCancelLayout()
            } else {
                inflateNormalLayout(it)
            }
        }
        viewModel.deleteResult.observe(this) {
            binding.pb.visibility = gone
            normalView?.visibility = gone
            inflateCancelLayout()
        }
        viewModel.cancelDeleteResult.observe(this) {
            binding.pb.visibility = visible
            abnormalView?.visibility = gone
            viewModel.getSelfData()
        }
        viewModel.getSelfData()
    }

    private fun inflateNormalLayout(data: UserData) {
        if (normalView == null) {
            normalView = binding.vNormal.inflate()
            val normalBinding = MergeToUnregisterBinding.bind(binding.root)
            normalBinding.tvTel.text = data.userTel.let { NumberUtils.hidePhoneNo(it) }
            normalBinding.tvConfirm.corner = 20F.dp
            normalBinding.tvConfirm.onClick = {
                val dialog = get<MessageTipDialog>()
                dialog.setTitleText("当前账号将立即注销")
                dialog.setContentText("确认注销？")
                dialog.setOnDialogButtonClickListener {
                    viewModel.delete()
                }
                dialog.show(supportFragmentManager, "unregister")
            }
        } else {
            normalView!!.visibility = visible
        }
    }

    private fun inflateCancelLayout() {
        if (abnormalView == null) {
            binding.vOperated.inflate()
            val abnormalBinding = MergeCancelUnregisterBinding.bind(binding.root)
            abnormalBinding.tvCancel.corner = 20F.dp
            abnormalBinding.tvCancel.onClick = {
                viewModel.undelete()
            }
        } else {
            abnormalView!!.visibility = visible
        }
    }
}