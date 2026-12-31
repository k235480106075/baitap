package com.visinhvien.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GreenLightContainer,
    onPrimaryContainer = GreenOnContainer,
    secondary = IncomeGreen,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = TextPrimary,
    tertiary = WarningAmber,
    onTertiary = Color.White,
    tertiaryContainer = WarningContainer,
    onTertiaryContainer = TextPrimary,
    error = ExpenseRed,
    onError = Color.White,
    errorContainer = ExpenseContainer,
    onErrorContainer = ExpenseRed,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    outlineVariant = OutlineSubtle
)

@Composable
fun ViSinhVienTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = AppTypography,
        content = content
    )
}
