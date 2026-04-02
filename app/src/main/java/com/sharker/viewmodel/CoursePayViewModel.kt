package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.PayField
import com.sharker.bean.UserData
import com.sharker.bean.pay.PayResult
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/26 10:05
 */
class CoursePayViewModel(private val repository: ApiRepository) : ViewModel() {

    val canPayObserver: LiveData<Boolean> get() = _canPayObserver
    private val _canPayObserver = MutableLiveData<Boolean>()

    val balancePayObserver: LiveData<ApiResult<Nothing>> get() = _balancePayObserver
    private val _balancePayObserver = MutableLiveData<ApiResult<Nothing>>()

    val thirdPayObserver: LiveData<ApiResult<PayResult>> get() = _thirdPayObserver
    private val _thirdPayObserver = MutableLiveData<ApiResult<PayResult>>()

    val userObserver: LiveData<ApiResult<UserData>> get() = _userObserver
    private val _userObserver = MutableLiveData<ApiResult<UserData>>()

    /**
     * 购买录播课程 @param productType=10
     */
    fun pay(albumId: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _balancePayObserver.postValue(ApiResult(e.message))
        }) {
            _balancePayObserver.postValue(repository.coursePay(albumId))
        }
    }

    /**
     * 购买录播课程
     * @param productType=10
     * @param paymentMethod 可选值： - alipay_APP：支付宝App支付 - wxPay_APP：微信
     */
    @Suppress("DEPRECATION")
    fun pay(albumId: String, paymentMethod: String) {
        val order = PayField()
        order.productType = 10
        order.productId = albumId
        order.paymentMethod = paymentMethod
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _thirdPayObserver.postValue(ApiResult(e.message))
        }) {
            _thirdPayObserver.postValue(repository.pay(order))
        }
    }

    fun getAccount() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _userObserver.postValue(ApiResult(e.message))
        }) {
            _userObserver.postValue(repository.getUserData())
        }
    }

    fun setCanPay(pay: Boolean) {
        _canPayObserver.value = pay
    }
}