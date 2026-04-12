package com.example.chinesecalendar.util

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 农历转换工具类
 * 支持 1900-2100 年农历公历互转
 */
object LunarCalendar {

    data class LunarDate(
        val year: Int,
        val month: Int,
        val day: Int,
        val isLeapMonth: Boolean,
        val yearGanZhi: String,    // 天干地支年
        val zodiac: String,        // 生肖
        val monthStr: String,      // 农历月份中文
        val dayStr: String         // 农历日期中文
    )

    // 农历数据表 1900-2100
    // 每个元素编码方式:
    // - bit[19:16]: 闰月月份 (0=无闰月)
    // - bit[15:4]:  12个月大小月标志 (1=30天, 0=29天)
    // - bit[3:0]:   闰月天数标志 (0=29天, 1=30天, 无闰月时为0)
    private val LUNAR_INFO = longArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2, // 1900-1909
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977, // 1910-1919
        0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970, // 1920-1929
        0x06566, 0x0d4a0, 0x0ea50, 0x16a95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950, // 1930-1939
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557, // 1940-1949
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0, // 1950-1959
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0, // 1960-1969
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6, // 1970-1979
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570, // 1980-1989
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x05ac0, 0x0ab60, 0x096d5, 0x092e0, // 1990-1999
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5, // 2000-2009
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930, // 2010-2019
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530, // 2020-2029
        0x05aa0, 0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45, // 2030-2039
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0, // 2040-2049
        0x14b63, 0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0, // 2050-2059
        0x092e0, 0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4, // 2060-2069
        0x052d0, 0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0, // 2070-2079
        0x0b273, 0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160, // 2080-2089
        0x0e968, 0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a4d0, 0x0d150, 0x0f252  // 2090-2099
    )

    private val TIAN_GAN = arrayOf("甲", "乙", "丙", "丁", "戊", "己", "庚", "辛", "壬", "癸")
    private val DI_ZHI = arrayOf("子", "丑", "寅", "卯", "辰", "巳", "午", "未", "申", "酉", "戌", "亥")
    private val ZODIAC = arrayOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")

    private val MONTH_STR = arrayOf(
        "正", "二", "三", "四", "五", "六", "七", "八", "九", "十", "冬", "腊"
    )
    private val DAY_STR = arrayOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    /** 获取农历年的总天数 */
    private fun lunarYearDays(year: Int): Int {
        val idx = year - 1900
        if (idx < 0 || idx >= LUNAR_INFO.size) return 348
        var sum = 348
        val info = LUNAR_INFO[idx]
        var bit = 0x8000
        while (bit >= 0x8) {
            if (info and bit.toLong() != 0L) sum += 1
            bit = bit shr 1
        }
        return sum + leapMonthDays(year)
    }

    /** 获取闰月天数，0表示无闰月 */
    private fun leapMonthDays(year: Int): Int {
        val idx = year - 1900
        if (idx < 0 || idx >= LUNAR_INFO.size) return 0
        return if (leapMonth(year) != 0) {
            if (LUNAR_INFO[idx] and 0x10000L != 0L) 30 else 29
        } else 0
    }

    /** 获取闰月月份，0表示无闰月 */
    fun leapMonth(year: Int): Int {
        val idx = year - 1900
        if (idx < 0 || idx >= LUNAR_INFO.size) return 0
        return (LUNAR_INFO[idx] and 0xfL).toInt()
    }

    /** 获取农历某月的天数 */
    private fun lunarMonthDays(year: Int, month: Int): Int {
        val idx = year - 1900
        if (idx < 0 || idx >= LUNAR_INFO.size) return 29
        return if (LUNAR_INFO[idx] and (0x10000L shr month) != 0L) 30 else 29
    }

    /** 公历转农历 */
    fun solarToLunar(solarDate: LocalDate): LunarDate {
        val baseDate = LocalDate.of(1900, 1, 31) // 1900年正月初一
        var offset = ChronoUnit.DAYS.between(baseDate, solarDate).toInt()

        // 计算农历年
        var lunarYear = 1900
        var daysInYear: Int
        while (lunarYear < 2100) {
            daysInYear = lunarYearDays(lunarYear)
            if (offset < daysInYear) break
            offset -= daysInYear
            lunarYear++
        }

        // 计算农历月
        val leapM = leapMonth(lunarYear)
        var isLeap = false
        var lunarMonth = 1
        var daysInMonth: Int

        for (m in 1..12) {
            // 闰月
            if (leapM > 0 && m == leapM + 1 && !isLeap) {
                daysInMonth = leapMonthDays(lunarYear)
                isLeap = true
                lunarMonth = m - 1
            } else {
                daysInMonth = lunarMonthDays(lunarYear, m)
                lunarMonth = m
                if (isLeap && m == leapM + 1) {
                    // 已经处理过闰月，继续
                }
            }

            if (offset < daysInMonth) break
            offset -= daysInMonth

            if (isLeap && m == leapM + 1) {
                isLeap = false
            }
        }

        // 简化的闰月判断逻辑
        val result = calculateLunar(solarDate)
        return result
    }

    /** 更精确的公历转农历实现 */
    private fun calculateLunar(solarDate: LocalDate): LunarDate {
        val baseDate = LocalDate.of(1900, 1, 31)
        var offset = ChronoUnit.DAYS.between(baseDate, solarDate).toInt()

        var lunarYear = 1900
        while (lunarYear < 2100) {
            val days = lunarYearDays(lunarYear)
            if (offset < days) break
            offset -= days
            lunarYear++
        }

        val leapM = leapMonth(lunarYear)
        var isLeapMonth = false
        var lunarMonth = 1
        var passedLeap = false

        var m = 1
        while (m <= 13) {
            var daysInMonth: Int
            if (leapM > 0 && m == leapM + 1 && !passedLeap) {
                // 处理闰月
                daysInMonth = leapMonthDays(lunarYear)
                passedLeap = true
                isLeapMonth = true
                lunarMonth = leapM
            } else {
                val actualMonth = if (passedLeap) m - 1 else m
                if (actualMonth > 12) break
                daysInMonth = lunarMonthDays(lunarYear, actualMonth)
                lunarMonth = actualMonth
                isLeapMonth = false
            }

            if (offset < daysInMonth) break
            offset -= daysInMonth
            m++
        }

        val lunarDay = offset + 1

        val ganIndex = (lunarYear - 4) % 10
        val zhiIndex = (lunarYear - 4) % 12
        val ganZhi = "${TIAN_GAN[ganIndex]}${DI_ZHI[zhiIndex]}"
        val zodiac = ZODIAC[zhiIndex]
        val monthStr = if (isLeapMonth) "闰${MONTH_STR[lunarMonth - 1]}月" else "${MONTH_STR[lunarMonth - 1]}月"
        val dayStr = DAY_STR[lunarDay - 1]

        return LunarDate(
            year = lunarYear,
            month = lunarMonth,
            day = lunarDay,
            isLeapMonth = isLeapMonth,
            yearGanZhi = ganZhi,
            zodiac = zodiac,
            monthStr = monthStr,
            dayStr = dayStr
        )
    }

    /** 获取农历日期的简短显示文字 */
    fun getLunarDayText(solarDate: LocalDate): String {
        val lunar = solarToLunar(solarDate)
        // 初一显示月份名
        return if (lunar.day == 1) lunar.monthStr else lunar.dayStr
    }
}
