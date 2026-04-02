package com.common.wheel

import android.content.Context
import android.util.AttributeSet
import android.util.SparseArray
import com.common.R
import java.util.*
import kotlin.math.max
import kotlin.math.min

/**
 * 自定义选择年份的 WheelView
 *
 * @author zyyoona7
 */
class WheelYearView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WheelView(context, attrs, defStyleAttr) {

    private var startYear = 1970
    private var endYear = 2100

    init {
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.WheelYearView)
            startYear = typedArray.getInt(R.styleable.WheelYearView_wv_startYear, 1970)
            endYear = typedArray.getInt(R.styleable.WheelYearView_wv_endYear, 2100)
            val selectedYear =
                typedArray.getInt(R.styleable.WheelYearView_wv_selectedYear, startYear)
            val maxSelectedYear =
                typedArray.getInt(R.styleable.WheelYearView_wv_maxSelectedYear, -1)
            val minSelectedYear =
                typedArray.getInt(R.styleable.WheelYearView_wv_minSelectedYear, -1)
            typedArray.recycle()

            val selectedPosition = indexOf(selectedYear)
            val maxSelectedPosition = indexOf(maxSelectedYear)
            val minSelectedPosition = indexOf(minSelectedYear)
            initSelectedPositionAndRange(selectedPosition, minSelectedPosition, maxSelectedPosition)

        }
        updateYearData()
    }

    override fun indexOf(item: Any?, isCompareFormatText: Boolean): Int {
        return if (item !is Int) {
            -1
        } else {
            if (item in startYear..endYear) {
                item - startYear
            } else {
                -1
            }
        }
    }

    private fun updateYearData() {
        val data: MutableList<Int> = arrayListOf()
        for (i in startYear..endYear) {
            data.add(i)
        }
        setData(data)
    }

    /**
     * 设置年份取值范围
     */
    fun setYearRange(start: Int, end: Int) {
        require(start <= end) {
            "endYear must be greater than startYear in WheelYearView."
        }

        startYear = start
        endYear = end
        updateYearData()
    }

    /**
     * 设置当前选中的年份
     */
    @JvmOverloads
    fun setSelectedYear(
        year: Int, isSmoothScroll: Boolean = false,
        smoothDuration: Int = DEFAULT_SCROLL_DURATION
    ) {
        setSelectedPosition(indexOf(year), isSmoothScroll, smoothDuration)
    }

    /**
     * 设置可以选中的年份范围
     */
    @JvmOverloads
    fun setSelectedYearRange(minYear: Int = startYear, maxYear: Int) {
        setSelectableRange(indexOf(minYear), indexOf(maxYear))
    }

    /**
     * 设置可以选中的年份范围
     */
    @JvmOverloads
    fun setSelectedYearRange(minYear: Int = startYear, maxYear: Int, overRangeMode: OverRangeMode) {
        setSelectableRange(indexOf(minYear), indexOf(maxYear), overRangeMode)
    }
}


/**
 * 自定义选择月份的 WheelView
 *
 * @author zyyoona7
 */
class WheelMonthView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WheelView(context, attrs, defStyleAttr) {

    companion object {
        const val MIN_MONTH = 1
        const val MAX_MONTH = 12
    }

    init {
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.WheelMonthView)
            val selectedMonth = typedArray.getInt(R.styleable.WheelMonthView_wv_selectedMonth, 1)
            val minSelectedMonth =
                typedArray.getInt(R.styleable.WheelYearView_wv_minSelectedYear, -1)
            val maxSelectedMonth =
                typedArray.getInt(R.styleable.WheelMonthView_wv_maxSelectedMonth, -1)
            typedArray.recycle()
            val selectedPosition = indexOf(selectedMonth)
            val maxSelectedPosition = indexOf(maxSelectedMonth)
            val minSelectedPosition = indexOf(minSelectedMonth)
            initSelectedPositionAndRange(selectedPosition, minSelectedPosition, maxSelectedPosition)
        }
        updateMonthData()
    }

    override fun indexOf(item: Any?, isCompareFormatText: Boolean): Int {
        return if (item !is Int) {
            -1
        } else {
            if (item in MIN_MONTH..MAX_MONTH) {
                item - 1
            } else {
                -1
            }
        }
    }

    private fun updateMonthData() {
        val data = mutableListOf<Int>()
        for (i in MIN_MONTH..MAX_MONTH) {
            data.add(i)
        }
        setData(data)
    }

    @JvmOverloads
    fun setSelectedMonth(
        month: Int, isSmoothScroll: Boolean = false,
        smoothDuration: Int = DEFAULT_SCROLL_DURATION
    ) {
        setSelectedPosition(indexOf(month), isSmoothScroll, smoothDuration)
    }

    @JvmOverloads
    fun setSelectedMonthRange(minMonth: Int = MIN_MONTH, maxMonth: Int) {
        setSelectableRange(indexOf(minMonth), indexOf(maxMonth))
    }

    @JvmOverloads
    fun setSelectedMonthRange(
        minMonth: Int = MIN_MONTH,
        maxMonth: Int,
        overRangeMode: OverRangeMode
    ) {
        setSelectableRange(indexOf(minMonth), indexOf(maxMonth), overRangeMode)
    }
}


/**
 * 自定义选择 日 的 WheelView
 *
 * @author zyyoona7
 */
class WheelDayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : WheelView(context, attrs, defStyleAttr) {

    var year: Int = -1
        set(value) {
            if (value == field) {
                return
            }
            field = max(value, 0)
            updateDayData()
        }

    var month: Int = -1
        set(value) {
            if (value == field) {
                return
            }
            field = min(12, max(0, value))
            updateDayData()
        }
    private val daysArray: SparseArray<List<Int>> by lazy { SparseArray<List<Int>>() }

    companion object {
        const val MIN_DAY = 1
    }

    init {
        attrs?.let {
            val typedArray = context.obtainStyledAttributes(it, R.styleable.WheelDayView)
            year = typedArray.getInt(R.styleable.WheelDayView_wv_year, 2019)
            month = typedArray.getInt(R.styleable.WheelDayView_wv_month, 1)
            val selectedDay = typedArray.getInt(R.styleable.WheelDayView_wv_selectedDay, 1)
            val minSelectedDay = typedArray.getInt(R.styleable.WheelDayView_wv_minSelectedDay, -1)
            val maxSelectedDay = typedArray.getInt(R.styleable.WheelDayView_wv_maxSelectedDay, -1)
            typedArray.recycle()

            val selectedPosition = indexOf(selectedDay)
            val maxSelectedPosition = indexOf(maxSelectedDay)
            val minSelectedPosition = indexOf(minSelectedDay)
            initSelectedPositionAndRange(selectedPosition, minSelectedPosition, maxSelectedPosition)

        }
        updateDayData()
    }

    override fun indexOf(item: Any?, isCompareFormatText: Boolean): Int {
        return if (item !is Int) {
            -1
        } else {
            val days = getDaysByCalendar()
            if (item in MIN_DAY..days) item - 1 else -1
        }
    }

    private fun updateDayData() {
        val days = getDaysByCalendar()
        //天数变化时才更新Adapter
        if (days == getItemCount()) {
            return
        }
        setData(daysArray.get(days) ?: generateDays(days))
    }

    private fun getDaysByCalendar(): Int {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month - 1)
        calendar.set(Calendar.DATE, 1)
        calendar.roll(Calendar.DATE, -1)

        return calendar.get(Calendar.DATE)
    }

    private fun generateDays(days: Int): List<Int> {
        val daysList = mutableListOf<Int>()
        for (i in MIN_DAY..days) {
            daysList.add(i)
        }
        daysArray.put(days, daysList)
        return daysList
    }

    fun setYearAndMonth(year: Int, month: Int) {
        this.year = year
        this.month = month

        updateDayData()
    }

    fun setDate(date: Date) {
        val calendar = Calendar.getInstance()
        calendar.time = date
        year = calendar.get(Calendar.YEAR)
        month = calendar.get(Calendar.MONTH) + 1
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        updateDayData()
        setSelectedDay(currentDay)
    }

    fun getDate(): Date {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month - 1)
        calendar.set(Calendar.DAY_OF_MONTH, getSelectedItem<Int>() ?: 1)
        return calendar.time
    }

    @JvmOverloads
    fun setSelectedDay(
        dayOfMonth: Int, isSmoothScroll: Boolean = false,
        smoothDuration: Int = DEFAULT_SCROLL_DURATION
    ) {
        setSelectedPosition(indexOf(dayOfMonth), isSmoothScroll, smoothDuration)
    }

    @JvmOverloads
    fun setSelectedDayRange(min: Int = MIN_DAY, max: Int) {
        setSelectableRange(indexOf(min), indexOf(max))
    }

    @JvmOverloads
    fun setSelectedDayRange(min: Int = MIN_DAY, max: Int, overRangeMode: OverRangeMode) {
        setSelectableRange(indexOf(min), indexOf(max), overRangeMode)
    }

    fun getMaxDay(): Int {
        return getAdapter()?.getItem(getItemCount() - 1) ?: -1
    }
}