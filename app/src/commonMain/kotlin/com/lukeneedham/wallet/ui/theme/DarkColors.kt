package com.lukeneedham.wallet.ui.theme

import androidx.compose.ui.graphics.Color

internal val DarkColors = AppThemeValues.Colors(
    background = Color(0xFF0F1114),
    card = Color(0xFF1B1E23),
    border = Color(0xFF434750),
    text = AppThemeValues.Colors.Text(
        primary = Color(0xFFE2E2E9),
        secondary = Color(0xFFB4B7C2),
    ),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFFAFC6FF),
        text = Color(0xFF0B2A66),
    ),
    badge = AppThemeValues.Colors.Badge(
        background = Color(0xFF2B4378),
        text = Color(0xFFDCE5FF),
    ),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFFFB4AB),
        warning = Color(0xFFE6C34A),
    ),
)
