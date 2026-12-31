package com.visinhvien.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.visinhvien.app.data.model.Category
import com.visinhvien.app.domain.TransactionFormatters
import com.visinhvien.app.ui.theme.ExpenseRed
import com.visinhvien.app.ui.theme.IncomeGreen
import com.visinhvien.app.ui.theme.OutlineSubtle
import com.visinhvien.app.ui.theme.TextPrimary
import com.visinhvien.app.ui.theme.TextSecondary

data class CategoryBreakdown(
    val category: Category,
    val amount: Long,
    val percentage: Float
)

@Composable
fun ExpenseDonutChart(
    items: List<CategoryBreakdown>,
    totalExpense: Long,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(180.dp)) {
                val strokeWidth = 30.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                if (totalExpense <= 0L || items.isEmpty()) {
                    drawArc(
                        color = OutlineSubtle,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                } else {
                    var startAngle = -90f
                    val gapDegrees = if (items.size > 1) 2f else 0f
                    items.forEach { item ->
                        val rawSweep = (item.amount.toFloat() / totalExpense.toFloat()) * 360f
                        val sweep = (rawSweep - gapDegrees).coerceAtLeast(1f)
                        drawArc(
                            color = item.category.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        startAngle += rawSweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Tổng chi",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = TransactionFormatters.formatVnd(totalExpense),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseRed
                )
            }
        }

        if (items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items.forEach { item ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(item.category.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.category.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${(item.percentage * 100f).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                            Text(
                                text = TransactionFormatters.formatVnd(item.amount),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(OutlineSubtle)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(item.percentage.coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(item.category.color)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IncomeExpenseBarChart(
    totalIncome: Long,
    totalExpense: Long,
    modifier: Modifier = Modifier
) {
    val maxValue = maxOf(totalIncome, totalExpense, 1L).toFloat()
    val incomeFraction = (totalIncome.toFloat() / maxValue).coerceIn(0f, 1f)
    val expenseFraction = (totalExpense.toFloat() / maxValue).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            val baseLineY = size.height
            // Đường nền ngang
            drawLine(
                color = OutlineSubtle,
                start = Offset(0f, baseLineY),
                end = Offset(size.width, baseLineY),
                strokeWidth = 2.dp.toPx()
            )

            val barWidth = (size.width * 0.24f).coerceAtMost(72.dp.toPx())
            val maxBarHeight = size.height - 10.dp.toPx()
            val minVisibleHeight = 6.dp.toPx()

            val incomeHeight = if (totalIncome > 0) {
                (maxBarHeight * incomeFraction).coerceAtLeast(minVisibleHeight)
            } else 0f
            val expenseHeight = if (totalExpense > 0) {
                (maxBarHeight * expenseFraction).coerceAtLeast(minVisibleHeight)
            } else 0f

            val incomeX = size.width * 0.28f - barWidth / 2f
            val expenseX = size.width * 0.72f - barWidth / 2f

            if (incomeHeight > 0f) {
                drawRoundRect(
                    color = IncomeGreen,
                    topLeft = Offset(incomeX, baseLineY - incomeHeight),
                    size = Size(barWidth, incomeHeight),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )
            }
            if (expenseHeight > 0f) {
                drawRoundRect(
                    color = ExpenseRed,
                    topLeft = Offset(expenseX, baseLineY - expenseHeight),
                    size = Size(barWidth, expenseHeight),
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Tổng thu",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = TransactionFormatters.formatVnd(totalIncome),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = IncomeGreen
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Tổng chi",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = TransactionFormatters.formatVnd(totalExpense),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseRed
                )
            }
        }
    }
}
