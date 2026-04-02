package com.sharker.bean

/**
 * @description:
 * @author:  79120
 * @date :   2022/1/7 14:53
 */
class ProfileAnalysis(
    //年龄数据
    val ageData: Map<String, Int>,
    // 留存数据
    val keepData: Map<String, Int>,
    // 休眠数据
    val dormantData: Map<String, Int>,
    //余额数据
    val balanceData: Map<String, Int>,
    //消费数据
    val spendingData: Map<String, Int>,
    //商品数据
    val goodsData: Map<String, Int>,
    //分析时间
    val analyzeReferenceTime: String
) {
    fun getDormantValueAt(index:Int): Int {
        val key = when (index) {
            0 -> "dormantMonths0_3"
            1 -> "dormantMonths3_6"
            2 -> "dormantMonths6_"
            else -> "undefined"
        }
        return try {
            dormantData[key] ?: 0
        } catch (e: Exception) {
            0
        }
    }

    fun getAgeValues(): MutableList<Int> {
        return mutableListOf(
            ageData["age0_20"] ?: 0,
            ageData["age21_25"] ?: 0,
            ageData["age26_30"] ?: 0,
            ageData["age31_35"] ?: 0,
            ageData["age36_40"] ?: 0,
            ageData["age41_45"] ?: 0,
            ageData["age46_50"] ?: 0,
            ageData["age51_"] ?: 0
        )
    }

    fun getRetainValues(): MutableList<Int> {
        return mutableListOf(
            keepData["keepYears0_1"] ?: 0,
            keepData["keepYears1_2"] ?: 0,
            keepData["keepYears2_3"] ?: 0,
            keepData["keepYears3_5"] ?: 0,
            keepData["keepYears5_"] ?: 0
        )
    }

    fun setTopItems(item: (MutableList<String>, MutableList<Int>) -> Unit) {
        item.invoke(goodsData.keys.toMutableList(), goodsData.values.toMutableList())
    }

    fun getBalanceValues(): MutableList<Int> {
        return mutableListOf(
            balanceData["balance0_2000"] ?: 0,
            balanceData["balance2000_5000"] ?: 0,
            balanceData["balance5000_10000"] ?: 0,
            balanceData["balance10000_30000"] ?: 0,
            balanceData["balance30000_"] ?: 0
        )
    }

    fun getSpendValues(): MutableList<Int> {
        return mutableListOf(
            spendingData["spending0_1"] ?: 0,
            spendingData["spending1_2"] ?: 0,
            spendingData["spending2_3"] ?: 0,
            spendingData["spending3_5"] ?: 0,
            spendingData["spending5_"] ?: 0
        )
    }
}