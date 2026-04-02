package com.sharker.ui.shop.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import androidx.appcompat.app.AppCompatActivity
import com.sharker.R
import com.sharker.app.Constant
import com.sharker.bean.PayField
import com.sharker.databinding.ActivityInputInvoiceBinding
import com.sharker.util.ToastUtils
import com.sharker.util.immersive

class InputInvoiceActivity : AppCompatActivity() {
    private val binding by lazy { ActivityInputInvoiceBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
       immersive(darkMode = true)

        binding.topBar.setTitle(getString(R.string.input_invoice))
            .setRightTitle(getString(R.string.sure))
            .setEndButtonOnClickListener {
                if (TextUtils.isEmpty(binding.etRise.text.toString().trim { it <= ' ' })) {
                    ToastUtils.show(this, "请输入发票抬头")
                    return@setEndButtonOnClickListener
                }
                if (TextUtils.isEmpty(binding.etDuty.text.toString().trim { it <= ' ' })) {
                    ToastUtils.show(this, "请输入税号")
                    return@setEndButtonOnClickListener
                }
                val intent = Intent()
                val invoiceInput = PayField.InvoiceInformation(
                    binding.etRise.text.toString().trim { it <= ' ' },
                    binding.etDuty.text.toString().trim { it <= ' ' })
                intent.putExtra("invoice", invoiceInput)
                setResult(RESULT_OK, intent)
                finish()
            }
            .setNavigationOnClickListener { finish() }
        val invoiceInput = intent.getParcelableExtra<PayField.InvoiceInformation>("invoice")
        if (invoiceInput != null) {
            binding.etRise.setText(invoiceInput.invoiceTitle)
            binding.etDuty.setText(invoiceInput.invoiceNumber)
        }
    }

    companion object {
        fun launch(context: Activity, invoiceInput: PayField.InvoiceInformation?) {
            val intent = Intent(context, InputInvoiceActivity::class.java)
            intent.putExtra("invoice", invoiceInput)
            context.startActivityForResult(intent, Constant.REQUEST_INVOICE)
        }
    }
}