package com.sharker.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sharker.app.PersistentStorage
import com.sharker.bean.LearnTime
import com.sharker.bean.course.Rank
import com.sharker.http.ApiRepository
import kotlinx.coroutines.launch
import kotlin.math.min

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/10 15:26
 */
class LearnViewModel(private val repository: ApiRepository) : ViewModel() {
    val userInfo by lazy { PersistentStorage.userInfo }
    private val _learnData = MutableLiveData<List<LearnTime>>()
    val learnData: LiveData<List<LearnTime>> get() = _learnData

    fun getStay() {
        viewModelScope.launch {
            val data = repository.getStay().map { ranks ->
                //默认第一条是自己
                val rank = ranks?.getOrNull(0)
                try {
                    if (rank?.userId==null){
                        LearnTime(0, -1, ranks?.take(50))
                    }
                    if (rank!=null&&(rank.userId == userInfo?.userId)) {
                        var ownerRank = -1
                        val ownerRanks = mutableListOf<Rank>()
                        for (index in 1 until min(ranks!!.size, 51)) {
                            val element = ranks.getOrNull(index)
                            if (element != null) {
                                if (element.userId ==userInfo?.userId) {
                                    ownerRank = index
                                }else{
                                    element.userRank=index
                                    ownerRanks.add(element)
                                }
                            }
                        }
                        LearnTime(rank?.staySeconds ?: 0, ownerRank, ownerRanks)
                    } else {
                        LearnTime(0, -1, ranks?.take(50))
                    }
                }catch (e:Exception){
                    LearnTime(0, -1, ranks?.take(50))
                }

            }.toList()
            _learnData.postValue(data)
        }
    }

}