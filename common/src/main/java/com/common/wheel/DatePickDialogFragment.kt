package com.common.wheel

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.LinearLayout
import androidx.fragment.app.DialogFragment
import com.common.FlowBus
import com.common.R
import com.common.anko.*
import java.util.*

/**
 * @description:
 * @author: 79120
 * @date :   2021/12/29 16:35
 */
class DatePickDialogFragment : DialogFragment(), OnItemSelectedListener, View.OnClickListener {
    private val calendar = Calendar.getInstance()
    private lateinit var yearSelector: WheelYearView
    private lateinit var monthSelector: WheelMonthView
    private var showMonthSelect: Boolean = true

    fun setShowMonthSelect(value: Boolean) {
        this.showMonthSelect = value
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        /**必须使用inflater来创建，其他参数可能为空，无法返回布局*/
        return LinearLayout(inflater.context).apply {
            orientation = vertical
            layoutParams = ViewGroup.LayoutParams(match_parent, 330.dp)
            padding_vertical = 20

            TextView {
                text = "选择时间"
                textSize = 15F
                textStyle = bold
                textColor = "#666666"
                gravity = gravity_center_horizontal
                layoutParams = LinearLayout.LayoutParams(match_parent, wrap_content)
            }

            LinearLayout {
                orientation = horizontal
                gravity = gravity_center
                layoutParams = LinearLayout.LayoutParams(match_parent, wrap_content).apply {
                    topMargin = 20.dp
                }

                yearSelector = WheelYearView(context).apply {
                    rightText = "年"
                    isShowDivider = true
                    dividerColor = Color.parseColor("#DDDDDD")
                    isCyclic = true
                    textSize = 20F.sp
                    lineSpacing = 10.dp
                    rightTextMarginLeft = 10.dp
                    setTextFormatter(IntTextFormatter("%04d"))
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                    setYearRange(2017, calendar[Calendar.YEAR])
                    setSelectedYear(calendar[Calendar.YEAR])
                    setOnItemSelectedListener(this@DatePickDialogFragment)
                }
                monthSelector = WheelMonthView(context).apply {
                    rightText = "月"
                    padding_horizontal = 20
                    isShowDivider = true
                    lineSpacing = 10.dp
                    rightTextMarginLeft = 10.dp
                    dividerColor = Color.parseColor("#DDDDDD")
                    isCyclic = true
                    textSize = 20F.sp
                    setTextFormatter(IntTextFormatter("%02d"))
                    setSelectedMonth(calendar[Calendar.MONTH] + 1)
                    layoutParams = ViewGroup.LayoutParams(wrap_content, wrap_content)
                }
                addView(yearSelector)
                if (showMonthSelect)
                    addView(monthSelector)
            }

            LinearLayout {
                orientation = horizontal
                padding_horizontal = 30
                layoutParams = LinearLayout.LayoutParams(match_parent, wrap_content).apply {
                    this.topMargin = 30.dp
                }

                TextView {
                    text = "取消"
                    textSize = 14F
                    textColor = "#333333"
                    layoutParams = LinearLayout.LayoutParams(0, 40.dp, 1F)
                    gravity = gravity_center
                    background_drawable = shape {
                        corner_radius = 20
                        solid_color = "#ECECEC"
                    }
                    onClick = { dismissAllowingStateLoss() }
                }
                TextView {
                    text = "确定"
                    textSize = 14F
                    setTextColor(Color.WHITE)
                    layoutParams = LinearLayout.LayoutParams(0, 40.dp, 1F)
                    gravity = gravity_center
                    margin_start = 20
                    background_drawable = shape {
                        corner_radius = 20
                        solid_color = "#FF654F"
                    }
                    setOnClickListener(this@DatePickDialogFragment)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val attr = dialog?.window?.attributes ?: WindowManager.LayoutParams()
        attr.apply {
            width = WindowManager.LayoutParams.MATCH_PARENT
            height = WindowManager.LayoutParams.WRAP_CONTENT
            dimAmount = 0.4f
            gravity = Gravity.BOTTOM
            windowAnimations = R.style.DialogAnim
        }
        /**必须设置，否则可能不会生效*/
        dialog?.window?.attributes = attr
        dialog?.window?.setBackgroundDrawableResource(R.drawable.bg_dialog_bottom)
    }

    override fun onItemSelected(
        wheelView: WheelView,
        adapter: ArrayWheelAdapter<*>,
        position: Int
    ) {
        if (!showMonthSelect) return
        when (yearSelector.getItem(position) ?: -1) {
            calendar[Calendar.YEAR] ->
                monthSelector.setSelectedMonthRange(
                    WheelMonthView.MIN_MONTH, (calendar[Calendar.MONTH] + 1)
                )
            else ->
                monthSelector.setSelectedMonthRange(-1, -1)
        }
    }

    override fun onClick(v: View?) {
        val year = yearSelector.getSelectedItem<Int>() ?: calendar[Calendar.YEAR]
        val month = if (showMonthSelect)
            monthSelector.getSelectedItem<Int>() else null
        FlowBus.with<Pair<Int, Int?>>(tag?:"non")
//            .post(viewLifecycleOwner.lifecycle.life, year to month)
        dismissAllowingStateLoss()
    }
}