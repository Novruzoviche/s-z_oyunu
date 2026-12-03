package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SozDunyasiColorScheme = darkColorScheme(
    primary = BakuGold,
    onPrimary = BakuNavyDeep,
    primaryContainer = BakuNavyElevated,
    onPrimaryContainer = BakuGoldLight,
    secondary = BakuGoldLight,
    onSecondary = BakuNavyDeep,
    background = BakuNavy,
    onBackground = BakuIvory,
    surface = BakuNavySurface,
    onSurface = BakuIvory,
    surfaceVariant = BakuNavyCard,
    onSurfaceVariant = BakuMuted,
    outline = BakuGoldSoft,
    error = BakuCrimson,
    onError = BakuIvory
)

@Composable
fun SozDunyasiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SozDunyasiColorScheme,
        typography = Typography,
        content = content
    )
}
