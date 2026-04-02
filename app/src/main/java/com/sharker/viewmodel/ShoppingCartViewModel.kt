package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.book.Book
import com.sharker.db.AppDatabase
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class ShoppingCartViewModel(private val database: AppDatabase) : ViewModel() {
    //总价格
    val totalPrice: MutableLiveData<Int> = MutableLiveData(0)

    //总数
    val totalCount: MutableLiveData<Int> = MutableLiveData(0)

    private val _books: MutableLiveData<List<Book>> = MutableLiveData()
    val books: LiveData<List<Book>> get() = _books

    fun getData() {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
            _books.postValue(emptyList())
        }) {
            withContext(Dispatchers.IO) { database.shoppingCartDao().getData() }?.let { result ->
                _books.postValue(result)
                val priceValue = result.filter { it.checked }.sumOf { it.bookPrice * it.quantity }
                totalPrice.postValue(priceValue)
                val countValue = result.filter { it.checked }.sumOf { it.quantity }
                totalCount.postValue(countValue)
            }
        }
    }

    fun save(book: Book) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->
        }) {
            withContext(Dispatchers.IO) { database.shoppingCartDao().insertData(book) }
            getData()
        }
    }

    fun update(vararg book: Book) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            Timber.e(e)
        }) {
            withContext(Dispatchers.IO) {
                database.shoppingCartDao().update(*book)
            }
        }
    }

    fun delete(book: Book) {
        viewModelScope.launch(CoroutineExceptionHandler { _, _ ->

        }) {
            withContext(Dispatchers.IO) {
                database.shoppingCartDao().delete(book)
            }
        }
    }
}