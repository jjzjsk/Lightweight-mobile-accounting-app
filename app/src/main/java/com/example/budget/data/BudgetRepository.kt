package com.example.budget.data

import android.content.Context
import android.net.Uri
import com.example.budget.util.Money
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.time.YearMonth

sealed interface BackupResult {
    data class Success(val categoryCount: Int, val transactionCount: Int) : BackupResult
    data class Failure(val message: String) : BackupResult
}

class BudgetRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun seedDefaultCategoriesIfNeeded() {
        if (categoryDao.getAll().isEmpty()) {
            categoryDao.insertAll(DefaultCategories.all)
        }
    }

    fun observeCategories(isExpense: Boolean): Flow<List<Category>> =
        categoryDao.observeByType(isExpense)

    fun observeAllCategories(): Flow<List<Category>> = categoryDao.observeAll()

    fun observeTransactions(startMillis: Long, endMillis: Long, isExpense: Int): Flow<List<TransactionWithCategory>> =
        transactionDao.observeInRange(startMillis, endMillis, isExpense)

    fun searchTransactions(
        keyword: String,
        accountType: String,
        isExpense: Int,
        startMillis: Long = -1L,
        endMillis: Long = -1L,
    ): Flow<List<TransactionWithCategory>> =
        transactionDao.search(keyword.trim(), accountType, isExpense, startMillis, endMillis)

    fun observeSum(isExpense: Boolean, startMillis: Long, endMillis: Long): Flow<Long> =
        transactionDao.observeSum(isExpense, startMillis, endMillis)

    fun observeSum(isExpense: Boolean, month: YearMonth): Flow<Long> =
        observeSum(
            isExpense,
            com.example.budget.util.DateRange.monthStartMillis(month),
            com.example.budget.util.DateRange.monthEndMillis(month),
        )

    fun observeCategoryTotals(isExpense: Boolean, startMillis: Long, endMillis: Long): Flow<List<CategoryTotal>> =
        transactionDao.observeCategoryTotals(isExpense, startMillis, endMillis)

    fun observeCategoryTotals(isExpense: Boolean, month: YearMonth): Flow<List<CategoryTotal>> =
        observeCategoryTotals(
            isExpense,
            com.example.budget.util.DateRange.monthStartMillis(month),
            com.example.budget.util.DateRange.monthEndMillis(month),
        )

    fun observeAccountTotals(isExpense: Boolean, startMillis: Long, endMillis: Long): Flow<List<AccountTotal>> =
        transactionDao.observeAccountTotals(isExpense, startMillis, endMillis)

    fun observeAccountTotals(isExpense: Boolean, month: YearMonth): Flow<List<AccountTotal>> =
        observeAccountTotals(
            isExpense,
            com.example.budget.util.DateRange.monthStartMillis(month),
            com.example.budget.util.DateRange.monthEndMillis(month),
        )

    suspend fun addTransaction(
        amountCents: Long,
        isExpense: Boolean,
        categoryId: Long,
        accountType: AccountType,
        date: Long,
        note: String,
    ): Long = transactionDao.insert(
        Transaction(
            amountCents = amountCents,
            isExpense = isExpense,
            categoryId = categoryId,
            accountType = accountType.name,
            date = date,
            note = note.trim(),
        ),
    )

    suspend fun updateTransaction(
        id: Long,
        amountCents: Long,
        isExpense: Boolean,
        categoryId: Long,
        accountType: AccountType,
        date: Long,
        note: String,
    ) {
        val existing = transactionDao.getAll().firstOrNull { it.id == id } ?: return
        transactionDao.update(
            existing.copy(
                amountCents = amountCents,
                isExpense = isExpense,
                categoryId = categoryId,
                accountType = accountType.name,
                date = date,
                note = note.trim(),
            ),
        )
    }

    suspend fun deleteTransaction(transaction: Transaction) = transactionDao.delete(transaction)

    suspend fun addCategory(name: String, isExpense: Boolean, icon: String): Long {
        val existing = categoryDao.observeByType(isExpense).first()
        val nextOrder = (existing.maxOfOrNull { it.sortOrder } ?: 0) + 1
        return categoryDao.insert(
            Category(
                name = name.trim(),
                isExpense = isExpense,
                icon = icon,
                sortOrder = nextOrder,
            ),
        )
    }

    suspend fun renameCategory(category: Category, newName: String, newIcon: String) {
        categoryDao.update(category.copy(name = newName.trim(), icon = newIcon))
    }

    suspend fun deleteCategory(category: Category): Boolean {
        if (categoryDao.countTransactions(category.id) > 0) return false
        categoryDao.delete(category)
        return true
    }

    suspend fun transactionCount(): Int = transactionDao.count()

    suspend fun exportJson(context: Context, uri: Uri): BackupResult = runCatching {
        val categories = categoryDao.getAll()
        val transactions = transactionDao.getAll()
        val payload = BackupFile(
            exportedAt = System.currentTimeMillis(),
            categories = categories.map {
                BackupCategory(it.id, it.name, it.isExpense, it.icon, it.sortOrder)
            },
            transactions = transactions.map {
                BackupTransaction(
                    it.id,
                    it.amountCents,
                    it.isExpense,
                    it.categoryId,
                    it.accountType,
                    it.date,
                    it.note,
                    it.createdAt,
                )
            },
        )
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(json.encodeToString(BackupFile.serializer(), payload).toByteArray())
        } ?: error("无法写入所选文件")
        BackupResult.Success(categories.size, transactions.size)
    }.getOrElse { BackupResult.Failure(it.message ?: "导出失败") }

    suspend fun exportCsv(context: Context, uri: Uri): BackupResult = runCatching {
        val categories = categoryDao.getAll().associateBy { it.id }
        val transactions = transactionDao.getAll()
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.append("日期,类型,分类,账户,金额(元),备注\n")
        transactions.forEach { t ->
            val category = categories[t.categoryId]?.name ?: "未知"
            val type = if (t.isExpense) "支出" else "收入"
            val account = AccountType.fromName(t.accountType).label
            val amount = Money.formatPlain(t.amountCents)
            val note = t.note.replace("\"", "\"\"")
            val date = com.example.budget.util.DateRange.fullDayLabel(t.date)
            sb.append("$date,$type,$category,$account,$amount,\"$note\"\n")
        }
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(sb.toString().toByteArray())
        } ?: error("无法写入所选文件")
        BackupResult.Success(categories.size, transactions.size)
    }.getOrElse { BackupResult.Failure(it.message ?: "导出失败") }

    suspend fun importJson(context: Context, uri: Uri): BackupResult = runCatching {
        val text = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader().use(BufferedReader::readText)
        } ?: error("无法读取所选文件")

        val backup = json.decodeFromString(BackupFile.serializer(), text)
        if (backup.format != BackupFile.FORMAT) error("不是本应用的备份文件")
        if (backup.version > BackupFile.VERSION) error("备份文件来自更新版本的应用")

        val categoryIds = backup.categories.map { it.id }.toSet()
        val orphan = backup.transactions.firstOrNull { it.categoryId !in categoryIds }
        if (orphan != null) error("备份文件有账目找不到对应分类")

        transactionDao.deleteAll()
        categoryDao.getAll().forEach { categoryDao.delete(it) }

        categoryDao.insertAll(
            backup.categories.map {
                Category(it.id, it.name, it.isExpense, it.icon, it.sortOrder)
            },
        )
        transactionDao.insertAll(
            backup.transactions.map {
                Transaction(
                    it.id,
                    it.amountCents,
                    it.isExpense,
                    it.categoryId,
                    it.accountType,
                    it.date,
                    it.note,
                    it.createdAt,
                )
            },
        )
        BackupResult.Success(backup.categories.size, backup.transactions.size)
    }.getOrElse { BackupResult.Failure(it.message ?: "导入失败") }
}
