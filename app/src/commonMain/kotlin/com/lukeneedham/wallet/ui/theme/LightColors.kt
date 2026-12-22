package com.lukeneedham.wallet.ui.theme

import androidx.compose.ui.graphics.Color

internal val LightColors = AppThemeValues.Colors(
    background = Color(0xFFF2F4FA),
    card = Color(0xFFFFFFFF),
    border = Color(0xFFC9CDD8),
    text = AppThemeValues.Colors.Text(
        primary = Color(0xFF191C20),
        secondary = Color(0xFF5A5E68),
    ),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFF3F5BA9),
        text = Color(0xFFFFFFFF),
    ),
    badge = AppThemeValues.Colors.Badge(
        background = Color(0xFFDCE5FF),
        text = Color(0xFF0B2A66),
    ),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFBA1A1A),
        warning = Color(0xFF8D6E00),
    ),
)
