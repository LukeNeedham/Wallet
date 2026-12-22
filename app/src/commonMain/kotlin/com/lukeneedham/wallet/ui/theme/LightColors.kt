package com.lukeneedham.wallet.ui.theme

import androidx.compose.ui.graphics.Color

internal val LightColors = AppThemeValues.Colors(
    background = Color(0xFFFFFFFF),
    card = Color(0xFFEEEEF3),
    border = Color(0xFF8A8A94),
    text = AppThemeValues.Colors.Text(
        primary = Color(0xFF1B1B1F),
        secondary = Color(0xFF5E5E68),
    ),
    accent = AppThemeValues.Colors.Accent(
        background = Color(0xFF3F51B5),
        text = Color(0xFFFFFFFF),
    ),
    status = AppThemeValues.Colors.Status(
        failed = Color(0xFFB3261E),
        warning = Color(0xFF8D6E00),
    ),
)
