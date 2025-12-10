package com.financia.mobile.ui.screens.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.financia.mobile.ui.theme.ThemeViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userId: String,
    qrResult: String? = null,
    onScanClick: () -> Unit,
    onStatsClick: () -> Unit,
    onProfileClick: () -> Unit, // ✅ NUEVO PARAMETRO REQUERIDO
    themeViewModel: ThemeViewModel? = null,
    // ❌ onLogout: () -> Unit  <-- ELIMINADO PORQUE YA NO SE USA AQUÍ
    viewModel: DashboardViewModel = hiltViewModel()
) {
    viewModel.initializeWithUser(userId)

    LaunchedEffect(qrResult) {
        if (qrResult != null) { viewModel.onQRScanned(qrResult) }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState()

    Box(modifier = Modifier.fillMaxSize()) {
        DashboardAnimated(
            summary = DashboardSummary(
                totalBalance = state.totalBalance.toDouble(),
                income = state.summaryIncome.toDouble(),
                expense = state.summaryExpense.toDouble(),
                savingsProgress = state.savingsProgress,
                goal = state.monthlyGoal.toDouble(),
                dailySavingsNeeded = state.dailySavingsNeeded.toDouble()
            ),
            items = state.filteredTransactions.map {
                TxUi(
                    id = it.id,
                    title = it.descripcion.ifBlank { it.categoria },
                    category = it.categoria,
                    amount = it.monto.toDouble(),
                    date = try { LocalDate.parse(it.fecha) } catch(e: Exception) { LocalDate.now() }
                )
            },
            onAdd = { viewModel.showAddDialog() },
            onScan = onScanClick,
            onStatsClick = onStatsClick,
            onGoalClick = { viewModel.openGoalSheet() },
            onProfileClick = onProfileClick, // ✅ CONECTADO
            onEdit = { tx -> state.filteredTransactions.find { it.id == tx.id }?.let { viewModel.showEditDialog(it) } },
            onDelete = { tx -> viewModel.deleteTransaction(tx.id) }
            // ❌ onLogout = onLogout <-- ELIMINADO
        )

        if (state.showConfetti) {
            val composition by rememberLottieComposition(LottieCompositionSpec.Asset("empty_box.json"))
            LottieAnimation(composition = composition, modifier = Modifier.fillMaxSize(), iterations = 1)
        }
    }

    if (state.showAddDialog) AddTransactionDialog(state, viewModel)
    if (state.showEditDialog) EditTransactionDialog(state, viewModel)
    if (state.showFilterDialog) FilterDialog(state, viewModel)

    if (state.showGoalSheet) {
        ModalBottomSheet(onDismissRequest = { viewModel.closeGoalSheet() }, sheetState = sheetState) {
            GoalBottomSheetContent(state, viewModel)
        }
    }
}
