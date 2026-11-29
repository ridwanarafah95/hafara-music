/*
 * Hafara 2.0 backdrop: ink background, a soft per-screen colour wash at the top and a
 * faint film grain, so dark screens have depth without glows or neon.
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube.core.ui.theming

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.spotube.millennium.theme.MillenniumTheme
import kotlin.random.Random

/** Top-wash colours per tab (dark mode only). */
object HafaraTint {
    val Home = Color(0xFF17332F)
    val Search = Color(0xFF2A1E1C)
    val Library = Color(0xFF33231A)
    val Settings = Color(0xFF1A2230)
}

private val grainBrush: ShaderBrush by lazy {
    val n = 160
    val bmp = ImageBitmap(n, n)
    val canvas = Canvas(bmp)
    val rnd = Random(7)
    fun pts(count: Int) = List(count) { Offset(rnd.nextInt(n) + 0.5f, rnd.nextInt(n) + 0.5f) }
    canvas.drawPoints(PointMode.Points, pts(2400), Paint().apply { color = Color.White.copy(alpha = 0.035f) })
    canvas.drawPoints(PointMode.Points, pts(2400), Paint().apply { color = Color.Black.copy(alpha = 0.12f) })
    ShaderBrush(ImageShader(bmp, TileMode.Repeated, TileMode.Repeated))
}

/** Background for a top-level screen: [tint] fades into the theme background over [washHeight]. */
@Composable
fun Modifier.hafaraBackdrop(tint: Color, washHeight: Dp = 300.dp): Modifier {
    val bg = MillenniumTheme.colors.background
    if (isLightAppearance()) return this.background(bg)
    return this.drawBehind {
        drawRect(bg)
        val h = washHeight.toPx()
        drawRect(
            Brush.verticalGradient(0f to tint, 1f to bg, startY = 0f, endY = h),
            size = Size(size.width, h.coerceAtMost(size.height))
        )
        drawRect(grainBrush)
    }.graphicsLayer() // Hafara: own layer for the content, so scrolling never repaints the backdrop
}
