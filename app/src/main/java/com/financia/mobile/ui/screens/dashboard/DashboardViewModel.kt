package com.financia.mobile.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.financia.mobile.data.local.dao.GoalDao
import com.financia.mobile.data.local.entity.TransactionEntity
import com.financia.mobile.data.local.entity.GoalEntity
import com.financia.mobile.data.model.Transaction
import com.financia.mobile.data.repository.TransactionRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.abs

data class DashboardUiState(
    val transactions: List<Transaction> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val totalBalance: Float = 0f,
    val isLoading: Boolean = false,
    val showAddDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val showFilterDialog: Boolean = false,
    val showGoalSheet: Boolean = false,
    val showConfetti: Boolean = false,
    val showDatePicker: Boolean = false,
    val editingTransaction: Transaction? = null,
    val newCategory: String = "",
    val newAmount: String = "",
    val newDescription: String = "",
    val newDate: LocalDate = LocalDate.now(),
    val isExpense: Boolean = true,
    val searchText: String = "",
    val selectedCategory: String? = null,
    val startDate: String = "",
    val endDate: String = "",
    val categoryChartData: Map<String, Float> = emptyMap(),
    val allCategories: List<String> = emptyList(),
    val currentUserId: String = "",
    val monthlyGoal: Float = 0f,
    val goalInput: String = ""
) {
    val summaryIncome: Float get() = filteredTransactions.filter { it.monto > 0 }.map { it.monto }.sum()
    val summaryExpense: Float get() = filteredTransactions.filter { it.monto < 0 }.map { abs(it.monto) }.sum()
    val savingsProgress: Float get() = if (monthlyGoal > 0) totalBalance / monthlyGoal else 0f

    val dailySavingsNeeded: Float get() {
        if (monthlyGoal <= 0 || totalBalance >= monthlyGoal) return 0f
        val remaining = monthlyGoal - totalBalance
        val today = LocalDate.now()
        val daysLeft = (YearMonth.from(today).lengthOfMonth() - today.dayOfMonth).coerceAtLeast(1)
        return remaining / daysLeft
    }
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val goalDao: GoalDao
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()
    private var hasInitialized = false

    fun initializeWithUser(userId: String) {
        if (hasInitialized && _state.value.currentUserId == userId) return
        _state.update { it.copy(currentUserId = userId) }
        loadTransactions(userId)
        loadGoal(userId)
        hasInitialized = true
    }

    fun onQRScanned(qrResult: String) {
        try {
            val type = object : TypeToken<Map<String, Any>>() {}.type
            val data: Map<String, Any> = Gson().fromJson(qrResult, type)
            val cat = data["categoria"]?.toString() ?: "Varios"
            val desc = data["descripcion"]?.toString() ?: ""
            val m = data["monto"]?.toString()?.replace(Regex("[^0-9.]"), "") ?: ""
            _state.update { it.copy(showAddDialog = true, newCategory = cat, newAmount = m, newDescription = desc, isExpense = true, newDate = LocalDate.now()) }
        } catch (e: Exception) { println("ERROR QR: ${e.message}") }
    }

    private fun loadTransactions(userId: String) {
        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { entities ->
                val userTrans = entities.filter { it.userId == userId }
                // ✅ MAPEO CORRECTO CON DESCRIPCIÓN
                val trans = userTrans.map {
                    Transaction(it.id, it.categoria, it.monto, it.descripcion, it.fecha, it.userId)
                }
                val cats = trans.map { it.categoria }.distinct().sorted()
                val chart = trans.groupBy { it.categoria }.mapValues { (_, t) -> t.sumOf { it.monto.toDouble() }.toFloat() }

                _state.update {
                    it.copy(
                        transactions = trans, filteredTransactions = trans,
                        totalBalance = trans.sumOf { t -> t.monto.toDouble() }.toFloat(),
                        categoryChartData = chart, allCategories = cats
                    )
                }
                applyFilters()
            }
        }
    }

    private fun loadGoal(userId: String) {
        viewModelScope.launch {
            val goal = goalDao.getGoal(userId, LocalDate.now().monthValue, LocalDate.now().year)
            _state.update { it.copy(monthlyGoal = goal?.amount ?: 0f) }
        }
    }

    fun showDatePicker() = _state.update { it.copy(showDatePicker = true) }
    fun hideDatePicker() = _state.update { it.copy(showDatePicker = false) }
    fun onDateSelected(millis: Long?) {
        if (millis != null) {
            val date = java.time.Instant.ofEpochMilli(millis).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            _state.update { it.copy(newDate = date, showDatePicker = false) }
        }
    }

    private fun applyFilters() {
        val st = _state.value
        var filtered = st.transactions
        if (st.searchText.isNotEmpty()) filtered = filtered.filter { it.categoria.contains(st.searchText, ignoreCase = true) }
        if (st.selectedCategory != null) filtered = filtered.filter { it.categoria.equals(st.selectedCategory, ignoreCase = true) }
        if (st.startDate.isNotEmpty()) filtered = filtered.filter { it.fecha >= st.startDate }
        if (st.endDate.isNotEmpty()) filtered = filtered.filter { it.fecha <= st.endDate }
        _state.update { it.copy(filteredTransactions = filtered) }
    }

    fun showFilterDialog() = _state.update { it.copy(showFilterDialog = true) }
    fun hideFilterDialog() = _state.update { it.copy(showFilterDialog = false) }
    fun clearFilters() { _state.update { it.copy(searchText = "", selectedCategory = null, startDate = "", endDate = "", showFilterDialog = false) }; applyFilters() }
    fun onSearchChange(s: String) { _state.update { it.copy(searchText = s) }; applyFilters() }
    fun onCategoryFilterChange(c: String?) { _state.update { it.copy(selectedCategory = c) }; applyFilters() }
    fun onStartDateChange(d: String) { _state.update { it.copy(startDate = d) }; applyFilters() }
    fun onEndDateChange(d: String) { _state.update { it.copy(endDate = d) }; applyFilters() }

    fun showAddDialog() = _state.update { it.copy(showAddDialog = true, newDate = LocalDate.now()) }
    fun hideAddDialog() = _state.update { it.copy(showAddDialog = false, newCategory = "", newAmount = "", newDescription = "", isExpense = true) }
    fun onCategoryChange(s: String) = _state.update { it.copy(newCategory = s) }
    fun onAmountChange(s: String) = _state.update { it.copy(newAmount = s) }
    fun onDescriptionChange(s: String) = _state.update { it.copy(newDescription = s) }
    fun onTransactionTypeChange(isExp: Boolean) = _state.update { it.copy(isExpense = isExp) }

    fun addTransaction() {
        val amountPos = _state.value.newAmount.toFloatOrNull()?.let { abs(it) } ?: return
        val cat = _state.value.newCategory.ifBlank { return }
        val finalAmount = if (_state.value.isExpense) -amountPos else amountPos

        val t = TransactionEntity(
            id = System.currentTimeMillis().toString(),
            categoria = cat,
            monto = finalAmount,
            descripcion = _state.value.newDescription,
            fecha = _state.value.newDate.toString(),
            userId = _state.value.currentUserId
        )

        viewModelScope.launch {
            transactionRepository.saveTransaction(t)
            hideAddDialog()
            checkConfetti(finalAmount)
        }
    }

    fun updateTransaction() {
        val t = _state.value.editingTransaction ?: return
        val amountPos = _state.value.newAmount.toFloatOrNull()?.let { abs(it) } ?: return
        val finalAmount = if (_state.value.isExpense) -amountPos else amountPos
        val updated = TransactionEntity(t.id, _state.value.newCategory, finalAmount, "", _state.value.newDate.toString(), t.userId)
        viewModelScope.launch { transactionRepository.saveTransaction(updated); _state.update { it.copy(showEditDialog = false, editingTransaction = null) } }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch { transactionRepository.deleteTransaction(id, _state.value.currentUserId) }
    }

    fun showEditDialog(t: Transaction) {
        _state.update { it.copy(showEditDialog = true, editingTransaction = t, newCategory = t.categoria, newAmount = abs(t.monto).toString(), isExpense = t.monto < 0, newDate = LocalDate.parse(t.fecha)) }
    }
    fun hideEditDialog() = _state.update { it.copy(showEditDialog = false) }

    private fun checkConfetti(amount: Float) {
        if (amount > 0 && _state.value.monthlyGoal > 0 && (_state.value.totalBalance + amount) >= _state.value.monthlyGoal) {
            viewModelScope.launch { _state.update { it.copy(showConfetti = true) }; delay(4000); _state.update { it.copy(showConfetti = false) } }
        }
    }

    fun openGoalSheet() = _state.update { it.copy(showGoalSheet = true, goalInput = if(it.monthlyGoal>0) it.monthlyGoal.toInt().toString() else "") }
    fun closeGoalSheet() = _state.update { it.copy(showGoalSheet = false) }
    fun onGoalInput(s: String) = _state.update { it.copy(goalInput = s) }
    fun setGoal() {
        val amt = _state.value.goalInput.toFloatOrNull() ?: return
        viewModelScope.launch {
            goalDao.insertGoal(GoalEntity(userId = _state.value.currentUserId, month = LocalDate.now().monthValue, year = LocalDate.now().year, amount = amt))
            _state.update { it.copy(monthlyGoal = amt, showGoalSheet = false) }
            if (_state.value.totalBalance >= amt) checkConfetti(1f)
        }
    }
}
