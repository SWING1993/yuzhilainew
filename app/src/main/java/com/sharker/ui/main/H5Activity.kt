package com.sharker.ui.main

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.common.FlowBus
import com.google.gson.Gson
import com.sharker.BuildConfig
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.app.PersistentStorage
import com.sharker.base.WebActivity
import com.sharker.bean.LiveColumnData
import com.sharker.bean.other.ShareItem
import com.sharker.bean.pay.AlipayInfo
import com.sharker.bean.pay.OrderInfo
import com.sharker.bean.pay.PayParams
import com.sharker.bean.pay.WXpayInfo
import com.sharker.dialog.MessageTipDialog
import com.sharker.http.HttpApi
import com.sharker.receiver.AppReceiver
import com.sharker.ui.common.dialog.ShareDialogFragment
import com.sharker.ui.common.pay.OrderContract
import com.sharker.ui.common.pay.OrderPresenter
import com.sharker.ui.common.pay.RefundContract
import com.sharker.ui.common.pay.RefundPresenter
import com.sharker.ui.live.action.LiveBrowseActivity
import com.sharker.ui.live.action.LiveColumnContract
import com.sharker.ui.live.action.LiveColumnPresenter
import com.sharker.ui.main.H5Activity
import com.sharker.ui.shop.activity.PaySuccessActivity
import com.sharker.util.AliPayUtils
import com.sharker.util.AliPayUtils.AliPayCallback
import com.sharker.util.ToastUtils
import com.sharker.util.WxPayUtils
import com.sharker.view.ChoosePayTypeDialog
import com.sharker.widget.AlertDialog.MessageBuilder
import com.umeng.socialize.UMShareAPI
import org.koin.android.ext.android.get

class H5Activity : WebActivity(), OrderContract.View, RefundContract.View, LiveColumnContract.View {
    private var orderPresenter: OrderPresenter? = null
    private var refundPresenter: RefundPresenter? = null
    private var columnPresenter: LiveColumnPresenter? = null
    private var shareItem: ShareItem? = null
    private var mShareDialogFragment: ShareDialogFragment? = null
    private var receiver: AppReceiver? = null
    private var params: PayParams? = null
    private var aNative: Native? = null
    override fun layout(): Int {
        return R.layout.activity_h5
    }

    @SuppressLint("JavascriptInterface")
    override fun init() {
        window.setFormat(PixelFormat.TRANSLUCENT)
        url = intent.getStringExtra("url")
        println("aaaaaaaaaaaaa"+url)
        topBar = findViewById(R.id.top_bar)
        val content = findViewById<FrameLayout>(R.id.container)
//        val map = HashMap<String, Any>()
//        map[TbsCoreSettings.TBS_SETTINGS_USE_SPEEDY_CLASSLOADER] = true
//        map[TbsCoreSettings.TBS_SETTINGS_USE_DEXLOADER_SERVICE] = true
//        QbSdk.initTbsSettings(map)
        webView = WebView(this)
        webView.layoutParams = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        content.addView(webView)
        orderPresenter = OrderPresenter(this)
        refundPresenter = RefundPresenter(this)
        columnPresenter = LiveColumnPresenter(this)
        aNative = Native(this)
        webView.addJavascriptInterface(aNative!!, "toCourse")
        webView.addJavascriptInterface(aNative!!, "vipPay")
        webView.addJavascriptInterface(aNative!!, "getUserInfo")
        webView.addJavascriptInterface(aNative!!, "livePay")
        webView.addJavascriptInterface(aNative!!, "didSelectLive")
        webView.addJavascriptInterface(aNative!!, "appPay")
        webView.addJavascriptInterface(aNative!!, "updateAppShareData")
        webView.addJavascriptInterface(aNative!!, "nativeShareAction")
        webView.addJavascriptInterface(aNative!!, "setRefundAction")
        webView.addJavascriptInterface(aNative!!, "toBackstage")
        super.init()
//        CookieSyncManager.createInstance(this)
//        CookieSyncManager.getInstance().sync()
        receiver = AppReceiver(this, Constant.ACTION_WX_PAY_SUCCESS)
        receiver!!.setOnReceiverListener { action: String, b: Bundle ->
            if (Constant.ACTION_WX_PAY_SUCCESS == action) {
                val ext = b.getString("extData")
                paySuccess(Gson().fromJson(ext, OrderInfo::class.java))
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (shareItem != null) {
            UMShareAPI.get(this).onSaveInstanceState(outState)
        }
    }

    override fun setTitle(title: String) {
        topBar.setTitle(title)
    }

    override fun onDestroy() {
        orderPresenter!!.detach()
        refundPresenter!!.detach()
        columnPresenter!!.detach()
        if (webView != null) {
            (webView.parent as ViewGroup).removeView(webView)
            webView.destroy()
            webView = null
        }
        if (shareItem != null) {
            UMShareAPI.get(this).release()
        }
        receiver!!.onDestroy()
        aNative!!.release()
        super.onDestroy()
    }

    override fun refundSuccess(message: String) {
        ToastUtils.show(this, message)
        setResult(RESULT_OK)
        onBackPressed()
    }

    override fun refundFailure(message: String) {
        ToastUtils.show(this, message)
    }

    override fun getColumnSuccess(column: LiveColumnData, liveId: String) {
        if (column.liveList == null) {
            return
        }
        for (info in column.liveList!!) {
            if (liveId == info.liveId) {
                LiveBrowseActivity.launch(this, info.liveId)
                return
            }
        }
    }

    override fun getColumnFailure(msg: String) {
        ToastUtils.show(this, msg)
        finish()
    }

    /**
     * 会员购买
     *
     * @param type 购买类型
     */
    @Deprecated("Use {@link #appPay(View, String)} ()} instead.")
    fun vipPay(type: Int) {
        params = PayParams("1", type.toString(), null)
        val dialog = ChoosePayTypeDialog(this@H5Activity)
        dialog.setAliPaySelected {
            orderPresenter!!.order(this@H5Activity, "alipay_APP", params)
            dialog.dismiss()
        }.setWxPaySelected {
            orderPresenter!!.order(this@H5Activity, "wxPay_APP", params)
            dialog.dismiss()
        }.show()
    }

    /**
     * 直播预约
     *
     * @param reserve 预约信息
     */
    @Deprecated("Use {@link #appPay(View, String)} ()} instead.")
    fun livePay(reserve: String?) {
        params = Gson().fromJson(reserve, PayParams::class.java)
        params!!.productType = "4"
        val dialog = ChoosePayTypeDialog(this@H5Activity)
        dialog.setAliPaySelected {
            orderPresenter!!.order(this@H5Activity, "alipay_APP", params)
            dialog.dismiss()
        }.setWxPaySelected {
            orderPresenter!!.order(this@H5Activity, "wxPay_APP", params)
            dialog.dismiss()
        }.show()
    }

    /**
     * 直播预约
     *
     * @param json 需求参数
     */
    fun appPay(json: String?) {
        params = Gson().fromJson(json, PayParams::class.java)
        val dialog = ChoosePayTypeDialog(this@H5Activity)
        println("ggggggggggg"+json)
        dialog.setAliPaySelected {
            orderPresenter!!.order(this@H5Activity, "alipay_APP", params)
            dialog.dismiss()
        }.setWxPaySelected {
            orderPresenter!!.order(this@H5Activity, "wxPay_APP", params)
            dialog.dismiss()
        }.show()
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    val userInfo: String?
        get() {
            val info = PersistentStorage.userInfo
            if (info == null) {
                startActivity(
                    Intent(this, MainActivity::class.java)
                        .putExtra(Constant.KEY_LOG, Constant.LOGOUT)
                )
                finish()
                return null
            }
            info.appVersion = BuildConfig.VERSION_NAME
            return Gson().toJson(info)
        }

    /**
     * 选择专栏直播课程
     * 只有选中且正在播放才会进入此方法，故不在接受参数，直接遍历
     */
    fun didSelectLive(liveId: String?) {
        println("dddddddddddddddd")
        val columnId = Uri.parse(url).getQueryParameter("columnId")
        columnPresenter!!.getColumnInfo(this, columnId, liveId)
    }

    /**
     * 设置分享内容
     *
     * @param json 标题、内容、链接、图片
     */
    fun updateAppShareData(json: String?) {
        shareItem = Gson().fromJson(json, ShareItem::class.java)
        if (mShareDialogFragment == null) {
            mShareDialogFragment = ShareDialogFragment.getInstance()
        }
        mShareDialogFragment!!.setShareItem(shareItem)
        setToolBarEvent(
            null,
            ContextCompat.getDrawable(this@H5Activity, R.mipmap.ic_share)
        ) { mShareDialogFragment!!.show(supportFragmentManager) }
    }

    /**
     * 吊起分享方法
     */
    fun nativeShareAction() {
        if (mShareDialogFragment != null) {
            mShareDialogFragment!!.show(supportFragmentManager)
        }
    }

    /**
     * 设置退款
     */
    fun setRefundAction(json: String?) {
        setToolBarEvent(
            "申请退款", null
        ) {
            MessageBuilder(this@H5Activity)
                .setTitle(getString(R.string.tip))
                .setContent("是否确认退款？")
                .setOnConfirmClickListener {
                    val params = Gson().fromJson(json, PayParams::class.java)
                    refundPresenter!!.refund(this@H5Activity, params)
                }
                .setOnCancelClickListener(null)
                .setCanceledOnTouchOutside(false)
                .show()
        }
    }

    /**
     * 设置TopBar的信息，并保存
     */
    private fun setToolBarEvent(text: String?, d: Drawable?, listener: View.OnClickListener) {
        topBar.setRightTitle(text).setRightIcon(d).setEndButtonOnClickListener(listener)
    }

    override fun orderSuccess(order: AlipayInfo) {
        AliPayUtils.toPay(this, order.payParam, object : AliPayCallback {
            override fun onSuccess() {
                paySuccess(order.orderInfo)
            }

            override fun onError(error: String) {
                ToastUtils.show(this@H5Activity, error)
            }
        })
    }

    override fun orderSuccess(order: WXpayInfo) {
        val builder = order.payParam
        if (order.orderInfo != null) {
            val orderInfo = Gson().toJson(order.orderInfo)
            builder.ext = orderInfo
        }
        WxPayUtils.toWXPayNotSign(this, builder)
    }

    override fun orderFail(msg: String) {
        ToastUtils.show(this, msg)
    }

    /**
     * 支付成功后逻辑
     */
    fun paySuccess(info: OrderInfo?) {
        ToastUtils.show(this, "支付成功")
        if (info == null) {
            return
        }
        if ("2" == info.orderType) { //团购
            webView.loadUrl(HttpApi.GROUP_DETAIL + info.orderGroupId)
        } else if (info.productType == "11") {
            val dialog = get<MessageTipDialog>()
            dialog.setTitleText(getString(R.string.tip))
            dialog.setContentText("支付成功")
            dialog.setBtnText("确定")
            dialog.setShowCancel(false)
            dialog.setOnDialogButtonClickListener {
                dialog?.dismiss()
               // webView.loadUrl(url)
                webView.reload()
//                webView.loadUrl(url)
//                //  onBackPressed()
            }
            dialog.show(supportFragmentManager, "confirm")
        } else { //普通购买
            FlowBus.with<String>(Constant.KEY_LOG).post(lifecycleScope, Constant.PERSONAL_UPDATE)
            PaySuccessActivity.launch(this@H5Activity, info.productType)
            onBackPressed()
        }
    }

    companion object {
        @JvmStatic
        fun launch(context: Context?, url: String?) {
            val intent = Intent(context, H5Activity::class.java)
            intent.putExtra("url", url)
            context?.startActivity(intent)
        }
    }
}