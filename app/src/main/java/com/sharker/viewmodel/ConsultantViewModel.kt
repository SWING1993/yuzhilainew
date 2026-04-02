package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.bean.Consultant
import com.sharker.http.ApiRepository

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/24 17:45
 */
class ConsultantViewModel(private val repository: ApiRepository) : ViewModel() {

    private var _paging: Pager<Int, Consultant>? = null
    val consultant: LiveData<PagingData<Consultant>>?
        get() = _paging?.flow?.cachedIn(viewModelScope)
            ?.asLiveData(viewModelScope.coroutineContext)

    fun refreshPagingParam() {
        _paging = Pager(PagingConfig(pageSize, prefetch)) {
            CommonPagingSource { repository.getConsultantData(it, pageSize) }
        }
    }

    companion object {
        const val prefetch = 2
        const val pageSize = 10
    }
}