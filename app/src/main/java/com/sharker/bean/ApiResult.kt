package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2022/8/29 15:59
 */
data class ApiResult<T>(val code: Int, val msg: String?, val result: T?, var ext: Any?) {

    constructor(msg: String?) : this(REQUEST_ERROR, msg ?: "请求出错", null, null)

    fun succeed(): Boolean {
        return code == REQUEST_SUCCESS
    }

    fun doOnSuccess(success: (String?, T?) -> Unit) {
        if (succeed()) {
            success(msg, result)
        }
    }

    fun doOnSuccessWithValue(success: (T) -> Unit) {
        if (succeed() && result != null) {
            success(result)
        }
    }

    fun doOnSuccessWithMsg(success: (String) -> Unit) {
        if (succeed() && msg != null) {
            success(msg)
        }
    }

    fun doOnFailure(failure: (Int, String?) -> Unit) {
        if (!succeed()) {
            failure(code, msg)
        }
    }

    fun <B> merge(apiResult: ApiResult<B>, setup: T.(B?) -> Unit):ApiResult<T> {
        result?.setup(apiResult.result)
        return this
    }
}