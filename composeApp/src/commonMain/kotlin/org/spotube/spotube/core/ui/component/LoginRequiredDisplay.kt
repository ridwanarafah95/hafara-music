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

package org.spotube.spotube.core.ui.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composeunstyled.Text
import compose.icons.FeatherIcons
import compose.icons.feathericons.AlignLeft
import compose.icons.feathericons.Heart
import compose.icons.feathericons.Music
import compose.icons.feathericons.Radio
import org.spotube.spotube.core.ui.theming.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.spotube.millennium.composables.MillenniumButton
import org.spotube.millennium.composables.MillenniumIcon
import spotube.composeapp.generated.resources.*

/** One floating "album" tile in the hero: colour, size, position (from centre) and tilt. */
private data class HeroTile(val color: Color, val size: Dp, val x: Dp, val y: Dp, val tilt: Float, val icon: ImageVector?)

private val heroTiles = listOf(
    HeroTile(Color(0xFFE8115B), 74.dp, (-118).dp, (-46).dp, -14f, FeatherIcons.Music),
    HeroTile(Color(0xFF8D67AB), 58.dp, (-96).dp, 62.dp, 10f, null),
    HeroTile(Color(0xFF1E3264), 64.dp, 116.dp, (-58).dp, 12f, FeatherIcons.Radio),
    HeroTile(Color(0xFFE1118C), 52.dp, 128.dp, 50.dp, -8f, FeatherIcons.Heart),
    HeroTile(Color(0xFF27856A), 40.dp, (-22).dp, (-96).dp, 18f, null),
    HeroTile(Color(0xFFBA5D07), 44.dp, 40.dp, 92.dp, -16f, null))

/** Hafara: welcome / sign-in screen for screens whose metadata plugin (Spotify) needs an account. */
@Composable
fun LoginRequiredDisplay(
    pluginName: String?,
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
    isLoggingIn: Boolean = false) {
    val provider = pluginName?.takeIf { it.isNotBlank() } ?: "Spotify"
    val float by rememberInfiniteTransition(label = "hero").animateFloat(
        initialValue = -5f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "float")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        // Hero: logo with a soft glow, surrounded by floating album tiles.
        Box(
            modifier = Modifier.fillMaxWidth().height(186.dp),
            contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(180.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(AppTheme.colors.primary.copy(alpha = 0.28f), Color.Transparent)),
                        CircleShape))
            heroTiles.forEachIndexed { i, t ->
                val dy = if (i % 2 == 0) float else -float
                Box(
                    modifier = Modifier
                        .offset(x = t.x * 0.8f, y = t.y * 0.72f + dy.dp)
                        .rotate(t.tilt)
                        .size(t.size * 0.8f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(listOf(t.color, t.color.copy(alpha = 0.55f)))),
                    contentAlignment = Alignment.Center) {
                    if (t.icon != null) {
                        MillenniumIcon(
                            imageVector = t.icon,
                            contentDescription = null,
                            modifier = Modifier.size(t.size * 0.3f),
                            tint = Color.White.copy(alpha = 0.9f))
                    }
                }
            }
            Image(
                painter = painterResource(Res.drawable.spotube_logo),
                contentDescription = null,
                modifier = Modifier.size(92.dp).offset(y = (float * 0.4f).dp).clip(RoundedCornerShape(22.dp)))
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.hafara_login_title),
            style = AppTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = AppTheme.colors.onSurface,
            textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.hafara_login_subtitle, provider),
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center)

        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AppTheme.colors.onSurface.copy(alpha = 0.05f))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureRow(FeatherIcons.Music, Color(0xFF1DB954), stringResource(Res.string.hafara_login_feature_songs))
            FeatureRow(FeatherIcons.Heart, Color(0xFFE1118C), stringResource(Res.string.hafara_login_feature_library))
            FeatureRow(FeatherIcons.AlignLeft, Color(0xFF8D67AB), stringResource(Res.string.hafara_login_feature_lyrics))
        }

        Spacer(Modifier.height(16.dp))
        MillenniumButton(
            onClick = onLogin,
            loading = isLoggingIn,
            modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text(
                stringResource(Res.string.hafara_login_action, provider),
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(Res.string.hafara_login_note, provider),
            style = AppTheme.typography.bodySmall,
            color = AppTheme.colors.onSurfaceVariant.copy(alpha = 0.8f),
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center) {
            MillenniumIcon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = color)
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = text,
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurface)
    }
}
