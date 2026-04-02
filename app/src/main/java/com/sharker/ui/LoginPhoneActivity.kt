package com.sharker.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.common.anko.background_res
import com.common.anko.onClick
import com.common.anko.onTextChange
import com.common.anko.textWatcher
import com.sharker.R
import com.sharker.bean.user.WxUserInfo
import com.sharker.databinding.ActivityLoginPhoneBinding
import com.sharker.util.KeyboardCallback
import com.sharker.util.NumberUtils
import com.sharker.util.immersive

class LoginPhoneActivity : AppCompatActivity() {
    private val binding by lazy { ActivityLoginPhoneBinding.inflate(layoutInflater) }
    private var wxUserInfo: WxUserInfo? = null
    private var loginResult: ActivityResultLauncher<Intent>? = null

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        wxUserInfo = intent.getParcelableExtra("wx")
        loginResult = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (it?.resultCode == RESULT_OK) {
                setResult(RESULT_OK)
                finish()
            }
        }
        binding.ibNavigation.onClick = { finish() }
        binding.tvTip.text = if (wxUserInfo == null) {
            getString(R.string.phone_number)
        } else {
            getString(R.string.bind_phone)
        }
        binding.et.onTextChange = textWatcher {
            afterTextChanged = {
                if (NumberUtils.isPhone(binding.et.text.toString().trim())) {
                    binding.tvYzm.isEnabled = true
                    binding.tvYzm.background_res = R.drawable.bg_ff654f_20
                } else {
                    binding.tvYzm.isEnabled = false
                    binding.tvYzm.background_res = R.drawable.bg_99ff654f_20
                }
            }
        }
        binding.tvYzm.onClick = {
            val intent = Intent(this, LoginCheckActivity::class.java)
            intent.putExtra("wx", wxUserInfo)
            intent.putExtra("tel", binding.et.text.toString().trim())
            loginResult?.launch(intent)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        loginResult?.unregister()
        loginResult = null
    }
}