package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.VersionData
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.launch


/**
 * @description:
 * @author:  79120
 * @date :   2021/11/18 10:03
 */
class AboutUsViewModel(private val repository: ApiRepository) : ViewModel() {

    private val _versionData = MutableLiveData<ApiResult<VersionData>>()
    val versionData: LiveData<ApiResult<VersionData>> get() = _versionData

    fun fetchData() {
        viewModelScope.launch {
            _versionData.postValue(repository.getVersionData())
        }
    }

}