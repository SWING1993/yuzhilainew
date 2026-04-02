package com.sharker.viewmodel

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.sharker.bean.CustomerDataTable
import com.sharker.bean.REQUEST_SUCCESS
import com.sharker.http.ApiRepository
import okio.IOException
import retrofit2.HttpException

class CustomerDataPagingSource(
    private val repository: ApiRepository,
    private var storeId: Int,
    private val titleGetBlock: suspend (List<String>) -> Unit,
) : PagingSource<Int, CustomerDataTable.CustomerData>() {

    override fun getRefreshKey(state: PagingState<Int, CustomerDataTable.CustomerData>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CustomerDataTable.CustomerData> {
        return try {
            // Start refresh at page 1 if undefined.
            val pageNo = params.key ?: 1
            val response = repository.getCustomerData(storeId, pageNo, 10)
            if (response.code == REQUEST_SUCCESS) {
                //头部标题数据
                if (pageNo == 1) titleGetBlock.invoke(response.result!!.allServiceNameList)
                LoadResult.Page(
                    data = response.result!!.customerDataPage.records,
                    prevKey = null, // Only paging forward.
                    nextKey = if (response.result.loadCompleted()) null else pageNo + 1
                )
            } else {
                LoadResult.Error(Throwable(response.msg))
            }
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
    }
}