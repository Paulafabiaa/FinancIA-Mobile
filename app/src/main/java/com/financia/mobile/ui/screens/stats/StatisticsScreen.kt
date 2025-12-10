package com.financia.mobile.ui.screens.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape // ✅ AGREGADO
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip // ✅ AGREGADO
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    userId: String,
    onBackClick: () -> Unit,
    viewModel: StatisticsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(userId) { viewModel.loadStatistics(userId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Análisis Financiero", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (state.totalExpense == 0f && !state.isLoading) {
            EmptyStatsState(padding)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item {
                    Text("Tendencia Semanal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            SmoothLineChart(
                                dataPoints = state.weeklyStats,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                state.weeklyStats.forEach { day ->
                                    Text(
                                        text = day.dateLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if(day.isToday) MaterialTheme.colorScheme.primary else Color.Gray,
                                        fontWeight = if(day.isToday) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Distribución de Gastos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            ProfessionalDonutChart(
                                stats = state.categoryStats,
                                modifier = Modifier.size(160.dp)
                            )
                            Column {
                                Text("Total Gastado", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                                Text(
                                    text = "$${state.totalExpense.toInt()}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item { Text("Desglose por Categoría", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }

                items(state.categoryStats) { stat -> CategoryRow(stat) }

                item { Spacer(modifier = Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
fun SmoothLineChart(dataPoints: List<DayStat>, modifier: Modifier = Modifier) {
    if (dataPoints.isEmpty()) return
    val primaryColor = MaterialTheme.colorScheme.primary
    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(dataPoints) { animationProgress.animateTo(1f, tween(1500, easing = FastOutSlowInEasing)) }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val spacing = width / (dataPoints.size - 1)
        val maxData = dataPoints.maxOfOrNull { it.amount } ?: 1f
        val points = dataPoints.mapIndexed { index, day ->
            val x = index * spacing
            val y = height - ((day.amount / maxData) * height * 0.8f)
            Offset(x, y)
        }

        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p1 = points[i]
                val p2 = points[i + 1]
                val controlPoint1 = Offset((p1.x + p2.x) / 2, p1.y)
                val controlPoint2 = Offset((p1.x + p2.x) / 2, p2.y)
                cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
            }
        }

        val fillPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }

        drawPath(path = fillPath, brush = Brush.verticalGradient(colors = listOf(primaryColor.copy(alpha = 0.3f), primaryColor.copy(alpha = 0.0f)), startY = 0f, endY = height))
        drawPath(path = path, color = primaryColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))

        points.forEachIndexed { index, point ->
            val scale = animationProgress.value
            if (scale > 0.5f) {
                drawCircle(color = Color.White, radius = 4.dp.toPx(), center = point, style = androidx.compose.ui.graphics.drawscope.Fill)
                drawCircle(color = primaryColor, radius = 4.dp.toPx(), center = point, style = Stroke(width = 2.dp.toPx()))
            }
        }
    }
}

@Composable
fun ProfessionalDonutChart(stats: List<CategoryStat>, modifier: Modifier = Modifier) {
    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(stats) { animationProgress.animateTo(1f, tween(1000)) }

    Canvas(modifier = modifier) {
        val strokeWidth = 30.dp.toPx()
        val radius = size.minDimension / 2 - strokeWidth / 2
        val center = Offset(size.width / 2, size.height / 2)
        var startAngle = -90f
        drawCircle(color = Color.LightGray.copy(0.1f), radius = radius, center = center, style = Stroke(strokeWidth))
        stats.forEach { stat ->
            val sweepAngle = 360f * stat.percentage * animationProgress.value
            drawArc(color = stat.color, startAngle = startAngle, sweepAngle = sweepAngle - 2f, useCenter = false, style = Stroke(width = strokeWidth, cap = StrokeCap.Round), topLeft = Offset(center.x - radius, center.y - radius), size = Size(radius * 2, radius * 2))
            startAngle += sweepAngle
        }
    }
}

@Composable
fun CategoryRow(stat: CategoryStat) {
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(stat.color))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(stat.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { stat.percentage }, modifier = Modifier.fillMaxWidth().height(4.dp).padding(top = 4.dp), color = stat.color, trackColor = stat.color.copy(alpha = 0.2f))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = "$${stat.amount.toInt()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EmptyStatsState(padding: PaddingValues) {
    Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.ShowChart, null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Sin datos suficientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.Gray)
        }
    }
}
