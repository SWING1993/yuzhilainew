package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.app.PersistentStorage
import com.sharker.bean.ApiResult
import com.sharker.bean.group.Group
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * @description:
 * @author:  79120
 * @date :   2022/12/5 14:09
 */
class GroupDetailViewModel(private val repository: ApiRepository) : ViewModel() {
    var mContentModified: Boolean = false
    val userData = PersistentStorage.userInfo
    private val _groupData = MutableLiveData<ApiResult<Group>>()
    val groupData: LiveData<ApiResult<Group>> get() = _groupData

    private val _dismissResult = MutableLiveData<ApiResult<Nothing>>()
    val dismissResult: LiveData<ApiResult<Nothing>> get() = _dismissResult

    private val _editResult = MutableLiveData<ApiResult<*>>()
    val editResult: LiveData<ApiResult<*>> get() = _editResult

    fun getGroupDetail(groupId: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e.message)
        }) {
            _groupData.postValue(repository.getGroupDetail(groupId))
        }
    }

    fun isLeader(): Boolean {
        return (groupData.value?.result?.groupLeaderId ?: "undefined") == userData?.userId
    }

    //群主解散组 / 群成员退出组
    fun groupDismiss() {
        val groupId: Int = groupData.value?.result?.groupId ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e.message)
        }) {
            _dismissResult.postValue(repository.quitGroup(groupId))
        }
    }

    //群主解散组 / 群成员退出组
    fun groupEdit(name: String? = null, avatar: String? = null) {
        val groupId: Int = groupData.value?.result?.groupId ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e.message)
        }) {
            _editResult.postValue(repository.editGroup(groupId, name, avatar))
        }
    }
}