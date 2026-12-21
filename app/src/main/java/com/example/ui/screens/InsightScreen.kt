package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.BarChartPoint
import com.example.domain.CategoryBreakdown
import com.example.domain.InsightSummary
import com.example.ui.components.GlassCard
import com.example.ui.components.MascotView
import com.example.ui.theme.LocalPokoColors
import com.example.ui.theme.tabular
import com.example.util.LocalIsEnglish
import com.example.util.LocalReduceMotion
import com.example.util.formatCompactRupiah
import com.example.util.formatRupiah
import kotlin.math.roundToInt

@Composable
fun InsightScreen(
    insight: InsightSummary,
    isWeekly: Boolean,
    onToggleWeekly: (Boolean) -> Unit,
) {
    val pokoColors = LocalPokoColors.current
    val isEnglish = LocalIsEnglish.current
    val bars = if (isWeekly) insight.weeklyBars else insight.monthlyBars

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "insight_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Poko Insight",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Ringkasan berbasis aturan sederhana (demo)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = isWeekly,
                        onClick = { onToggleWeekly(true) },
                        label = { Text(if (isEnglish) "Week" else "Minggu") },
                    )
                    FilterChip(
                        selected = !isWeekly,
                        onClick = { onToggleWeekly(false) },
                        label = { Text(if (isEnglish) "Month" else "Bulan") },
                    )
                }
            }
        }

        // Totals & comparison card
        item(key = "insight_totals") {
            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isWeekly) "Pengeluaran 7 Hari" else "Pengeluaran Bulan Ini",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = formatRupiah(insight.totalExpense),
                            style = MaterialTheme.typography.displayMedium.tabular().copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(8.dp))
                        val deltaPositive = insight.deltaPercent > 0
                        val badgeColor = if (deltaPositive) pokoColors.expense else pokoColors.income
                        Box(
                            modifier = Modifier
                                .background(badgeColor.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = when {
                                    insight.deltaPercent == 0 -> "Sama seperti bulan lalu"
                                    deltaPositive -> "Naik ${insight.deltaPercent}% vs bulan lalu"
                                    else -> "Turun ${kotlin.math.abs(insight.deltaPercent)}% vs bulan lalu"
                                },
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = badgeColor,
                            )
                        }
                    }
                    MascotView(mood = insight.mood, size = 76.dp)
                }
            }
        }

        // Animated Bar Chart
        item(key = "bar_chart") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isWeekly) "Aktivitas Harian" else "Aktivitas Mingguan",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.height(14.dp))
                AnimatedBarChart(
                    bars = bars,
                    primaryColor = MaterialTheme.colorScheme.primary,
                    accentColor = pokoColors.lime,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    bars.forEach { pt ->
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Animated Donut Chart & Category breakdown
        item(key = "donut_chart") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Distribusi Kategori",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(Modifier.height(14.dp))
                if (insight.categoryBreakdown.isEmpty()) {
                    Text(
                        text = "Belum ada pengeluaran pada periode ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.size(136.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            AnimatedDonutChart(
                                breakdown = insight.categoryBreakdown,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Text(
                                text = formatCompactRupiah(insight.totalExpense),
                                style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            insight.categoryBreakdown.take(5).forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(item.category.color),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = item.category.label(isEnglish),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Text(
                                        text = "${(item.percent * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "advice_header") {
            Text(
                text = "3 Saran dari Poko",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        items(insight.advices, key = { it.title }) { advice ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.Top) {
                    MascotView(mood = advice.mood, size = 50.dp, showSparkle = false)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = advice.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Box(
                                modifier = Modifier
                                    .background(pokoColors.lime.copy(alpha = 0.8f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = advice.tag,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = pokoColors.onLime,
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = advice.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedBarChart(
    bars: List<BarChartPoint>,
    primaryColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(bars, reduceMotion) {
        if (reduceMotion) {
            anim.snapTo(1f)
        } else {
            anim.snapTo(0f)
            anim.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
    }
    val maxAmount = (bars.maxOfOrNull { it.amount } ?: 1L).coerceAtLeast(1L)
    val maxIndex = bars.indexOfFirst { it.amount == maxAmount }

    Canvas(modifier = modifier) {
        if (bars.isEmpty()) return@Canvas
        val slotW = size.width / bars.size
        val barW = slotW * 0.56f
        bars.forEachIndexed { idx, pt ->
            val ratio = (pt.amount.toFloat() / maxAmount.toFloat()) * anim.value
            val bh = (ratio * (size.height - 16f)).coerceAtLeast(8f)
            val x = idx * slotW + (slotW - barW) / 2f
            val y = size.height - bh
            // Track
            drawRoundRect(
                color = primaryColor.copy(alpha = 0.08f),
                topLeft = Offset(x, 0f),
                size = Size(barW, size.height),
                cornerRadius = CornerRadius(24f, 24f),
            )
            // Filled bar
            drawRoundRect(
                color = if (idx == maxIndex && pt.amount > 0L) accentColor else primaryColor,
                topLeft = Offset(x, y),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(24f, 24f),
            )
        }
    }
}

@Composable
private fun AnimatedDonutChart(
    breakdown: List<CategoryBreakdown>,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val anim = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(breakdown, reduceMotion) {
        if (reduceMotion) {
            anim.snapTo(1f)
        } else {
            anim.snapTo(0f)
            anim.animateTo(1f, tween(750, easing = FastOutSlowInEasing))
        }
    }
    Canvas(modifier = modifier.padding(10.dp)) {
        var startAngle = -90f
        val stroke = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Butt)
        breakdown.forEach { item ->
            val sweep = (item.percent * 360f) * anim.value
            drawArc(
                color = item.category.color,
                startAngle = startAngle,
                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                useCenter = false,
                style = stroke,
            )
            startAngle += sweep
        }
    }
}
