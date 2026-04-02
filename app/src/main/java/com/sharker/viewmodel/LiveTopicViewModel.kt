package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.bean.*
import com.sharker.bean.pay.PayResult
import com.sharker.http.ApiRepository
import com.sharker.util.AppUtil
import com.sharker.util.DateUtils
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch

/**
 * @description:
 * @author:  79120
 * @date :   2023/2/15 11:11
 */
class LiveTopicViewModel(private val repository: ApiRepository) : ViewModel() {
    val liveTopicObserver: LiveData<LiveTopicProcessed> get() = _liveTopicObserver
    private val _liveTopicObserver = MutableLiveData<LiveTopicProcessed>()

    val confirmObserver: LiveData<ApiResult<Nothing>> get() = _confirmObserver
    private val _confirmObserver = MutableLiveData<ApiResult<Nothing>>()

    val thirdPayObserver: LiveData<ApiResult<PayResult>> get() = _thirdPayObserver
    private val _thirdPayObserver = MutableLiveData<ApiResult<PayResult>>()

    val zeroPayObserver: LiveData<ApiResult<String>> get() = _zeroPayObserver
    private val _zeroPayObserver = MutableLiveData<ApiResult<String>>()

    class LiveTopicProcessed(catalog: LiveTopicCatalog) {
        val id = catalog.columnId
        val chapterTitles: MutableList<String> = mutableListOf()

        val chapters: MutableList<Section<LiveItem>> = mutableListOf()
        var courseOpenedCount: Int = 0
        val price: Int = catalog.columnPrice
        val purchasedNum: Int = catalog.columnPurchaseNum
        val purchasedState: Boolean = catalog.purchaseStatus == PURCHASED
        val metaState: Int = catalog.columnStatus
        val courseItemCount: Int by lazy { chapters.size - chapterTitles.size }
        val title = catalog.columnTitle
        val subtitle = catalog.columnSubtitle
        val introduce = catalog.columnDesc
        val shareUrl = catalog.columnDescUrl
        val cover: String = AppUtil.unitUrl(catalog.columnBgImg)
        val shareImage: String = AppUtil.unitUrl(catalog.columnCoverImg)
        val startTime: Long = DateUtils.toDate(catalog.columnStartTime)?.time ?: 0L

        init {
            catalog.chapterList.forEach { topicItem ->
                val itemTitle = topicItem.chapterName
                chapterTitles.add(itemTitle)
                chapters.add(Section<LiveItem>(true).also { it.headerText = itemTitle })
                topicItem.liveList.forEach { liveItem ->
                    chapters.add(Section<LiveItem>(false).also { it.data = liveItem })
                    if (liveItem.liveStatus == LIVE_OVER) {
                        courseOpenedCount += 1
                    }
                }
            }
        }
    }

    fun getLiveTopic(columnId: Int) {
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
//            _liveTopicObserver.postValue()
            _liveTopicObserver.postValue(liveTopicObserver.value)
        }) {
            val result = repository.getLiveTopicDetail(columnId)
            result.doOnSuccessWithValue {
                _liveTopicObserver.postValue(LiveTopicProcessed(it))
            }
        }
    }

    fun pay(paymentMethod: String) {
        val columnId = liveTopicObserver.value?.id ?: return
        val order = PayField()
        order.productType = 4
        order.productId = columnId.toString()
        order.paymentMethod = paymentMethod
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _thirdPayObserver.postValue(ApiResult(e.message))
        }) {
            _thirdPayObserver.postValue(repository.pay(order))
        }
    }

    fun confirm(liveId: String?) {
        liveId ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _confirmObserver.postValue(ApiResult(e.message))
        }) {
            _confirmObserver.postValue(repository.playConfirm(liveId).also { it.ext = liveId })
        }
    }

    fun zeroDollarsPay() {
        val columnId = liveTopicObserver.value?.id ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _zeroPayObserver.postValue(ApiResult(e.message))
        }) {
            _zeroPayObserver.postValue(repository.zeroDollarsPay( columnId.toString()))
        }
    }
}