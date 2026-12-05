package com.example.ui.activities

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingBubble(
    val id: Long,
    var x: Float,
    var y: Float,
    val baseX: Float,
    val radius: Float,
    val speedPxPerSec: Float,
    val swayAmplitude: Float,
    val swayFreq: Float,
    val phase: Float,
    val tint: Color,
    val sizeRatio: Float
)

private data class PopBurst(
    val x: Float,
    val y: Float,
    val maxRadius: Float,
    val tint: Color,
    var progress: Float = 0f
)

private val BubblePalette = listOf(
    Color(0xFF72C5F8), // Sky
    Color(0xFFFF9EB5), // Rose Pink
    Color(0xFF7AD9A8), // Mint
    Color(0xFFFFCE6B), // Sunny Gold
    Color(0xFFC39DF7), // Lavender
    Color(0xFFFFA575)  // Apricot
)

/**
 * Cat-themed Slow Bubble Pop activity tailored for a panoramic landscape tablet sky.
 * Drifting fluffy cat-ear clouds float behind large iridescent bubbles that burst into
 * pastel droplets and fading kitty paw prints on any touch or swipe.
 */
@Composable
fun SlowBubblePopActivity(
    onBubblePopped: (sizeRatio: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val bubbles = remember { mutableStateListOf<FloatingBubble>() }
    val bursts = remember { mutableStateListOf<PopBurst>() }
    var frameTick by remember { mutableIntStateOf(0) }
    var elapsedTimeSec by remember { mutableStateOf(0f) }

    // 8 calm bubbles across a wide landscape tablet screen
    val targetBubbleCount = 8

    fun createBubble(width: Float, height: Float, spawnAtBottom: Boolean): FloatingBubble {
        val minDim = min(width, height).coerceAtLeast(260f)
        val minRadius = with(density) { 44.dp.toPx() }.coerceAtMost(minDim * 0.16f)
        val maxRadius = with(density) { 74.dp.toPx() }.coerceAtMost(minDim * 0.25f)
        val sizeRatio = Random.nextFloat()
        val radius = minRadius + sizeRatio * (maxRadius - minRadius)
        val safeMargin = radius + with(density) { 24.dp.toPx() }
        val usableWidth = (width - safeMargin * 2f).coerceAtLeast(20f)
        val baseX = safeMargin + Random.nextFloat() * usableWidth
        val startY = if (spawnAtBottom) {
            height + radius + Random.nextFloat() * radius * 1.3f
        } else {
            radius + Random.nextFloat() * (height - radius * 2f).coerceAtLeast(20f)
        }
        val speedDp = 28f + (1f - sizeRatio) * 22f
        val speedPx = with(density) { speedDp.dp.toPx() }

        return FloatingBubble(
            id = Random.nextLong(),
            x = baseX,
            y = startY,
            baseX = baseX,
            radius = radius,
            speedPxPerSec = speedPx,
            swayAmplitude = with(density) { (14f + Random.nextFloat() * 18f).dp.toPx() },
            swayFreq = 0.65f + Random.nextFloat() * 0.55f,
            phase = Random.nextFloat() * (2f * PI.toFloat()),
            tint = BubblePalette[Random.nextInt(BubblePalette.size)],
            sizeRatio = sizeRatio
        )
    }

    LaunchedEffect(canvasSize) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && bubbles.isEmpty()) {
            repeat(targetBubbleCount) {
                bubbles.add(
                    createBubble(
                        width = canvasSize.width.toFloat(),
                        height = canvasSize.height.toFloat(),
                        spawnAtBottom = false
                    )
                )
            }
        }
    }

    LaunchedEffect(canvasSize) {
        if (canvasSize.width == 0 || canvasSize.height == 0) return@LaunchedEffect
        val width = canvasSize.width.toFloat()
        val height = canvasSize.height.toFloat()
        var lastNanos = 0L

        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) {
                    lastNanos = now
                    return@withFrameNanos
                }
                val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = now
                elapsedTimeSec += dt

                for (i in bubbles.indices) {
                    val b = bubbles[i]
                    b.y -= b.speedPxPerSec * dt
                    b.x = (b.baseX + sin(elapsedTimeSec * b.swayFreq + b.phase) * b.swayAmplitude)
                        .coerceIn(b.radius + 8f, (width - b.radius - 8f).coerceAtLeast(b.radius + 8f))

                    if (b.y < -b.radius * 1.2f) {
                        bubbles[i] = createBubble(width, height, spawnAtBottom = true)
                    }
                }

                while (bubbles.size < targetBubbleCount) {
                    bubbles.add(createBubble(width, height, spawnAtBottom = true))
                }

                val burstIter = bursts.listIterator()
                while (burstIter.hasNext()) {
                    val burst = burstIter.next()
                    burst.progress += dt * 2.1f
                    if (burst.progress >= 1f) {
                        burstIter.remove()
                    }
                }

                frameTick++
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFDFF1FF),
                        Color(0xFFEEF7FF),
                        Color(0xFFFFF8EE)
                    )
                )
            )
            .onSizeChanged { canvasSize = it }
            .testTag("slow_bubble_pop_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(canvasSize) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val width = size.width.toFloat()
                            val height = size.height.toFloat()

                            event.changes.forEach { change ->
                                if (change.pressed) {
                                    val touch = change.position
                                    for (i in bubbles.indices.reversed()) {
                                        val b = bubbles[i]
                                        val dx = touch.x - b.x
                                        val dy = touch.y - b.y
                                        val hitR = b.radius * 1.22f
                                        if (dx * dx + dy * dy <= hitR * hitR) {
                                            bursts.add(
                                                PopBurst(
                                                    x = b.x,
                                                    y = b.y,
                                                    maxRadius = b.radius * 1.45f,
                                                    tint = b.tint
                                                )
                                            )
                                            onBubblePopped(b.sizeRatio)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            bubbles[i] = createBubble(width, height, spawnAtBottom = true)
                                            break
                                        }
                                    }
                                    change.consume()
                                }
                            }
                        }
                    }
                }
        ) {
            @Suppress("UNUSED_EXPRESSION")
            frameTick

            // Dreamy slow-drifting fluffy cat-ear clouds across the landscape sky
            val cloudDrift = (elapsedTimeSec * 7.dp.toPx()) % (size.width + 300.dp.toPx())
            drawKittyCloud(
                center = Offset(cloudDrift - 120.dp.toPx(), size.height * 0.24f),
                scale = 1.05f
            )
            drawKittyCloud(
                center = Offset(
                    ((cloudDrift + size.width * 0.45f) % (size.width + 300.dp.toPx())) - 120.dp.toPx(),
                    size.height * 0.56f
                ),
                scale = 0.90f
            )
            drawKittyCloud(
                center = Offset(
                    ((cloudDrift + size.width * 0.80f) % (size.width + 300.dp.toPx())) - 110.dp.toPx(),
                    size.height * 0.30f
                ),
                scale = 0.80f
            )

            // Draw glossy iridescent soap bubbles
            for (i in bubbles.indices) {
                val b = bubbles[i]
                val wobble = 1f + 0.03f * sin(elapsedTimeSec * 2.4f + b.phase)
                val r = b.radius * wobble
                val center = Offset(b.x, b.y)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            b.tint.copy(alpha = 0.26f),
                            b.tint.copy(alpha = 0.48f)
                        ),
                        center = Offset(center.x - r * 0.28f, center.y - r * 0.28f),
                        radius = r * 1.25f
                    ),
                    radius = r,
                    center = center
                )

                drawCircle(
                    color = b.tint.copy(alpha = 0.72f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = r - 3.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.8.dp.toPx())
                )

                // Glossy window highlight
                drawCircle(
                    color = Color.White.copy(alpha = 0.82f),
                    radius = r * 0.22f,
                    center = Offset(center.x - r * 0.34f, center.y - r * 0.34f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.62f),
                    radius = r * 0.09f,
                    center = Offset(center.x - r * 0.16f, center.y - r * 0.50f)
                )
            }

            // Draw joyful pop bursts with expanding ring, pastel droplets & a fading kitty paw print!
            for (i in bursts.indices) {
                val burst = bursts[i]
                val p = burst.progress.coerceIn(0f, 1f)
                val alpha = (1f - p).coerceIn(0f, 1f)
                val ringRadius = burst.maxRadius * (0.45f + 0.65f * p)

                drawCircle(
                    color = burst.tint.copy(alpha = alpha * 0.72f),
                    radius = ringRadius,
                    center = Offset(burst.x, burst.y),
                    style = Stroke(width = (4.5.dp.toPx() * alpha).coerceAtLeast(1f))
                )

                // Cute fading cat paw print in the center of the pop!
                val pawR = 11.dp.toPx() * (0.75f + 0.45f * p)
                val pawColor = burst.tint.copy(alpha = alpha * 0.85f)
                drawCircle(pawColor, radius = pawR * 0.75f, center = Offset(burst.x, burst.y + pawR * 0.2f))
                drawCircle(pawColor, radius = pawR * 0.34f, center = Offset(burst.x - pawR * 0.8f, burst.y - pawR * 0.45f))
                drawCircle(pawColor, radius = pawR * 0.38f, center = Offset(burst.x, burst.y - pawR * 0.8f))
                drawCircle(pawColor, radius = pawR * 0.34f, center = Offset(burst.x + pawR * 0.8f, burst.y - pawR * 0.45f))

                val dropletCount = 8
                for (d in 0 until dropletCount) {
                    val angle = (d.toFloat() / dropletCount) * 2f * PI.toFloat()
                    val dist = burst.maxRadius * (0.35f + 0.85f * p)
                    val dx = burst.x + cos(angle) * dist
                    val dy = burst.y + sin(angle) * dist
                    drawCircle(
                        color = burst.tint.copy(alpha = alpha * 0.9f),
                        radius = (7.dp.toPx() * alpha).coerceAtLeast(1.5f),
                        center = Offset(dx, dy)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawKittyCloud(
    center: Offset,
    scale: Float
) {
    val cloudColor = Color.White.copy(alpha = 0.74f)
    val baseR = 32.dp.toPx() * scale
    // Cute rounded cat ears peeking out the top of each cloud!
    val leftEar = Path().apply {
        moveTo(center.x - baseR * 0.85f, center.y - baseR * 0.45f)
        lineTo(center.x - baseR * 0.62f, center.y - baseR * 1.42f)
        lineTo(center.x - baseR * 0.12f, center.y - baseR * 0.75f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(center.x + baseR * 0.12f, center.y - baseR * 0.75f)
        lineTo(center.x + baseR * 0.62f, center.y - baseR * 1.42f)
        lineTo(center.x + baseR * 0.85f, center.y - baseR * 0.45f)
        close()
    }
    drawPath(leftEar, color = cloudColor)
    drawPath(rightEar, color = cloudColor)

    drawCircle(cloudColor, radius = baseR, center = center)
    drawCircle(cloudColor, radius = baseR * 0.78f, center = Offset(center.x - baseR * 0.92f, center.y + baseR * 0.16f))
    drawCircle(cloudColor, radius = baseR * 0.82f, center = Offset(center.x + baseR * 0.92f, center.y + baseR * 0.16f))
}
