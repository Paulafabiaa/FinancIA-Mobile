package com.financia.mobile.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financia.mobile.data.local.dao.TransactionDao
import com.financia.mobile.data.local.dao.GoalDao
import com.financia.mobile.data.local.entity.TransactionEntity
import com.financia.mobile.data.local.entity.GoalEntity
import com.financia.mobile.data.model.Transaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.LocalDate

data class DashboardUiState(
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val totalBalance: Float = 0f,
    val isLoading: Boolean = false,
    val showAddDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val showFilterDialog: Boolean = false,
    val showGoalDialog: Boolean = false,
    val editingTransaction: Transaction? = null,
    val newCategory: String = "",
    val newAmount: String = "",
    val searchText: String = "",
    val selectedCategory: String? = null,
    val startDate: String = "",
    val endDate: String = "",
    val categoryChartData: Map<String, Float> = emptyMap(),
    val allCategories: List<String> = emptyList(),
    val currentUserId: String = "",
    val monthlyGoal: Float = 0f,
    val goalInput: String = ""
    // ❌ ELIMINADOS: ufValue, ipcValue, isLoadingBanco, bancoError
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionDao: TransactionDao,
    private val goalDao: GoalDao
    // ❌ ELIMINADO: bancoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    private var hasInitialized = false

    fun initializeWithUser(userId: String) {
        // Solo inicializar UNA VEZ
        if (hasInitialized && _state.value.currentUserId == userId) {
            return
        }

        _state.update { it.copy(currentUserId = userId) }
        loadTransactionsFromDB(userId)
        loadGoalForCurrentMonth(userId)
        // ❌ ELIMINADO: loadBancoData()

        hasInitialized = true
    }

    // ========== CARGAR DATOS DE LA BASE DE DATOS ==========
    private fun loadTransactionsFromDB(userId: String) {
        viewModelScope.launch {
            transactionDao.getAllTransactions().collect { entities ->
                val userTransactions = entities.filter { it.userId == userId }

                val transactions = userTransactions.map { entity ->
                    Transaction(
                        id = entity.id,
                        categoria = entity.categoria,
                        monto = entity.monto,
                        fecha = entity.fecha,
                        userId = entity.userId
                    )
                }

                val allCategories = transactions.map { it.categoria }.distinct().sorted()

                val chartData = transactions.groupBy { it.categoria }
                    .mapValues { (_, trans) -> trans.sumOf { it.monto.toDouble() }.toFloat() }

                _state.update {
                    it.copy(
                        transactions = transactions,
                        filteredTransactions = transactions,
                        totalBalance = transactions.sumOf { t -> t.monto.toDouble() }.toFloat(),
                        categoryChartData = chartData,
                        allCategories = allCategories
                    )
                }
            }
        }
    }

    // ========== CARGAR META DEL MES ACTUAL ==========
    private fun loadGoalForCurrentMonth(userId: String) {
        viewModelScope.launch {
            val now = LocalDate.now()
            val goal = goalDao.getGoal(userId, now.monthValue, now.year)
            _state.update {
                it.copy(monthlyGoal = goal?.amount ?: 0f)
            }
        }
    }

    // ========== BÚSQUEDA Y FILTROS ==========
    fun onSearchChange(search: String) {
        _state.update { it.copy(searchText = search) }
        applyFilters()
    }

    fun onCategoryFilterChange(category: String?) {
        _state.update { it.copy(selectedCategory = category) }
        applyFilters()
    }

    fun onStartDateChange(date: String) {
        _state.update { it.copy(startDate = date) }
        applyFilters()
    }

    fun onEndDateChange(date: String) {
        _state.update { it.copy(endDate = date) }
        applyFilters()
    }

    fun showFilterDialog() = _state.update { it.copy(showFilterDialog = true) }
    fun hideFilterDialog() = _state.update { it.copy(showFilterDialog = false) }

    fun clearFilters() {
        _state.update {
            it.copy(
                searchText = "",
                selectedCategory = null,
                startDate = "",
                endDate = "",
                showFilterDialog = false
            )
        }
        applyFilters()
    }

    private fun applyFilters() {
        val state = _state.value
        var filtered = state.transactions

        if (state.searchText.isNotEmpty()) {
            filtered = filtered.filter {
                it.categoria.contains(state.searchText, ignoreCase = true)
            }
        }

        if (state.selectedCategory != null) {
            filtered = filtered.filter {
                it.categoria.equals(state.selectedCategory, ignoreCase = true)
            }
        }

        if (state.startDate.isNotEmpty()) {
            filtered = filtered.filter {
                it.fecha >= state.startDate
            }
        }

        if (state.endDate.isNotEmpty()) {
            filtered = filtered.filter {
                it.fecha <= state.endDate
            }
        }

        _state.update {
            it.copy(filteredTransactions = filtered)
        }
    }

    // ========== AGREGAR GASTO ==========
    fun showAddDialog() = _state.update { it.copy(showAddDialog = true) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false, newCategory = "", newAmount = "") }

    fun onCategoryChange(category: String) = _state.update { it.copy(newCategory = category) }
    fun onAmountChange(amount: String) = _state.update { it.copy(newAmount = amount) }

    fun addTransaction() {
        val amount = _state.value.newAmount.toFloatOrNull() ?: return
        val category = _state.value.newCategory.ifBlank { return }
        val userId = _state.value.currentUserId.ifBlank { return }

        val newTransaction = TransactionEntity(
            id = System.currentTimeMillis().toString(),
            categoria = category,
            monto = amount,
            descripcion = "",
            fecha = LocalDate.now().toString(),
            userId = userId
        )

        viewModelScope.launch {
            try {
                transactionDao.insertAll(listOf(newTransaction))
                _state.update {
                    it.copy(
                        showAddDialog = false,
                        newCategory = "",
                        newAmount = ""
                    )
                }
            } catch (e: Exception) {
                println("Error al agregar: ${e.message}")
            }
        }
    }

    // ========== EDITAR GASTO ==========
    fun showEditDialog(transaction: Transaction) {
        _state.update {
            it.copy(
                showEditDialog = true,
                editingTransaction = transaction,
                newCategory = transaction.categoria,
                newAmount = transaction.monto.toString()
            )
        }
    }

    fun hideEditDialog() {
        _state.update {
            it.copy(
                showEditDialog = false,
                editingTransaction = null,
                newCategory = "",
                newAmount = ""
            )
        }
    }

    fun updateTransaction() {
        val transaction = _state.value.editingTransaction ?: return
        val amount = _state.value.newAmount.toFloatOrNull() ?: return
        val category = _state.value.newCategory.ifBlank { return }

        val updatedEntity = TransactionEntity(
            id = transaction.id,
            categoria = category,
            monto = amount,
            descripcion = "",
            fecha = transaction.fecha,
            userId = transaction.userId
        )

        viewModelScope.launch {
            try {
                transactionDao.insertAll(listOf(updatedEntity))
                _state.update {
                    it.copy(
                        showEditDialog = false,
                        editingTransaction = null,
                        newCategory = "",
                        newAmount = ""
                    )
                }
            } catch (e: Exception) {
                println("Error al actualizar: ${e.message}")
            }
        }
    }

    // ========== ELIMINAR GASTO ==========
    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            try {
                _state.update { state ->
                    val updated = state.transactions.filter { it.id != id }
                    val chartData = updated.groupBy { it.categoria }
                        .mapValues { (_, trans) -> trans.sumOf { it.monto.toDouble() }.toFloat() }

                    state.copy(
                        transactions = updated,
                        totalBalance = updated.sumOf { it.monto.toDouble() }.toFloat(),
                        categoryChartData = chartData
                    )
                }
                applyFilters()
            } catch (e: Exception) {
                println("Error al eliminar: ${e.message}")
            }
        }
    }

    // ========== METAS DE AHORRO (GUARDADAS MENSUALMENTE) ==========
    fun showGoalDialog() = _state.update { it.copy(showGoalDialog = true) }
    fun hideGoalDialog() = _state.update { it.copy(showGoalDialog = false, goalInput = "") }

    fun onGoalInputChange(goal: String) = _state.update { it.copy(goalInput = goal) }

    fun setMonthlyGoal() {
        val userId = _state.value.currentUserId
        val amount = _state.value.goalInput.toFloatOrNull() ?: return
        if (amount <= 0) return

        val now = LocalDate.now()
        viewModelScope.launch {
            val goal = GoalEntity(
                userId = userId,
                month = now.monthValue,
                year = now.year,
                amount = amount
            )
            goalDao.insertGoal(goal)
            _state.update {
                it.copy(
                    monthlyGoal = amount,
                    showGoalDialog = false,
                    goalInput = ""
                )
            }
        }
    }

    fun getGoalProgress(): Float {
        val goal = _state.value.monthlyGoal
        if (goal <= 0) return 0f
        return (_state.value.totalBalance / goal)
    }

    fun getRemainingAmount(): Float {
        return (_state.value.monthlyGoal - _state.value.totalBalance).coerceAtLeast(0f)
    }
}
