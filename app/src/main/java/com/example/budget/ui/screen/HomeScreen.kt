package com.example.budget.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.budget.data.AccountType
import com.example.budget.data.CategoryTotal
import com.example.budget.data.TransactionWithCategory
import com.example.budget.ui.HomeListType
import com.example.budget.ui.HomePeriod
import com.example.budget.ui.MonthSummary
import com.example.budget.util.DateRange
import com.example.budget.util.Money

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    period: HomePeriod,
    periodLabel: String,
    summary: MonthSummary,
    transactions: List<TransactionWithCategory>,
    categoryTotals: List<CategoryTotal>,
    isExpenseTab: Boolean,
    homeListType: HomeListType,
    listState: LazyListState,
    onPeriodChange: (HomePeriod) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTabChange: (Boolean) -> Unit,
    onHomeListTypeChange: (HomeListType) -> Unit,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    contentPadding: PaddingValues,
) {
    val totalCents = categoryTotals.sumOf { it.totalCents }
    val listTitle = when (period) {
        HomePeriod.TODAY -> "今日账目（${transactions.size} 笔）"
        HomePeriod.LAST_7_DAYS -> "近 7 天账目（${transactions.size} 笔）"
        HomePeriod.MONTH -> "本月账目（${transactions.size} 笔）"
    }
    val emptyMessage = when (period) {
        HomePeriod.TODAY -> "今天还没有记账，点右下角的 + 记一笔"
        HomePeriod.LAST_7_DAYS -> "最近一周还没有记账，点右下角的 + 记一笔"
        HomePeriod.MONTH -> "还没有记账，点右下角的 + 记第一笔"
    }

    Column(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
        ) {
            item {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                ) {
                    HomePeriod.entries.forEachIndexed { index, item ->
                        SegmentedButton(
                            selected = period == item,
                            onClick = { onPeriodChange(item) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = HomePeriod.entries.size,
                            ),
                        ) { Text(item.label) }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            item {
                if (period == HomePeriod.MONTH) {
                    MonthHeader(periodLabel, onPreviousMonth, onNextMonth)
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = periodLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            item {
                SummaryCard(summary)
                Spacer(modifier = Modifier.height(12.dp))
            }
            item {
                TabRow(selectedTabIndex = if (isExpenseTab) 0 else 1) {
                    Tab(
                        selected = isExpenseTab,
                        onClick = { onTabChange(true) },
                        text = { Text("支出占比") },
                    )
                    Tab(
                        selected = !isExpenseTab,
                        onClick = { onTabChange(false) },
                        text = { Text("收入占比") },
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (categoryTotals.isNotEmpty()) {
                item {
                    CategoryBreakdownCard(categoryTotals, totalCents)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            item {
                TabRow(selectedTabIndex = HomeListType.entries.indexOf(homeListType)) {
                    HomeListType.entries.forEach { type ->
                        Tab(
                            selected = homeListType == type,
                            onClick = { onHomeListTypeChange(type) },
                            text = { Text(type.label) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            item {
                Text(
                    text = listTitle,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            if (transactions.isEmpty()) {
                item {
                    Text(
                        text = when (homeListType) {
                            HomeListType.ALL -> emptyMessage
                            HomeListType.EXPENSE -> "这个时间段没有支出记录"
                            HomeListType.INCOME -> "这个时间段没有收入记录"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                    )
                }
            } else {
                items(transactions, key = { it.transaction.id }) { item ->
                    TransactionRow(
                        item = item,
                        onClick = { onTransactionClick(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(monthLabel: String, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上个月")
        }
        Text(text = monthLabel, style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下个月")
        }
    }
}

@Composable
private fun SummaryCard(summary: MonthSummary) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("结余", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "¥${Money.format(summary.balanceCents)}",
                style = MaterialTheme.typography.headlineMedium,
                color = if (summary.balanceCents < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("收入", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("¥${Money.format(summary.incomeCents)}", style = MaterialTheme.typography.titleSmall)
                }
                Column {
                    Text("支出", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("¥${Money.format(summary.expenseCents)}", style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(totals: List<CategoryTotal>, totalCents: Long) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("分类占比", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(12.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                DonutChart(
                    slices = totals.map { it.categoryName to it.totalCents },
                    totalCents = totalCents,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            totals.forEachIndexed { index, total ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .then(Modifier),
                    ) {
                        Surface(color = sliceColor(index), modifier = Modifier.fillMaxSize()) {}
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = total.categoryName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${total.count} 笔",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "¥${Money.format(total.totalCents)}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = percentText(total.totalCents, totalCents),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun percentText(part: Long, total: Long): String {
    if (total <= 0) return "0%"
    val pct = part.toDouble() / total.toDouble() * 100.0
    return "%.1f%%".format(pct)
}

@Composable
fun TransactionRow(
    item: TransactionWithCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = item.transaction
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = item.categoryIcon, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.categoryName, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = buildString {
                        append(DateRange.dayLabel(t.date))
                        append(" · ")
                        append(AccountType.fromName(t.accountType).label)
                        if (t.note.isNotBlank()) {
                            append(" · ")
                            append(t.note)
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = (if (t.isExpense) "-" else "+") + "¥" + Money.format(t.amountCents),
                style = MaterialTheme.typography.bodyLarge,
                color = if (t.isExpense) MaterialTheme.colorScheme.error else Color(0xFF2E6B4F),
                maxLines = 1,
                softWrap = false,
            )
        }
        HorizontalDivider()
    }
}
