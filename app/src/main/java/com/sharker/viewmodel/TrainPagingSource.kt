package com.sharker.viewmodel

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.sharker.bean.PageData
import com.sharker.bean.REQUEST_SUCCESS
import com.sharker.bean.TrainCourse
import com.sharker.bean.ApiResult
import retrofit2.HttpException
import java.io.IOException

/**
 * @description:
 * @author:  79120
 * @date :   2022/4/25 9:03
 */
class TrainPagingSource(
    private val request: suspend (Int, Int) -> ApiResult<PageData<TrainCourse>>
) : PagingSource<Int, TrainCourse>() {

    override fun getRefreshKey(state: PagingState<Int, TrainCourse>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TrainCourse> {
        return try {
            // Start refresh at page 1 if undefined.
            val pageNo = params.key ?: 1
            val response = request.invoke(pageNo, 10)
            if (response.code == REQUEST_SUCCESS && response.result != null) {
                //头部标题数据
                LoadResult.Page(
                    data = response.result.records,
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