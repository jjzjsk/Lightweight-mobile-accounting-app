package com.example.budget.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.budget.data.AccountType
import com.example.budget.data.TransactionWithCategory
import com.example.budget.ui.SearchDateFilter

@Composable
fun SearchScreen(
    keyword: String,
    accountFilter: String,
    typeFilter: Int,
    dateFilter: SearchDateFilter,
    results: List<TransactionWithCategory>,
    onKeywordChange: (String) -> Unit,
    onAccountChange: (String) -> Unit,
    onTypeChange: (Int) -> Unit,
    onDateFilterChange: (SearchDateFilter) -> Unit,
    onReset: () -> Unit,
    onTransactionClick: (TransactionWithCategory) -> Unit,
    contentPadding: PaddingValues,
) {
    Column(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
        OutlinedTextField(
            value = keyword,
            onValueChange = onKeywordChange,
            label = { Text("搜索备注或分类") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (keyword.isNotEmpty()) {
                    IconButton(onClick = { onKeywordChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "清空")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SearchDateFilter.entries.forEach { filter ->
                FilterChip(
                    selected = dateFilter == filter,
                    onClick = { onDateFilterChange(filter) },
                    label = { Text(filter.label) },
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = typeFilter == -1,
                onClick = { onTypeChange(-1) },
                label = { Text("全部") },
            )
            FilterChip(
                selected = typeFilter == 1,
                onClick = { onTypeChange(1) },
                label = { Text("支出") },
            )
            FilterChip(
                selected = typeFilter == 0,
                onClick = { onTypeChange(0) },
                label = { Text("收入") },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = accountFilter.isEmpty(),
                onClick = { onAccountChange("") },
                label = { Text("全部账户") },
            )
            AccountType.entries.forEach { type ->
                FilterChip(
                    selected = accountFilter == type.name,
                    onClick = { onAccountChange(type.name) },
                    label = { Text(type.label) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "共 ${results.size} 笔",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            TextButton(onClick = onReset) { Text("重置筛选") }
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            if (results.isEmpty()) {
                item {
                    Text(
                        text = "没有符合条件的账目",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp, 32.dp),
                    )
                }
            } else {
                items(results, key = { it.transaction.id }) { item ->
                    TransactionRow(item = item, onClick = { onTransactionClick(item) })
                }
            }
        }
    }
}
