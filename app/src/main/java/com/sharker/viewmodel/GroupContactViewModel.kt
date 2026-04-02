package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.ApiResult
import com.sharker.bean.UserData
import com.sharker.bean.group.GroupMember
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import retrofit2.HttpException
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/7 17:41
 */
class GroupContactViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _userResult = MutableLiveData<ApiResult<UserData>>()
    val userResult: LiveData<ApiResult<UserData>> get() = _userResult
    private val _joinsResult = MutableLiveData<ApiResult<GroupMember>>()
    val joinsResult: LiveData<ApiResult<GroupMember>> get() = _joinsResult

    fun getUserData(userTel: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            if (e is HttpException){
                _userResult.postValue(ApiResult(e.response()?.errorBody()?.string()))
            }else {
                _userResult.postValue(ApiResult(e.message))
            }
        }) {
            _userResult.postValue(repository.getUserInfo(userTel))
        }
    }

    fun groupJoin(groupId: Int, tel: String) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            if (e is HttpException){
                _joinsResult.postValue(ApiResult(e.response()?.errorBody()?.string()))
            }else {
                _joinsResult.postValue(ApiResult(e.message))
            }
        }) {
            _joinsResult.postValue(repository.joinGroup(groupId, tel))
        }
    }
}