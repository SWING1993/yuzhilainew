package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ApiResult

import com.sharker.bean.ParkInfo
import com.sharker.bean.user.SelfInfo
import com.sharker.bean.user.TeachInfo
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

class SelfModel (private val repository: ApiRepository) : ViewModel()  {

    private val _parkResult = MutableLiveData<ApiResult<List<ParkInfo>>>()
    val parkResult: LiveData<ApiResult<List<ParkInfo>>> get() = _parkResult
    /**
     * 二维码列表
     */
    fun getParkCodeList() {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _parkResult.postValue(ApiResult("获取失败"))
        }) {
            _parkResult.postValue(repository.getParkCode())
        }
    }

    private val _menuResult = MutableLiveData<ApiResult<SelfInfo>>()
    val menuResult: LiveData<ApiResult<SelfInfo>> get() = _menuResult
    /**
     * 菜单
     */
    fun getMenuList() {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _menuResult.postValue(ApiResult("获取失败"))
        }) {
            _menuResult.postValue(repository.getMenuList())
        }
    }

    private val _teachResult= MutableLiveData<ApiResult<List<TeachInfo>>>()
    val teachResult: LiveData<ApiResult<List<TeachInfo>>> get() = _teachResult
    /**
     * 菜单
     */
    fun getTeachVideo() {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _teachResult.postValue(ApiResult("获取失败"))
        }) {
            _teachResult.postValue(repository.getTeachVideo())
        }
    }
}