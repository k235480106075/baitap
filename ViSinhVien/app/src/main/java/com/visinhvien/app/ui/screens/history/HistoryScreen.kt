package com.visinhvien.app.ui.screens.history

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.visinhvien.app.data.local.TransactionEntity
import com.visinhvien.app.domain.TransactionFormatters
import com.visinhvien.app.ui.components.FullscreenImageDialog
import com.visinhvien.app.ui.components.MonthSelector
import com.visinhvien.app.ui.components.TransactionRow
import com.visinhvien.app.ui.theme.CardSurface
import com.visinhvien.app.ui.theme.ExpenseRed
import com.visinhvien.app.ui.theme.GreenLightContainer
import com.visinhvien.app.ui.theme.GreenPrimary
import com.visinhvien.app.ui.theme.IncomeGreen
import com.visinhvien.app.ui.theme.TextPrimary
import com.visinhvien.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onEditTransaction: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Lịch sử giao dịch",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
        }

        item {
            MonthSelector(
                selectedMonth = state.selectedMonth,
                onPreviousMonth = viewModel::previousMonth,
                onNextMonth = viewModel::nextMonth
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Thu trong tháng", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = TransactionFormatters.formatVnd(state.monthIncome),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = IncomeGreen
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Chi trong tháng", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = TransactionFormatters.formatVnd(state.monthExpense),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ExpenseRed
                        )
                    }
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HistoryFilter.entries.forEach { filter ->
                    val selected = state.selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setFilter(filter) },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenLightContainer,
                            selectedLabelColor = GreenPrimary
                        )
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Vuốt trái để xóa",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        if (state.groups.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Không có giao dịch trong ${TransactionFormatters.formatMonth(state.selectedMonth).lowercase()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Thử chuyển tháng khác hoặc nhấn + để thêm mới.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            state.groups.forEach { group ->
                item(key = "header_${group.epochDay}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = TransactionFormatters.formatDateHeader(group.epochDay),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary
                        )
                        val netColor = if (group.net >= 0L) IncomeGreen else ExpenseRed
                        Text(
                            text = TransactionFormatters.formatSignedVnd(group.net, group.net >= 0L),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = netColor
                        )
                    }
                }

                items(
                    items = group.transactions,
                    key = { it.id }
                ) { transaction ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                transactionToDelete = transaction
                            }
                            // Trả về false để item giữ nguyên vị trí cho tới khi người dùng xác nhận xóa.
                            false
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = true,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ExpenseRed)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Xóa",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Xóa giao dịch",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    ) {
                        TransactionRow(
                            transaction = transaction,
                            showDate = false,
                            onClick = { onEditTransaction(transaction.id) },
                            onThumbnailClick = { path -> previewImagePath = path }
                        )
                    }
                }
            }
        }
    }

    transactionToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = { Text("Xác nhận xóa giao dịch") },
            text = {
                val hasPhotoNote = if (!item.imagePath.isNullOrBlank()) {
                    " Ảnh hóa đơn đính kèm cũng sẽ bị xóa khỏi thiết bị."
                } else {
                    ""
                }
                Text(
                    "Bạn có chắc muốn xóa khoản ${item.transactionType.label.lowercase()} " +
                        "\"${item.category.label}\" (${TransactionFormatters.formatVnd(item.amount)})?$hasPhotoNote"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(item)
                        transactionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
                ) {
                    Text("Xóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text("Hủy", color = TextSecondary)
                }
            }
        )
    }

    previewImagePath?.let { path ->
        FullscreenImageDialog(
            imagePath = path,
            onDismiss = { previewImagePath = null }
        )
    }
}
