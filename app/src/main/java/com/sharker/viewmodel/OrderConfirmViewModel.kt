package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.PayField
import com.sharker.bean.book.Address
import com.sharker.bean.pay.PayResult
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/30 10:13
 */
class OrderConfirmViewModel(private val repository: ApiRepository) : ViewModel() {

    private val _addressData = MutableLiveData<Address>()
    val addressData: LiveData<Address> get() = _addressData

    fun setAddress(data: Address?) {
        _addressData.value = data ?: return
    }

    /**
     * 获取默认地址
     */
    fun fetchData() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e.message)
        }) {
            repository.getAddress().doOnSuccessWithValue { result ->
                val data = result.find { it.addressStatus == 2 } ?: result.getOrNull(0)
                data?.let { _addressData.postValue(it) }
            }
        }
    }

    val loadObserver: LiveData<ApiResult<PayResult>> get() = _loadObserver
    private val _loadObserver = MutableLiveData<ApiResult<PayResult>>()

    /**
     * 充值
     * @param productType=5
     * @param paymentMethod 可选值： - alipay_APP：支付宝App支付 - wxPay_APP：微信
     */
    fun pay(
        products: List<PayField.Product>,
        payType: String,
        orderRemark: String,
        invoiceInput: PayField.InvoiceInformation?
    ) {
        val params = PayField()
        params.addressId = addressData.value?.addressId?.toString() ?: return
        params.productList = products
        params.paymentMethod = payType
        params.orderRemark = orderRemark
        params.invoiceInformation = invoiceInput
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _loadObserver.postValue(ApiResult(e.message))
        }) {
            _loadObserver.postValue(repository.pay(params))
        }
    }
}