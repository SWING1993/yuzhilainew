package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.BookList
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/26 10:05
 */
class BookViewModel(private val repository: ApiRepository) : ViewModel() {

    val booksObserver: LiveData<ApiResult<BookList>> get() = _booksObserver
    private val _booksObserver = MutableLiveData<ApiResult<BookList>>()

    fun getBooks() {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _booksObserver.postValue(ApiResult(e.message))
        }) {
            _booksObserver.postValue(repository.getBooks())
        }
    }
}