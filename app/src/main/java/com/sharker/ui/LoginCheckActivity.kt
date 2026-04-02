package com.sharker.ui

import android.content.Context
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.common.anko.*
import com.common.view.TipDialog
import com.common.view.TipDialog.Companion.ICON_TYPE_FAIL
import com.common.view.TipDialog.Companion.ICON_TYPE_LOADING
import com.sharker.R
import com.sharker.app.PersistentStorage
import com.sharker.bean.LoginParam
import com.sharker.bean.user.WxUserInfo
import com.sharker.databinding.ActivityLoginCheckBinding
import com.sharker.util.immersive
import com.sharker.viewmodel.LoginViewModel
import kotlinx.coroutines.Job
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber


class LoginCheckActivity : AppCompatActivity() {
    private val binding by lazy { ActivityLoginCheckBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<LoginViewModel>()
    private var mCountdownJob: Job? = null
    private var phoneStr: String? = null
    private var wxInfo: WxUserInfo? = null
    private var dialog: TipDialog? = null

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        phoneStr = intent.getStringExtra("tel")
        wxInfo = intent.getParcelableExtra("wx")
        binding.ibNavigation.onClick = { finish() }
        binding.tvTime.onClick = { sendCode() }
        binding.pswEt.setOnInputTextListener { text ->
            hideSoftInput()
            if (dialog != null) {
                dialog?.dismiss()
            }
            dialog = TipDialog.Builder(this)
                .setIconType(ICON_TYPE_LOADING)
                .setTipWord("正在登录...")
                .create(false)
            dialog?.show()
            val loginParam = LoginParam(
                phoneStr, text.toString(), wxInfo?.unionid, wxInfo?.nickname, wxInfo?.img_url
            )
            viewModel.login(loginParam)
        }
        viewModel.codeResult.observe(this) { result ->
            result.doOnSuccess { _, _ ->
                binding.tvNumber.text =
                    String.format(getString(R.string.yzm_broadcasted), phoneStr)
                binding.tvTime.visibility = visible
                count()
            }
            result.doOnFailure { _, s ->
                binding.tvNumber.text = getString(R.string.yzm_send_fail)
                Timber.e(s ?: "")
                binding.tvTime.visibility = visible
                binding.tvTime.text = getString(R.string.send_again)
                binding.tvTime.text_color_res = R.color.main_color
                binding.tvTime.isEnabled = true
            }
        }
        viewModel.userData.observe(this) { result ->
            result.doOnSuccessWithValue { data ->
                PersistentStorage.userToken = data.token ?: ""
                dialog?.dismiss()
                setResult(RESULT_OK)
                finish()
            }
            result.doOnFailure { _, s ->
                if (dialog != null) {
                    dialog?.dismiss()
                }
                dialog = TipDialog.Builder(this)
                    .setIconType(ICON_TYPE_FAIL)
                    .setTipWord(s)
                    .create(false)
                dialog?.show(1500)
            }
        }
        sendCode()
        binding.pswEt.post {
            binding.pswEt.requestFocus()
            val imm: InputMethodManager? =
                getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.hideSoftInputFromWindow(binding.pswEt.windowToken, 0)
        }
    }

    private fun sendCode() {
        binding.tvNumber.text = getString(R.string.yzm_sending)
        binding.tvTime.visibility = gone
        val type = if (wxInfo != null) {
            METHOD_BIND
        } else {
            METHOD_LOGIN
        }
        phoneStr?.let { viewModel.sendCode(it, type) }
    }

    fun count() {
        mCountdownJob = countDownCoroutines(60, lifecycleScope,
            onTick = { second ->
                binding.tvTime.text = String.format(getString(R.string.send_interval), second)
                binding.tvTime.text_color_res = R.color.color909090
                binding.tvTime.isEnabled = false
            }, onStart = null, onFinish = {
                binding.tvTime.text = getString(R.string.send_again)
                binding.tvTime.text_color_res = R.color.main_color
                binding.tvTime.isEnabled = true
            })
    }

    override fun onPause() {
        super.onPause()
        hideSoftInput()
    }

    private fun hideSoftInput() {
        if (currentFocus != null) {
            val imm: InputMethodManager =
                getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(currentFocus!!.windowToken, 0)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mCountdownJob?.cancel()
        mCountdownJob = null
        dialog?.dismiss()
    }

    companion object {
        private const val METHOD_BIND = "BIND"
        private const val METHOD_LOGIN = "LOGIN"
    }
}