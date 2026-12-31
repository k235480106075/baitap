package com.visinhvien.app.ui.screens.add_edit

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.visinhvien.app.data.model.Category
import com.visinhvien.app.data.model.TransactionType
import com.visinhvien.app.domain.BudgetLevel
import com.visinhvien.app.domain.TransactionFormatters
import com.visinhvien.app.ui.components.FullscreenImageDialog
import com.visinhvien.app.ui.components.LocalReceiptImage
import com.visinhvien.app.ui.theme.AppBackground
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: AddEditViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDatePicker by remember { mutableStateOf(false) }
    var previewImagePath by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        viewModel.onCameraCaptureResult(success)
    }

    fun launchCamera() {
        try {
            val uri = viewModel.prepareCameraCaptureUri()
            takePictureLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            scope.launch {
                snackbarHostState.showSnackbar("Thiết bị không có ứng dụng camera.")
            }
        } catch (_: Exception) {
            scope.launch {
                snackbarHostState.showSnackbar("Không thể mở camera. Vui lòng thử lại.")
            }
        }
    }

    LaunchedEffect(state.saveCompleted) {
        if (state.saveCompleted) {
            onNavigateBack()
        }
    }

    Scaffold(
        containerColor = AppBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (state.isEditing) "Sửa giao dịch" else "Thêm giao dịch",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppBackground)
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GreenPrimary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Chọn Thu / Chi
            TypeToggle(
                selectedType = state.type,
                onSelectType = viewModel::onTypeChange
            )

            // Nhập số tiền
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Số tiền (VND)",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.amountDigits,
                        onValueChange = viewModel::onAmountInputChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ví dụ: 35000") },
                        suffix = { Text("đ", fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        isError = state.amountError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        supportingText = {
                            if (state.amountError != null) {
                                Text(text = state.amountError!!, color = ExpenseRed)
                            } else if (state.amountDigits.isNotEmpty()) {
                                Text(
                                    text = "Hiển thị: ${TransactionFormatters.formatGroupingDigits(state.amountDigits)} đ",
                                    color = if (state.type == TransactionType.INCOME) IncomeGreen else ExpenseRed,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val suggestions = if (state.type == TransactionType.EXPENSE) {
                            listOf(15_000L to "15k", 35_000L to "35k", 50_000L to "50k", 100_000L to "100k", 200_000L to "200k")
                        } else {
                            listOf(200_000L to "200k", 500_000L to "500k", 1_000_000L to "1tr", 2_000_000L to "2tr", 3_000_000L to "3tr")
                        }
                        suggestions.forEach { (value, label) ->
                            AssistChip(
                                onClick = { viewModel.onQuickAmountSelected(value) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            // Chọn danh mục
            Card(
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
                            text = "Danh mục",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        if (state.categoryError != null) {
                            Text(
                                text = state.categoryError!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = ExpenseRed
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    CategoryGrid(
                        categories = Category.forType(state.type),
                        selectedCategoryId = state.selectedCategoryId,
                        onSelectCategory = viewModel::onCategorySelected
                    )
                }
            }

            // Chọn ngày & ghi chú
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ngày giao dịch",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OutlineSubtle),
                        color = CardSurface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = "Chọn ngày",
                                tint = GreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = TransactionFormatters.formatDate(state.dateEpochDay),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ghi chú (không bắt buộc)") },
                        placeholder = { Text("Ví dụ: Cơm trưa căn tin...") },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            // Ảnh hóa đơn (chỉ dành cho khoản Chi)
            if (state.type == TransactionType.EXPENSE) {
                ReceiptPhotoCard(
                    imagePath = state.displayedImagePath,
                    onCaptureClick = ::launchCamera,
                    onRemoveClick = viewModel::onRemovePhoto,
                    onPreviewClick = { path -> previewImagePath = path }
                )
            }

            Button(
                onClick = viewModel::save,
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (state.isEditing) "Lưu thay đổi" else "Lưu giao dịch",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = TransactionFormatters.epochDayToUtcMillis(state.dateEpochDay)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.onDateSelected(TransactionFormatters.utcMillisToEpochDay(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Chọn", color = GreenPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Hủy", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    state.budgetWarning?.let { warning ->
        val isExceeded = warning.level == BudgetLevel.EXCEEDED
        val accentColor = if (isExceeded) ExpenseRed else WarningAmber
        val title = if (isExceeded) {
            if (warning.exceeded > 0L) "Cảnh báo vượt hạn mức!" else "Đã chạm 100% hạn mức!"
        } else {
            "Cảnh báo sắp đạt hạn mức!"
        }
        val remainingOrExceeded = if (isExceeded) {
            "Số tiền vượt hạn mức: ${TransactionFormatters.formatVnd(warning.exceeded)}"
        } else {
            "Số tiền còn lại: ${TransactionFormatters.formatVnd(warning.remaining)}"
        }

        AlertDialog(
            onDismissRequest = viewModel::dismissWarningAndFinish,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = title,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Chi tiêu ${TransactionFormatters.formatMonth(state.warningMonth)} đã đạt ${warning.percentage}% hạn mức.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Tổng đã chi: ${TransactionFormatters.formatVnd(warning.spent)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Hạn mức tháng: ${TransactionFormatters.formatVnd(warning.limit)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = remainingOrExceeded,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = viewModel::dismissWarningAndFinish,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Text("Đã hiểu")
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

@Composable
private fun TypeToggle(
    selectedType: TransactionType,
    onSelectType: (TransactionType) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEach { type ->
                val selected = selectedType == type
                val activeBg = if (type == TransactionType.INCOME) IncomeContainer else ExpenseContainer
                val activeColor = if (type == TransactionType.INCOME) IncomeGreen else ExpenseRed
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) activeBg else Color.Transparent)
                        .clickable { onSelectType(type) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) activeColor else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryGrid(
    categories: List<Category>,
    selectedCategoryId: String?,
    onSelectCategory: (String) -> Unit
) {
    val rows = categories.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { category ->
                    val selected = category.id == selectedCategoryId
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectCategory(category.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) category.containerColor else AppBackground,
                        border = if (selected) BorderStroke(1.5.dp, category.color) else null
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) Color.White else category.containerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = category.label,
                                    tint = category.color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) category.color else TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ReceiptPhotoCard(
    imagePath: String?,
    onCaptureClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onPreviewClick: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ảnh hóa đơn (không bắt buộc)",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )

            if (imagePath.isNullOrBlank()) {
                OutlinedButton(
                    onClick = onCaptureClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = GreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Chụp ảnh hóa đơn",
                        color = GreenPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            } else {
                LocalReceiptImage(
                    path = imagePath,
                    contentDescription = "Xem trước ảnh hóa đơn",
                    maxSizePx = 1024,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPreviewClick(imagePath) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCaptureClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = null,
                            tint = GreenPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chụp lại", color = GreenPrimary)
                    }
                    OutlinedButton(
                        onClick = onRemoveClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = ExpenseRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Xóa ảnh", color = ExpenseRed)
                    }
                }
            }
        }
    }
}
