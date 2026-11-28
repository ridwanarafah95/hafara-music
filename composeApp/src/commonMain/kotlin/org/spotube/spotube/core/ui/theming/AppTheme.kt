/*
 * Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.spotube.spotube.core.ui.theming

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import spotube.composeapp.generated.resources.Res
import spotube.composeapp.generated.resources.plus_jakarta_sans_regular
import spotube.composeapp.generated.resources.plus_jakarta_sans_medium
import spotube.composeapp.generated.resources.plus_jakarta_sans_semibold
import spotube.composeapp.generated.resources.plus_jakarta_sans_bold
import spotube.composeapp.generated.resources.plus_jakarta_sans_extrabold

import org.spotube.spotube.modules.settings.Theme
import org.spotube.spotube.modules.settings.UserSettings
import org.spotube.millennium.composables.MillenniumModalBottomSheetTheme
import org.spotube.millennium.composables.MillenniumTooltipHost
import org.spotube.millennium.composables.MillenniumTopAppBarTheme
import org.spotube.millennium.composables.MillenniumTopAppBarThemeProperties
import org.spotube.millennium.composables.defaultMillenniumModalBottomSheetTheme
import org.spotube.millennium.composables.defaultMillenniumTopAppBarTheme
import org.spotube.millennium.theme.MillenniumColors
import org.spotube.millennium.theme.MillenniumDarkThemeComponents
import org.spotube.millennium.theme.MillenniumLightThemeComponents
import org.spotube.millennium.theme.MillenniumPalette
import org.spotube.millennium.theme.MillenniumTheme
import org.spotube.millennium.theme.MillenniumThemeConfig

/**
 * Semantic color roles used across the app, resolved from the active Millennium palette.
 *
 * This is not a second palette: every role is derived from [MillenniumColors], so the
 * whole app follows the selected Millennium accent family and light/dark appearance.
 */
@Immutable
data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val outline: Color,
    val outlineVariant: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val scrim: Color
)

/** Maps Millennium's semantic palette onto the app's role names. */
fun appColorsFrom(m: MillenniumColors): AppColors = AppColors(
    primary = m.accent,
    onPrimary = m.onAccent,
    primaryContainer = m.raised,
    onPrimaryContainer = m.text,
    secondary = m.accent,
    onSecondary = m.onAccent,
    secondaryContainer = m.raised,
    onSecondaryContainer = m.text,
    tertiaryContainer = m.raised,
    onTertiaryContainer = m.text,
    background = m.background,
    onBackground = m.text,
    surface = m.surface,
    onSurface = m.text,
    surfaceVariant = m.inset,
    onSurfaceVariant = m.muted,
    surfaceContainer = m.surface,
    surfaceContainerHigh = m.raised,
    surfaceContainerHighest = m.raised,
    inverseSurface = m.text,
    inverseOnSurface = m.background,
    outline = m.border,
    outlineVariant = m.border,
    error = m.danger,
    onError = m.background,
    errorContainer = m.danger.copy(alpha = 0.16f),
    onErrorContainer = m.danger,
    scrim = m.scrim
)

/** Named text styles used by the app, independent of Material typography. */
@Immutable
data class AppTypography(
    val displaySmall: TextStyle,
    val headlineLarge: TextStyle,
    val headlineMedium: TextStyle,
    val headlineSmall: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val titleSmall: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val labelLarge: TextStyle,
    val labelMedium: TextStyle,
    val labelSmall: TextStyle
)

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal
): TextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight
)

val AppDefaultTypography = AppTypography(
    displaySmall = style(36, 44),
    headlineLarge = style(32, 40),
    headlineMedium = style(28, 36),
    headlineSmall = style(24, 32),
    titleLarge = style(22, 28, FontWeight.Medium),
    titleMedium = style(16, 24, FontWeight.Medium),
    titleSmall = style(14, 20, FontWeight.Medium),
    bodyLarge = style(16, 24),
    bodyMedium = style(14, 20),
    bodySmall = style(12, 16),
    labelLarge = style(14, 20, FontWeight.Medium),
    labelMedium = style(12, 16, FontWeight.Medium),
    labelSmall = style(11, 16, FontWeight.Medium)
)

/** Corner shapes used by the app. */
@Immutable
data class AppShapes(
    val small: Shape,
    val medium: Shape,
    val large: Shape
)

val AppDefaultShapes = AppShapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

val LocalAppColors =
    staticCompositionLocalOf { appColorsFrom(org.spotube.millennium.theme.MillenniumLightColors) }
val LocalAppTypography = staticCompositionLocalOf { AppDefaultTypography }
val LocalAppShapes = staticCompositionLocalOf { AppDefaultShapes }

/** Reads the active app theme tokens, all backed by Millennium. */
object AppTheme {
    val colors: AppColors @Composable get() = LocalAppColors.current
    val typography: AppTypography @Composable get() = LocalAppTypography.current
    val shapes: AppShapes @Composable get() = LocalAppShapes.current
}

/**
 * The app's single source of truth for colour.
 *
 * Installs [MillenniumTheme] with the user's selected [UserSettings.palette] and light/dark
 * [UserSettings.theme], then derives the app's semantic [AppColors], [AppTypography] and
 * [AppShapes] tokens from the active Millennium theme.
 */
@Composable
fun SpotubeTheme(
    settings: UserSettings,
    content: @Composable () -> Unit
) {
    val isDarkTheme = when (settings.theme) {
        Theme.LIGHT -> false
        Theme.DARK -> true
        Theme.SYSTEM -> isSystemDarkTheme()
    }
    val palette: MillenniumPalette = settings.palette

    // Hafara: one bundled font everywhere so phones with a custom system font look the same.
    val hafaraFont = FontFamily(
        Font(Res.font.plus_jakarta_sans_regular, FontWeight.Normal),
        Font(Res.font.plus_jakarta_sans_medium, FontWeight.Medium),
        Font(Res.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
        Font(Res.font.plus_jakarta_sans_bold, FontWeight.Bold),
        Font(Res.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
    )
    val typography = remember(hafaraFont) { AppDefaultTypography.withFont(hafaraFont) }

    val darkTheme = MillenniumDarkThemeComponents.let {
        it.copy(
            textTheme = it.textTheme.withFont(hafaraFont),
            textFieldTheme = it.textFieldTheme.hafara(hafaraFont, flat = true)
        )
    }
    val lightTheme = MillenniumLightThemeComponents.let {
        it.copy(
            textTheme = it.textTheme.withFont(hafaraFont),
            textFieldTheme = it.textFieldTheme.hafara(hafaraFont, flat = false)
        )
    }

    MillenniumTheme(
        dark = isDarkTheme,
        config = MillenniumThemeConfig(
            colorSchemes = HafaraColorSchemes,
            palette = palette,
            dark = darkTheme.copy(
                topAppBarTheme = MillenniumTopAppBarTheme(
                    properties = darkTheme.topAppBarTheme.properties.copy(
                        separatorColor = Color.Transparent
                    )
                ),
                modalBottomSheetTheme = compactModalBottomSheetTheme()
            ),
            light = lightTheme.copy(
                topAppBarTheme = MillenniumTopAppBarTheme(
                    properties = lightTheme.topAppBarTheme.properties.copy(
                        separatorColor = Color.Transparent
                    )
                ),
                modalBottomSheetTheme = compactModalBottomSheetTheme()
            )
        )
    ) {
        val colors = appColorsFrom(MillenniumTheme.colors)
        MillenniumTooltipHost {
            CompositionLocalProvider(
                com.composeunstyled.LocalTextStyle provides
                    com.composeunstyled.LocalTextStyle.current.copy(fontFamily = hafaraFont),
                LocalAppColors provides colors,
                LocalAppTypography provides typography,
                LocalAppShapes provides AppDefaultShapes,
                content = content
            )
        }
    }
}

/**
 * Hafara Music palette (matches the "Vinyl Play" logo): night-violet surfaces, cyan accent
 * fading to violet. Replaces the default Blue light/dark schemes; Orange/Lime stay as-is.
 */
private val HafaraColorSchemes: org.spotube.millennium.theme.MillenniumColorSchemes =
    org.spotube.millennium.theme.MillenniumColorSchemes().let { base ->
        base.copy(
            light = base.light.copy(
                accent = Color(0xFF0FB5A8),
                accentTop = Color(0xFF14C2B4),
                accentBottom = Color(0xFF0FB5A8),
                onAccent = Color(0xFFFFFFFF)
            ),
            dark = base.dark.copy(
                // Hafara 2.0: ink-black with a cool tint, flat mint accent (no gradient).
                background = Color(0xFF0D1113),
                surface = Color(0xFF151B1E),
                raised = Color(0xFF1B2327),
                inset = Color(0xFF090C0E),
                border = Color(0xFF252E33),
                accent = Color(0xFF2EE6D6),
                accentTop = Color(0xFF2EE6D6),
                accentBottom = Color(0xFF2EE6D6),
                onAccent = Color(0xFF06201E)
            )
        )
    }

private fun AppTypography.withFont(f: FontFamily): AppTypography = copy(
    displaySmall = displaySmall.copy(fontFamily = f),
    headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f),
    headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f),
    titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f),
    bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f),
    bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f),
    labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f)
)

private fun org.spotube.millennium.composables.MillenniumTextThemeProperties.withFont(f: FontFamily) = copy(
    body = body.copy(fontFamily = f),
    label = label.copy(fontFamily = f),
    button = button.copy(fontFamily = f),
    title = title.copy(fontFamily = f),
    headline = headline.copy(fontFamily = f),
    caption = caption.copy(fontFamily = f),
    avatar = avatar.copy(fontFamily = f)
)

private fun org.spotube.millennium.composables.MillenniumTextTheme.withFont(f: FontFamily) = copy(
    states = org.spotube.millennium.theme.MillenniumControlStateProperty(
        states.default.withFont(f), states.hovered.withFont(f), states.focused.withFont(f),
        states.pressed.withFont(f), states.disabled.withFont(f), states.selected.withFont(f),
        states.error.withFont(f)
    )
)

/** Hafara: bundled font in text fields; in dark mode a flat filled box with no glow or rim. */
private fun org.spotube.millennium.composables.MillenniumTextFieldTheme.hafara(
    f: FontFamily,
    flat: Boolean
): org.spotube.millennium.composables.MillenniumTextFieldTheme {
    fun org.spotube.millennium.composables.MillenniumTextFieldThemeProperties.fix(focused: Boolean) =
        copy(
            textStyle = textStyle.copy(fontFamily = f),
            labelStyle = labelStyle.copy(fontFamily = f),
            placeholderStyle = placeholderStyle.copy(fontFamily = f),
            errorStyle = errorStyle.copy(fontFamily = f)
        ).let {
            if (!flat) it else it.copy(
                background = androidx.compose.ui.graphics.SolidColor(Color(0xFF1B2327)),
                shape = RoundedCornerShape(12.dp),
                borderColor = if (focused) Color(0xFF3A474D) else Color.Transparent,
                insetShadeColor = Color.Transparent,
                innerGlowColor = Color.Transparent,
                bottomRimColor = Color.Transparent
            )
        }
    return copy(
        states = org.spotube.millennium.theme.MillenniumControlStateProperty(
            states.default.fix(false), states.hovered.fix(false), states.focused.fix(true),
            states.pressed.fix(true), states.disabled.fix(false), states.selected.fix(true),
            states.error.fix(false)
        )
    )
}

/** Library default is 24dp padding + 16dp spacing, which is far too roomy on phones. */
private fun compactModalBottomSheetTheme(): MillenniumModalBottomSheetTheme {
    val padding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
    fun org.spotube.millennium.composables.MillenniumModalBottomSheetThemeProperties.compact() =
        copy(contentPadding = padding, contentSpacing = 8.dp)
    val states = defaultMillenniumModalBottomSheetTheme().states
    return MillenniumModalBottomSheetTheme(
        states = org.spotube.millennium.theme.MillenniumControlStateProperty(
            default = states.default.compact(),
            hovered = states.hovered.compact(),
            focused = states.focused.compact(),
            pressed = states.pressed.compact(),
            disabled = states.disabled.compact(),
            selected = states.selected.compact(),
            error = states.error.compact()))
}

/** Whether the active Millennium appearance is light. */
@Composable
fun isLightAppearance(): Boolean = MillenniumTheme.colors.background.luminance() > 0.5f
