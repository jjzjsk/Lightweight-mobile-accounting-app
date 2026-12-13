package com.example.budget.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.budget.data.AccountType
import com.example.budget.data.Category
import com.example.budget.data.Transaction
import com.example.budget.util.DateRange
import com.example.budget.util.Money

private val QuickAmounts = listOf("2.5", "8", "10")
private val QuickNotes = listOf("早饭", "中饭", "晚饭")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditTransactionScreen(
    existing: Transaction?,
    expenseCategories: List<Category>,
    incomeCategories: List<Category>,
    onSave: (amountCents: Long, isExpense: Boolean, categoryId: Long, account: AccountType, date: Long, note: String) -> Unit,
    onDelete: (() -> Unit)?,
    onBack: () -> Unit,
) {
    var isExpense by remember { mutableStateOf(existing?.isExpense ?: true) }
    var amountText by remember {
        mutableStateOf(existing?.let { Money.formatPlain(it.amountCents) } ?: "")
    }
    var account by remember {
        mutableStateOf(existing?.let { AccountType.fromName(it.accountType) } ?: AccountType.WECHAT)
    }
    var dateMillis by remember { mutableStateOf(existing?.date ?: DateRange.todayMillis()) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val categories = if (isExpense) expenseCategories else incomeCategories
    var selectedCategoryId by remember(isExpense) {
        mutableStateOf(existing?.categoryId ?: categories.firstOrNull()?.id ?: 0L)
    }
    val validCategoryId = categories.firstOrNull { it.id == selectedCategoryId }?.id
        ?: categories.firstOrNull()?.id

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            },
        ) {
            DatePicker(state = state)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing == null) "记一笔" else "编辑账目") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (onDelete != null) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Filled.Delete, contentDescription = "删除")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = isExpense,
                    onClick = { isExpense = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) { Text("支出") }
                SegmentedButton(
                    selected = !isExpense,
                    onClick = { isExpense = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) { Text("收入") }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it; errorText = null },
                label = { Text("金额") },
                prefix = { Text("¥") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = errorText != null,
                supportingText = errorText?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickAmounts.forEach { amount ->
                    FilterChip(
                        selected = amountText.trim() == amount,
                        onClick = { amountText = amount; errorText = null },
                        label = { Text("¥$amount") },
                    )
                }
            }

            Text("账户", style = MaterialTheme.typography.labelLarge)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AccountType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = account == type,
                        onClick = { account = type },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = AccountType.entries.size),
                    ) { Text(type.label) }
                }
            }

            Text("分类", style = MaterialTheme.typography.labelLarge)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = category.id == validCategoryId,
                        onClick = { selectedCategoryId = category.id },
                        label = { Text("${category.icon} ${category.name}") },
                    )
                }
            }

            OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                Text("日期：${DateRange.fullDayLabel(dateMillis)}")
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 100) note = it },
                label = { Text("备注（选填）") },
                singleLine = true,
                supportingText = { Text("${note.length}/100") },
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickNotes.forEach { preset ->
                    FilterChip(
                        selected = note == preset,
                        onClick = { note = preset },
                        label = { Text(preset) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val cents = Money.parseToCents(amountText)
                    when {
                        cents == null -> errorText = "请输入正确金额，最多两位小数"
                        cents <= 0 -> errorText = "金额必须大于 0"
                        cents > Money.MAX_AMOUNT_CENTS -> errorText = "金额太大"
                        validCategoryId == null -> errorText = "请先在分类管理里添加分类"
                        else -> onSave(cents, isExpense, validCategoryId, account, dateMillis, note)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("保存")
            }
        }
    }
}
