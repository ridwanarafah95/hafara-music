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

package org.spotube.spotube.modules.shell

import com.composeunstyled.LocalTextStyle
import com.composeunstyled.Text
import org.spotube.millennium.composables.MillenniumBottomNavigationBar
import org.spotube.millennium.composables.MillenniumBottomNavigationItem
import org.spotube.millennium.composables.MillenniumIcon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import org.spotube.millennium.composables.MillenniumBottomNavigationBarTheme
import org.spotube.millennium.composables.MillenniumBottomNavigationBarThemeProperties
import org.spotube.millennium.composables.MillenniumBottomNavigationItemThemeProperties
import org.spotube.millennium.composables.defaultMillenniumBottomNavigationBarTheme
import org.spotube.millennium.theme.MillenniumControlStateProperty
import org.spotube.millennium.theme.MillenniumTheme
import androidx.compose.ui.Modifier
import org.spotube.spotube.NavigationItem
import org.jetbrains.compose.resources.stringResource
import org.spotube.spotube.bottombarTabs
import org.spotube.spotube.core.navigation.NavigationState
import org.spotube.spotube.core.navigation.Navigator
import org.spotube.spotube.core.navigation.Routes
import org.spotube.spotube.modules.downloads.DownloadBadgeIndicator

@Composable
fun AppBottombar(
    navigator: Navigator,
    navigationState: NavigationState,
    modifier: Modifier = Modifier,
    libraryBadge: @Composable () -> Unit = { DownloadBadgeIndicator() }
) {
    val navTheme = rememberHafaraBottomNavTheme()
    // Hafara: a short accent line slides (with a little spring) to the selected tab.
    val tabList = bottombarTabs.filterIsInstance<NavigationItem.Tab<*>>()
    val selectedIndex = tabList.indexOfFirst { it.route == navigationState.topLevelRoute }.coerceAtLeast(0)
    val indicator by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "tab-indicator")
    val accent = MillenniumTheme.colors.accent
    MillenniumBottomNavigationBar(
        modifier = modifier.background(MillenniumTheme.colors.background).drawWithContent {
            drawContent()
            if (tabList.isNotEmpty()) {
                val slot = size.width / tabList.size
                val w = 26.dp.toPx()
                val h = 3.dp.toPx()
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(slot * (indicator + 0.5f) - w / 2, 0f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h / 2))
            }
        },
        theme = navTheme
    ) {
        bottombarTabs.filterIsInstance<NavigationItem.Tab<*>>()
            .forEach { tab ->
                val selected = navigationState.topLevelRoute == tab.route
                val title = stringResource(tab.title)
                MillenniumBottomNavigationItem(
                    theme = navTheme,
                    selected = selected,
                    onClick = { navigator.navigate(tab.route) },
                    contentDescription = title,
                    icon = {
                        MillenniumIcon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = LocalTextStyle.current.color
                        )
                    },
                    label = { Text(title) },
                    badge = if (tab.route == Routes.Library) {
                        libraryBadge
                    } else {
                        null
                    }
                )
            }
    }
}

/**
 * Hafara (Spotify-like) bottom navigation: a flat bar that fades from transparent into the
 * page background, no pill/border/glow on items; the active tab is tinted with the accent.
 */
@Composable
private fun rememberHafaraBottomNavTheme(): MillenniumBottomNavigationBarTheme {
    val colors = MillenniumTheme.colors
    return remember(colors) {
        val base = defaultMillenniumBottomNavigationBarTheme()
        val clear = SolidColor(Color.Transparent)
        fun bar(p: MillenniumBottomNavigationBarThemeProperties) = p.copy(
            background = Brush.verticalGradient(
                listOf(colors.background.copy(alpha = 0.96f), colors.background)
            ),
            shape = RectangleShape,
            borderWidth = 0.dp,
            shadowElevation = 0.dp,
            innerGlowColor = Color.Transparent
        )
        fun item(p: MillenniumBottomNavigationItemThemeProperties, active: Boolean) = p.copy(
            background = clear,
            foreground = if (active) colors.accent else colors.muted,
            borderWidth = 0.dp,
            shadowElevation = 0.dp,
            innerGlowColor = Color.Transparent
        )
        val s = base.states
        val i = base.item
        MillenniumBottomNavigationBarTheme(
            MillenniumControlStateProperty(
                bar(s.default), bar(s.hovered), bar(s.focused), bar(s.pressed),
                bar(s.disabled), bar(s.selected), bar(s.error)
            ),
            MillenniumControlStateProperty(
                item(i.default, false), item(i.hovered, false), item(i.focused, false),
                item(i.pressed, false), item(i.disabled, false), item(i.selected, true),
                item(i.error, false)
            )
        )
    }
}
