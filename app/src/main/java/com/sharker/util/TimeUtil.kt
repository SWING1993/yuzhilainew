package com.sharker.util

import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeUtil {
    /**
     * 格式：年－月－日 小时：分钟：秒
     */
    const val FORMAT_ONE = "yyyy-MM-dd HH:mm:ss"

    private val dateFormat: ThreadLocal<DateFormat> = object : ThreadLocal<DateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat(FORMAT_ONE, Locale.getDefault())
        }
    }
    fun getFormatDate(date: Date?, iFlag: Int): String? {
        val simpleDateFormat: SimpleDateFormat
        simpleDateFormat = if (iFlag == 0) {
            SimpleDateFormat("yyyyMMddHHmmss")
        } else if (iFlag == 1) {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        } else if (iFlag == 2) {
            SimpleDateFormat("yyyyMMdd")
        } else if (iFlag == 3) {
            SimpleDateFormat("yyyy-MM-dd")
        } else if (iFlag == 4) {
            SimpleDateFormat("yyyy-MM")
        } else if (iFlag == 5) {
            SimpleDateFormat("yyyy-MM HH")
        } else {
            SimpleDateFormat("yyyy-MM HH:mm")
        }
        return simpleDateFormat.format(date)
    }

    //格式转化+
    // 把yyyymmdd转成yyyy-MM-dd格式
    fun formatDate(str: String?, iFlag: Int): String? {
        var simpleDateFormat: SimpleDateFormat? = when (iFlag) {
            0 -> {
                SimpleDateFormat("yyyyMMddHHmmss")
            }
            1 -> {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            }
            2 -> {
                SimpleDateFormat("yyyyMMdd")
            }
            3 -> {
                SimpleDateFormat("yyyy-MM-dd")
            }
            4 -> {
                SimpleDateFormat("yyyy-MM")
            }
            5 -> {
                SimpleDateFormat("yyyy-MM HH")
            }
            6 -> {
                SimpleDateFormat("yyyy-MM-dd")
            }
            else -> {
                SimpleDateFormat("yyyy-MM HH:mm")
            }
        }
        return simpleDateFormat?.format(simpleDateFormat.parse(str))
    }
    /***************************************************************************
     * //nd=1表示返回的值中包含年度 //yf=1表示返回的值中包含月份 //rq=1表示返回的值中包含日期 //format表示返回的格式 1
     * 以年月日中文返回 2 以横线-返回 // 3 以斜线/返回 4 以缩写不带其它符号形式返回 // 5 以点号.返回
     **************************************************************************/


    fun getStringDateMonth(
        sdate: String?,
        nd: String,
        yf: String,
        rq: String,
        format: String
    ): String? {
        var sdate = sdate
        val currentTime = Date()
        val formatter = SimpleDateFormat("yyyy-MM-dd")
        val dateString = formatter.format(currentTime)
        var s_nd = dateString.substring(0, 4) // 年份
        var s_yf = dateString.substring(5, 7) // 月份
        var s_rq = dateString.substring(8, 10) // 日期
        var sreturn = ""

        if (sdate == null || sdate == "" ) { // 处理空值情况
            if (nd == "1") {
                sreturn = s_nd
                // 处理间隔符
                if (format == "1") sreturn = sreturn + "年" else if (format == "2") sreturn =
                    "$sreturn-" else if (format == "3") sreturn =
                    "$sreturn/" else if (format == "5") sreturn =
                    "$sreturn."
            }
            // 处理月份
            if (yf == "1") {
                sreturn = sreturn + s_yf
                if (format == "1") sreturn = sreturn + "月" else if (format == "2") sreturn =
                    "$sreturn-" else if (format == "3") sreturn =
                    "$sreturn/" else if (format == "5") sreturn =
                    "$sreturn."
            }
            // 处理日期
            if (rq == "1") {
                sreturn = sreturn + s_rq
                if (format == "1") sreturn = sreturn + "日"
            }
        } else {
            // 不是空值，也是一个合法的日期值，则先将其转换为标准的时间格式

            s_nd = sdate.substring(0, 4) // 年份
            s_yf = sdate.substring(5, 7) // 月份
            s_rq = sdate.substring(8, 10) // 日期
            if (nd == "1") {
                sreturn = s_nd
                // 处理间隔符
                if (format == "1") sreturn = sreturn + "年" else if (format == "2") sreturn =
                    "$sreturn-" else if (format == "3") sreturn =
                    "$sreturn/" else if (format == "5") sreturn =
                    "$sreturn."
            }
            // 处理月份
            if (yf == "1") {
                sreturn = sreturn + s_yf
                if (format == "1") sreturn = sreturn + "月" else if (format == "2") sreturn =
                    "$sreturn-" else if (format == "3") sreturn =
                    "$sreturn/" else if (format == "5") sreturn =
                    "$sreturn."
            }
            // 处理日期
            if (rq == "1") {
                sreturn = sreturn + s_rq
                if (format == "1") sreturn = sreturn + "日"
            }
        }
        return sreturn
    }

    fun getLongDate(dateString: String?): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

        //This creates a date object from your string
        var date: Date? = null
        try {
            date = sdf.parse(dateString)
        } catch (e: ParseException) {
            // TODO Auto-generated catch block
            e.printStackTrace()
        }

        //getTime() always returns milliseconds since 01/01/1970
        return date?.time?:0
    }

    fun getCountTimeByLong(finishTime: Long): String? {
        var totalTime = (finishTime / 1000).toInt() //秒
        var hour = 0
        var minute = 0
        var second = 0
        if (3600 <= totalTime) {
            hour = totalTime / 3600
            totalTime = totalTime - 3600 * hour
        }
        if (60 <= totalTime) {
            minute = totalTime / 60
            totalTime = totalTime - 60 * minute
        }
        if (0 <= totalTime) {
            second = totalTime
        }
        val sb = StringBuilder()
        if (hour < 10) {
            sb.append("0").append(hour).append("时")
        } else {
            sb.append(hour).append("时")
        }
        if (minute < 10) {
            sb.append("0").append(minute).append("分")
        } else {
            sb.append(minute).append("分")
        }
        if (second < 10) {
            sb.append("0").append(second).append("秒")
        } else {
            sb.append(second).append("秒")
        }
        return sb.toString()
    }

}