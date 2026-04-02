package com.sharker.ui.lesson.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.common.anko.*
import com.google.gson.Gson
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.databinding.ActivityCoursePayBinding
import com.sharker.receiver.AppReceiver
import com.sharker.ui.user.activity.AccountActivity
import com.sharker.util.*
import com.sharker.util.AliPayUtils.AliPayCallback
import com.sharker.util.ContextExt.color
import com.sharker.viewmodel.CoursePayViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class CoursePayActivity : AppCompatActivity() {
    private val binding by lazy { ActivityCoursePayBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<CoursePayViewModel>()
    private var receiver: AppReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener { finish() }
        binding.bnRecharge.setOnClickListener {
            startActivity(Intent(this, AccountActivity::class.java))
        }
        val albumId = intent.getStringExtra("albumId") ?: return
        val coursePrice = intent.getIntExtra("price", 0)
        val courseTitle = intent.getStringExtra("title")
        val courseSubTitle = intent.getStringExtra("subTitle")
        val courseCover = intent.getStringExtra("cover")
        val mediaType = intent.getIntExtra("mediaType", -1)
        Glide.with(this)
            .load(courseCover)
            .placeholder(R.mipmap.icon_default_album)
            .error(R.mipmap.icon_default_album)
            .transform(RoundedCorners(3.dp))
            .into(binding.cover)
        binding.title.text = courseTitle
        binding.subTitle.text = courseSubTitle
        val curPrice = AmountUtils.changeF2Y(coursePrice)
        binding.price.text = String.format("%s%s", getString(R.string.yuan_unit), curPrice)
        binding.tvTotal.text =
            SpannableString(String.format(getString(R.string.total_price), curPrice)).also { span ->
                span.setSpan(ForegroundColorSpan(color(R.color.mine_shaft)), 0, 3, span_format)
                span.setSpan(
                    ForegroundColorSpan(color(R.color.main_color)),
                    3,
                    span.length,
                    span_format
                )
            }
        binding.bnPay.setOnClickListener {
            when (binding.rg.checkedRadioButtonId) {
                R.id.rb_alipay -> viewModel.pay(albumId, "alipay_APP")
                R.id.rb_wx -> viewModel.pay(albumId, "wxPay_APP")
                R.id.rb_balance -> viewModel.pay(albumId)
            }
        }
        viewModel.canPayObserver.observe(this) {
            binding.bnPay.isEnabled = it
            val res = if (it) R.drawable.bg_ff654f_20 else R.drawable.bg_99ff654f_20
            binding.bnPay.setBackgroundResource(res)
        }
        viewModel.userObserver.observe(this) {
            it.doOnSuccessWithValue { data ->
                if (data.userBalance == 0) {
                    binding.rbBalance.visibility = gone
                    binding.bnRecharge.visibility = gone
                } else {
                    binding.rbBalance.visibility = visible
                    if (binding.rbBalance.isChecked) {
                        viewModel.setCanPay(data.userBalance >= coursePrice)
                    }
                    val amount = AmountUtils.changeF2Y(data.userBalance)
                    if (data.userBalance < coursePrice) {
                        binding.bnRecharge.visibility = visible
                        binding.rbBalance.text = getSpanBalanceText(amount, "（不足支付）")
                    } else {
                        binding.bnRecharge.visibility = gone
                        binding.rbBalance.text = getSpanBalanceText(amount)
                    }
                }
            }
            it.doOnFailure { _, _ ->
                binding.rbBalance.visibility = gone
                binding.bnRecharge.visibility = gone
            }
        }
        viewModel.balancePayObserver.observe(this) { result ->
            result.doOnSuccessWithMsg {
                ToastUtils.show(this, it)
                VideoCourseActivity.launch(this, albumId)
            }
            result.doOnFailure { _, s -> ToastUtils.show(this, s) }
        }
        viewModel.thirdPayObserver.observe(this) { result ->
            result.doOnSuccessWithValue { info ->
                if (info.paymentMethod == "alipay_APP") {
                    AliPayUtils.toPay(this, info.getPayParamByAli(), object : AliPayCallback {
                        override fun onSuccess() {
                            ToastUtils.show(this@CoursePayActivity, "支付成功")
                            VideoCourseActivity.launch(this@CoursePayActivity, albumId)
                        }

                        override fun onError(error: String) {
                            ToastUtils.show(this@CoursePayActivity, error)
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
        binding.rg.setOnCheckedChangeListener { group, _ ->
            when (group.checkedRadioButtonId) {
                R.id.rb_alipay -> {
                    binding.bnPay.isEnabled = true
                    binding.bnPay.setBackgroundResource(R.drawable.bg_ff654f_20)
                }
                R.id.rb_wx -> {
                    binding.bnPay.isEnabled = true
                    binding.bnPay.setBackgroundResource(R.drawable.bg_ff654f_20)
                }
                R.id.rb_balance -> {
                    val userBalance = viewModel.userObserver.value?.result?.userBalance ?: 0
                    viewModel.setCanPay(userBalance >= coursePrice)
                }
            }
        }
        viewModel.setCanPay(binding.rg.checkedRadioButtonId != -1)
        receiver = AppReceiver(this, Constant.ACTION_WX_PAY_SUCCESS)
        receiver?.setOnReceiverListener { action: String, _: Bundle ->
            if (Constant.ACTION_WX_PAY_SUCCESS == action) {
                ToastUtils.show(this@CoursePayActivity, "支付成功")
                if (mediaType == 0) {
                    VideoCourseActivity.launch(this@CoursePayActivity, albumId)
                } else {
                    startActivity(
                        Intent(
                            this,
                            AudioBrowseActivity::class.java
                        ).putExtra("albumId", albumId)
                    )
                }
            }
        }
    }

    private fun getSpanBalanceText(amount: String, ext: String? = ""): CharSequence {
        return SpannableString(String.format("余额  %s知识币%s", amount, ext)).also { span ->
            span.setSpan(ForegroundColorSpan(color(R.color.mine_shaft)), 0, 4, span_format)
            span.setSpan(
                ForegroundColorSpan(color(R.color.main_color)),
                4,
                span.length,
                span_format
            )
            span.setSpan(AbsoluteSizeSpan(14F.sp.toInt()), 0, 4, span_format)
            val extStartSize = span.length - (ext?.length ?: 0)
            span.setSpan(
                AbsoluteSizeSpan(10F.sp.toInt()),
                extStartSize - 3,
                extStartSize,
                span_format
            )
            if (ext != null) {
                span.setSpan(
                    AbsoluteSizeSpan(14F.sp.toInt()),
                    extStartSize,
                    span.length,
                    span_format
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.getAccount()
    }

    override fun onDestroy() {
        super.onDestroy()
        receiver?.onDestroy()
    }

    companion object {
        @JvmStatic
        fun launch(
            context: Activity, albumId: String?, cover: String?,
            title: String?, subTitle: String?, price: Int, mediaType: Int
        ) {
            val intent = Intent(context, CoursePayActivity::class.java)
            intent.putExtra("albumId", albumId)
            intent.putExtra("cover", cover)
            intent.putExtra("title", title)
            intent.putExtra("subTitle", subTitle)
            intent.putExtra("price", price)
            intent.putExtra("mediaType", mediaType)
            context.startActivity(intent)
        }
    }
}