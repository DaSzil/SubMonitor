package com.szil.submonitor.ui.habits

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

enum class MetricType { COST, HOURS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendingHabitsScreen(viewModel: HabitsViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val insights by viewModel.insights.collectAsState()
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsState()
    var selectedMetric by remember { mutableStateOf(MetricType.COST) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Spending Habits") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.points.size < 2) {
                EmptyHabitsState()
            } else {
                uiState.percentChangeFromPrevious?.let { change ->
                    SectionCard {
                        TrendCallout(change)
                    }
                }

                if (insights.isNotEmpty()) {
                    SectionCard(title = "Insights") {
                        InsightsSection(insights = insights)
                    }
                }

                SectionCard(
                    title = if (selectedMetric == MetricType.COST) "Monthly cost trend" else "Hours worked trend"
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        FilterChip(
                            selected = selectedMetric == MetricType.COST,
                            onClick = { selectedMetric = MetricType.COST },
                            label = { Text("Cost") }
                        )
                        FilterChip(
                            selected = selectedMetric == MetricType.HOURS,
                            onClick = { selectedMetric = MetricType.HOURS },
                            label = { Text("Hours") }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        TimeRange.entries.forEach { range ->
                            FilterChip(
                                selected = uiState.selectedRange == range,
                                onClick = { viewModel.selectRange(range) },
                                label = { Text(range.label) }
                            )
                        }
                    }

                    CostTrendChart(
                        points = uiState.points,
                        metric = selectedMetric,
                        currency = uiState.currency,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    )
                }

                if (categoryBreakdown.isNotEmpty()) {
                    SectionCard(title = "Spending by category") {
                        CategoryPieChart(
                            breakdown = categoryBreakdown,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            content()
        }
    }
}

@Composable
private fun InsightsSection(insights: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 0.dp)
    ) {
        insights.forEach { insight ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = insight,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun EmptyHabitsState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Not enough data yet",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Check back after a couple of weeks to see your spending trend.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}


@Composable
private fun TrendCallout(percentChange: Double) {
    val isUp = percentChange > 0
    val color = if (isUp) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val arrow = if (isUp) "▲" else "▼"

    Text(
        text = "$arrow ${String.format("%.1f", kotlin.math.abs(percentChange))}% vs last week",
        style = MaterialTheme.typography.titleLarge,
        color = color
    )
}

private fun valueOf(point: SnapshotPoint, metric: MetricType): Double =
    if (metric == MetricType.COST) point.totalMonthlyCost else point.hoursWorkedPerMonth

private fun formatValue(value: Double, metric: MetricType, currency: String): String =
    if (metric == MetricType.COST) "$currency ${String.format("%.0f", value)}"
    else "${String.format("%.1f", value)}h"

@Composable
private fun CostTrendChart(
    points: List<SnapshotPoint>,
    metric: MetricType,
    currency: String,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val fillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val shortFormat = remember { SimpleDateFormat("MMM d", Locale.getDefault()) }
    val longFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val values = points.map { valueOf(it, metric) }
    val minValue = values.min()
    val maxValue = values.max()

    val weekLabel = { start: Long ->
        val end = start + 6L * 24 * 60 * 60 * 1000
        "${shortFormat.format(Date(start))} – ${longFormat.format(Date(end))}"
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "High ${formatValue(maxValue, metric, currency)}",
                style = MaterialTheme.typography.labelMedium,
                color = labelColor
            )
            Text(
                text = "Low ${formatValue(minValue, metric, currency)}",
                style = MaterialTheme.typography.labelMedium,
                color = labelColor
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .pointerInput(points, metric) {
                    detectTapGestures { offset ->
                        val index = nearestIndex(offset.x, points.size, size.width, 8.dp.toPx())
                        selectedIndex = if (selectedIndex == index) null else index
                    }
                }
                .pointerInput(points, metric) {
                    detectDragGestures(
                        onDrag = { change, _ ->
                            selectedIndex = nearestIndex(change.position.x, points.size, size.width, 8.dp.toPx())
                        },
                        onDragEnd = { selectedIndex = null },
                        onDragCancel = { selectedIndex = null }
                    )
                }
        ) {
            val range = (maxValue - minValue).takeIf { it > 0 } ?: 1.0
            val paddingPx = 8.dp.toPx()
            val axisLabelHeight = 28.dp.toPx()
            val chartWidth = size.width - paddingPx * 2
            val chartHeight = size.height - paddingPx * 2 - axisLabelHeight
            val chartBottom = paddingPx + chartHeight
            val stepX = if (points.size > 1) chartWidth / (points.size - 1) else 0f

            listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
                val y = paddingPx + chartHeight * fraction
                drawLine(gridColor, Offset(paddingPx, y), Offset(size.width - paddingPx, y), 1f)
            }

            val coordinates = points.mapIndexed { index, point ->
                val x = paddingPx + stepX * index
                val normalized = (valueOf(point, metric) - minValue) / range
                val y = paddingPx + chartHeight - (normalized * chartHeight).toFloat()
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(coordinates.first().x, coordinates.first().y)
                for (i in 0 until coordinates.size - 1) {
                    val p0 = coordinates[i]
                    val p1 = coordinates[i + 1]
                    val midX = (p0.x + p1.x) / 2
                    cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                }
            }

            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(coordinates.last().x, chartBottom)
                lineTo(coordinates.first().x, chartBottom)
                close()
            }
            drawPath(fillPath, color = fillColor)
            drawPath(linePath, color = lineColor, style = Stroke(width = 4f, cap = StrokeCap.Round))

            coordinates.forEachIndexed { index, point ->
                val isSelected = index == selectedIndex
                val isLast = index == coordinates.lastIndex && selectedIndex == null
                val radius = if (isSelected || isLast) 7f else 4f
                drawCircle(color = lineColor, radius = radius, center = point)
                if (isSelected || isLast) {
                    drawCircle(color = Color.White, radius = 3f, center = point)
                }
            }

            val axisBaseline = chartBottom + 20.dp.toPx()
            val axisPaint = android.graphics.Paint().apply {
                isAntiAlias = true
                color = labelColor.toArgb()
                textSize = 12.sp.toPx()
            }

            val selected = selectedIndex
            if (selected == null) {
                // No selection: first and last dates on the x axis
                axisPaint.textAlign = android.graphics.Paint.Align.LEFT
                drawContext.canvas.nativeCanvas.drawText(
                    shortFormat.format(Date(points.first().weekStartDate)),
                    paddingPx, axisBaseline, axisPaint
                )
                axisPaint.textAlign = android.graphics.Paint.Align.RIGHT
                drawContext.canvas.nativeCanvas.drawText(
                    shortFormat.format(Date(points.last().weekStartDate)),
                    size.width - paddingPx, axisBaseline, axisPaint
                )
            } else {
                val point = coordinates[selected]

                // Scrub line runs down to the x axis label
                drawLine(
                    color = lineColor.copy(alpha = 0.4f),
                    start = Offset(point.x, paddingPx),
                    end = Offset(point.x, chartBottom + 6.dp.toPx()),
                    strokeWidth = 1f
                )

                // Exact week on the x axis, centered under the point
                val dateLabel = weekLabel(points[selected].weekStartDate)
                axisPaint.apply {
                    color = lineColor.toArgb()
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                val dateHalfWidth = axisPaint.measureText(dateLabel) / 2
                val dateX = point.x.coerceIn(dateHalfWidth, size.width - dateHalfWidth)
                drawContext.canvas.nativeCanvas.drawText(dateLabel, dateX, axisBaseline, axisPaint)

                // Value bubble (unchanged)
                val label = formatValue(valueOf(points[selected], metric), metric, currency)
                val textPaint = android.graphics.Paint().apply {
                    color = labelColor.toArgb()
                    textSize = 12.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                val bgPaint = android.graphics.Paint().apply {
                    color = surfaceColor.toArgb()
                }
                val textWidth = textPaint.measureText(label)
                val labelY = (point.y - 16.dp.toPx()).coerceAtLeast(paddingPx + 14.sp.toPx())

                drawContext.canvas.nativeCanvas.apply {
                    drawRoundRect(
                        point.x - textWidth / 2 - 8.dp.toPx(),
                        labelY - 14.sp.toPx(),
                        point.x + textWidth / 2 + 8.dp.toPx(),
                        labelY + 4.dp.toPx(),
                        8f, 8f, bgPaint
                    )
                    drawText(label, point.x, labelY, textPaint)
                }
            }
        }
    }
}

private fun nearestIndex(x: Float, count: Int, canvasWidth: Int, padding: Float): Int {
    if (count <= 1) return 0
    val step = (canvasWidth - padding * 2) / (count - 1)
    return ((x - padding) / step).roundToInt().coerceIn(0, count - 1)
}

@Composable
private fun CategoryPieChart(
    breakdown: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val colors = listOf(
        Color(0xFFE91E63), Color(0xFF2196F3), Color(0xFF4CAF50),
        Color(0xFFFF9800), Color(0xFF9C27B0), Color(0xFF607D8B)
    )
    val total = breakdown.sumOf { it.second }.takeIf { it > 0 } ?: 1.0

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(vertical = 8.dp)
        ) {
            var startAngle = -90f
            val diameter = minOf(size.width, size.height)
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f
            )
            breakdown.forEachIndexed { index, (_, value) ->
                val sweep = (value / total * 360.0).toFloat()
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = androidx.compose.ui.geometry.Size(diameter, diameter)
                )
                startAngle += sweep
            }
        }


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            breakdown.forEachIndexed { index, (category, value) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(colors[index % colors.size], CircleShape)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = category,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${String.format("%.0f", value / total * 100)}%",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}