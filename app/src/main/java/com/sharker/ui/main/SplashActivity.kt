package com.sharker.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.sharker.app.PersistentStorage
import com.sharker.app.PersistentStorage.privacyShow
import com.sharker.bean.UNAUTHORIZED
import com.sharker.ui.LoginInActivity
import com.sharker.viewmodel.SplashViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 启动屏
 */
class SplashActivity : AppCompatActivity() {
    private val isPrivacyShowed = AtomicBoolean(false)
    private val viewModel by viewModel<SplashViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT != 0) {
            // Activity was brought to front and not created,
            // Thus finishing this will get us to the last viewed activity
            finish()
            return
        }
        supportFragmentManager.setFragmentResultListener(
            PolicyDialogFragment.RESULT_ADOPT,
            this
        ) { _, _ -> next() }
        if (!privacyShow) {
            if (!isPrivacyShowed.getAndSet(true)) {
                get<PolicyDialogFragment>().show(supportFragmentManager)
            }
            return
        }
        viewModel.userObserver.observe(this) { result ->
            result.doOnSuccessWithValue {
                PersistentStorage.userInfo = it
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
            result.doOnFailure { i, _ ->
                if ( PersistentStorage.userInfo!=null){
                    startActivity(Intent(this, MainActivity::class.java))
                }else{
                    if (i == UNAUTHORIZED) {
                        PersistentStorage.clearUserInfo()
                        startActivity(Intent(this, LoginInActivity::class.java))
                    } else {
                        //获取用户信息失败
                        startActivity(Intent(this, LoginInActivity::class.java))
                    }
                }

                finish()
            }
        }
        next()
    }

    private fun next() {
        if (PersistentStorage.userInfo == null || PersistentStorage.userToken.isEmpty()) {
            lifecycleScope.launch {
                delay(2000)
                startActivity(Intent(this@SplashActivity, LoginInActivity::class.java))
                finish()
            }
        } else {
            viewModel.getUserData()
        }
    }

}