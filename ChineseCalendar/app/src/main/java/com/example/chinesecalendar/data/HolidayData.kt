package com.example.chinesecalendar.data

import com.example.chinesecalendar.util.LunarCalendar
import java.time.LocalDate

data class HolidayInfo(
    val name: String,
    val isStatutory: Boolean = false  // 是否法定节假日
)

object HolidayData {

    /** 公历固定节日 */
    private val solarHolidays = mapOf(
        "01-01" to HolidayInfo("元旦", true),
        "02-14" to HolidayInfo("情人节"),
        "03-08" to HolidayInfo("妇女节"),
        "03-12" to HolidayInfo("植树节"),
        "04-01" to HolidayInfo("愚人节"),
        "04-05" to HolidayInfo("清明节", true),  // 近似，实际需要按节气
        "05-01" to HolidayInfo("劳动节", true),
        "05-04" to HolidayInfo("青年节"),
        "06-01" to HolidayInfo("儿童节"),
        "07-01" to HolidayInfo("建党节"),
        "08-01" to HolidayInfo("建军节"),
        "09-10" to HolidayInfo("教师节"),
        "10-01" to HolidayInfo("国庆节", true),
        "10-02" to HolidayInfo("国庆节", true),
        "10-03" to HolidayInfo("国庆节", true),
        "11-11" to HolidayInfo("双十一"),
        "12-24" to HolidayInfo("平安夜"),
        "12-25" to HolidayInfo("圣诞节"),
    )

    /** 农历固定节日 */
    private val lunarHolidays = mapOf(
        "01-01" to HolidayInfo("春节", true),
        "01-02" to HolidayInfo("春节", true),
        "01-03" to HolidayInfo("春节", true),
        "01-15" to HolidayInfo("元宵节"),
        "02-02" to HolidayInfo("龙抬头"),
        "05-05" to HolidayInfo("端午节", true),
        "07-07" to HolidayInfo("七夕"),
        "07-15" to HolidayInfo("中元节"),
        "08-15" to HolidayInfo("中秋节", true),
        "09-09" to HolidayInfo("重阳节"),
        "12-08" to HolidayInfo("腊八节"),
        "12-23" to HolidayInfo("小年"),
        "12-30" to HolidayInfo("除夕", true),
        "12-29" to HolidayInfo("除夕", true), // 小月时腊月二十九为除夕
    )

    /** 二十四节气近似日期（简化版本） */
    private val solarTerms2024 = mapOf(
        "2024-01-06" to "小寒", "2024-01-20" to "大寒",
        "2024-02-04" to "立春", "2024-02-19" to "雨水",
        "2024-03-05" to "惊蛰", "2024-03-20" to "春分",
        "2024-04-04" to "清明", "2024-04-19" to "谷雨",
        "2024-05-05" to "立夏", "2024-05-20" to "小满",
        "2024-06-05" to "芒种", "2024-06-21" to "夏至",
        "2024-07-06" to "小暑", "2024-07-22" to "大暑",
        "2024-08-07" to "立秋", "2024-08-22" to "处暑",
        "2024-09-07" to "白露", "2024-09-22" to "秋分",
        "2024-10-08" to "寒露", "2024-10-23" to "霜降",
        "2024-11-07" to "立冬", "2024-11-22" to "小雪",
        "2024-12-06" to "大雪", "2024-12-21" to "冬至",
    )

    private val solarTerms2025 = mapOf(
        "2025-01-05" to "小寒", "2025-01-20" to "大寒",
        "2025-02-03" to "立春", "2025-02-18" to "雨水",
        "2025-03-05" to "惊蛰", "2025-03-20" to "春分",
        "2025-04-04" to "清明", "2025-04-20" to "谷雨",
        "2025-05-05" to "立夏", "2025-05-21" to "小满",
        "2025-06-05" to "芒种", "2025-06-21" to "夏至",
        "2025-07-07" to "小暑", "2025-07-22" to "大暑",
        "2025-08-07" to "立秋", "2025-08-23" to "处暑",
        "2025-09-07" to "白露", "2025-09-23" to "秋分",
        "2025-10-08" to "寒露", "2025-10-23" to "霜降",
        "2025-11-07" to "立冬", "2025-11-22" to "小雪",
        "2025-12-07" to "大雪", "2025-12-22" to "冬至",
    )

    private val solarTerms2026 = mapOf(
        "2026-01-05" to "小寒", "2026-01-20" to "大寒",
        "2026-02-04" to "立春", "2026-02-18" to "雨水",
        "2026-03-05" to "惊蛰", "2026-03-20" to "春分",
        "2026-04-05" to "清明", "2026-04-20" to "谷雨",
        "2026-05-05" to "立夏", "2026-05-21" to "小满",
        "2026-06-05" to "芒种", "2026-06-21" to "夏至",
        "2026-07-07" to "小暑", "2026-07-23" to "大暑",
        "2026-08-07" to "立秋", "2026-08-23" to "处暑",
        "2026-09-07" to "白露", "2026-09-23" to "秋分",
        "2026-10-08" to "寒露", "2026-10-23" to "霜降",
        "2026-11-07" to "立冬", "2026-11-22" to "小雪",
        "2026-12-07" to "大雪", "2026-12-22" to "冬至",
    )

    private val allSolarTerms = solarTerms2024 + solarTerms2025 + solarTerms2026

    /** 获取某天的节假日信息 */
    fun getHoliday(date: LocalDate): HolidayInfo? {
        // 先查公历节日
        val solarKey = String.format("%02d-%02d", date.monthValue, date.dayOfMonth)
        solarHolidays[solarKey]?.let { return it }

        // 再查农历节日
        val lunar = LunarCalendar.solarToLunar(date)
        if (!lunar.isLeapMonth) {
            val lunarKey = String.format("%02d-%02d", lunar.month, lunar.day)
            lunarHolidays[lunarKey]?.let { return it }
        }

        return null
    }

    /** 获取某天的节气 */
    fun getSolarTerm(date: LocalDate): String? {
        return allSolarTerms[date.toString()]
    }

    /** 获取某天需要显示的特殊文字（优先级：节日 > 节气 > 农历） */
    fun getDisplayText(date: LocalDate): Pair<String, Boolean> {
        val holiday = getHoliday(date)
        if (holiday != null) return Pair(holiday.name, holiday.isStatutory)

        val solarTerm = getSolarTerm(date)
        if (solarTerm != null) return Pair(solarTerm, false)

        return Pair(LunarCalendar.getLunarDayText(date), false)
    }
}
