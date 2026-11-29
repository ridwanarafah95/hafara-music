/*
 * Hafara: shared motion. Springs (no fixed durations) so taps feel physical, and every
 * effect runs in graphicsLayer (draw phase only: no recomposition or relayout per frame).
 * Based on Spotube, licensed under the GNU Affero General Public License v3 or later.
 */

package org.spotube.spotube.core.ui.component

import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.delay

/** Bouncy press: shrinks while held, springs back with a small overshoot on release. */
@Composable
fun Modifier.hafaraPress(interaction: InteractionSource, pressedScale: Float = 0.95f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (pressed) spring(stiffness = Spring.StiffnessHigh)
        else spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium),
        label = "hafara-press"
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Staggered entrance (fade + rise + slight scale) played once per screen visit.
 * [index] staggers by 35 ms, capped so long lists don't wait.
 */
@Composable
fun Modifier.hafaraEnter(index: Int, key: Any = Unit): Modifier {
    val played = rememberSaveable(key) { mutableStateOf(false) }
    val progress = remember(key) { Animatable(if (played.value) 1f else 0f) }
    LaunchedEffect(key) {
        if (progress.value < 1f) {
            played.value = true
            delay(35L * index.coerceAtMost(10))
            progress.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    return graphicsLayer {
        val p = progress.value
        alpha = p.coerceIn(0f, 1f)
        translationY = (1f - p) * 24.dp(density)
        val s = 0.96f + 0.04f * p
        scaleX = s; scaleY = s
    }
}

private fun Int.dp(density: Float) = this * density

/** Play/pause glyph that pops and turns when it switches. */
@Composable
fun HafaraPlayPauseIcon(
    isPlaying: Boolean,
    contentDescription: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    androidx.compose.animation.AnimatedContent(
        targetState = isPlaying,
        transitionSpec = {
            val pop = spring<Float>(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)
            (androidx.compose.animation.scaleIn(pop, initialScale = 0.4f) +
                androidx.compose.animation.fadeIn(spring(stiffness = Spring.StiffnessMedium))) togetherWith
                (androidx.compose.animation.scaleOut(spring(stiffness = Spring.StiffnessHigh), targetScale = 0.4f) +
                    androidx.compose.animation.fadeOut(spring(stiffness = Spring.StiffnessHigh)))
        },
        label = "play-pause"
    ) { playing ->
        org.spotube.millennium.composables.MillenniumIcon(
            if (playing) HafaraIcons.Pause else HafaraIcons.Play,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint
        )
    }
}
