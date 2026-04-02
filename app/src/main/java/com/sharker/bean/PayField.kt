package com.sharker.bean

import android.os.Parcelable
import com.sharker.bean.pay.PayParams
import com.sharker.bean.pay.PayParams.InvoiceInformation
import com.sharker.bean.pay.PayParams.Product
import kotlinx.parcelize.Parcelize

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/30 12:50
 */
class PayField {
    @Deprecated("Switch to use this.Product instead")
    var productType: Int? = null// 1是会员2是书籍3是直播单课4为直播预约5是充值10是录播课程

    @Deprecated("Switch to use this.Product instead")
    var productId: String? = null
    var addressId: String? = null//书籍购买地址
    var orderRemark: String? = null//书籍购买备注
    var paymentMethod: String? = null             //- alipay_APP：支付宝App支付 - wxPay_APP：微信
    var invoiceInformation: InvoiceInformation? = null
    var orderAttachParam: PayParams.OrderAttachParam? = null
    var productList: List<Product>? = null

    @Parcelize
    class InvoiceInformation(
        var invoiceTitle: String,
        var invoiceNumber: String
    ) : Parcelable

//    inner class OrderAttachParam {
//        private val storeType: String? = null
//        private val storeNum: String? = null
//        private val storeAge: String? = null
//    }

    class Product(
        // 1是会员2是书籍3是直播单课4为直播预约5是充值
        val productType: Int,
        val productQuantity: Int,
        val productId: Int
    )
}