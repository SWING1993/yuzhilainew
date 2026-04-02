package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2021/12/17 13:48
 */
data class CustomerDataTable(
    var allServiceNameList: MutableList<String>,
    var customerDataPage: PageData<CustomerData>
) {

    fun loadCompleted(): Boolean {
        return customerDataPage.current >= customerDataPage.total
    }

    data class CustomerData(
        var customerName: String,
        var customerAge: Int,
        var customerBalance: Int,
        var annualSpending: Int,
        var keepDays: Int,
        var dormantDays: Int,
        var serviceNameSet: MutableList<String>,
    )
}