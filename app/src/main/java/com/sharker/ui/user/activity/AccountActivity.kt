package com.sharker.ui.user.activity

import android.os.Bundle
import android.text.SpannableString
import android.text.method.ScrollingMovementMethod
import android.text.style.AbsoluteSizeSpan
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.common.anko.dp
import com.common.anko.onClick
import com.common.anko.span_format
import com.google.gson.Gson
import com.sharker.R
import com.sharker.adapter.RechargeInfoAdapter
import com.sharker.app.Constant
import com.sharker.databinding.ActivityAccountBinding
import com.sharker.receiver.AppReceiver
import com.sharker.util.*
import com.sharker.view.ChoosePayTypeDialog
import com.sharker.viewmodel.AccountViewModel
import com.sharker.widget.RecycleGridDivider
import org.koin.androidx.viewmodel.ext.android.viewModel

class AccountActivity : AppCompatActivity() {
    private val binding by lazy { ActivityAccountBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<AccountViewModel>()
    private var receiver: AppReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener { finish() }
        binding.rv.layoutManager = GridLayoutManager(this, 3)
        binding.rv.addItemDecoration(RecycleGridDivider(18.dp))
        val contentAdapter = RechargeInfoAdapter()
        binding.rv.adapter = contentAdapter
        binding.tvDesc.movementMethod = ScrollingMovementMethod.getInstance()
        binding.bnRecharge.onClick = {
            val rechargeInfo = contentAdapter.getSelected()
            if (rechargeInfo != null) {
                val dialog = ChoosePayTypeDialog(this)
                dialog.setAliPaySelected {
                    viewModel.pay(rechargeInfo.productId, "alipay_APP")
                    dialog.dismiss()
                }.setWxPaySelected {
                    viewModel.pay(rechargeInfo.productId, "wxPay_APP")
                    dialog.dismiss()
                }.show()
            }
        }
        viewModel.userObserver.observe(this) { result ->
            result.doOnSuccessWithValue {
                val ss = SpannableString(
                    String.format(
                        getString(R.string.price),
                        AmountUtils.changeF2Y(it.userBalance)
                    )
                )
                ss.setSpan(AbsoluteSizeSpan(22, true), 0, 1, span_format)
                ss.setSpan(AbsoluteSizeSpan(30, true), 1, ss.length, span_format)
                binding.tvAccount.text = ss
            }
        }
        viewModel.rechargeObserver.observe(this) { result ->
            result.doOnSuccessWithValue { data ->
                data.getOrNull(0)?.takeIf { it.productValue != 0 }?.let { info ->
                    binding.tvTip.text =
                        String.format("1元人民币=%d知识币", info.productPrice / info.productValue)
                }
                contentAdapter.submitList(data)
            }
        }
        viewModel.loadObserver.observe(this) { result ->
            result.doOnSuccessWithValue { info ->
                if (info.paymentMethod == "alipay_APP") {
                    AliPayUtils.toPay(
                        this,
                        info.getPayParamByAli(),
                        object : AliPayUtils.AliPayCallback {
                            override fun onSuccess() {
                                ToastUtils.show(this@AccountActivity, "支付成功")
                                viewModel.getAccount()
                            }

                            override fun onError(error: String) {
                                ToastUtils.show(this@AccountActivity, error)
                            }
                        })
                } else if (info.paymentMethod == "wxPay_APP") {
                    val builder = info.getPayParamByWx()
                    builder?.ext = Gson().toJson(info.orderInfo)
                    WxPayUtils.toWXPayNotSign(this, builder)
                }
            }
        }
        viewModel.getAccount()
        viewModel.getRechargeList()
        receiver = AppReceiver(this, Constant.ACTION_WX_PAY_SUCCESS)
        receiver?.setOnReceiverListener { action: String, _: Bundle ->
            if (Constant.ACTION_WX_PAY_SUCCESS == action) {
                ToastUtils.show(this@AccountActivity, "支付成功")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        receiver?.onDestroy()
    }
}