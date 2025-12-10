package com.financia.mobile.ui.screens.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(state: DashboardUiState, viewModel: DashboardViewModel) {
    if (state.showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { viewModel.hideDatePicker() },
            confirmButton = { TextButton(onClick = { viewModel.onDateSelected(datePickerState.selectedDateMillis) }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { viewModel.hideDatePicker() }) { Text("Cancelar") } }
        ) { DatePicker(state = datePickerState) }
    }

    AlertDialog(
        onDismissRequest = { viewModel.hideAddDialog() },
        title = { Text("Agregar Movimiento") },
        text = {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !state.isExpense, onClick = { viewModel.onTransactionTypeChange(false) }, label = { Text("Ingreso") }, leadingIcon = { if(!state.isExpense) Text("💰") }, modifier = Modifier.weight(1f))
                    FilterChip(selected = state.isExpense, onClick = { viewModel.onTransactionTypeChange(true) }, label = { Text("Gasto") }, leadingIcon = { if(state.isExpense) Text("💸") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = state.newCategory, onValueChange = { viewModel.onCategoryChange(it) }, label = { Text("Categoría") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = state.newDescription, onValueChange = { viewModel.onDescriptionChange(it) }, label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.newDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    onValueChange = {}, label = { Text("Fecha") }, readOnly = true,
                    trailingIcon = { IconButton(onClick = { viewModel.showDatePicker() }) { Icon(Icons.Default.CalendarToday, null) } },
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.showDatePicker() }
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = state.newAmount, onValueChange = { viewModel.onAmountChange(it) }, label = { Text("Monto") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), prefix = { Text("$") })
            }
        },
        confirmButton = { Button(onClick = { viewModel.addTransaction() }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = { viewModel.hideAddDialog() }) { Text("Cancelar") } }
    )
}

@Composable
fun EditTransactionDialog(state: DashboardUiState, viewModel: DashboardViewModel) {
    // Usamos la misma estructura pero conectando updateTransaction
    AlertDialog(
        onDismissRequest = { viewModel.hideEditDialog() },
        title = { Text("Editar Movimiento") },
        text = {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !state.isExpense, onClick = { viewModel.onTransactionTypeChange(false) }, label = { Text("Ingreso") }, modifier = Modifier.weight(1f))
                    FilterChip(selected = state.isExpense, onClick = { viewModel.onTransactionTypeChange(true) }, label = { Text("Gasto") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = state.newCategory, onValueChange = { viewModel.onCategoryChange(it) }, label = { Text("Categoría") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = state.newAmount, onValueChange = { viewModel.onAmountChange(it) }, label = { Text("Monto") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), prefix = { Text("$") })
            }
        },
        confirmButton = { Button(onClick = { viewModel.updateTransaction() }) { Text("Actualizar") } },
        dismissButton = { TextButton(onClick = { viewModel.hideEditDialog() }) { Text("Cancelar") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDialog(state: DashboardUiState, viewModel: DashboardViewModel) {
    var expanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = { viewModel.hideFilterDialog() },
        title = { Text("Filtrar") },
        text = {
            Column {
                OutlinedTextField(value = state.searchText, onValueChange = { viewModel.onSearchChange(it) }, label = { Text("Buscar") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = state.selectedCategory ?: "Todas", onValueChange = {}, readOnly = true, trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }, modifier = Modifier.fillMaxWidth().clickable { expanded = true })
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Todas") }, onClick = { viewModel.onCategoryFilterChange(null); expanded = false })
                        state.allCategories.forEach { category -> DropdownMenuItem(text = { Text(category) }, onClick = { viewModel.onCategoryFilterChange(category); expanded = false }) }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { viewModel.hideFilterDialog() }) { Text("Listo") } },
        dismissButton = { TextButton(onClick = { viewModel.clearFilters() }) { Text("Limpiar") } }
    )
}

@Composable
fun GoalBottomSheetContent(state: DashboardUiState, viewModel: DashboardViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Savings, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Configurar Meta Mensual", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Define cuánto quieres ahorrar este mes. Te ayudaremos a calcular tu ritmo diario.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
        OutlinedTextField(value = state.goalInput, onValueChange = { viewModel.onGoalInput(it) }, label = { Text("Monto Objetivo") }, placeholder = { Text("Ej: 100000") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), prefix = { Text("$") }, shape = MaterialTheme.shapes.medium)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { viewModel.setGoal() }, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Guardar Meta", fontSize = 16.sp) }
    }
}
