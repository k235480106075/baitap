package com.visinhvien.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.visinhvien.app.domain.BudgetLevel
import com.visinhvien.app.domain.BudgetStatus
import com.visinhvien.app.domain.TransactionFormatters
import com.visinhvien.app.ui.theme.CardSurface
import com.visinhvien.app.ui.theme.ExpenseContainer
import com.visinhvien.app.ui.theme.ExpenseRed
import com.visinhvien.app.ui.theme.GreenPrimary
import com.visinhvien.app.ui.theme.IncomeContainer
import com.visinhvien.app.ui.theme.IncomeGreen
import com.visinhvien.app.ui.theme.OutlineSubtle
import com.visinhvien.app.ui.theme.TextPrimary
import com.visinhvien.app.ui.theme.TextSecondary
import com.visinhvien.app.ui.theme.WarningAmber
import com.visinhvien.app.ui.theme.WarningContainer

fun budgetBarColor(level: BudgetLevel): Color = when (level) {
    BudgetLevel.NORMAL -> IncomeGreen
    BudgetLevel.WARNING -> WarningAmber
    BudgetLevel.EXCEEDED -> ExpenseRed
    BudgetLevel.NOT_SET -> OutlineSubtle
}

fun budgetBadgeBackground(level: BudgetLevel): Color = when (level) {
    BudgetLevel.NORMAL -> IncomeContainer
    BudgetLevel.WARNING -> WarningContainer
    BudgetLevel.EXCEEDED -> ExpenseContainer
    BudgetLevel.NOT_SET -> OutlineSubtle
}

@Composable
fun BudgetProgressCard(
    budgetStatus: BudgetStatus,
    onConfigureBudget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val barColor = budgetBarColor(budgetStatus.level)
    val badgeBg = budgetBadgeBackground(budgetStatus.level)
    val animatedProgress by animateFloatAsState(
        targetValue = budgetStatus.progress,
        animationSpec = tween(durationMillis = 450),
        label = "budgetProgress"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hạn mức chi tháng này",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                if (budgetStatus.isSet) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${budgetStatus.percentage}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    }
                } else {
                    TextButton(onClick = onConfigureBudget) {
                        Text(
                            text = "Đặt ngay",
                            color = GreenPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (!budgetStatus.isSet) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Bạn chưa đặt hạn mức chi hàng tháng. Vào mục Cài đặt để theo dõi và nhận cảnh báo khi sắp vượt chi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(OutlineSubtle)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = animatedProgress)
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(barColor)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Đã chi: ${TransactionFormatters.formatVnd(budgetStatus.spent)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Hạn mức: ${TransactionFormatters.formatVnd(budgetStatus.limit)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                val statusMessage = when (budgetStatus.level) {
                    BudgetLevel.NORMAL -> "Còn lại ${TransactionFormatters.formatVnd(budgetStatus.remaining)} để chi tiêu an toàn."
                    BudgetLevel.WARNING -> "Sắp đạt hạn mức! Còn lại ${TransactionFormatters.formatVnd(budgetStatus.remaining)}."
                    BudgetLevel.EXCEEDED -> {
                        if (budgetStatus.exceeded > 0L) {
                            "Đã vượt hạn mức ${TransactionFormatters.formatVnd(budgetStatus.exceeded)}."
                        } else {
                            "Đã chạm đúng 100% hạn mức tháng này."
                        }
                    }
                    BudgetLevel.NOT_SET -> ""
                }
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = barColor
                )
            }
        }
    }
}
