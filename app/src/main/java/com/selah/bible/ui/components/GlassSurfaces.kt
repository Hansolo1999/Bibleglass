package com.selah.bible.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.selah.bible.ui.theme.SelahTheme

enum class GlassElevation {
    SUBTLE,
    STANDARD,
    STRONG,
    ELEVATED
}

/**
 * Core frosted glass card/surface with layered translucent gradient,
 * hairline specular light border, and delicate top-edge rim sheen.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: GlassElevation = GlassElevation.STANDARD,
    accented: Boolean = false,
    borderWidth: Dp = 1.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = SelahTheme.glass
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.982f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
        label = "glass_press_scale"
    )

    val fillColors = when (elevation) {
        GlassElevation.SUBTLE -> listOf(
            glass.surfaceFillTop.copy(alpha = glass.surfaceFillTop.alpha * 0.7f),
            glass.surfaceFillBottom.copy(alpha = glass.surfaceFillBottom.alpha * 0.65f)
        )
        GlassElevation.STANDARD -> listOf(glass.surfaceFillTop, glass.surfaceFillBottom)
        GlassElevation.STRONG -> listOf(glass.surfaceStrongTop, glass.surfaceStrongBottom)
        GlassElevation.ELEVATED -> listOf(glass.surfaceElevatedTop, glass.surfaceElevatedBottom)
    }

    val borderColors = if (accented) {
        listOf(glass.borderAccent, glass.borderTop, glass.borderAccent.copy(alpha = 0.45f))
    } else {
        listOf(glass.borderTop, glass.borderMid, glass.borderBottom)
    }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = fillColors,
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                ),
                shape = shape
            )
            .then(
                if (accented) {
                    Modifier.background(
                        brush = Brush.radialGradient(
                            colors = listOf(glass.innerGlow, Color.Transparent),
                            center = Offset(120f, 0f),
                            radius = 650f
                        ),
                        shape = shape
                    )
                } else {
                    Modifier
                }
            )
            .border(
                border = BorderStroke(
                    width = borderWidth,
                    brush = Brush.linearGradient(
                        colors = borderColors,
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                // Delicate top-edge specular reflection to sell real frosted glass depth
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            glass.borderTop.copy(alpha = if (glass.isDark) 0.42f else 0.72f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.12f, 1.2f),
                    end = Offset(size.width * 0.88f, 1.2f),
                    strokeWidth = 1.6f
                )
            }
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}
