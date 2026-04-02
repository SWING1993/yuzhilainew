package com.sharker.ui.user.activity

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.sharker.R
import com.sharker.bean.ProfileAnalysis
import com.sharker.bean.other.PieChartEntity
import com.sharker.util.immersive
import com.sharker.view.ColumnarChartView
import com.sharker.view.PieChartView
import com.sharker.view.TitleBar
import com.sharker.viewmodel.CustomerProfileViewModel
import org.koin.androidx.viewmodel.ext.android.getViewModel

class CustomerProfileAnalysisActivity : AppCompatActivity() {
    private lateinit var chart1: PieChartView
    private lateinit var chart2: ColumnarChartView
    private lateinit var chart3: ColumnarChartView
    private lateinit var chart4: ColumnarChartView
    private lateinit var chart5: ColumnarChartView
    private lateinit var chart6: ColumnarChartView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_customer_profile_analysis)
  immersive(darkMode = true)
        findViewById<TitleBar>(R.id.title_bar).setNavigationOnClickListener { finish() }
        val viewModel = getViewModel<CustomerProfileViewModel>()
        chart1 = findViewById(R.id.pie1)
        chart2 = findViewById(R.id.pie2)
        chart3 = findViewById(R.id.pie3)
        chart4 = findViewById(R.id.pie4)
        chart5 = findViewById(R.id.pie5)
        chart6 = findViewById(R.id.pie6)
        viewModel.data.observe(this) { result ->
            result.doOnSuccessWithValue { onSuccess(it) }
            result.doOnFailure { _, _ -> onFailure() }
        }
        viewModel.getData(intent.getIntExtra("shopId", -1))
    }

    private fun onSuccess(analysis: ProfileAnalysis) {
        analysisEffectiveMan(analysis)
        analysisManAge(analysis)
        analysisManRetain(analysis)
        analysisTopItem(analysis)
        analysisBalance(analysis)
        analysisSpending(analysis)
    }

    /**
     * 有效会员数与休眠人数
     */
    private fun analysisEffectiveMan(analysis: ProfileAnalysis) {
        val manValue1 = analysis.getDormantValueAt(0)
        val manValue2 = analysis.getDormantValueAt(1)
        val manValue3 = analysis.getDormantValueAt(2)
        val entity1 = PieChartEntity(
            "",
            "$manValue1 个",
            manValue1.toFloat() / (manValue1 + manValue2 + manValue3),
            Color.parseColor("#4FB160")
        )
        val entity2 = PieChartEntity(
            "",
            "$manValue2 个",
            manValue2.toFloat() / (manValue1 + manValue2 + manValue3),
            Color.parseColor("#F0A932")
        )
        val entity3 = PieChartEntity(
            "",
            "$manValue3 个",
            manValue3.toFloat() / (manValue1 + manValue2 + manValue3),
            Color.parseColor("#EE5651")
        )
        chart1.setData(mutableListOf(entity1, entity2, entity3))
    }

    /**
     * 顾客年龄
     */
    private fun analysisManAge(analysis: ProfileAnalysis) {
        chart2.updateValueData(
            analysis.getAgeValues(),
            resources.getStringArray(R.array.customersAgeData).toMutableList()
        )
    }

    /**
     * 顾客留存
     */
    private fun analysisManRetain(analysis: ProfileAnalysis) {
        chart3.updateValueData(
            analysis.getRetainValues(),
            resources.getStringArray(R.array.customersRetainData).toMutableList()
        )
    }

    /**
     * 商品Top7
     */
    private fun analysisTopItem(analysis: ProfileAnalysis) {
        analysis.setTopItems { list1, list2 ->
            if (list1.isEmpty()) {
                chart4.updateValueData(mutableListOf(0), mutableListOf("暂无数据"))
            } else {
                chart4.updateValueData(list2, list1)
            }
        }
    }

    /**
     * 余额
     */
    private fun analysisBalance(analysis: ProfileAnalysis) {
        chart5.updateValueData(
            analysis.getBalanceValues(),
            resources.getStringArray(R.array.cardBalanceData).toMutableList()
        )
    }

    /**
     * 消费
     */
    private fun analysisSpending(analysis: ProfileAnalysis) {
        chart6.updateValueData(
            analysis.getSpendValues(),
            resources.getStringArray(R.array.yearSpendingData).toMutableList()
        )
    }

    private fun onFailure() {

    }
}