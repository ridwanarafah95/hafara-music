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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.ui.unit.sp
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
    BrowseCategory("Musik Indonesia", "lagu indonesia populer", 0xFFC9453B),
    BrowseCategory("Pop", "pop hits", 0xFF2F6F62),
    BrowseCategory("K-Pop", "kpop hits", 0xFF5B4A8A),
    BrowseCategory("Dangdut", "dangdut", 0xFFC77A2E),
    BrowseCategory("Hip Hop", "hip hop", 0xFF3D4F66),
    BrowseCategory("Indie", "indie indonesia", 0xFF7A3A4E),
    BrowseCategory("Rock", "rock", 0xFF4C6B3A),
    BrowseCategory("Galau", "lagu galau", 0xFF34407A),
    BrowseCategory("Chill", "chill lofi", 0xFFA8613A),
    BrowseCategory("Akustik", "akustik indonesia", 0xFF6E5A44),
    BrowseCategory("R&B", "rnb", 0xFF8A4470),
    BrowseCategory("Dance / Elektronik", "edm dance", 0xFF2E6A7A),
    BrowseCategory("Jazz", "jazz", 0xFF4E3F6E),
    BrowseCategory("Pop Melayu", "pop melayu", 0xFF7A4B5E),
    BrowseCategory("Lagu Jepang", "j-pop", 0xFFA8383F),
    BrowseCategory("Lagu 90-an", "lagu indonesia 90an", 0xFF5A6B34),
    BrowseCategory("Olahraga", "workout music", 0xFF2F6B52),
    BrowseCategory("Tidur", "musik tidur", 0xFF29334F),
)

/**
 * Hafara: Spotify-style "Jelajahi" grid shown on the search tab before the user types.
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
                "Jelajahi",
                style = AppTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
        }
        itemsIndexed(categories) { i, c -> CategoryTile(c, i + 1) { onPick(c.query) } }
    }
}

@Composable
private fun CategoryTile(c: BrowseCategory, index: Int, onClick: () -> Unit) {
    // Hafara 2.0: calm flat colour, big title bottom-left, small index top-right.
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(c.color))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Text(
            index.toString().padStart(2, '0'),
            style = AppTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.TopEnd)
        )
        Text(
            c.title,
            style = AppTheme.typography.titleMedium.copy(
                fontSize = 17.sp, lineHeight = 19.sp, letterSpacing = (-0.3).sp
            ),
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.align(Alignment.BottomStart).padding(end = 20.dp)
        )
    }
}