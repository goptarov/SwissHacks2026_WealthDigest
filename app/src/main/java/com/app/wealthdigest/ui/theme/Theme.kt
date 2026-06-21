package com.app.wealthdigest.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val JuliusBaerColorScheme = darkColorScheme(
    primary            = GoldPrimary,
    onPrimary          = NavyDeep,
    primaryContainer   = GoldDark,
    onPrimaryContainer = GoldLight,
    secondary          = NavyElevated,
    onSecondary        = TextPrimary,
    background         = NavyDeep,
    onBackground       = TextPrimary,
    surface            = NavySurface,
    onSurface          = TextPrimary,
    surfaceVariant     = NavyCard,
    onSurfaceVariant   = TextSecondary,
    outline            = BorderSubtle,
    error              = NegativeRed,
    onError            = TextPrimary,
)

@Composable
fun WealthDigestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JuliusBaerColorScheme,
        typography  = Typography,
        content     = content,
    )
}
