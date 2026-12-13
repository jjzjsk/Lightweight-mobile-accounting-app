package com.example.budget.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query(
        """
        SELECT t.*, c.name AS category_name, c.icon AS category_icon
        FROM transactions t
        JOIN categories c ON c.id = t.category_id
        WHERE t.date BETWEEN :startMillis AND :endMillis
          AND (:isExpense = -1 OR t.is_expense = :isExpense)
        ORDER BY t.date DESC, t.id DESC
        """,
    )
    fun observeInRange(startMillis: Long, endMillis: Long, isExpense: Int): Flow<List<TransactionWithCategory>>

    @Query(
        """
        SELECT t.*, c.name AS category_name, c.icon AS category_icon
        FROM transactions t
        JOIN categories c ON c.id = t.category_id
        WHERE (:keyword = '' OR t.note LIKE '%' || :keyword || '%' OR c.name LIKE '%' || :keyword || '%')
          AND (:accountType = '' OR t.account_type = :accountType)
          AND (:isExpense = -1 OR t.is_expense = :isExpense)
          AND (:startMillis = -1 OR t.date >= :startMillis)
          AND (:endMillis = -1 OR t.date <= :endMillis)
        ORDER BY t.date DESC, t.id DESC
        """,
    )
    fun search(
        keyword: String,
        accountType: String,
        isExpense: Int,
        startMillis: Long,
        endMillis: Long,
    ): Flow<List<TransactionWithCategory>>

    @Query(
        """
        SELECT COALESCE(SUM(amount_cents), 0) FROM transactions
        WHERE is_expense = :isExpense AND date BETWEEN :startMillis AND :endMillis
        """,
    )
    fun observeSum(isExpense: Boolean, startMillis: Long, endMillis: Long): Flow<Long>

    @Query(
        """
        SELECT c.id AS category_id, c.name AS category_name,
               SUM(t.amount_cents) AS total_cents, COUNT(*) AS count
        FROM transactions t
        JOIN categories c ON c.id = t.category_id
        WHERE t.is_expense = :isExpense AND t.date BETWEEN :startMillis AND :endMillis
        GROUP BY c.id, c.name
        ORDER BY total_cents DESC
        """,
    )
    fun observeCategoryTotals(
        isExpense: Boolean,
        startMillis: Long,
        endMillis: Long,
    ): Flow<List<CategoryTotal>>

    @Query(
        """
        SELECT account_type, SUM(amount_cents) AS total_cents
        FROM transactions
        WHERE is_expense = :isExpense AND date BETWEEN :startMillis AND :endMillis
        GROUP BY account_type
        ORDER BY total_cents DESC
        """,
    )
    fun observeAccountTotals(
        isExpense: Boolean,
        startMillis: Long,
        endMillis: Long,
    ): Flow<List<AccountTotal>>

    @Query("SELECT * FROM transactions ORDER BY id ASC")
    suspend fun getAll(): List<Transaction>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: Transaction): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(transactions: List<Transaction>)

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
