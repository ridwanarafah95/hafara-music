/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.settings.sections

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composeunstyled.Text
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.millennium.composables.MillenniumButtonStyle
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.modules.plugin.MetadataAuthViewModel
import org.spotube.spotube.modules.settings.components.SettingCardItem
import org.spotube.spotube.resources.iconsax.Iconsax
import org.spotube.spotube.resources.iconsax.IconsaxUserRemove
import spotube.composeapp.generated.resources.*

/** Hafara: sign in to / out of Spotify (the bundled metadata plugin) from Settings. */
internal fun LazyListScope.accountSection() {
    settingsSectionHeader(Res.string.hafara_account_section)
    settingsSectionCard(items = listOf { SpotifyAccountCard() })
}

@Composable
private fun SpotifyAccountCard(viewModel: MetadataAuthViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val loggedIn = state.isLoggedIn
    SettingCardItem(
        title = state.pluginName ?: stringResource(Res.string.hafara_account_title),
        subtitle = stringResource(
            if (loggedIn) Res.string.hafara_account_signed_in else Res.string.hafara_account_signed_out
        ),
        icon = {
            SettingsItemIcon(
                Iconsax.IconsaxUserRemove,
                stringResource(Res.string.hafara_account_section),
                Color(0xFF1DB954)
            )
        },
        trailingContent = {
            MillenniumButton(
                onClick = { if (loggedIn) viewModel.logout() else viewModel.login() },
                loading = state.isLoggingIn,
                style = if (loggedIn) MillenniumButtonStyle.Secondary else MillenniumButtonStyle.Primary
            ) {
                Text(
                    stringResource(if (loggedIn) Res.string.plugin_action_logout else Res.string.plugin_action_login),
                    style = AppTheme.typography.labelLarge
                )
            }
        }
    )
}
