package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.AlbumData
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/6/30 16:24
 */
class CollegeViewModel(private val repository: ApiRepository) : ViewModel() {
    private val _albumData = MutableLiveData<ApiResult<List<AlbumData>>>()
    val albumData: LiveData<ApiResult<List<AlbumData>>> get() = _albumData

    fun getCollegeData(albumType: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _albumData.value = ApiResult(e.message)
        }) {
            _albumData.postValue(repository.getCollegeData(albumType))
        }
    }
}