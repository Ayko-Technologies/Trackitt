package com.ayko.trackitt.service.budget

import com.ayko.trackitt.data.local.entity.BudgetEntity
import com.ayko.trackitt.domain.model.TransactionCategory

/** One category in a pasted plan, with what it was before the import (null when it's new). */
data class BudgetImportRow(
    val category: TransactionCategory,
    val amount: Double,
    val previousAmount: Double?,
)

/** What an import will do, shown before the user taps Import. */
data class BudgetImportPreview(
    val rows: List<BudgetImportRow>,
    /** Existing budgets whose category isn't in the plan. */
    val notInPlan: List<BudgetEntity>,
) {
    val planTotal: Double get() = rows.sumOf { it.amount }

    fun totalAfter(removeNotInPlan: Boolean): Double =
        planTotal + if (removeNotInPlan) 0.0 else notInPlan.sumOf { it.amount }
}

fun previewBudgetImport(
    existing: List<BudgetEntity>,
    plan: List<Pair<TransactionCategory, Double>>,
): BudgetImportPreview {
    val existingByCategory = existing.groupBy { it.category }
    val planCategories = plan.map { it.first.name }.toSet()
    return BudgetImportPreview(
        rows = plan.map { (category, amount) ->
            BudgetImportRow(
                category = category,
                amount = amount,
                previousAmount = existingByCategory[category.name]?.sumOf { it.amount },
            )
        },
        notInPlan = existing.filter { it.category !in planCategories },
    )
}
