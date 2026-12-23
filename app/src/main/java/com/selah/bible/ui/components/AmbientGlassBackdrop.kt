package com.selah.bible.ui.components

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.selah.bible.ui.theme.SelahTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * Peaceful ambient atmospheric canvas with slowly drifting radial light orbs
 * and optional RenderEffect blur (API 31+) so translucent glass surfaces feel luminous
 * and grounded without ever blurring readable foreground typography.
 */
@Composable
fun AmbientGlassBackdrop(
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = SelahTheme.glass

    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "ambient_light")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 28000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orb_phase"
        )
        animated
    } else {
        0.7f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        glass.backgroundTop,
                        glass.backgroundMid,
                        glass.backgroundBottom
                    )
                )
            )
    ) {
        val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(radius = 85.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        } else {
            Modifier
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            val w = size.width
            val h = size.height

            val primaryCenter = Offset(
                x = w * (0.78f + 0.10f * cos(phase)),
                y = h * (0.14f + 0.06f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbPrimary, Color.Transparent),
                    center = primaryCenter,
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = primaryCenter
            )

            val secondaryCenter = Offset(
                x = w * (0.16f + 0.09f * sin(phase * 0.8f)),
                y = h * (0.42f + 0.08f * cos(phase * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbSecondary, Color.Transparent),
                    center = secondaryCenter,
                    radius = w * 0.76f
                ),
                radius = w * 0.76f,
                center = secondaryCenter
            )

            val tertiaryCenter = Offset(
                x = w * (0.62f + 0.11f * sin(phase + 1.8f)),
                y = h * (0.86f + 0.05f * cos(phase + 1.4f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glass.orbTertiary, Color.Transparent),
                    center = tertiaryCenter,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = tertiaryCenter
            )
        }

        // Subtle atmospheric top-to-bottom veil to deepen serenity and boost contrast
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to (if (glass.isDark) Color(0x20FFFFFF) else Color(0x28FFFFFF)),
                        0.28f to Color.Transparent,
                        1.0f to (if (glass.isDark) Color(0x3804060D) else Color(0x1E8F7B5B))
                    )
                )
            )
        }

        content()
    }
}
