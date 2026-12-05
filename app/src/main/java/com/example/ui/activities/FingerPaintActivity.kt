package com.example.ui.activities

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.PaintBrushColor
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class PaintSegment(
    val start: Offset,
    val end: Offset,
    val color: Color,
    val strokeWidthPx: Float
)

private data class PawStamp(
    val center: Offset,
    val color: Color,
    val radiusPx: Float
)

private data class PaintSparkle(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    var life: Float
)

/**
 * Cat-themed Multi-Touch Paw Paint canvas tailored for landscape tablets.
 * Every finger touchdown stamps a cute washable cat paw print and drags into lush
 * multi-touch paint strokes with rainbow trails and pentatonic chimes.
 */
@Composable
fun FingerPaintActivity(
    selectedBrushColor: PaintBrushColor,
    clearTrigger: Int,
    onSelectBrushColor: (PaintBrushColor) -> Unit,
    onPaintTouch: (normalizedY: Float, isStart: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val segments = remember { mutableStateListOf<PaintSegment>() }
    val pawStamps = remember { mutableStateListOf<PawStamp>() }
    val sparkles = remember { mutableStateListOf<PaintSparkle>() }
    var sparkleTick by remember { mutableIntStateOf(0) }

    val activeFingerPoints = remember { mutableMapOf<PointerId, Offset>() }
    val activeFingerHues = remember { mutableMapOf<PointerId, Float>() }

    LaunchedEffect(clearTrigger) {
        if (clearTrigger > 0) {
            segments.clear()
            pawStamps.clear()
            sparkles.clear()
            activeFingerPoints.clear()
            activeFingerHues.clear()
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now

                if (sparkles.isNotEmpty()) {
                    val iterator = sparkles.listIterator()
                    while (iterator.hasNext()) {
                        val s = iterator.next()
                        s.x += s.vx * dt
                        s.y += s.vy * dt
                        s.life -= dt * 1.9f
                        if (s.life <= 0f) {
                            iterator.remove()
                        }
                    }
                    sparkleTick++
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Panoramic top washable paint palette bar — clear of top-left Parent Gate lock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 76.dp, end = 18.dp, top = 8.dp, bottom = 6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 3.dp
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    PaintBrushColor.entries.forEach { brush ->
                        PaintSwatchButton(
                            brush = brush,
                            selected = brush == selectedBrushColor,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectBrushColor(brush)
                            }
                        )
                    }
                }
            }
        }

        // Giant Multi-Touch Landscape Drawing Sheet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = MaterialTheme.shapes.large
                )
                .testTag("finger_paint_canvas")
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(selectedBrushColor) {
                        val strokeWidthPx = 30.dp.toPx()
                        val pawRadiusPx = strokeWidthPx * 0.56f
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val canvasHeight = size.height.coerceAtLeast(1).toFloat()

                                event.changes.forEach { change ->
                                    val id = change.id
                                    val pos = change.position

                                    if (change.pressed) {
                                        val isNewFinger = !activeFingerPoints.containsKey(id)
                                        val hue = activeFingerHues.getOrPut(id) {
                                            ((id.value * 53L) % 360L).toFloat()
                                        }
                                        val drawColor = if (selectedBrushColor.isRainbow) {
                                            Color.hsv(hue = hue % 360f, saturation = 0.72f, value = 0.96f)
                                        } else {
                                            selectedBrushColor.swatchColor
                                        }

                                        if (isNewFinger) {
                                            pawStamps.add(PawStamp(pos, drawColor, pawRadiusPx))
                                            activeFingerPoints[id] = pos
                                            spawnSparkles(sparkles, pos, drawColor, count = 4)
                                            onPaintTouch(pos.y / canvasHeight, true)
                                            if (pawStamps.size > 350) {
                                                pawStamps.removeAt(0)
                                            }
                                        } else {
                                            val previous = activeFingerPoints[id] ?: pos
                                            val distSq = (pos - previous).getDistanceSquared()
                                            if (distSq >= 9f) {
                                                segments.add(
                                                    PaintSegment(
                                                        start = previous,
                                                        end = pos,
                                                        color = drawColor,
                                                        strokeWidthPx = strokeWidthPx
                                                    )
                                                )
                                                activeFingerPoints[id] = pos
                                                activeFingerHues[id] = (hue + 5.5f) % 360f
                                                if (distSq >= 160f) {
                                                    spawnSparkles(sparkles, pos, drawColor, count = 2)
                                                    onPaintTouch(pos.y / canvasHeight, false)
                                                }
                                                if (segments.size > 2400) {
                                                    segments.removeRange(0, 200)
                                                }
                                            }
                                        }
                                        change.consume()
                                    } else {
                                        activeFingerPoints.remove(id)
                                        activeFingerHues.remove(id)
                                        change.consume()
                                    }
                                }
                            }
                        }
                    }
            ) {
                @Suppress("UNUSED_EXPRESSION")
                sparkleTick

                // Warm subtle sketchbook paper dots
                val gridStep = 38.dp.toPx()
                val paperDot = Color(0xFFEBE2D5).copy(alpha = 0.35f)
                var gx = gridStep * 0.5f
                while (gx < size.width) {
                    var gy = gridStep * 0.5f
                    while (gy < size.height) {
                        drawCircle(color = paperDot, radius = 1.5.dp.toPx(), center = Offset(gx, gy))
                        gy += gridStep
                    }
                    gx += gridStep
                }

                // Draw cute kitty paw stamps on every finger touchdown!
                for (i in pawStamps.indices) {
                    val paw = pawStamps[i]
                    drawPaintPawStamp(paw.center, paw.radiusPx, paw.color)
                }

                // Draw smooth multi-touch strokes with soft washable halo
                for (i in segments.indices) {
                    val seg = segments[i]
                    drawLine(
                        color = seg.color.copy(alpha = 0.20f),
                        start = seg.start,
                        end = seg.end,
                        strokeWidth = seg.strokeWidthPx * 1.32f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = seg.color,
                        start = seg.start,
                        end = seg.end,
                        strokeWidth = seg.strokeWidthPx,
                        cap = StrokeCap.Round
                    )
                }

                // Joyful fingertip sparkles
                for (i in sparkles.indices) {
                    val s = sparkles[i]
                    val alpha = s.life.coerceIn(0f, 1f)
                    drawCircle(
                        color = s.color.copy(alpha = alpha * 0.9f),
                        radius = (5.dp.toPx() * alpha).coerceAtLeast(1f),
                        center = Offset(s.x, s.y)
                    )
                }
            }

            // Friendly paw-print invite cue when canvas is fresh
            androidx.compose.animation.AnimatedVisibility(
                visible = segments.isEmpty() && pawStamps.isEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f),
                    modifier = Modifier.size(76.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawPaintPawStamp(center: Offset, radius: Float, color: Color) {
    // Soft watercolor halo behind main paw pad
    drawCircle(color = color.copy(alpha = 0.20f), radius = radius * 1.30f, center = center)
    // Main central pad
    drawCircle(color = color, radius = radius * 0.85f, center = Offset(center.x, center.y + radius * 0.18f))
    // Three adorable toe beans arched above
    val toeR = radius * 0.38f
    drawCircle(color = color, radius = toeR, center = Offset(center.x - radius * 0.85f, center.y - radius * 0.52f))
    drawCircle(color = color, radius = toeR * 1.08f, center = Offset(center.x, center.y - radius * 0.90f))
    drawCircle(color = color, radius = toeR, center = Offset(center.x + radius * 0.85f, center.y - radius * 0.52f))
}

private fun spawnSparkles(
    sparkles: MutableList<PaintSparkle>,
    origin: Offset,
    color: Color,
    count: Int
) {
    if (sparkles.size > 70) return
    repeat(count) {
        val angle = Random.nextFloat() * 6.28318f
        val speed = 60f + Random.nextFloat() * 140f
        sparkles.add(
            PaintSparkle(
                x = origin.x,
                y = origin.y,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                color = color,
                life = 1f
            )
        )
    }
}

@Composable
private fun PaintSwatchButton(
    brush: PaintBrushColor,
    selected: Boolean,
    onClick: () -> Unit
) {
    val label = stringResource(brush.labelRes)
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.16f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "swatch_scale"
    )

    val rainbowBrush = remember {
        Brush.sweepGradient(
            colors = listOf(
                Color(0xFFEF5D60),
                Color(0xFFFF9843),
                Color(0xFFF8CA3B),
                Color(0xFF4CB979),
                Color(0xFF4AA3E8),
                Color(0xFF9C72E8),
                Color(0xFFEF5D60)
            )
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .scale(scale)
            .testTag("paint_swatch_${brush.name.lowercase()}")
            .semantics { contentDescription = label }
            .clip(CircleShape)
            .then(
                if (brush.isRainbow) {
                    Modifier.background(rainbowBrush)
                } else {
                    Modifier.background(brush.swatchColor)
                }
            )
            .border(
                width = if (selected) 4.dp else 2.dp,
                color = if (selected) MaterialTheme.colorScheme.onBackground else Color.White,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    ) {
        if (brush.isRainbow) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        } else if (selected) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
