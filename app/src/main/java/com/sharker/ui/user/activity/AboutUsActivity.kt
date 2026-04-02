package com.sharker.ui.user.activity

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.common.anko.onClick
import com.common.anko.span_format
import com.sharker.BuildConfig
import com.sharker.R
import com.sharker.bean.VersionData
import com.sharker.bean.other.AppUpdate
import com.sharker.databinding.ActivityAboutUsBinding
import com.sharker.dialog.MessageTipDialog
import com.sharker.http.HttpApi
import com.sharker.ui.main.H5Activity
import com.sharker.ui.main.UpdateDialogFragment
import com.sharker.util.ContextExt.color
import com.sharker.util.ToastUtils
import com.sharker.util.immersive
import com.sharker.viewmodel.AboutUsViewModel
import org.koin.android.ext.android.get
import org.koin.androidx.viewmodel.ext.android.viewModel

class AboutUsActivity : AppCompatActivity() {
    private val viewModel by viewModel<AboutUsViewModel>()
    private var mUpdateTipDialog: UpdateDialogFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAboutUsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        immersive()
        binding.topBar.setNavigationOnClickListener { finish() }
        binding.version.text = BuildConfig.VERSION_NAME
        viewModel.versionData.observe(this) { it.doOnSuccessWithValue { value -> checkData(value) } }
        binding.flTel.onClick = {
            val dialog = get<MessageTipDialog>()
            dialog.setTitleText(getString(R.string.customer_number))
            dialog.setContentText("是否要拨打此电话？")
            dialog.setOnDialogButtonClickListener {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:19906633780"))
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
            }
            dialog.show(supportFragmentManager, "call")
        }
        binding.update.onClick = {
            viewModel.fetchData()
        }
        binding.copy.onClick = {
            pageToAgreement(false)
        }
        val builder = SpannableString(getString(R.string.service_and_privacy_agreement))
        builder.setSpan(ClickSpan(0), 0, 4, span_format)
        builder.setSpan(ClickSpan(1), 7, builder.length, span_format)
        binding.pravincy.text = builder
        binding.pravincy.highlightColor = Color.TRANSPARENT
        binding.pravincy.movementMethod = LinkMovementMethod.getInstance()
    }

    private fun checkData(update: VersionData) {
        if (update.canUpdate()) {
            if (mUpdateTipDialog == null) {
                val data = AppUpdate()
                data.androidDownloadUrl = update.latestAndroidDownloadUrl
                data.fileDomain = update.fileDomain
                data.latestVersionId = update.latestVersionId
                data.latestVersionDesc = update.latestVersionDesc
                data.updateStrategy = update.updateStrategy
                mUpdateTipDialog = UpdateDialogFragment.getInstance(data)
            }
            mUpdateTipDialog?.show(supportFragmentManager, "update")
        } else {
            ToastUtils.show(this, "当前已经是最新版本")
        }
    }

    private fun pageToAgreement(toPrivacy: Boolean) {
        val url = if (toPrivacy) HttpApi.PRIVACY else HttpApi.SERVICE_COPY
        H5Activity.launch(this, url)
    }

    private inner class ClickSpan(private val index: Int) : ClickableSpan() {
        override fun onClick(widget: View) {
            pageToAgreement(index != 0)
        }

        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
            ds.color = color(R.color.main_color)
        }
    }
}