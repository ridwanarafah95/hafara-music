/* Copyright (C) 2026 Kingkor Roy Tirtho and Spotube Contributors
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package org.spotube.spotube.modules.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.composeunstyled.Text
import org.spotube.millennium.composables.MillenniumIcon
import org.spotube.spotube.core.ui.theming.AppTheme
import org.spotube.spotube.resources.iconsax.Iconsax
import org.spotube.spotube.resources.iconsax.IconsaxMusic

private data class BrowseCategory(val title: String, val query: String, val color: Long)

private val categories = listOf(
    BrowseCategory("Musik Indonesia", "lagu indonesia populer", 0xFFE1306C),
    BrowseCategory("Pop", "pop hits", 0xFF148A7E),
    BrowseCategory("K-Pop", "kpop hits", 0xFF8C3BD9),
    BrowseCategory("Dangdut", "dangdut", 0xFFD9480F),
    BrowseCategory("Hip Hop", "hip hop", 0xFF5B6B8C),
    BrowseCategory("Indie", "indie indonesia", 0xFF9B1D45),
    BrowseCategory("Rock", "rock", 0xFF1E7F4F),
    BrowseCategory("Galau", "lagu galau", 0xFF3D4FB8),
    BrowseCategory("Chill", "chill lofi", 0xFFC2662D),
    BrowseCategory("Akustik", "akustik indonesia", 0xFF7A5A3A),
    BrowseCategory("R&B", "rnb", 0xFFB0458C),
    BrowseCategory("Dance / Elektronik", "edm dance", 0xFF2C8FA8),
    BrowseCategory("Jazz", "jazz", 0xFF6A3FA0),
    BrowseCategory("Pop Melayu", "pop melayu", 0xFF8A4B6B),
    BrowseCategory("Lagu Jepang", "j-pop", 0xFFC0263B),
    BrowseCategory("Lagu 90-an", "lagu indonesia 90an", 0xFF4F7A28),
    BrowseCategory("Olahraga", "workout music", 0xFF0F8C5C),
    BrowseCategory("Tidur", "musik tidur", 0xFF27365E),
)

/**
 * Hafara: Spotify-style "Jelajahi semua" grid shown on the search tab before the user types.
 * Each tile runs a search for its keyword.
 */
@Composable
internal fun HafaraBrowseGrid(onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 180.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(2) }) {
            Text(
                "Jelajahi semua",
                style = AppTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
        }
        items(categories) { c -> CategoryTile(c) { onPick(c.query) } }
    }
}

@Composable
private fun CategoryTile(c: BrowseCategory, onClick: () -> Unit) {
    val base = Color(c.color)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(base)
            .clickable(onClick = onClick)
    ) {
        Text(
            c.title,
            style = AppTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(12.dp).padding(end = 36.dp)
        )
        // Tilted "cover" in the corner, like Spotify's category art.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 14.dp, y = 8.dp)
                .rotate(25f)
                .size(64.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.25f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            MillenniumIcon(
                Iconsax.IconsaxMusic,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
