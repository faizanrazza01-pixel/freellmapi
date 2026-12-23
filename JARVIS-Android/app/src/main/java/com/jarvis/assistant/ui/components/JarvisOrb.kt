package com.jarvis.assistant.ui.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.theme.JarvisTheme
import com.jarvis.assistant.ui.theme.OrbMode
import com.jarvis.assistant.ui.theme.OrbSize
import com.jarvis.assistant.ui.theme.OrbState

/**
 * Animated JARVIS orb.
 *
 * States: Idle / Listening / Processing / Thinking / Speaking / Offline / Error.
 * Two visual modes: Mode A (minimal) and Mode B (layered futuristic energy orb).
 */
@Composable
fun JarvisOrb(
    state: OrbState,
    mode: OrbMode = OrbMode.MODE_A,
    size: OrbSize = OrbSize.MEDIUM,
    glowIntensity: Float = 1f,
    reducedMotion: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val stateColor = when (state) {
        OrbState.IDLE -> Color(0xFF00D4FF)
        OrbState.LISTENING -> Color(0xFF2ECC71)
        OrbState.PROCESSING -> Color(0xFF2A6FB4)
        OrbState.THINKING -> Color(0xFF9B59B6)
        OrbState.SPEAKING -> Color(0xFFFF7F3F)
        OrbState.OFFLINE -> Color(0xFF95A5A6)
        OrbState.ERROR -> Color(0xFFE74C3C)
    }

    val sizeDp: Dp = when (size) {
        OrbSize.SMALL -> 64.dp
        OrbSize.MEDIUM -> 120.dp
        OrbSize.LARGE -> 200.dp
    }

    val animate = !reducedMotion && state != OrbState.OFFLINE && state != OrbState.ERROR
    if (animate) {
        val transition = rememberInfiniteTransition(label = "orb")
        val pulse by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "pulse",
        )
        OrbContent(stateColor, sizeDp, mode, glowIntensity, pulse, onClick, modifier)
    } else {
        OrbContent(stateColor, sizeDp, mode, glowIntensity, 0f, onClick, modifier)
    }
}

@Composable
private fun OrbContent(
    stateColor: Color,
    sizeDp: Dp,
    mode: OrbMode,
    glowIntensity: Float,
    pulse: Float,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .size(sizeDp)
            .clickable(onClick = onClick)
            .background(stateColor.copy(alpha = 0.08f), CircleShape)
    ) {
        if (mode == OrbMode.MODE_A) {
            // Mode A — minimal elegant glowing orb
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(sizeDp)
                    .background(stateColor, CircleShape)
                    .alpha(0.75f + 0.25f * pulse),
            )
        } else {
            // Mode B — layered futuristic energy orb with rings
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(sizeDp * 0.85f)
                    .alpha(0.5f + 0.2f * pulse)
                    .background(stateColor.copy(alpha = 0.7f), CircleShape),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(sizeDp * 0.6f)
                    .background(stateColor.copy(alpha = 0.5f * glowIntensity), CircleShape),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(sizeDp * 0.35f)
                    .background(JarvisTheme.ACCENT_BLUE.copy(alpha = 0.3f), CircleShape),
            )
        }
    }
}
