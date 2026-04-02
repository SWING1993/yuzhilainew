package com.sharker.view

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.webkit.*
import android.widget.FrameLayout
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.sharker.BuildConfig
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.bean.pay.AlipayInfo
import com.sharker.bean.pay.PayParams
import com.sharker.bean.pay.WXpayInfo
import com.sharker.receiver.AppReceiver
import com.sharker.ui.LoginInActivity
import com.sharker.ui.common.pay.OrderContract
import com.sharker.ui.common.pay.OrderPresenter
import com.sharker.util.*
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.lang.ref.WeakReference

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/14 10:55
 */
class WebViewLoader @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr), OrderContract.View {
    private val mInflater = LayoutInflater.from(context)
    private var orderPresenter: OrderPresenter? = null
    private var receiver: AppReceiver? = null
    private var loading: View? = null
    private var webView: WebView? = null
    private var params: PayParams? = null
    private var error: View? = null
    private var payed: View? = null

    init {
        if (loading == null) {
            loading = mInflater
                .inflate(R.layout.layout_loading, this@WebViewLoader, false)
        }
        ViewUtil.show(loading, this@WebViewLoader)
    }

    fun create() {
        orderPresenter = OrderPresenter(this)
        receiver = AppReceiver(context, Constant.ACTION_WX_PAY_SUCCESS)
        receiver!!.setOnReceiverListener { action: String, _: Bundle ->
            if (Constant.ACTION_WX_PAY_SUCCESS == action) {
                paySuccess()
            }
        }
        initWebView()
    }

    fun loadUrl(url: String) {
        bringChildToFront(loading)
//        webView?.loadUrl("about:blank")
        webView?.loadUrl(url)
    }

    @Suppress("DEPRECATION")
    @SuppressLint("SetJavaScriptEnabled")
    private fun initWebView() {
        webView = WebView(context)
        webView!!.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        addView(webView)
        val aNative = Native(this)
        webView!!.addJavascriptInterface(aNative, "getUserInfo")
        webView!!.addJavascriptInterface(aNative, "appPay")
        val webSetting = webView!!.settings
        webSetting.javaScriptEnabled = true
        webSetting.javaScriptCanOpenWindowsAutomatically = true
        webSetting.loadWithOverviewMode = true
        webSetting.allowFileAccess = true
        webSetting.setSupportZoom(false)
        webSetting.displayZoomControls = false
        webSetting.builtInZoomControls = true
        webSetting.useWideViewPort = true
        webSetting.setSupportMultipleWindows(true)
        webSetting.domStorageEnabled = true
        webSetting.setGeolocationEnabled(true)
        webSetting.cacheMode = WebSettings.LOAD_NO_CACHE
        /* 不支持http与https混合*/
        webSetting.mixedContentMode =
            WebSettings.MIXED_CONTENT_NEVER_ALLOW
        webView!!.webViewClient = mWebViewClient
        webView!!.webChromeClient = mWebChromeClient
    }

    private val mWebViewClient: WebViewClient = object : WebViewClient() {
        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            ViewUtil.hide(this@WebViewLoader, error)
            loading?.visibility = View.VISIBLE
            this@WebViewLoader.bringChildToFront(loading)
        }

        @Deprecated("Deprecated in Java")
        override fun onReceivedError(webView: WebView, i: Int, s: String, s1: String) {
            ToastUtils.show(context, s1)
            if (error == null) {
                error = mInflater
                    .inflate(R.layout.layout_no_data2, this@WebViewLoader, false)
                error?.setOnClickListener { webView.reload() }
            }
            ViewUtil.show(error, this@WebViewLoader)
        }
    }

    private val mWebChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(p0: WebView?, p1: Int) {
            if (p1 > 95) {
                loading?.visibility = View.GONE
            }
            super.onProgressChanged(p0, p1)
        }
    }

    fun onPause() {
        webView?.onPause()
        webView?.pauseTimers()
    }

    fun onResume() {
        webView?.resumeTimers()
        webView?.onResume()
    }

    /**
     * 直播预约
     *
     * @param json 需求参数
     */
    fun appPay(json: String?) {
        val activity = DensityUtils.findActivity(context) as? FragmentActivity ?: return
        activity.lifecycleScope.launch(
            CoroutineExceptionHandler { _, e ->
                ToastUtils.show(context, e.message)
            }) {
            withContext(Dispatchers.Main) {
                params = Gson().fromJson(json, PayParams::class.java)
                val dialog = ChoosePayTypeDialog(context)
                dialog.setAliPaySelected {
                    orderPresenter?.order(activity, "alipay_APP", params)
                    dialog.dismiss()
                }.setWxPaySelected {
                    orderPresenter?.order(activity, "wxPay_APP", params)
                    dialog.dismiss()
                }.show()
            }
        }
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    fun getUserInfo(): String? {
        val info = PersistentStorage.userInfo
        return if (info == null) {
            context?.startActivity(Intent(context, LoginInActivity::class.java))
            null
        } else {
            info.appVersion = BuildConfig.VERSION_NAME
            Gson().toJson(info)
        }
    }

    override fun orderSuccess(order: AlipayInfo?) {
        order ?: return
        val activity = DensityUtils.findActivity(context) as? FragmentActivity ?: return
        AliPayUtils.toPay(activity, order.payParam, object : AliPayUtils.AliPayCallback {
            override fun onSuccess() {
                paySuccess()
            }

            override fun onError(error: String) {
                ToastUtils.show(context, error)
            }
        })
    }

    override fun orderSuccess(order: WXpayInfo?) {
        order ?: return
        val builder = order.payParam
        if (order.orderInfo != null) {
            val orderInfo = Gson().toJson(order.orderInfo)
            builder.ext = orderInfo
        }
        WxPayUtils.toWXPayNotSign(context, builder)
    }

    override fun orderFail(msg: String?) {
        ToastUtils.show(context, msg)
    }

    /**
     * 支付成功后逻辑
     */
    private fun paySuccess() {
        if (payed == null) {
            payed = mInflater
                .inflate(R.layout.layout_pay_success, this@WebViewLoader, false)
            payed?.findViewById<View>(R.id.bn)?.setOnClickListener {
                ViewUtil.hide(this@WebViewLoader, payed)
            }
        }
        ViewUtil.show(payed, this@WebViewLoader)
    }

    fun release() {
        orderPresenter?.detach()
        if (webView != null) {
            this@WebViewLoader.removeView(webView)
            webView?.destroy()
            webView = null
        }
        receiver?.onDestroy()
    }

    class Native(view: WebViewLoader) {
        private val view = WeakReference(view)

        /**
         * 直播预约
         *
         * @param json 需求参数
         */
        @JavascriptInterface
        fun appPay(json: String) {
            view.get()?.appPay(json)
        }

        /**
         * 获取用户信息
         *
         * @return 用户信息
         */
        @JavascriptInterface
        fun getUserInfo(): String? {
            Timber.e(view.get()?.getUserInfo())
            return view.get()?.getUserInfo()
        }
    }
}