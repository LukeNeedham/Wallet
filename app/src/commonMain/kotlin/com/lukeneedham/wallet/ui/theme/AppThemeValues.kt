package com.lukeneedham.wallet.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * What the theme holds, in groups: the [colors] and the [typefaces]. Read with `AppTheme.current`, so a colour is
 * `AppTheme.current.colors.background` and a typeface `AppTheme.current.typefaces.body`. No text styles: each composable sets its own size.
 */
@Immutable
data class AppThemeValues(
    val colors: Colors,
    val typefaces: Typefaces,
) {
    /**
     * Every colour the app uses, read as `AppTheme.current.colors`. A colour is named for what it is used for (`card`, `border`, `text`,
     * `accent.background`, `status.failed`), never for a Material slot (`surface`, `outline`, `onSurface`, `primary`, `error`): add a name
     * when a colour has a new meaning, and put two colours that belong together in a group (`accent.background` and `accent.text`).
     */
    @Immutable
    data class Colors(
        /** Behind every page. */
        val background: Color,
        /** Cards and sheets sitting on the [background]. */
        val card: Color,
        /** Outlines of cards and buttons, and dividers. */
        val border: Color,
        val text: Text,
        val accent: Accent,
        val badge: Badge,
        val status: Status,
    ) {
        @Immutable
        data class Text(
            /** The text on the [background] and on a [card]. */
            val primary: Color,
            /** Less important text on the [background] and on a [card]: dates, hints. */
            val secondary: Color,
        )

        @Immutable
        data class Accent(
            /** The brand colour: selected things and the main button. */
            val background: Color,
            /** Text and icons on the [Accent.background]. */
            val text: Color,
        )

        @Immutable
        data class Badge(
            /** The tinted block that holds the day of a ticket. */
            val background: Color,
            /** The month and the day on the [Badge.background]. */
            val text: Color,
        )

        @Immutable
        data class Status(
            /** Broken, and error text. */
            val failed: Color,
            /** Needs attention, but nothing is broken. */
            val warning: Color,
        )
    }

    /**
     * Every typeface the app uses, read as `AppTheme.current.typefaces`. A typeface is named for what it is used for (`body`, `title`, `poem`),
     * without `font` or `family` in the name. An app with one typeface has one field, `body`: add a field when a text gets its own typeface.
     */
    @Immutable
    data class Typefaces(
        /** All text. */
        val body: FontFamily,
    )
}
