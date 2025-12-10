package com.financia.mobile.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.*
import kotlin.math.roundToInt

// Reutilizable: nuevo dashboard animado sin romper tu pantalla actual
@Composable
fun DashboardAnimated(
    summary: DashboardSummary,
    items: List<TxUi>,
    onAdd: () -> Unit,
    onEdit: (TxUi) -> Unit,
    onDelete: (TxUi) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f)
        ), start = Offset.Zero, end = Offset.Infinite
    )

    Scaffold(
        topBar = {
            SmallTopAppBar(title = { Text("FinancIA") }, actions = {
                IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, null) }
            })
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Default.AttachMoney, null) }, text = { Text("Agregar") })
        }
    ) { padding ->
        Column(
            modifier = modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedBalanceCard(
                balance = summary.totalBalance,
                monthIncome = summary.income,
                monthExpense = summary.expense,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(gradient).padding(20.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DonutProgress(
                    progress = summary.savingsProgress.coerceIn(0f, 1f),
                    size = 112.dp, stroke = 14.dp, title = "Meta ahorro",
                    subtitle = "${(summary.savingsProgress * 100).roundToInt()}%"
                )
                ElevatedCard(Modifier.weight(1f).height(112.dp), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("Tendencia", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AssistChip(onClick = {}, label = { Text("Semanal") }, leadingIcon = { Icon(Icons.Default.Insights, null) })
                            AssistChip(onClick = {}, label = { Text("Mensual") }, leadingIcon = { Icon(Icons.Default.Insights, null) })
                        }
                    }
                }
            }

            AnimatedVisibility(visible = items.isNotEmpty(), enter = fadeIn() + slideInVertically { it / 2 }, exit = fadeOut()) {
                TransactionsList(items, onDelete, onEdit)
            }

            AnimatedVisibility(visible = items.isEmpty(), enter = fadeIn(), exit = fadeOut()) {
                EmptyState()
            }
        }
    }
}

@Composable
private fun AnimatedBalanceCard(balance: Double, monthIncome: Double, monthExpense: Double, modifier: Modifier = Modifier) {
    val duration = 800
    val animatedBalance by animateFloatAsState(balance.toFloat(), tween(duration, easing = FastOutSlowInEasing), label = "bal")
    val animatedIncome by animateFloatAsState(monthIncome.toFloat(), tween(duration + 200), label = "inc")
    val animatedExpense by animateFloatAsState(monthExpense.toFloat(), tween(duration + 300), label = "exp")

    Column(modifier) {
        Text("Balance total", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
        Text(
            "$" + "% ,.2f".format(animatedBalance).replace(" ", ""),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimary
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Pill("Ingresos", animatedIncome, true)
            Pill("Gastos", animatedExpense, false)
        }
    }
}

@Composable
private fun Pill(label: String, value: Float, positive: Boolean) {
    val bg = if (positive) MaterialTheme.colorScheme.inversePrimary else MaterialTheme.colorScheme.errorContainer
    val fg = if (positive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            val sign = if (positive) "+" else "-"
            Text("$label  $sign$" + "% ,.0f".format(value).replace(" ", ""), color = fg, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun DonutProgress(progress: Float, size: Dp, stroke: Dp, title: String, subtitle: String) {
    val animated = remember(progress) { Animatable(0f) }
    LaunchedEffect(progress) { animated.animateTo(progress, tween(900, easing = FastOutSlowInEasing)) }
    val strokePx = with(LocalDensity.current) { stroke.toPx() }

    ElevatedCard(modifier = Modifier.size(size), shape = CircleShape) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawArc(color = MaterialTheme.colorScheme.surfaceVariant, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(width = strokePx, cap = StrokeCap.Round))
                drawArc(color = MaterialTheme.colorScheme.primary, startAngle = -90f, sweepAngle = 360f * animated.value, useCenter = false, style = Stroke(width = strokePx, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, style = MaterialTheme.typography.labelMedium)
                Text(subtitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionsList(items: List<TxUi>, onDelete: (TxUi) -> Unit, onEdit: (TxUi) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(items, key = { it.id }) { tx ->
            val state = rememberDismissState(
                confirmValueChange = { value -> if (value == DismissValue.DismissedToStart) { onDelete(tx); true } else false }
            )
            SwipeToDismiss(
                state = state,
                background = {
                    Box(
                        Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.errorContainer),
                        contentAlignment = Alignment.CenterEnd
                    ) { Text("Eliminar", Modifier.padding(end = 20.dp), color = MaterialTheme.colorScheme.onErrorContainer) }
                },
                dismissContent = { TransactionCard(tx) { onEdit(tx) } },
                directions = setOf(DismissDirection.EndToStart)
            )
        }
    }
}

@Composable
private fun TransactionCard(tx: TxUi, onClick: () -> Unit) {
    val amountColor by animateColorAsState(if (tx.amount >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, label = "amount")
    ElevatedCard(onClick = onClick, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column { Text(tx.title, style = MaterialTheme.typography.titleMedium); Text(tx.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            Text(text = (if (tx.amount >= 0) "+$" else "-$") + "% ,.2f".format(kotlin.math.abs(tx.amount)).replace(" ", ""), color = amountColor, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyState() {
    val composition by rememberLottieComposition(LottieCompositionSpec.Asset("empty_box.json"))
    val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        LottieAnimation(composition, progress, modifier = Modifier.size(180.dp))
        Text("Sin movimientos aún", style = MaterialTheme.typography.bodyMedium)
        Text("Agrega tu primera transacción", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Datos simples para conectar desde tu VM
data class DashboardSummary(val totalBalance: Double, val income: Double, val expense: Double, val savingsProgress: Float)
data class TxUi(val id: String, val title: String, val category: String, val amount: Double)
