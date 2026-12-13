package com.example.budget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.budget.data.BudgetDatabase
import com.example.budget.data.BudgetRepository
import com.example.budget.data.TransactionWithCategory
import com.example.budget.ui.BudgetViewModel
import com.example.budget.ui.HomeListType
import com.example.budget.ui.HomePeriod
import com.example.budget.ui.screen.BackupScreen
import com.example.budget.ui.screen.CategoryScreen
import com.example.budget.ui.screen.EditTransactionScreen
import com.example.budget.ui.screen.HomeScreen
import com.example.budget.ui.screen.SearchScreen
import com.example.budget.ui.theme.BudgetTheme
import com.example.budget.util.DateRange

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = BudgetDatabase.get(this)
        val repository = BudgetRepository(database.categoryDao(), database.transactionDao())
        setContent {
            BudgetTheme {
                BudgetApp(repository)
            }
        }
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("账本", Icons.Filled.Home),
    Search("搜索", Icons.Filled.Search),
    Category("分类", Icons.AutoMirrored.Filled.List),
    Backup("备份", Icons.Filled.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BudgetApp(repository: BudgetRepository) {
    val viewModel: BudgetViewModel = viewModel(factory = BudgetViewModel.factory(repository))
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(Tab.Home) }
    var editing by remember { mutableStateOf<TransactionWithCategory?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var transactionCount by remember { mutableStateOf(0) }

    val homePeriod by viewModel.homePeriod.collectAsState()
    val month by viewModel.month.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val monthTransactions by viewModel.monthTransactions.collectAsState()
    val categoryTotals by viewModel.categoryTotals.collectAsState()
    val isExpenseTab by viewModel.isExpenseTab.collectAsState()
    val homeListType by viewModel.homeListType.collectAsState()
    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val incomeCategories by viewModel.incomeCategories.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val searchKeyword by viewModel.searchKeyword.collectAsState()
    val searchAccount by viewModel.searchAccount.collectAsState()
    val searchIsExpense by viewModel.searchIsExpense.collectAsState()
    val searchDateFilter by viewModel.searchDateFilter.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val backupState by viewModel.backupState.collectAsState()
    val homeListState = rememberLazyListState()
    val showFab = rememberFabVisible(homeListState)

    if (showEditor) {
        EditTransactionScreen(
            existing = editing?.transaction,
            expenseCategories = expenseCategories,
            incomeCategories = incomeCategories,
            onSave = { cents, isExpense, categoryId, account, date, note ->
                viewModel.saveTransaction(
                    editing?.transaction,
                    cents,
                    isExpense,
                    categoryId,
                    account,
                    date,
                    note,
                )
                showEditor = false
                editing = null
            },
            onDelete = editing?.let { target ->
                {
                    viewModel.deleteTransaction(target.transaction)
                    showEditor = false
                    editing = null
                }
            },
            onBack = { showEditor = false; editing = null },
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = ScaffoldDefaults.contentWindowInsets.union(WindowInsets.displayCutout),
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = currentTab == Tab.Home && showFab,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut(),
            ) {
                FloatingActionButton(onClick = { editing = null; showEditor = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "记一笔")
                }
            }
        },
    ) { padding ->
        when (currentTab) {
            Tab.Home -> {
                val periodLabel = when (homePeriod) {
                    HomePeriod.TODAY -> DateRange.todayDisplayLabel()
                    HomePeriod.LAST_7_DAYS -> DateRange.lastSevenDaysDisplayLabel()
                    HomePeriod.MONTH -> DateRange.monthLabel(month)
                }
                HomeScreen(
                    period = homePeriod,
                    periodLabel = periodLabel,
                    summary = summary,
                    transactions = monthTransactions,
                    categoryTotals = categoryTotals,
                    isExpenseTab = isExpenseTab,
                    homeListType = homeListType,
                    listState = homeListState,
                    onPeriodChange = viewModel::setHomePeriod,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onTabChange = viewModel::setExpenseTab,
                    onHomeListTypeChange = viewModel::setHomeListType,
                    onTransactionClick = { editing = it; showEditor = true },
                    contentPadding = padding,
                )
            }

            Tab.Search -> SearchScreen(
                keyword = searchKeyword,
                accountFilter = searchAccount,
                typeFilter = searchIsExpense,
                dateFilter = searchDateFilter,
                results = searchResults,
                onKeywordChange = viewModel::setSearchKeyword,
                onAccountChange = viewModel::setSearchAccount,
                onTypeChange = viewModel::setSearchIsExpense,
                onDateFilterChange = viewModel::setSearchDateFilter,
                onReset = viewModel::resetSearchFilters,
                onTransactionClick = { editing = it; showEditor = true },
                contentPadding = padding,
            )

            Tab.Category -> CategoryScreen(
                categories = allCategories,
                onAdd = viewModel::addCategory,
                onRename = viewModel::renameCategory,
                onDelete = viewModel::deleteCategory,
                contentPadding = padding,
            )

            Tab.Backup -> {
                androidx.compose.runtime.LaunchedEffect(backupState) {
                    transactionCount = repository.transactionCount()
                }
                BackupScreen(
                    state = backupState,
                    transactionCount = transactionCount,
                    onExportJson = { uri -> viewModel.exportBackup(context, uri) },
                    onExportCsv = { uri -> viewModel.exportCsv(context, uri) },
                    onImport = { uri -> viewModel.importBackup(context, uri) },
                    onClearMessage = viewModel::clearBackupMessage,
                    contentPadding = padding,
                )
            }
        }
    }
}

@Composable
private fun rememberFabVisible(listState: LazyListState): Boolean {
    var visible by remember(listState) { mutableStateOf(true) }
    LaunchedEffect(listState) {
        var previousIndex = listState.firstVisibleItemIndex
        var previousOffset = listState.firstVisibleItemScrollOffset
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                listState.canScrollBackward,
            )
        }.collect { (index, offset, canScrollBackward) ->
            visible = when {
                !canScrollBackward -> true
                index > previousIndex -> false
                index < previousIndex -> true
                offset > previousOffset -> false
                offset < previousOffset -> true
                else -> visible
            }
            previousIndex = index
            previousOffset = offset
        }
    }
    return visible
}
