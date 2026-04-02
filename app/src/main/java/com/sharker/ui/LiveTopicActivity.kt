package com.sharker.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.gson.Gson
import com.sharker.app.Constant
import com.sharker.bean.LIVING
import com.sharker.bean.LiveTopicCatalog
import com.sharker.bean.PURCHASED
import com.sharker.bean.other.ShareItem
import com.sharker.component.ILiveTopicPresenter
import com.sharker.component.LiveTopicUi
import com.sharker.receiver.AppReceiver
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.util.AliPayUtils
import com.sharker.util.ToastUtils
import com.sharker.util.WxPayUtils
import com.sharker.util.immersive
import com.sharker.viewmodel.LiveTopicViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import splitties.bundle.BundleSpec
import splitties.bundle.bundle
import splitties.bundle.withExtras
import splitties.intents.ActivityIntentSpec
import splitties.intents.activitySpec

class LiveTopicActivity : AppCompatActivity(), ILiveTopicPresenter {
    private val viewModel by viewModel<LiveTopicViewModel>()
    private var mShareDialogFragment: ShareDialogFragment? = null
    private var receiver: AppReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val contentUi = LiveTopicUi(this, this)
        setContentView(contentUi.root)
        immersive(darkMode = true)
        withExtras(ExtrasSpec) { viewModel.getLiveTopic(topicColumnId) }
        viewModel.liveTopicObserver.observe(this) { data ->
            if (mShareDialogFragment == null) {
                val shareItem = ShareItem(data.title, data.subtitle, data.shareUrl, data.shareImage)
                mShareDialogFragment = ShareDialogFragment.getInstance()
                mShareDialogFragment!!.setShareItem(shareItem)
            }
            contentUi.updateDataUi(data)
        }
        viewModel.thirdPayObserver.observe(this) { result ->
            result.doOnSuccessWithValue { info ->
                if (info.paymentMethod == "alipay_APP") {
                    AliPayUtils.toPay(this, info.getPayParamByAli(), object : AliPayUtils.AliPayCallback {
                        override fun onSuccess() {
                            ToastUtils.show(this@LiveTopicActivity, "支付成功")
                            val state = viewModel.liveTopicObserver.value?.metaState == LIVING
                            contentUi.updateLivingStateAfterPurchased(state)
                        }

                        override fun onError(error: String) {
                            ToastUtils.show(this@LiveTopicActivity, error)
                        }
                    })
                } else if (info.paymentMethod == "wxPay_APP") {
                    val builder = info.getPayParamByWx()
                    builder?.ext = Gson().toJson(info.orderInfo)
                    WxPayUtils.toWXPayNotSign(this, builder)
                }
            }
            result.doOnFailure { _, s -> ToastUtils.show(this, s) }
        }
        viewModel.zeroPayObserver.observe(this){
            it.doOnSuccessWithMsg {
                ToastUtils.show(this@LiveTopicActivity, "支付成功")
                val state = viewModel.liveTopicObserver.value?.metaState == LIVING
                contentUi.updateLivingStateAfterPurchased(state)
                if (viewModel.liveTopicObserver.value?.chapters!=null){
                    for (item in viewModel.liveTopicObserver.value?.chapters!!){
                        item.data?.purchaseStatus= PURCHASED
                    }
                }
            }
            it.doOnFailure { _, s -> ToastUtils.show(this, s) }

        }
        receiver = AppReceiver(this, Constant.ACTION_WX_PAY_SUCCESS)
        receiver?.setOnReceiverListener { action: String, _: Bundle ->
            if (Constant.ACTION_WX_PAY_SUCCESS == action) {
                ToastUtils.show(this, "支付成功")
                val state = viewModel.liveTopicObserver.value?.metaState == LIVING
                contentUi.updateLivingStateAfterPurchased(state)
            }
        }

    }
    private val createResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        //首先判断resultCode
        if (result.resultCode == RESULT_OK){
            withExtras(ExtrasSpec) { viewModel.getLiveTopic(ExtrasSpec.topicColumnId) }
        }
    }
    companion object : ActivityIntentSpec<LiveTopicActivity, ExtrasSpec> by activitySpec(ExtrasSpec)

    object ExtrasSpec : BundleSpec() {
        var topicColumnId: Int by bundle()
    }

    override fun onDestroy() {
        super.onDestroy()
        receiver?.onDestroy()
    }

    override fun generateFragmentAdapter(): FragmentStateAdapter {
        return object : FragmentStateAdapter(this@LiveTopicActivity) {
            override fun getItemCount(): Int = 2

            override fun createFragment(position: Int): Fragment {
                if(position == 1){
                    var fragment= get<LiveTopic2ndFragment>()
                    fragment.setActivityResultLauncher(createResult)
                    return fragment;
                }else{
                    return   get<LiveTopic1stFragment>()
                }
            }
        }
    }

    override fun pay(way: String) {
        viewModel.pay(way)
    }

    override fun share() {
        mShareDialogFragment?.show(supportFragmentManager)
    }

    override fun zeroDollarsPay() {
        viewModel.zeroDollarsPay()
    }
}