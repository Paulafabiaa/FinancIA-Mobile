package com.financia.mobile.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardAnimated(
    summary: DashboardSummary,
    items: List<TxUi>,
    onAdd: () -> Unit,
    onScan: () -> Unit,
    onStatsClick: () -> Unit,
    onGoalClick: () -> Unit,
    onProfileClick: () -> Unit, // ✅ NUEVO: Clic en perfil
    onEdit: (TxUi) -> Unit,
    onDelete: (TxUi) -> Unit,
    // ❌ ELIMINADO: onLogout (Ya no va aquí)
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("FinancIA", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                },
                actions = {
                    // ✅ Icono de Perfil en lugar de Logout
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.AccountCircle, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(32.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SmallFloatingActionButton(
                    onClick = onScan,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) { Icon(Icons.Default.QrCodeScanner, "QR") }

                ExtendedFloatingActionButton(
                    onClick = onAdd,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(6.dp),
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Nuevo") }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedBalanceCard(summary.totalBalance, summary.income, summary.expense, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DonutProgress(summary.totalBalance, summary.goal, 140.dp, 12.dp, summary.dailySavingsNeeded, onGoalClick)
                Card(onClick = onStatsClick, modifier = Modifier.weight(1f).height(140.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Analytics, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Ver Análisis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Gráficos y Datos", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                }
            }
            Text("Movimientos Recientes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (items.isEmpty()) EmptyState() else TransactionsGroupedList(items, onDelete, onEdit)
        }
    }
}

// ... (El resto de funciones auxiliares como AnimatedBalanceCard, DonutProgress, etc. se mantienen igual que antes)
// ASEGÚRATE DE NO BORRARLAS AL PEGAR ESTE CÓDIGO
@Composable
private fun AnimatedBalanceCard(balance: Double, monthIncome: Double, monthExpense: Double, modifier: Modifier = Modifier) {
    val animatedBalance by animateFloatAsState(balance.toFloat(), label = "bal")
    Box(modifier = modifier.shadow(8.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary))).padding(24.dp)) {
        Column {
            Text("Balance Total", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(0.9f))
            Text("$" + "%,.0f".format(animatedBalance).replace(",", "."), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BalanceIndicator("Ingresos", monthIncome, Icons.Default.ArrowUpward, Color(0xFF86EFAC))
                BalanceIndicator("Gastos", monthExpense, Icons.Default.ArrowDownward, Color(0xFFFCA5A5))
            }
        }
    }
}
@Composable
fun BalanceIndicator(label: String, amount: Double, icon: ImageVector, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.clip(CircleShape).background(Color.White.copy(0.2f)).padding(4.dp)) { Icon(icon, null, tint = color, modifier = Modifier.size(16.dp)) }
        Spacer(modifier = Modifier.width(8.dp))
        Column { Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f)); Text("$" + "%,.0f".format(amount).replace(",", "."), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = Color.White) }
    }
}
@Composable
private fun DonutProgress(currentAmount: Double, goalAmount: Double, size: Dp, stroke: Dp, dailySavingsNeeded: Double = 0.0, onClick: () -> Unit) {
    val progress = if (goalAmount > 0) (currentAmount / goalAmount).toFloat().coerceIn(0f, 1f) else 0f
    val isGoalMet = progress >= 1f
    val strokePx = with(LocalDensity.current) { stroke.toPx() }
    val animatedProgress = remember(progress) { Animatable(0f) }
    val gradientColors = listOf(MaterialTheme.colorScheme.secondary, Color(0xFF34D399))
    LaunchedEffect(progress) { animatedProgress.animateTo(progress) }
    ElevatedCard(onClick = onClick, modifier = Modifier.size(size), shape = CircleShape, colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawArc(color = Color.LightGray.copy(0.15f), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(strokePx, cap = StrokeCap.Round))
                drawArc(brush = Brush.verticalGradient(gradientColors), startAngle = -90f, sweepAngle = 360f * animatedProgress.value, useCenter = false, style = Stroke(strokePx, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (isGoalMet) { Icon(Icons.Default.EmojiEvents, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(28.dp)) } else {
                    Text("Meta", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    if (goalAmount > 0 && dailySavingsNeeded > 0) { Text("$${dailySavingsNeeded.toInt()}/día", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontSize = 9.sp) } else if (goalAmount == 0.0) { Text("Definir", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary) }
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionsGroupedList(items: List<TxUi>, onDelete: (TxUi) -> Unit, onEdit: (TxUi) -> Unit) {
    val grouped = remember(items) { items.groupBy { it.date } }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(bottom = 80.dp)) {
        grouped.forEach { (date, transactions) ->
            item { Text(text = getDateLabel(date), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)) }
            items(transactions, key = { it.id }) { tx ->
                val dismissState = rememberSwipeToDismissBoxState(confirmValueChange = { if (it == SwipeToDismissBoxValue.EndToStart) { onDelete(tx); true } else false })
                SwipeToDismissBox(state = dismissState, backgroundContent = { Box(Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.error), contentAlignment = Alignment.CenterEnd) { Icon(Icons.Default.Delete, null, tint = Color.White, modifier = Modifier.padding(end = 16.dp)) } }, content = { TransactionRow(tx) { onEdit(tx) } })
            }
        }
    }
}
@Composable
private fun TransactionRow(tx: TxUi, onClick: () -> Unit) {
    val isPositive = tx.amount >= 0
    val (icon, iconBg) = getCategoryIconAndColor(tx.category)
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surface).clickable { onClick() }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(iconBg.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = iconBg, modifier = Modifier.size(24.dp)) }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = tx.title.ifBlank { tx.category }, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            if (tx.title.isNotBlank() && tx.title != tx.category) { Text(tx.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray) }
        }
        Text(text = (if (isPositive) "+" else "-") + "$" + "%,.0f".format(kotlin.math.abs(tx.amount)).replace(",", "."), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (isPositive) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface)
    }
}
@Composable
private fun EmptyState() { Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) { val composition by rememberLottieComposition(LottieCompositionSpec.Asset("empty_box.json")); LottieAnimation(composition, modifier = Modifier.size(180.dp), iterations = LottieConstants.IterateForever); Text("Todo limpio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Agrega tu primer gasto", style = MaterialTheme.typography.bodyMedium, color = Color.Gray) } }
@Composable
fun getCategoryIconAndColor(category: String): Pair<ImageVector, Color> {
    val cat = category.lowercase()
    return when {
        "comida" in cat || "restaurante" in cat -> Pair(Icons.Default.Restaurant, Color(0xFFFF9800))
        "transporte" in cat || "uber" in cat -> Pair(Icons.Default.DirectionsCar, Color(0xFF2196F3))
        "casa" in cat || "arriendo" in cat -> Pair(Icons.Default.Home, Color(0xFF9C27B0))
        "salud" in cat || "farmacia" in cat -> Pair(Icons.Default.LocalHospital, Color(0xFFF44336))
        "ocio" in cat || "cine" in cat -> Pair(Icons.Default.Movie, Color(0xFFE91E63))
        "compra" in cat || "super" in cat -> Pair(Icons.Default.ShoppingBag, Color(0xFF4CAF50))
        "sueldo" in cat || "ingreso" in cat -> Pair(Icons.Default.AttachMoney, Color(0xFF10B981))
        else -> Pair(Icons.Default.Category, MaterialTheme.colorScheme.primary)
    }
}
fun getDateLabel(date: LocalDate): String { val today = LocalDate.now(); return when { date.isEqual(today) -> "Hoy"; date.isEqual(today.minusDays(1)) -> "Ayer"; else -> date.format(DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())) } }
data class DashboardSummary(val totalBalance: Double, val income: Double, val expense: Double, val savingsProgress: Float, val goal: Double = 0.0, val dailySavingsNeeded: Double = 0.0)
data class TxUi(val id: String, val title: String, val category: String, val amount: Double, val date: LocalDate)
