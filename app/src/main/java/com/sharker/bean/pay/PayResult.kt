package com.sharker.bean.pay

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/30 15:06
 */
class PayResult {
    private val payParam: Any? = null
    var orderInfo: OrderInfo? = null

    //支付方式 （赋值便于判断调起支付的方式）客户端自定义（orderInfo的字段中含有，但是可能为空）
    var paymentMethod: String? = null

    //- alipay_APP：支付宝App支付 - wxPay_APP：微信
    fun getPayParamByAli(): String? {
        return if (paymentMethod == "alipay_APP") {
            payParam as? String
        } else null
    }

    fun getPayParamByWx(): WxBuilder? {
        return if (paymentMethod == "wxPay_APP") {
            val data = payParam as? Map<*, *>
            WxBuilder().apply {
                appid = data?.get("appid") as? String
                noncestr = data?.get("noncestr") as? String
                packageX = data?.get("package") as? String
                partnerid = data?.get("partnerid") as? String
                prepayid = data?.get("prepayid") as? String
                sign = data?.get("sign") as? String
                timestamp = data?.get("timestamp") as? String
            }
        } else null
    }
}