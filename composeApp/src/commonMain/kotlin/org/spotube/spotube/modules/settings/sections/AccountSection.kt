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
import org.spotube.spotube.resources.iconsax.IconsaxHeart
import org.spotube.spotube.resources.iconsax.IconsaxInformation
import org.spotube.spotube.resources.iconsax.IconsaxRefreshArrow2
import org.spotube.spotube.openUrlInBrowser
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import spotube.composeapp.generated.resources.*

/** Hafara: sign in to / out of Spotify (the bundled metadata plugin) from Settings. */
internal fun LazyListScope.accountSection() {
    settingsSectionHeader(Res.string.hafara_account_section)
    settingsSectionCard(items = listOf { SpotifyAccountCard() })
    item(key = "hafara_update") { HafaraUpdateCard() }
    item(key = "hafara_support") { HafaraSupportCard() }
    item(key = "hafara_report") { HafaraReportCard() }
}

/** Hafara: manual update check; a found update opens the regular update dialog. */
@Composable
private fun HafaraUpdateCard() {
    val service: org.spotube.spotube.modules.update.AppUpdateService = org.koin.compose.koinInject()
    val state by service.manualCheck.collectAsStateWithLifecycle()
    val checking = state == org.spotube.spotube.modules.update.AppUpdateService.ManualCheck.Checking
    val status = when (state) {
        org.spotube.spotube.modules.update.AppUpdateService.ManualCheck.Idle -> "Ketuk Cek untuk mencari versi baru."
        org.spotube.spotube.modules.update.AppUpdateService.ManualCheck.Checking -> "Sedang mengecek…"
        org.spotube.spotube.modules.update.AppUpdateService.ManualCheck.UpToDate -> "Sudah versi terbaru."
        org.spotube.spotube.modules.update.AppUpdateService.ManualCheck.Found -> "Versi baru tersedia."
        org.spotube.spotube.modules.update.AppUpdateService.ManualCheck.Failed -> "Gagal mengecek. Periksa internet lalu coba lagi."
    }
    androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
        SettingCardItem(
            title = "Cek update",
            subtitle = "Versi ${org.spotube.spotube.AppBuildInfo.VERSION} · $status",
            icon = {
                SettingsItemIcon(Iconsax.IconsaxRefreshArrow2, "Cek update", Color(0xFF22D3C5))
            },
            onClick = { service.checkNow() },
            trailingContent = {
                MillenniumButton(
                    onClick = { service.checkNow() },
                    enabled = !checking,
                    style = MillenniumButtonStyle.Secondary
                ) {
                    Text(if (checking) "Mengecek…" else "Cek", style = AppTheme.typography.labelLarge)
                }
            }
        )
    }
}

/** Hafara: share app/device info, the last crash and recent errors with the maker. */
@Composable
private fun HafaraReportCard() {
    androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
        SettingCardItem(
            title = "Laporkan masalah",
            subtitle = "Kirim info perangkat dan catatan error agar masalah cepat diperbaiki. Tidak berisi kata sandi atau token.",
            icon = {
                SettingsItemIcon(Iconsax.IconsaxInformation, "Laporkan masalah", Color(0xFFE0A33A))
            },
            trailingContent = {
                MillenniumButton(
                    onClick = { runCatching { org.spotube.spotube.hafaraReportProblem() } },
                    style = MillenniumButtonStyle.Secondary
                ) {
                    Text("Kirim", style = AppTheme.typography.labelLarge)
                }
            }
        )
    }
}

/** Hafara: voluntary support via the maker's Saweria page. The app stays free. */
const val HAFARA_SUPPORT_URL = "https://saweria.co/ridwanarafah"

@Composable
private fun HafaraSupportCard() {
    androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(horizontal = 6.dp, vertical = 6.dp)) {
        SettingCardItem(
            title = "Dukung Hafara",
            subtitle = "Hafara tetap gratis. Kalau suka, traktir kopi lewat Saweria.",
            icon = {
                SettingsItemIcon(Iconsax.IconsaxHeart, "Dukung Hafara", Color(0xFFE5484D))
            },
            trailingContent = {
                MillenniumButton(
                    onClick = { runCatching { openUrlInBrowser(HAFARA_SUPPORT_URL) } },
                    style = MillenniumButtonStyle.Primary
                ) {
                    Text("Dukung", style = AppTheme.typography.labelLarge)
                }
            }
        )
    }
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
