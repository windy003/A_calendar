package com.example.chinesecalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chinesecalendar.data.HolidayData
import com.example.chinesecalendar.ui.theme.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarGrid(
    yearMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // 星期标题行
        WeekHeader()

        Spacer(modifier = Modifier.height(4.dp))

        // 日期网格
        val firstDayOfMonth = yearMonth.atDay(1)
        val daysInMonth = yearMonth.lengthOfMonth()
        // 周一=0, 周日=6
        val startDayOfWeek = (firstDayOfMonth.dayOfWeek.value % 7) // 周日=0, 周一=1, ...
        val adjustedStart = if (firstDayOfMonth.dayOfWeek == DayOfWeek.SUNDAY) 0
                            else firstDayOfMonth.dayOfWeek.value

        val totalCells = adjustedStart + daysInMonth
        val rows = (totalCells + 6) / 7

        for (row in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayOfMonth = cellIndex - adjustedStart + 1

                    if (dayOfMonth in 1..daysInMonth) {
                        val date = yearMonth.atDay(dayOfMonth)
                        DayCell(
                            date = date,
                            isSelected = date == selectedDate,
                            isToday = date == today,
                            isWeekend = col == 0 || col == 6,
                            modifier = Modifier.weight(1f),
                            onClick = { onDateSelected(date) }
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekHeader() {
    val weekDays = listOf("一", "二", "三", "四", "五", "六", "日")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        weekDays.forEachIndexed { index, day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = if (index >= 5) Red500 else GrayText
            )
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isSelected: Boolean,
    isToday: Boolean,
    isWeekend: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val (lunarText, isStatutoryHoliday) = HolidayData.getDisplayText(date)
    val holiday = HolidayData.getHoliday(date)
    val solarTerm = HolidayData.getSolarTerm(date)

    val bgColor = when {
        isSelected -> Red700
        isToday -> RedLight
        else -> Color.Transparent
    }

    val dayTextColor = when {
        isSelected -> Color.White
        isWeekend -> Red500
        else -> Color(0xFF212121)
    }

    val lunarTextColor = when {
        isSelected -> Color.White.copy(alpha = 0.85f)
        isStatutoryHoliday || holiday != null -> Red500
        solarTerm != null -> GreenDark
        else -> GrayText
    }

    Column(
        modifier = modifier
            .padding(1.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 公历日期
        Text(
            text = date.dayOfMonth.toString(),
            fontSize = 16.sp,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = dayTextColor,
            textAlign = TextAlign.Center
        )

        // 农历/节日/节气
        Text(
            text = lunarText,
            fontSize = 9.sp,
            color = lunarTextColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (holiday != null || solarTerm != null) FontWeight.Bold else FontWeight.Normal
        )

        // 法定节假日标记点
        if (isStatutoryHoliday && !isSelected) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Red500)
            )
        }
    }
}
