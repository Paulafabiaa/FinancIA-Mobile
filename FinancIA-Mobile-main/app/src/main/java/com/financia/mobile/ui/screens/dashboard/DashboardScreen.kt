package com.financia.mobile.ui.screens.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.financia.mobile.ui.theme.ThemeViewModel

@Composable
fun DashboardScreen(
    userId: String,
    themeViewModel: ThemeViewModel? = null,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    viewModel.initializeWithUser(userId)
    val state by viewModel.state.collectAsStateWithLifecycle()

    DashboardAnimated(
        summary = DashboardSummary(
            totalBalance = state.totalBalance.toDouble(),
            income = state.summaryIncome.toDouble(),
            expense = state.summaryExpense.toDouble(),
            savingsProgress = state.savingsProgress
        ),
        items = state.filteredTransactions.map { TxUi(it.id, it.categoria, it.categoria, it.monto.toDouble()) },
        onAdd = { viewModel.showAddDialog() },
        onEdit = { tx -> state.filteredTransactions.find { it.id == tx.id }?.let { viewModel.showEditDialog(it) } },
        onDelete = { tx -> viewModel.deleteTransaction(tx.id) },
        onLogout = onLogout
    )

    if (state.showAddDialog) { AddTransactionDialog(state, viewModel) }
    if (state.showEditDialog) { EditTransactionDialog(state, viewModel) }
    if (state.showFilterDialog) { FilterDialog(state, viewModel) }
}
