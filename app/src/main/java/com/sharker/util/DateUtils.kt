package com.sharker.util

//import java.util.Objects.requireNonNull
import android.content.Context
import com.sharker.bean.LiveColumnData
import com.sharker.ui.LiveTopicActivity
import splitties.intents.start
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max

object DateUtils {

    /**
     * 格式：年－月－日 小时：分钟：秒
     */
    const val FORMAT_1 = "yyyy-MM-dd HH:mm:ss"

    /**
     * 格式：年－月－日
     */
    const val FORMAT_2 = "yyyy-MM-dd"

    /**
     * 格式：月－日 小时：分钟
     */
    const val FORMAT_3 = "MM月dd日 HH:mm"

    /**
     * 格式：月－日 小时：分钟
     */
    const val FORMAT_4 = "MM/dd"

    @JvmStatic
    private val dateFormat1: ThreadLocal<DateFormat> =
        object : ThreadLocal<DateFormat>() {
            override fun initialValue(): DateFormat {
                return SimpleDateFormat(FORMAT_1, Locale.getDefault())
            }
        }

    @JvmStatic
    private val dateFormat2: ThreadLocal<DateFormat> =
        object : ThreadLocal<DateFormat>() {
            override fun initialValue(): DateFormat {
                return SimpleDateFormat(FORMAT_2, Locale.getDefault())
            }
        }
    @JvmStatic
    private val dateFormat4: ThreadLocal<DateFormat> =
        object : ThreadLocal<DateFormat>() {
            override fun initialValue(): DateFormat {
                return SimpleDateFormat(FORMAT_4, Locale.getDefault())
            }
        }

    @JvmStatic
    private val dateFormat3: ThreadLocal<DateFormat> =
        object : ThreadLocal<DateFormat>() {
            override fun initialValue(): DateFormat {
                return SimpleDateFormat(FORMAT_3, Locale.getDefault())
            }
        }
    @JvmStatic
       fun jumpToLive(context: Context, liveColumnData: LiveColumnData) {
        if ( liveColumnData?.topicColumn==true){
            liveColumnData. columnId.let { context.start(LiveTopicActivity) { _, extrasSpec -> extrasSpec.topicColumnId = it } }
        }else{
            liveColumnData?.jump(context)
        }
    }

    @JvmStatic
    fun toDate(date: String?): Date? {
        return try {
            dateFormat1.get()?.parse(requireNotNull(date))
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun toDate2(date: String?): Date? {
        return try {
            dateFormat2.get()?.parse(requireNotNull(date))
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun toString1(date: Date): String? {
        return try {
            dateFormat1.get()?.format(date)
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun liveShowTime(time: String?): String? {
        return try {
            val date = dateFormat1.get()?.parse(requireNotNull(time))
            dateFormat3.get()?.format(requireNotNull(date))
        } catch (e: Exception) {
            null
        }
    }
    @JvmStatic
    fun liveShowTime1(time: String?): String? {
        return try {
            val date = dateFormat1.get()?.parse(requireNotNull(time))
            dateFormat4.get()?.format(requireNotNull(date))
        } catch (e: Exception) {
            null
        }
    }

    @JvmStatic
    fun isToday(year: Int, month: Int, day: Int): Boolean {
        val calendar = GregorianCalendar()
        calendar.timeInMillis = System.currentTimeMillis()
        return (year == calendar[GregorianCalendar.YEAR]
                && month == calendar[GregorianCalendar.MONTH]
                && day == calendar[GregorianCalendar.DAY_OF_MONTH])
    }

    /**
     *      * 判断时间是否在时间段内
     *      * @param nowTime
     *      * @param beginTime
     *      * @param endTime
     *      * @return
     *      
     */
    @JvmStatic
    fun belongCalendar(nowTime: Date?, beginTime: Date?, endTime: Date?): Boolean {
        if (nowTime == null || beginTime == null || endTime == null) {
            return false
        }
        val date = Calendar.getInstance()
        date.time = nowTime
        val begin = Calendar.getInstance()
        begin.time = beginTime
        val end = Calendar.getInstance()
        end.time = endTime
        return date.after(begin) && date.before(end)
    }

    @JvmStatic
    fun getRelativeTime(date: Date): String {
        var distance = ""
        val cur = Date()
        //判断是否是同一天
        val sdf = dateFormat2.get()
        val curDate = sdf?.format(cur.time)
        val paramDate = sdf?.format(date)
        if (curDate == paramDate) {
            val hour = ((cur.time - date.time) / 3600000).toInt()
            distance = if (hour == 0) Math.max((cur.time - date.time) / 60000, 1)
                .toString() + "分钟前" else hour.toString() + "小时前"
            return distance
        }
        val lt = date.time / 86400000
        val ct = cur.time / 86400000
        val days = (ct - lt).toInt()
        if (days == 0) {
            val hour = ((cur.time - date.time) / 3600000).toInt()
            distance = if (hour == 0) max((cur.time - date.time) / 60000, 1)
                .toString() + "分钟前" else hour.toString() + "小时前"
        } else if (days == 1) {
            distance = "昨天"
        } else if (days == 2) {
            distance = "前天"
        } else if (days in 3..10) {
            distance = days.toString() + "天前"
        } else if (days > 10) {
            distance = paramDate.toString()
        }
        return distance
    }

    /**
     * 格式化毫秒数为 xx:xx:xx这样的时间格式。
     *
     * @param ms 毫秒数
     * @return 格式化后的字符串
     */
    fun formatMs(ms: Long): String {
        val seconds = (ms / 1000).toInt()
        val finalSec = seconds % 60
        val finalMin = seconds / 60 % 60
        val finalHour = seconds / 3600
        val msBuilder = StringBuilder()
        if (finalHour > 9) {
            msBuilder.append(finalHour).append(":")
        } else if (finalHour > 0) {
            msBuilder.append("0").append(finalHour).append(":")
        }
        if (finalMin > 9) {
            msBuilder.append(finalMin).append(":")
        } else if (finalMin > 0) {
            msBuilder.append("0").append(finalMin).append(":")
        } else {
            msBuilder.append("00").append(":")
        }
        if (finalSec > 9) {
            msBuilder.append(finalSec)
        } else if (finalSec > 0) {
            msBuilder.append("0").append(finalSec)
        } else {
            msBuilder.append("00")
        }
        return msBuilder.toString()
    }

    @JvmStatic
    fun formatTime(month: Int): String {
        return if (month >= 10) {
            month.toString()
        } else {
            String.format("0%s", month)
        }
    }

    /**
     * 判断日期是否在7天之内，是true/否false
     *
     * @param timeStr
     * @return
     */
    @JvmStatic
    fun isLatestWeek(timeStr: String?): Boolean {
        timeStr ?: return false
        return try {
            val judgeTime = dateFormat1.get()?.parse(timeStr)
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_MONTH, -7) //设置为7天前
            val before7days = calendar.time //得到7天前的时间
            before7days < judgeTime
        } catch (e: ParseException) {
            false
        }
    }
}