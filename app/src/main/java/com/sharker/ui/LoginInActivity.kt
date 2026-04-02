package com.sharker.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import com.common.anko.gone
import com.common.anko.onClick
import com.common.anko.span_format
import com.common.anko.visible
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.bean.LoginParam
import com.sharker.bean.REQUEST_WX_BIND
import com.sharker.bean.user.WxUserInfo
import com.sharker.databinding.ActivityLoginInBinding
import com.sharker.http.HttpApi
import com.sharker.ui.main.H5Activity
import com.sharker.ui.main.MainActivity
import com.sharker.util.ContextExt.color
import com.sharker.util.ToastUtils
import com.sharker.util.immersive
import com.sharker.viewmodel.LoginViewModel
import com.umeng.socialize.UMAuthListener
import com.umeng.socialize.UMShareAPI
import com.umeng.socialize.bean.SHARE_MEDIA
import org.koin.androidx.viewmodel.ext.android.viewModel


class LoginInActivity : AppCompatActivity() {
    private val binding by lazy { ActivityLoginInBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<LoginViewModel>()
    private var loginResult: ActivityResultLauncher<Intent>? = null
    private var wxInfo: WxUserInfo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive(darkMode = true)
        setContentView(binding.root)
        val builder = SpannableString(getString(R.string.login_policy_content))
        builder.setSpan(ClickSpan(0), 6, 12, span_format)
        builder.setSpan(ClickSpan(1), 13, 19, span_format)
        binding.tvTips.text = builder
        binding.tvTips.highlightColor = Color.TRANSPARENT
        binding.tvTips.movementMethod = LinkMovementMethod.getInstance()
        loginResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it?.resultCode == RESULT_OK) {
                jumpToMain()
            }
        }
        binding.tvPhone.onClick = {
            if (!binding.rbRules.isChecked) {
                ToastUtils.show(this, "请阅读和同意服务协议和隐私协议")
            } else {
                val intent = Intent(this, LoginPhoneActivity::class.java)
                loginResult?.launch(intent)
            }
        }
        binding.flWx.onClick = {
            if (!binding.rbRules.isChecked) {
                ToastUtils.show(this, "请阅读和同意服务协议和隐私协议")
            } else {
                loginByWx()
            }
        }
        viewModel.userData.observe(this) { result ->
            //微信登录设置按钮不可点击
            binding.flWx.isEnabled = false
            binding.tvWx.visibility = gone
            binding.tvPhone.isEnabled = false
            binding.pb.visibility = visible
            result.doOnSuccessWithValue { data ->
                PersistentStorage.userToken = data.token ?: ""
                jumpToMain()
            }
            result.doOnFailure { i, s ->
                if (i == REQUEST_WX_BIND) {
                    val intent = Intent(this@LoginInActivity, LoginPhoneActivity::class.java)
                    wxInfo?.let { intent.putExtra("wx", it) }
                    loginResult?.launch(intent)
                } else {
                    ToastUtils.show(this, s)
                }
            }
        }
    }

    private inner class ClickSpan(private val index: Int) : ClickableSpan() {
        override fun onClick(widget: View) {
            if (index == 0) {
                H5Activity.launch(this@LoginInActivity, HttpApi.SERVICE_COPY)
            } else {
                H5Activity.launch(this@LoginInActivity, HttpApi.PRIVACY)
            }
        }

        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
            ds.color = this@LoginInActivity.color(R.color.main_color)
        }
    }

    private fun jumpToMain() {
        val intent =
            Intent(this, MainActivity::class.java).putExtra(Constant.KEY_LOG, Constant.LOGIN)
        startActivity(intent)
        finish()
    }

    private fun loginByWx() {
        if (!UMShareAPI.get(this).isInstall(this, SHARE_MEDIA.WEIXIN)) {
            ToastUtils.show(this, "您手机上还没安装微信")
            return
        }
        UMShareAPI.get(this).getPlatformInfo(this, SHARE_MEDIA.WEIXIN, object : UMAuthListener {
            override fun onStart(share_media: SHARE_MEDIA) {
                //微信登录设置按钮不可点击
                binding.flWx.isEnabled = false
                binding.tvWx.visibility = gone
                binding.tvPhone.isEnabled = false
                binding.pb.visibility = visible
            }

            override fun onComplete(
                share_media: SHARE_MEDIA, i: Int, data: Map<String, String>
            ) {
                wxInfo = WxUserInfo(data["uid"], data["name"], data["iconurl"])
                val loginParam = LoginParam(
                    userWx = wxInfo?.unionid,
                    userNickname = wxInfo?.nickname,
                    userAvatar = wxInfo?.img_url
                )
                viewModel.login(loginParam)
            }

            override fun onError(share_media: SHARE_MEDIA, i: Int, throwable: Throwable) {
                ToastUtils.show(this@LoginInActivity, "授权拒绝")
                //按钮恢复
                binding.flWx.isEnabled = true
                binding.tvWx.visibility = visible
                binding.tvPhone.isEnabled = true
                binding.pb.visibility = gone
            }

            override fun onCancel(share_media: SHARE_MEDIA, i: Int) {
                ToastUtils.show(this@LoginInActivity, "取消微信登陆")
                //按钮恢复
                binding.flWx.isEnabled = true
                binding.tvWx.visibility = visible
                binding.tvPhone.isEnabled = true
                binding.pb.visibility = gone
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        UMShareAPI.get(this).release()
        loginResult?.unregister()
        loginResult = null
    }
}