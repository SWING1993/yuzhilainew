package com.sharker.viewmodel

import androidx.lifecycle.*
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.sharker.bean.CustomerDataTable
import com.sharker.bean.user.BeauticianStuff
import com.sharker.bean.user.StoreData
import com.sharker.http.ApiRepository
import com.sharker.bean.ApiResult
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.launch
import java.util.*

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/17 13:39
 */
class Data58ViewModel(private val repository: ApiRepository) : ViewModel() {

    //门店ID
    private val _storeId = MutableLiveData<Int>()
    val storeId: LiveData<Int> get() = _storeId

    fun setStoreId(id: Int) {
        _storeId.value = id
    }

    fun map(data: List<StoreData>, isMonth: Boolean = false): MutableList<Array<String>> {
        val total = StoreData(0)
        val dataArrays = data.mapIndexed { index, storeData ->
            total.plus(storeData)
            storeData.valueOf(index.inc().toString().plus(if (isMonth) "号" else "月"))
        }.toMutableList()
        dataArrays.add(total.valueOf("总计"))
        return dataArrays
    }

    //--------------------门店13大数据-----------------------------------------------
    private val _storeData = MutableLiveData<ApiResult<List<StoreData>>>()
    val storeData: LiveData<ApiResult<List<StoreData>>> get() = _storeData

    val storeSelectedYear = MutableLiveData<Int>()

    fun getStoreData() {
        val id = _storeId.value ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _storeData.value = ApiResult(e.message)
        }) {
            _storeData.postValue(repository.getStoreData(id, storeSelectedYear.value ?: 0))
        }
    }

    //--------------------美容师13大数据-------------------------------------------------
    //当前选择的员工
    private val _selectedStaff = MutableLiveData<BeauticianStuff?>()
    val selectedStaff: LiveData<BeauticianStuff?> get() = _selectedStaff

    fun setSelectStaff(staff: BeauticianStuff?) {
//        if (staff!=null) {
        _selectedStaff.value = staff
//        }else{
//            _selectedStaff.value = BeauticianStuff()
//        }
    }

    /**
     * month=-1是按年，否则按月
     */
    private val _staffSelectedTime = MutableLiveData<Pair<Int, Int?>>().also {
        val calendar = Calendar.getInstance()
        it.value = calendar[Calendar.YEAR] to (calendar[Calendar.MONTH] + 1)
    }
    val staffSelectedTime: LiveData<Pair<Int, Int?>> get() = _staffSelectedTime

    fun setSelectTime(year: Int, month: Int?) {
        _staffSelectedTime.value = year to month
    }

    fun getTimeString(year: Int?, month: Int?): String {
        if (month == null) {
            return String.format("%d年", year)
        }
        return String.format("%d年%d月", year, month)
    }

    fun getTimeSelectMode(isTitle: Boolean, month: Int?): String {
        return if (month == null) {
            if (isTitle) "年份" else "按年"
        } else {
            if (isTitle) "月份" else "按月"
        }
    }

    //员工列表数据
    private val _staffs = MutableLiveData<ApiResult<List<BeauticianStuff>>>()
    val staffs: LiveData<ApiResult<List<BeauticianStuff>>> get() = _staffs

    fun getStaffs() {
        val id = _storeId.value ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _staffs.value = ApiResult(e.message)
        }) {
            _staffs.postValue(repository.getStaffList(id))
        }
    }

    private val _staffData = MutableLiveData<ApiResult<List<StoreData>>>()
    val staffData: LiveData<ApiResult<List<StoreData>>> get() = _staffData

    //美容师13大数据
    fun getStaffData() {
        val id = _storeId.value ?: return
        val staffId = _selectedStaff.value?.staffId ?: return
        val time = _staffSelectedTime.value ?: return
        viewModelScope.launch(CoroutineExceptionHandler { _, e ->
            _staffData.value = ApiResult(e.message)
        }) {
            val data =
                repository.getStaffData(id, staffId, time.first, time.second)
            _staffData.postValue(data)
        }
    }

    //--------------------顾客群数据-------------------------------------------------
    private val _customerDataTitles = MutableLiveData<List<String>>()
    val customerTitles: LiveData<List<String>> get() = _customerDataTitles

    private var _paging: Pager<Int, CustomerDataTable.CustomerData>? = null
    val customerData: LiveData<PagingData<CustomerDataTable.CustomerData>>?
        get() = _paging?.flow?.cachedIn(viewModelScope)
            ?.asLiveData(viewModelScope.coroutineContext)

    fun refreshPagingParam(id: Int) {
        _paging = Pager(PagingConfig(10, 2)) {
            CustomerDataPagingSource(repository, id) { _customerDataTitles.postValue(it) }
        }
    }
}