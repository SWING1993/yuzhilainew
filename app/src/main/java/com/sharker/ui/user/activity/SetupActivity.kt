package com.sharker.ui.user.activity

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import com.common.anko.onClick
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.databinding.ActivitySetupBinding
import com.sharker.ui.main.MainActivity
import com.sharker.util.AppStoreUtils
import com.sharker.util.CacheUtil
import com.sharker.util.IMUtil
import com.sharker.util.immersive
import com.sharker.widget.AlertDialog.MessageBuilder
import com.umeng.socialize.UMShareAPI
import com.umeng.socialize.bean.SHARE_MEDIA
import timber.log.Timber

class SetupActivity : AppCompatActivity() {
    private val binding by lazy { ActivitySetupBinding.inflate(layoutInflater) }
    private var marketResult: ActivityResultLauncher<Intent>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
      immersive(darkMode = true)
        binding.topBar.setNavigationOnClickListener { onBackPressed() }
        binding.clearCache.text = CacheUtil.getTotalCacheSize(this)

        binding.bnExit.visibility = if (PersistentStorage.userToken.isEmpty()) {
            View.GONE
        } else {
            View.VISIBLE
        }
//        val isOpenPush = PersistentStorage.decodeBoolean("open_push")
//        binding.cb.isChecked = isOpenPush
        val isPushOpen = isNotificationEnabled(this)
        binding.cb.isChecked = isPushOpen
        binding.cb.setOnClickListener { startModifyState() }
        marketResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                result?.let {
                    val isPushOpen = isNotificationEnabled(this)
                    binding.cb.isChecked = isPushOpen
//                    PersistentStorage.encode("open_push", isPushOpen)
                }
            }
        binding.personInfo.onClick = {
            if (PersistentStorage.userToken.isEmpty()) {
                startActivity(Intent(this, MainActivity::class.java)
                    .putExtra(Constant.KEY_LOG,Constant.LOGOUT))
                finish()
            } else {
                startActivity(Intent(this, PersonalInfoActivity::class.java))
            }
        }
        binding.accountSet.onClick = {
            if (PersistentStorage.userToken.isEmpty()) {
                startActivity(Intent(this, MainActivity::class.java)
                    .putExtra(Constant.KEY_LOG,Constant.LOGOUT))
                finish()
            } else {
                startActivity(Intent(this, AccountSetActivity::class.java))
            }
        }
        binding.welcomeScore.onClick = {
            MessageBuilder(this)
                .setTitle("即将打开应用商店")
                .setOnConfirmClickListener {
                    AppStoreUtils.goAppShop(this, packageName)
                }
                .setOnCancelClickListener(null)
                .show()
        }
        binding.llClear.onClick = {
            CacheUtil.clearAllCache(this)
            binding.clearCache.text = CacheUtil.getTotalCacheSize(this)
        }
        binding.aboutUs.onClick = {
            startActivity(Intent(this, AboutUsActivity::class.java))
        }
        binding.bnExit.onClick = {
            MessageBuilder(this)
                .setTitle("您确定要退出吗？")
                .setOnConfirmClickListener {
                    IMUtil.logout(null)
                    PersistentStorage.clearUserInfo()
                    UMShareAPI.get(this@SetupActivity)
                        .deleteOauth(this@SetupActivity, SHARE_MEDIA.WEIXIN, null)
                    startActivity(
                        Intent(this, MainActivity::class.java)
                            .putExtra(Constant.KEY_LOG, Constant.LOGOUT)
                    )
                    finish()
                }.setOnCancelClickListener(null)
                .show()
        }
    }

    private fun isNotificationEnabled(context: Context): Boolean {
        return NotificationManagerCompat.from(context.applicationContext).areNotificationsEnabled()
    }

    private fun startModifyState() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            //这种方案适用于 API 26, 即8.0（含8.0）以上可以用
            val intent = Intent()
            intent.action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, this@SetupActivity.packageName)
            intent.putExtra(Settings.EXTRA_CHANNEL_ID, this@SetupActivity.applicationInfo.uid)
            marketResult?.launch(intent)
        } else {
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.LOLLIPOP_MR1) {
                try {
                    val intent = Intent(Settings.ACTION_SETTINGS)
                    marketResult?.launch(intent)
                } catch (e: Exception) {
                    Timber.e(e)
                }
            } else {
                try {
                    val localIntent = Intent()
                    localIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    localIntent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                    localIntent.data =
                        Uri.fromParts("package", this@SetupActivity.packageName, null)
                    marketResult?.launch(intent)
                } catch (e: Exception) {
                    try {
                        val intent = Intent(Settings.ACTION_SETTINGS)
                        marketResult?.launch(intent)
                    } catch (e1: Exception) {
                        Timber.e(e1)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        marketResult?.unregister()
        super.onDestroy()
    }
}