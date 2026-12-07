package com.ayko.trackitt.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ayko.trackitt.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets ORDER BY CASE WHEN category = 'OTHER' THEN 1 ELSE 0 END, amount DESC")
    fun getAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets ORDER BY CASE WHEN category = 'OTHER' THEN 1 ELSE 0 END, amount DESC")
    suspend fun getAllNow(): List<BudgetEntity>

    @Query("SELECT * FROM budgets WHERE category = :category LIMIT 1")
    suspend fun getByCategory(category: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM budgets WHERE category = :category")
    suspend fun deleteByCategory(category: String)

    @Query("DELETE FROM budgets WHERE category NOT IN (:categories)")
    suspend fun deleteAllExcept(categories: List<String>)

    @Query("DELETE FROM budgets")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(budgets: List<BudgetEntity>)

    /**
     * Applies a pasted monthly plan in one transaction: sets each planned category's amount and,
     * when [removeOthers] is true, deletes budgets for categories the plan leaves out.
     */
    @Transaction
    suspend fun importPlan(plan: List<Pair<String, Double>>, removeOthers: Boolean) {
        if (removeOthers) deleteAllExcept(plan.map { it.first })
        plan.forEach { (category, amount) ->
            deleteByCategory(category)
            upsert(BudgetEntity(category = category, amount = amount))
        }
    }

    /** Puts back an earlier set of budgets exactly, for Undo. */
    @Transaction
    suspend fun replaceAll(budgets: List<BudgetEntity>) {
        deleteAll()
        upsertAll(budgets)
    }
}
