package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriorityLowFg
import com.example.ui.theme.PriorityMediumFg
import com.example.ui.theme.RoyalBlue600
import com.example.ui.theme.SkyBlue300
import com.example.ui.theme.SkyBlue400
import com.example.viewmodel.DayStudyPoint
import kotlin.math.max

@Composable
fun StudyProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    strokeWidth: Dp = 9.dp,
    trackColor: Color = MaterialTheme.colorScheme.primaryContainer,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    centerContent: @Composable () -> Unit = {},
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "ring_progress",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke,
            )
            if (animatedProgress > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(progressColor, SkyBlue400, progressColor)),
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    style = stroke,
                )
            }
        }
        centerContent()
    }
}

@Composable
fun WeeklyStudyBarChart(
    points: List<DayStudyPoint>,
    dailyTargetMinutes: Int,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 156.dp,
) {
    val activeColor = RoyalBlue600
    val inactiveColor = SkyBlue300
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val targetLineColor = MaterialTheme.colorScheme.outline
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    val maxVal = max(
        points.maxOfOrNull { it.minutes } ?: 0,
        dailyTargetMinutes.coerceAtLeast(60),
    ).coerceAtLeast(60)

    Column(modifier = modifier.fillMaxWidth()) {
        // Minute labels row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEachIndexed { idx, point ->
                val isToday = idx == points.lastIndex
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (point.minutes > 0) "${point.minutes}m" else "-",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isToday) MaterialTheme.colorScheme.primary else textColor,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
        ) {
            if (points.isEmpty()) return@Canvas
            val slotWidth = size.width / points.size
            val barWidth = (slotWidth * 0.52f).coerceAtMost(28.dp.toPx())
            val chartBottom = size.height

            // Target line
            val targetRatio = (dailyTargetMinutes.toFloat() / maxVal).coerceIn(0f, 1f)
            val targetY = chartBottom * (1f - targetRatio)
            drawLine(
                color = targetLineColor,
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
            )

            points.forEachIndexed { index, point ->
                val xCenter = slotWidth * index + slotWidth / 2f
                val left = xCenter - barWidth / 2f

                // Track background pill
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barWidth, chartBottom),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                )

                val ratio = (point.minutes.toFloat() / maxVal).coerceIn(0f, 1f)
                val barHeight = (chartBottom * ratio).coerceAtLeast(if (point.minutes > 0) 8.dp.toPx() else 0f)
                val isToday = index == points.lastIndex
                if (barHeight > 0f) {
                    drawRoundRect(
                        brush = if (isToday) {
                            Brush.verticalGradient(listOf(SkyBlue400, activeColor))
                        } else {
                            Brush.verticalGradient(listOf(inactiveColor, inactiveColor.copy(alpha = 0.72f)))
                        },
                        topLeft = Offset(left, chartBottom - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEachIndexed { idx, point ->
                val isToday = idx == points.lastIndex
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(
                        text = point.dayLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (isToday) MaterialTheme.colorScheme.primary else textColor,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Garis putus-putus = target harian ${dailyTargetMinutes} menit",
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

@Composable
fun TaskBreakdownDonut(
    completed: Int,
    inProgress: Int,
    notStarted: Int,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
) {
    val total = (completed + inProgress + notStarted).coerceAtLeast(1)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val doneSweep = completed.toFloat() / total * 360f
    val progressSweep = inProgress.toFloat() / total * 360f
    val todoSweep = notStarted.toFloat() / total * 360f
    val percent = ((completed.toFloat() / total) * 100).toInt()

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke,
            )
            var start = -90f
            if (doneSweep > 0f) {
                drawArc(color = PriorityLowFg, startAngle = start, sweepAngle = doneSweep, useCenter = false, style = stroke)
                start += doneSweep
            }
            if (progressSweep > 0f) {
                drawArc(color = RoyalBlue600, startAngle = start, sweepAngle = progressSweep, useCenter = false, style = stroke)
                start += progressSweep
            }
            if (todoSweep > 0f) {
                drawArc(color = PriorityMediumFg.copy(alpha = 0.7f), startAngle = start, sweepAngle = todoSweep, useCenter = false, style = stroke)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Selesai",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
