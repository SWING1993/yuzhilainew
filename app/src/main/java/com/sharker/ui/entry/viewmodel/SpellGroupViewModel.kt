package com.sharker.ui.entry.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.bean.ApiResult
import com.sharker.bean.SpellGroupEntity
import com.sharker.http.ApiRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SpellGroupViewModel (private val repository: ApiRepository) : ViewModel() {

    private var _paging: Pager<Int, SpellGroupEntity>? = null
    val course: LiveData<PagingData<SpellGroupEntity>>?
        get() = _paging?.flow?.cachedIn(viewModelScope)
            ?.asLiveData(viewModelScope.coroutineContext)

    fun refreshPagingParam(lectureStatus: String) {
        _paging = Pager(PagingConfig(10, 2)) {
            SpellGroupPagingSource{no,size->
                repository.getSpellGroupData(lectureStatus,no,size)
            }
        }
    }

    private val _delResult = MutableLiveData<ApiResult<Nothing>>()
    val delResult: LiveData<ApiResult<Nothing>> get() = _delResult
    fun  deleteGroupData(groupId:String){

        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _delResult.postValue(ApiResult("取消失败"))
        }) {
            _delResult.postValue(repository.deleteGroupData(groupId).also { it.ext = groupId })
        }

    }

}
