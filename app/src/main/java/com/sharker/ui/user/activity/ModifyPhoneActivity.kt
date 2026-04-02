package com.sharker.ui.user.activity

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextUtils
import android.text.style.AbsoluteSizeSpan
import android.text.style.StyleSpan
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ComponentActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import butterknife.OnClick
import com.common.FlowBus
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage.userInfo
import com.sharker.databinding.ActivityModifyPhoneBinding
import com.sharker.ui.account.SendCaptchaContract
import com.sharker.ui.account.SendCaptchaPresenter
import com.sharker.util.TimeDownTool
import com.sharker.util.TimeDownTool.OnTimeDownListener
import com.sharker.util.ToastUtils
import com.sharker.util.immersive
import java.util.*

class ModifyPhoneActivity : AppCompatActivity(), SendCaptchaContract.View, ModifyPhoneContract.View,
    OnTimeDownListener {
    private val binding by lazy { ActivityModifyPhoneBinding.inflate(layoutInflater) }
    private var timer: TimeDownTool? = null
    private var sendCaptcha: SendCaptchaPresenter? = null
    private var modifyPresenter: ModifyPhonePresenter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.topBar.setTitle(getString(R.string.modify_phone))
            .setNavigationOnClickListener { onBackPressed() }
        val info = userInfo ?: return
        val string = SpannableString(
            """
    当前绑定手机号
    ${info.userTel}
    """.trimIndent()
        )
        string.setSpan(AbsoluteSizeSpan(12, true), 0, 7, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        string.setSpan(
            AbsoluteSizeSpan(17, true),
            7,
            string.length,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        string.setSpan(StyleSpan(Typeface.BOLD), 7, string.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        binding.tv.text = string
        timer = TimeDownTool(60000, 1000)
        timer!!.setOnTimeDownListener(this)
        sendCaptcha = SendCaptchaPresenter(this)
        modifyPresenter = ModifyPhonePresenter(this)
    }

    @OnClick(R.id.bn_yzm, R.id.bn_modify)
    fun onClick(view: View) {
        if (view.id == R.id.bn_yzm) {
            if (TextUtils.isEmpty(binding.etPhone.text.toString().trim { it <= ' ' })) {
                ToastUtils.show(this, "请输入您的新手机号码")
                return
            }
            sendCaptcha!!.sendCaptcha(
                this,
                binding.etPhone.text.toString().trim { it <= ' ' },
                "CHANGE_TEL"
            )
        } else if (view.id == R.id.bn_modify) {
            if (TextUtils.isEmpty(binding.etPhone.text.toString())) {
                ToastUtils.show(this, "请输入您的新手机号码")
                return
            }
            if (TextUtils.isEmpty(binding.etCaptcha.text.toString())) {
                ToastUtils.show(this, "请输入正确的验证码")
                return
            }
//            modifyPresenter!!.change(
//                this,
//                binding.etPhone.text.toString().trim { it <= ' ' },
//                binding.etCaptcha.text.toString().trim { it <= ' ' })
        }
    }

    override fun onFinish() {
        binding.bnYzm.isEnabled = true
        binding.bnYzm.text = getString(R.string.send_again)
        binding.bnYzm.setTextColor(ContextCompat.getColor(this, R.color.main_color))
    }

    override fun onTick(millisUntilFinished: Long) {
        binding.bnYzm.isEnabled = false
        binding.bnYzm.text =
            String.format(Locale.getDefault(), "%ds", millisUntilFinished / 1000)
        binding.bnYzm.setTextColor(ContextCompat.getColor(this, R.color.color99ff654f))
    }

    override fun sendSuccess(message: String) {
        timer!!.start()
    }

    override fun sendFailure(message: String) {
        ToastUtils.show(this, getString(R.string.send_code_fail))
        binding.bnYzm.text = getString(R.string.send_again)
        binding.bnYzm.isEnabled = true
        binding.bnYzm.setTextColor(ContextCompat.getColor(this, R.color.main_color))
    }

    public override fun onDestroy() {
        modifyPresenter!!.detach()
        sendCaptcha!!.detach()
        if (timer != null) {
            timer!!.setOnTimeDownListener(null)
            timer!!.cancel()
        }
        super.onDestroy()
    }

    override fun changeSuccess() {
        ToastUtils.show(this, "更改成功")
        FlowBus.with<String>(Constant.KEY_LOG).post(lifecycleScope, Constant.PERSONAL_UPDATE)
        finish()
    }

    override fun changeFail(msg: String) {
        ToastUtils.show(this, msg)
    }
}