package com.sharker.adapter

import androidx.recyclerview.widget.DiffUtil
import com.google.gson.Gson
import com.sharker.bean.CustomerDataTable
import org.koin.java.KoinJavaComponent.inject

class CustomerDataDifferCallback : DiffUtil.ItemCallback<CustomerDataTable.CustomerData>() {
    private val gson by inject<Gson>(Gson::class.java)

    override fun areItemsTheSame(
        oldItem: CustomerDataTable.CustomerData,
        newItem: CustomerDataTable.CustomerData
    ): Boolean {
        return oldItem.customerName == newItem.customerName
    }

    override fun areContentsTheSame(
        oldItem: CustomerDataTable.CustomerData,
        newItem: CustomerDataTable.CustomerData
    ): Boolean {
        return oldItem.annualSpending == newItem.annualSpending
                && oldItem.annualSpending == newItem.annualSpending
                && oldItem.customerAge == newItem.customerAge
                && oldItem.customerBalance == newItem.customerBalance
                && oldItem.keepDays == newItem.keepDays
                && oldItem.dormantDays == newItem.dormantDays
                && gson.toJson(oldItem.serviceNameSet) == gson.toJson(newItem.serviceNameSet)
    }
}