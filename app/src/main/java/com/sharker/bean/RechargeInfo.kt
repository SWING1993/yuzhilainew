package com.sharker.bean

import androidx.recyclerview.widget.DiffUtil

/**
 * @description:
 * @author:  79120
 * @date :   2022/5/26 15:43
 */
class RechargeInfo(
    val productId: String,//产品ID
    val productPrice: Int,//产品价格（分）
    val productValue: Int,//相当于多少知识币（分）
) {
    companion object {
        val differ = object : DiffUtil.ItemCallback<RechargeInfo>() {
            override fun areItemsTheSame(oldItem: RechargeInfo, newItem: RechargeInfo): Boolean {
                return oldItem.productId == newItem.productId
            }

            override fun areContentsTheSame(oldItem: RechargeInfo, newItem: RechargeInfo): Boolean {
                return oldItem.productPrice == newItem.productPrice
                        && oldItem.productValue == newItem.productValue
            }

        }
    }
}