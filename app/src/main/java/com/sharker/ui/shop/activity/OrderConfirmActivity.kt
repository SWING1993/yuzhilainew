package com.sharker.ui.shop.activity

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.common.anko.gone
import com.common.anko.visible
import com.google.gson.Gson
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.bean.PayField
import com.sharker.bean.book.Address
import com.sharker.bean.book.Book
import com.sharker.bean.pay.PayParams
import com.sharker.databinding.ActivityOrderConfirmBinding
import com.sharker.receiver.AppReceiver
import com.sharker.ui.shop.adapter.OrderConfirmInfoAdapter
import com.sharker.util.*
import com.sharker.view.BottomChooseDialog
import com.sharker.view.ChoosePayTypeDialog
import com.sharker.viewmodel.OrderConfirmViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class OrderConfirmActivity : AppCompatActivity() {
    private val binding by lazy { ActivityOrderConfirmBinding.inflate(layoutInflater) }
    private val viewModel by viewModel<OrderConfirmViewModel>()
    private lateinit var edit: EditText
    private lateinit var tvChooseType: TextView
    private lateinit var rise: TextView
    private lateinit var tvRise: TextView
    private lateinit var duty: TextView
    private lateinit var tvDuty: TextView

    private var books: List<Book>? = null
    private var invoiceInput: PayField.InvoiceInformation? = null
    private var contentAdapter: OrderConfirmInfoAdapter? = null
    private var receiver: AppReceiver? = null
    private var params: PayParams? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        immersive(darkMode = true)
        binding.topBar.setTitle(getString(R.string.certain_pay))
            .setNavigationOnClickListener { finish() }

        books = intent.getParcelableArrayListExtra("cartBooks")
        binding.rv.layoutManager = LinearLayoutManager(this)
        contentAdapter = OrderConfirmInfoAdapter(books)
        contentAdapter?.setHeaderFooterEmpty(true, true)
        val emptyHeader = LayoutInflater.from(this).inflate(
            R.layout.layout_add_address,
            binding.rv.parent as ViewGroup,
            false
        )
        val footer = LayoutInflater.from(this).inflate(
            R.layout.layout_order_footer,
            binding.rv.parent as ViewGroup,
            false
        )
        tvChooseType = footer.findViewById(R.id.choose_type)
        rise = footer.findViewById(R.id.rise)
        tvRise = footer.findViewById(R.id.tv_rise)
        duty = footer.findViewById(R.id.duty)
        tvDuty = footer.findViewById(R.id.tv_duty)
        edit = footer.findViewById(R.id.edit)
        emptyHeader.setOnClickListener {
            AddressListActivity.launch(
                this,
                Constant.REQUEST_ADDRESS
            )
        }
        tvChooseType.setOnClickListener {
            showBottomInvoice()
        }

        contentAdapter?.setHeaderView(emptyHeader)
        contentAdapter?.setFooterView(footer)
        binding.rv.adapter = contentAdapter
        val price = books?.sumOf { it.quantity * it.bookPrice } ?: 0

        binding.tvTotal.text = getSpannableString(AmountUtils.changeF2Y(price))
        binding.tvSure.setOnClickListener {
            if (viewModel.addressData.value == null) {
                ToastUtils.show(this, "请选择收货地址")
                return@setOnClickListener
            }
            showPay()
        }
        viewModel.addressData.observe(this) { setAddress(it) }
        viewModel.loadObserver.observe(this) { result ->
            result.doOnSuccessWithValue { info ->
                if (info.paymentMethod == "alipay_APP") {
                    AliPayUtils.toPay(
                        this,
                        info.getPayParamByAli(),
                        object : AliPayUtils.AliPayCallback {
                            override fun onSuccess() {
                                ToastUtils.show(this@OrderConfirmActivity, "支付成功")
                                PaySuccessActivity.launch(
                                    this@OrderConfirmActivity,
                                    params?.productType
                                )
                            }

                            override fun onError(error: String) {
                                ToastUtils.show(this@OrderConfirmActivity, error)
                            }
                        })
                } else if (info.paymentMethod == "wxPay_APP") {
                    val builder = info.getPayParamByWx()
                    builder?.ext = Gson().toJson(info.orderInfo)
                    WxPayUtils.toWXPayNotSign(this, builder)
                }
            }
            result.doOnFailure { _, s -> ToastUtils.show(this, s ?: "下单失败") }
        }
        viewModel.fetchData()
        receiver = AppReceiver(this, Constant.ACTION_WX_PAY_SUCCESS)
        receiver?.setOnReceiverListener { action, _ ->
            if (Constant.ACTION_WX_PAY_SUCCESS == action && params != null) {
                ToastUtils.show(this, "支付成功")
                PaySuccessActivity.launch(this, params?.productType)
            }
        }
    }

    private fun getSpannableString(price: String): SpannableString {
        val total = String.format(getString(R.string.total_price), price)
        val totalPrice = SpannableString(total)
        totalPrice.setSpan(AbsoluteSizeSpan(17, true), 0, 3, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        totalPrice.setSpan(AbsoluteSizeSpan(15, true), 3, 4, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        totalPrice.setSpan(
            AbsoluteSizeSpan(21, true),
            3,
            totalPrice.length,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        totalPrice.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this, R.color.mine_shaft)),
            0,
            3,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        totalPrice.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this, R.color.main_color)),
            3,
            totalPrice.length,
            Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
        totalPrice.setSpan(
            StyleSpan(Typeface.BOLD),
            4,
            totalPrice.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return totalPrice
    }

    private fun showBottomInvoice() {
        val str = arrayOf(getString(R.string.no_invoice), getString(R.string.normal_invoice))
        val dialog = BottomChooseDialog(this, str) { _, position ->
            when (position) {
                0 -> {
//                     tvChooseType.text = str[0]
                    rise.visibility = gone
                    tvRise.visibility = gone
                    duty.visibility = gone
                    tvDuty.visibility = gone
                }
                1 ->
                    InputInvoiceActivity.launch(this, invoiceInput)
            }
        }
        dialog.show()
    }

    private fun showPay() {
        val dialog = ChoosePayTypeDialog(this)
        dialog.setAliPaySelected {
            pay("alipay_APP")
            dialog.dismiss()
        }.setWxPaySelected {
            pay("wxPay_APP")
            dialog.dismiss()
        }.show()
    }

    private fun pay(payType: String) {
        val products = books?.map {
            PayField.Product(2, it.quantity, it.bookId.toInt())
        } ?: return
        viewModel.pay(products, payType, edit.text.toString().trim(), invoiceInput)
    }


    private fun setAddress(address: Address) {
        val header = LayoutInflater.from(this).inflate(
            R.layout.layout_book_order_header,
            binding.rv.parent as ViewGroup,
            false
        )
        val name = header.findViewById<TextView>(R.id.name)
        val phone = header.findViewById<TextView>(R.id.phone)
        val tvAddress = header.findViewById<TextView>(R.id.address)
        name.text = address.name
        phone.text = address.tel
        tvAddress.text = address.addressBody.totalAddress
        header.setOnClickListener { AddressListActivity.launch(this, Constant.REQUEST_ADDRESS) }
        contentAdapter?.setHeaderView(header)
    }

    @Suppress("DEPRECATION")
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (RESULT_OK == resultCode && data != null) {
            if (Constant.REQUEST_ADDRESS == requestCode) {
                val address = data.getParcelableExtra<Address>("address")
                viewModel.setAddress(address)
            } else if (Constant.REQUEST_INVOICE == requestCode) {
                tvChooseType.text = getString(R.string.normal_invoice)
                invoiceInput = data.getParcelableExtra("invoice")
                rise.visibility = visible
                tvRise.visibility = visible
                duty.visibility = visible
                tvDuty.visibility = visible
                tvRise.text = invoiceInput?.invoiceTitle
                tvDuty.text = invoiceInput?.invoiceNumber
            }
        }
    }

    override fun onDestroy() {
        receiver?.onDestroy()
        super.onDestroy()
    }

    companion object {
        @JvmStatic
        fun launch(context: Context, books: List<Book>) {
            val intent = Intent(context, OrderConfirmActivity::class.java)
            intent.putExtra("cartBooks", books as ArrayList<Book>)
            context.startActivity(intent)
        }
    }
}