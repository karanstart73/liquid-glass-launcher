package com.liquidglass.launcher.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.liquidglass.launcher.data.WallpaperPreset
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-layered iOS 26 "Liquid Glass" surface modifier:
 * translucent frosting gradient, specular rim highlight, and soft depth shadow.
 */
fun Modifier.liquidGlass(
    cornerRadius: Dp = 26.dp,
    alpha: Float = 0.22f,
    borderAlpha: Float = 0.52f,
    elevation: Dp = 12.dp,
    tint: Color = Color.White
): Modifier = liquidGlassShape(
    shape = RoundedCornerShape(cornerRadius),
    alpha = alpha,
    borderAlpha = borderAlpha,
    elevation = elevation,
    tint = tint
)

fun Modifier.liquidGlassShape(
    shape: Shape,
    alpha: Float = 0.22f,
    borderAlpha: Float = 0.52f,
    elevation: Dp = 12.dp,
    tint: Color = Color.White
): Modifier {
    val safeAlpha = alpha.coerceIn(0.06f, 0.55f)
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            tint.copy(alpha = (safeAlpha + 0.14f).coerceAtMost(0.65f)),
            tint.copy(alpha = (safeAlpha * 0.52f).coerceAtLeast(0.04f)),
            tint.copy(alpha = (safeAlpha + 0.05f).coerceAtMost(0.55f))
        ),
        start = Offset(0f, 0f),
        end = Offset(800f, 1000f)
    )
    val specularBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = (borderAlpha + 0.20f).coerceAtMost(0.92f)),
            Color.White.copy(alpha = borderAlpha * 0.30f),
            Color.White.copy(alpha = (borderAlpha + 0.08f).coerceAtMost(0.75f))
        ),
        start = Offset(0f, 0f),
        end = Offset(600f, 900f)
    )
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.28f),
            spotColor = Color.Black.copy(alpha = 0.34f)
        )
        .clip(shape)
        .background(surfaceBrush, shape)
        .border(width = 1.dp, brush = specularBorder, shape = shape)
}

/**
 * Spring bounce press modifier for iOS-style tactile icons and glass cards.
 */
fun Modifier.springBounceClick(
    pressedScale: Float = 0.91f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "springScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

/**
 * Animated Liquid Glass mesh wallpapers (or transparent pass-through for SYSTEM live wallpaper).
 */
@Composable
fun LiquidWallpaperBackground(
    preset: WallpaperPreset,
    blurStrength: Float,
    modifier: Modifier = Modifier
) {
    if (preset == WallpaperPreset.SYSTEM) {
        // Let the user's real Android home wallpaper shine right behind the glass UI!
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.16f),
                            Color.Black.copy(alpha = 0.08f),
                            Color.Black.copy(alpha = 0.26f)
                        )
                    )
                )
        )
        return
    }

    val (baseColors, orbColors) = when (preset) {
        WallpaperPreset.AURORA -> Pair(
            listOf(Color(0xFF0A1334), Color(0xFF1F1C58), Color(0xFF0B2748)),
            listOf(Color(0xFF6CEBFF), Color(0xFFB37CFF), Color(0xFFFF72C6), Color(0xFF4CA8FF))
        )
        WallpaperPreset.SUNSET -> Pair(
            listOf(Color(0xFF2B123A), Color(0xFF6B1E50), Color(0xFF1B173D)),
            listOf(Color(0xFFFFDF82), Color(0xFFFF6F96), Color(0xFFFF8C4B), Color(0xFF7B5EFF))
        )
        WallpaperPreset.OCEAN -> Pair(
            listOf(Color(0xFF041C2E), Color(0xFF0A3E60), Color(0xFF051829)),
            listOf(Color(0xFF6EE7FF), Color(0xFF38BDF8), Color(0xFF2DD4BF), Color(0xFF6366F1))
        )
        WallpaperPreset.FOREST -> Pair(
            listOf(Color(0xFF08241E), Color(0xFF124638), Color(0xFF071A1D)),
            listOf(Color(0xFFA3FFC2), Color(0xFF34D399), Color(0xFF38BDF8), Color(0xFF84CC16))
        )
        WallpaperPreset.OBSIDIAN -> Pair(
            listOf(Color(0xFF05070D), Color(0xFF10182B), Color(0xFF060912)),
            listOf(Color(0xFF94A3B8), Color(0xFF6366F1), Color(0xFF0EA5E9), Color(0xFF64748B))
        )
        WallpaperPreset.SYSTEM -> Pair(listOf(Color.Transparent, Color.Transparent), emptyList())
    }

    val transition = rememberInfiniteTransition(label = "liquidMesh")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "meshPhase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.linearGradient(baseColors))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val alphaFactor = (0.38f + (blurStrength / 100f)).coerceIn(0.32f, 0.72f)

            val centers = listOf(
                Offset(w * (0.22f + 0.14f * cos(phase)), h * (0.18f + 0.08f * sin(phase))),
                Offset(w * (0.82f + 0.12f * sin(phase * 1.1f)), h * (0.26f + 0.10f * cos(phase))),
                Offset(w * (0.72f + 0.15f * cos(phase * 0.9f)), h * (0.76f + 0.09f * sin(phase))),
                Offset(w * (0.22f + 0.10f * sin(phase * 0.8f)), h * (0.82f + 0.07f * cos(phase * 1.2f)))
            )

            orbColors.forEachIndexed { idx, color ->
                val center = centers[idx % centers.size]
                val radius = w * (0.58f + (idx % 2) * 0.14f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color.copy(alpha = alphaFactor), Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }
        }
    }
}
