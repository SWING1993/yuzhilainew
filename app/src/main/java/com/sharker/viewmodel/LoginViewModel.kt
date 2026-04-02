package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.LoginParam
import com.sharker.bean.UserData
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/6/7 15:53
 */
class LoginViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _userData = MutableLiveData<ApiResult<UserData>>()
    val userData: LiveData<ApiResult<UserData>> get() = _userData
    private val _codeResult = MutableLiveData<ApiResult<Nothing>>()
    val codeResult: LiveData<ApiResult<Nothing>> get() = _codeResult

    fun login(loginParam: LoginParam) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _userData.postValue(ApiResult(e.message))
        }) {
            _userData.postValue(repository.login(loginParam))
        }
    }

    fun sendCode(phoneStr: String, type: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _codeResult.postValue(ApiResult(e.message))
        }) {
            _codeResult.postValue(repository.sendCaptcha(phoneStr, type))
        }
    }
}