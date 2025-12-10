package com.financia.mobile.ui.screens.stats

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financia.mobile.data.local.dao.TransactionDao
import com.financia.mobile.data.local.entity.TransactionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

data class CategoryStat(
    val name: String,
    val amount: Float,
    val percentage: Float,
    val color: Color
)

data class DayStat(
    val dateLabel: String, // Ej: "Lun"
    val fullDate: LocalDate,
    val amount: Float,
    val isToday: Boolean
)

data class StatisticsUiState(
    val isLoading: Boolean = true,
    val totalExpense: Float = 0f,
    val categoryStats: List<CategoryStat> = emptyList(),
    val weeklyStats: List<DayStat> = emptyList()
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val transactionDao: TransactionDao
) : ViewModel() {

    private val _state = MutableStateFlow(StatisticsUiState())
    val state: StateFlow<StatisticsUiState> = _state.asStateFlow()

    // 🎨 PALETA PROFESIONAL "OCEAN & NEON"
    // Diseñada para contrastar bien sobre fondo blanco o negro
    private val chartColors = listOf(
        Color(0xFF4338CA), // Indigo Principal
        Color(0xFF3B82F6), // Azul Brillante
        Color(0xFF06B6D4), // Cyan
        Color(0xFF10B981), // Esmeralda
        Color(0xFFF59E0B), // Ámbar
        Color(0xFFEC4899), // Rosa Neón
        Color(0xFF8B5CF6), // Violeta
        Color(0xFF6366F1)  // Indigo Claro
    )

    fun loadStatistics(userId: String) {
        viewModelScope.launch {
            transactionDao.getAllTransactions().collectLatest { transactions ->
                processTransactions(transactions, userId)
            }
        }
    }

    private fun processTransactions(transactions: List<TransactionEntity>, userId: String) {
        val expenses = transactions.filter { it.userId == userId && it.monto < 0 }
        val totalExpense = expenses.sumOf { abs(it.monto.toDouble()) }.toFloat()

        if (totalExpense == 0f) {
            _state.value = StatisticsUiState(isLoading = false)
            return
        }

        // 1. Categorías
        val groupedByCat = expenses.groupBy { it.categoria }
            .mapValues { entry -> entry.value.sumOf { abs(it.monto.toDouble()) }.toFloat() }
            .toList()
            .sortedByDescending { it.second }

        val catStats = groupedByCat.mapIndexed { index, (category, amount) ->
            CategoryStat(
                name = category,
                amount = amount,
                percentage = amount / totalExpense,
                color = chartColors[index % chartColors.size]
            )
        }

        // 2. Tendencia Semanal (Últimos 7 días)
        val today = LocalDate.now()
        val last7Days = (0..6).map { today.minusDays(it.toLong()) }.reversed()

        val weeklyStats = last7Days.map { date ->
            val amountForDay = expenses
                .filter { LocalDate.parse(it.fecha) == date }
                .sumOf { abs(it.monto.toDouble()) }
                .toFloat()

            DayStat(
                dateLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).uppercase().take(3),
                fullDate = date,
                amount = amountForDay,
                isToday = date == today
            )
        }

        _state.value = StatisticsUiState(
            isLoading = false,
            totalExpense = totalExpense,
            categoryStats = catStats,
            weeklyStats = weeklyStats
        )
    }
}
