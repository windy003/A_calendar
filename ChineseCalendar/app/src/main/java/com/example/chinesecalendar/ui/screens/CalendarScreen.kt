package com.example.chinesecalendar.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.chinesecalendar.data.HolidayData
import com.example.chinesecalendar.ui.components.CalendarGrid
import com.example.chinesecalendar.ui.theme.*
import com.example.chinesecalendar.util.LunarCalendar
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen() {
    val today = LocalDate.now()
    var currentYearMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }
    var showYearMonthPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CalendarTopBar(
                yearMonth = currentYearMonth,
                onPreviousMonth = { currentYearMonth = currentYearMonth.minusMonths(1) },
                onNextMonth = { currentYearMonth = currentYearMonth.plusMonths(1) },
                onToday = {
                    currentYearMonth = YearMonth.from(today)
                    selectedDate = today
                },
                onTitleClick = { showYearMonthPicker = true }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // 年份农历信息
            YearInfoBar(currentYearMonth)

            // 日历网格（支持左右滑动）
            Box(
                modifier = Modifier
                    .pointerInput(Unit) {
                        var totalDrag = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { totalDrag = 0f },
                            onDragEnd = {
                                if (totalDrag > 100) {
                                    // 右滑 → 上个月
                                    currentYearMonth = currentYearMonth.minusMonths(1)
                                } else if (totalDrag < -100) {
                                    // 左滑 → 下个月
                                    currentYearMonth = currentYearMonth.plusMonths(1)
                                }
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                totalDrag += dragAmount
                            }
                        )
                    }
            ) {
                CalendarGrid(
                    yearMonth = currentYearMonth,
                    selectedDate = selectedDate,
                    today = today,
                    onDateSelected = { selectedDate = it },
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 选中日期详情
            DateDetailCard(selectedDate)

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // 年月选择弹窗
    if (showYearMonthPicker) {
        YearMonthPickerDialog(
            currentYearMonth = currentYearMonth,
            onConfirm = { ym ->
                currentYearMonth = ym
                showYearMonthPicker = false
            },
            onDismiss = { showYearMonthPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarTopBar(
    yearMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToday: () -> Unit,
    onTitleClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.Default.ChevronLeft, "上个月")
                }

                // 可点击的年月标题
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onTitleClick)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${yearMonth.year}年${yearMonth.monthValue}月",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = "选择年月",
                        modifier = Modifier.size(20.dp),
                        tint = GrayText
                    )
                }

                IconButton(onClick = onNextMonth) {
                    Icon(Icons.Default.ChevronRight, "下个月")
                }
            }
        },
        actions = {
            IconButton(onClick = onToday) {
                Icon(Icons.Default.Today, "今天", tint = Red700)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        )
    )
}

// ==================== 年月选择弹窗 ====================

@Composable
private fun YearMonthPickerDialog(
    currentYearMonth: YearMonth,
    onConfirm: (YearMonth) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(currentYearMonth.year) }
    var selectedMonth by remember { mutableIntStateOf(currentYearMonth.monthValue) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // 标题
                Text(
                    text = "选择年月",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 年份选择
                Text(
                    text = "年份",
                    fontSize = 13.sp,
                    color = GrayText,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                YearSelector(
                    selectedYear = selectedYear,
                    onYearChange = { selectedYear = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 月份选择
                Text(
                    text = "月份",
                    fontSize = 13.sp,
                    color = GrayText,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                MonthSelector(
                    selectedMonth = selectedMonth,
                    onMonthChange = { selectedMonth = it }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 按钮行
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", color = GrayText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(YearMonth.of(selectedYear, selectedMonth)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Red700)
                    ) {
                        Text("确定")
                    }
                }
            }
        }
    }
}

@Composable
private fun YearSelector(
    selectedYear: Int,
    onYearChange: (Int) -> Unit
) {
    val minYear = 1900
    val maxYear = 2099
    val years = (minYear..maxYear).toList()
    val initialIndex = selectedYear - minYear

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (initialIndex - 2).coerceAtLeast(0)
    )

    // 监听滚动停止后，自动选中居中的年份
    val centerIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = layoutInfo.viewportStartOffset +
                    (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull {
                kotlin.math.abs((it.offset + it.size / 2) - viewportCenter)
            }?.index ?: initialIndex
        }
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            val newYear = years[centerIndex]
            if (newYear != selectedYear) {
                onYearChange(newYear)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        contentAlignment = Alignment.Center
    ) {
        // 选中区域高亮背景
        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(RedLight)
        )

        // 上下渐变遮罩分隔线
        Column(modifier = Modifier.fillMaxWidth(0.5f).height(150.dp)) {
            Divider(color = Color(0xFFE0E0E0), modifier = Modifier.offset(y = 55.dp))
            Spacer(modifier = Modifier.weight(1f))
            Divider(color = Color(0xFFE0E0E0), modifier = Modifier.offset(y = (-55).dp))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(150.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(vertical = 55.dp) // 上下留白让第一个和最后一个能居中
        ) {
            items(years.size) { index ->
                val year = years[index]
                val isCenter = index == centerIndex

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clickable {
                            onYearChange(year)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${year}年",
                        fontSize = if (isCenter) 20.sp else 15.sp,
                        fontWeight = if (isCenter) FontWeight.Bold else FontWeight.Normal,
                        color = if (isCenter) Red700 else GrayText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthSelector(
    selectedMonth: Int,
    onMonthChange: (Int) -> Unit
) {
    val months = (1..12).toList()

    // 4列3行的月份网格
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (col in 0 until 4) {
                    val month = row * 4 + col + 1
                    val isSelected = month == selectedMonth

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) Red700 else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Red700 else Color(0xFFE0E0E0),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onMonthChange(month) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${month}月",
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) Color.White else Color(0xFF212121)
                        )
                    }
                }
            }
        }
    }
}

// ==================== 其他组件 ====================

@Composable
private fun YearInfoBar(yearMonth: YearMonth) {
    val firstDay = yearMonth.atDay(1)
    val lunar = LunarCalendar.solarToLunar(firstDay)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${lunar.yearGanZhi}年（${lunar.zodiac}年）",
            fontSize = 14.sp,
            color = GrayText
        )
        Text(
            text = "农历${lunar.monthStr}",
            fontSize = 14.sp,
            color = Red700,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DateDetailCard(date: LocalDate) {
    val lunar = LunarCalendar.solarToLunar(date)
    val holiday = HolidayData.getHoliday(date)
    val solarTerm = HolidayData.getSolarTerm(date)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GrayLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 日期大字
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Red700
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = date.format(DateTimeFormatter.ofPattern("yyyy年M月")),
                        fontSize = 14.sp,
                        color = GrayText
                    )
                    Text(
                        text = getWeekDayStr(date),
                        fontSize = 14.sp,
                        color = GrayText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFE0E0E0))
            Spacer(modifier = Modifier.height(12.dp))

            // 农历信息
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "农历",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                    Text(
                        text = "${lunar.monthStr}${lunar.dayStr}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF212121)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "干支",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                    Text(
                        text = "${lunar.yearGanZhi}年",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF212121)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "生肖",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                    Text(
                        text = "${lunar.zodiac}年",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF212121)
                    )
                }
            }

            // 节日/节气标签
            if (holiday != null || solarTerm != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    holiday?.let {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (it.isStatutory) RedLight else Color(0xFFFFF3E0)
                        ) {
                            Text(
                                text = if (it.isStatutory) "🎉 ${it.name}" else it.name,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 14.sp,
                                color = if (it.isStatutory) Red700 else OrangeAccent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    solarTerm?.let {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = it,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 14.sp,
                                color = GreenDark,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun getWeekDayStr(date: LocalDate): String {
    return when (date.dayOfWeek.value) {
        1 -> "星期一"
        2 -> "星期二"
        3 -> "星期三"
        4 -> "星期四"
        5 -> "星期五"
        6 -> "星期六"
        7 -> "星期日"
        else -> ""
    }
}
