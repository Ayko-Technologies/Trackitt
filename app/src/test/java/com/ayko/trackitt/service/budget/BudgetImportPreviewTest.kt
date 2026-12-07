package com.ayko.trackitt.service.budget

import com.ayko.trackitt.data.local.entity.BudgetEntity
import com.ayko.trackitt.domain.model.TransactionCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BudgetImportPreviewTest {

    private val existing = listOf(
        BudgetEntity(id = 1, category = "HOUSE", amount = 1000.0),
        BudgetEntity(id = 2, category = "SNACKS", amount = 100.0),
        BudgetEntity(id = 3, category = "HEALTH", amount = 200.0),
    )
    private val plan = listOf(
        TransactionCategory.HOUSE to 1200.0,
        TransactionCategory.TRANSPORT to 300.0,
    )

    @Test
    fun marks_new_and_updated_categories() {
        val preview = previewBudgetImport(existing, plan)

        assertEquals(1000.0, preview.rows.single { it.category == TransactionCategory.HOUSE }.previousAmount!!, 0.001)
        assertNull(preview.rows.single { it.category == TransactionCategory.TRANSPORT }.previousAmount)
    }

    @Test
    fun lists_budgets_left_out_of_the_plan() {
        val preview = previewBudgetImport(existing, plan)

        assertEquals(listOf("SNACKS", "HEALTH"), preview.notInPlan.map { it.category })
    }

    @Test
    fun total_matches_the_plan_only_when_replacing() {
        val preview = previewBudgetImport(existing, plan)

        assertEquals(1500.0, preview.totalAfter(removeNotInPlan = true), 0.001)
        assertEquals(1800.0, preview.totalAfter(removeNotInPlan = false), 0.001)
    }

    @Test
    fun nothing_left_out_when_the_plan_covers_every_budget() {
        val preview = previewBudgetImport(existing.take(1), plan)

        assertEquals(emptyList<BudgetEntity>(), preview.notInPlan)
    }
}
