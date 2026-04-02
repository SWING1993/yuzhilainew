package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2022/11/2 16:23
 */
class Section<T>(val isHeader: Boolean) {
    var headerText: String? = null
    var data: T? = null
}