package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.PayField
import com.sharker.bean.RechargeInfo
import com.sharker.bean.UserData
import com.sharker.bean.pay.PayResult
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/26 15:36
 */
class AccountViewModel(private val repository: ApiRepository) : ViewModel() {

    val rechargeObserver: LiveData<ApiResult<List<RechargeInfo>>> get() = _rechargeObserver
    private val _rechargeObserver = MutableLiveData<ApiResult<List<RechargeInfo>>>()

    val loadObserver: LiveData<ApiResult<PayResult>> get() = _loadObserver
    private val _loadObserver = MutableLiveData<ApiResult<PayResult>>()

    val userObserver: LiveData<ApiResult<UserData>> get() = _userObserver
    private val _userObserver = MutableLiveData<ApiResult<UserData>>()

    /**
     * 充值
     * @param productType=5
     * @param paymentMethod 可选值： - alipay_APP：支付宝App支付 - wxPay_APP：微信
     */
    @Suppress("DEPRECATION")
    fun pay(productId: String, paymentMethod: String) {
        val order = PayField()
        order.productType = 5
        order.productId = productId
        order.paymentMethod = paymentMethod
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _loadObserver.postValue(ApiResult(e.message))
        }) {
            _loadObserver.postValue(repository.pay(order))
        }
    }

    fun getAccount() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _userObserver.postValue(ApiResult(e.message))
        }) {
            _userObserver.postValue(repository.getUserData())
        }
    }

    fun getRechargeList() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _rechargeObserver.postValue(ApiResult(e.message))
        }) {
            _rechargeObserver.postValue(repository.rechargeInfo())
        }
    }

}