package com.example.ui.activities

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CatFriend

/**
 * Cat-themed Peek-a-Mew 3D Flip Cards in a panoramic landscape tablet row.
 * Four cozy cat hiding spots (Cardboard Box, Yarn Basket, Sunny Window, Cozy Blanket)
 * with adorable peeking cat ears & eyes flip smoothly in 3D to reveal smiling kittens!
 */
@Composable
fun PeekABooActivity(
    revealedCards: Set<CatFriend>,
    onToggleCard: (CatFriend) -> Unit,
    modifier: Modifier = Modifier
) {
    val cats = CatFriend.entries

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 18.dp, end = 18.dp, top = 66.dp, bottom = 12.dp)
            .testTag("peekaboo_cards_grid")
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                cats.forEach { cat ->
                    PeekABooFlipCard(
                        cat = cat,
                        isRevealed = revealedCards.contains(cat),
                        onToggle = { onToggleCard(cat) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    PeekABooFlipCard(
                        cat = cats[0],
                        isRevealed = revealedCards.contains(cats[0]),
                        onToggle = { onToggleCard(cats[0]) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    PeekABooFlipCard(
                        cat = cats[1],
                        isRevealed = revealedCards.contains(cats[1]),
                        onToggle = { onToggleCard(cats[1]) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    PeekABooFlipCard(
                        cat = cats[2],
                        isRevealed = revealedCards.contains(cats[2]),
                        onToggle = { onToggleCard(cats[2]) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    PeekABooFlipCard(
                        cat = cats[3],
                        isRevealed = revealedCards.contains(cats[3]),
                        onToggle = { onToggleCard(cats[3]) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun PeekABooFlipCard(
    cat: CatFriend,
    isRevealed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current.density
    val interactionSource = remember { MutableInteractionSource() }

    val rotationY by animateFloatAsState(
        targetValue = if (isRevealed) 180f else 0f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessLow
        ),
        label = "peekaboo_flip_${cat.name}"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "peek_pulse")
    val inviteScale by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "invite_scale"
    )

    val showingBack = rotationY > 90f
    val hidingLabel = stringResource(cat.hidingSpotRes)
    val catName = stringResource(cat.nameRes)

    Box(
        modifier = modifier
            .graphicsLayer {
                this.rotationY = rotationY
                cameraDistance = 14f * density
                if (!isRevealed) {
                    scaleX = inviteScale
                    scaleY = inviteScale
                }
            }
            .clip(MaterialTheme.shapes.large)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            }
            .testTag("peekaboo_card_${cat.name.lowercase()}")
    ) {
        if (!showingBack) {
            PeekABooFrontFace(
                cat = cat,
                hidingLabel = hidingLabel
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { this.rotationY = 180f }
            ) {
                PeekABooRevealedFace(
                    cat = cat,
                    catName = catName
                )
            }
        }
    }
}

@Composable
private fun PeekABooFrontFace(
    cat: CatFriend,
    hidingLabel: String
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = cat.doorPrimaryColor,
        border = BorderStroke(3.dp, Color.White.copy(alpha = 0.88f)),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Illustrated cozy cat hiding spot background
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (cat) {
                    CatFriend.TABBY -> drawCardboardBoxScene(cat.doorAccentColor)
                    CatFriend.TUXEDO -> drawYarnBasketScene(cat.doorAccentColor)
                    CatFriend.CALICO -> drawSunnyWindowScene(cat.doorAccentColor)
                    CatFriend.SIAMESE -> drawCozyBlanketScene(cat.doorAccentColor)
                }
            }

            // Cute peeking kitty silhouette with triangular cat ears + blinking-ready eyes!
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 26.dp)
            ) {
                // Two cute triangular cat ears sitting right atop the peeking eyes pill
                Canvas(
                    modifier = Modifier.size(width = 76.dp, height = 22.dp)
                ) {
                    val earColor = Color(0xFF3E2F26)
                    val innerEar = Color(0xFFFFB5C2)
                    // Left ear
                    val leftEar = Path().apply {
                        moveTo(6.dp.toPx(), size.height)
                        lineTo(18.dp.toPx(), 1.dp.toPx())
                        lineTo(31.dp.toPx(), size.height)
                        close()
                    }
                    drawPath(leftEar, color = earColor)
                    val leftInner = Path().apply {
                        moveTo(11.dp.toPx(), size.height)
                        lineTo(18.dp.toPx(), 7.dp.toPx())
                        lineTo(25.dp.toPx(), size.height)
                        close()
                    }
                    drawPath(leftInner, color = innerEar)

                    // Right ear
                    val rightEar = Path().apply {
                        moveTo(size.width - 31.dp.toPx(), size.height)
                        lineTo(size.width - 18.dp.toPx(), 1.dp.toPx())
                        lineTo(size.width - 6.dp.toPx(), size.height)
                        close()
                    }
                    drawPath(rightEar, color = earColor)
                    val rightInner = Path().apply {
                        moveTo(size.width - 25.dp.toPx(), size.height)
                        lineTo(size.width - 18.dp.toPx(), 7.dp.toPx())
                        lineTo(size.width - 11.dp.toPx(), size.height)
                        close()
                    }
                    drawPath(rightInner, color = innerEar)
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF3E2F26).copy(alpha = 0.90f),
                    border = BorderStroke(2.5.dp, Color.White.copy(alpha = 0.92f))
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        PeekingEye()
                        PeekingEye()
                    }
                }
            }

            // Hiding spot label pill at bottom
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 10.dp, end = 10.dp, bottom = 12.dp)
            ) {
                Text(
                    text = hidingLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun PeekingEye() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Color(0xFF3E2F26))
        )
    }
}

@Composable
private fun PeekABooRevealedFace(
    cat: CatFriend,
    catName: String
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = cat.cardBackground,
        border = BorderStroke(3.dp, cat.cardBorder),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(cat.drawableRes),
                contentDescription = "${stringResource(R.string.peekaboo_prompt)} $catName",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, end = 8.dp, top = 36.dp, bottom = 42.dp)
            )

            // Joyful "Peek-a-Mew!" banner at top
            Surface(
                shape = RoundedCornerShape(50),
                color = cat.badgeColor,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.peekaboo_prompt),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            // Kitten name badge at bottom
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, cat.cardBorder.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = cat.badgeColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = catName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCardboardBoxScene(accent: Color) {
    // Folded cardboard top flap seam
    val flapY = size.height * 0.24f
    drawRect(
        color = accent.copy(alpha = 0.32f),
        topLeft = Offset.Zero,
        size = Size(size.width, flapY)
    )
    drawLine(
        color = accent.copy(alpha = 0.72f),
        start = Offset(0f, flapY),
        end = Offset(size.width, flapY),
        strokeWidth = 4.dp.toPx()
    )
    // Center packing tape vertical strip
    val tapeW = 28.dp.toPx()
    drawRect(
        color = Color(0xFFFFEBC6).copy(alpha = 0.58f),
        topLeft = Offset((size.width - tapeW) / 2f, 0f),
        size = Size(tapeW, size.height * 0.42f)
    )
    // Cute corner shipping stamp lines
    drawRoundRect(
        color = Color.White.copy(alpha = 0.42f),
        topLeft = Offset(16.dp.toPx(), size.height * 0.68f),
        size = Size(44.dp.toPx(), 26.dp.toPx()),
        cornerRadius = CornerRadius(6.dp.toPx()),
        style = Stroke(width = 2.5.dp.toPx())
    )
}

private fun DrawScope.drawYarnBasketScene(accent: Color) {
    // Cozy woven basket horizontal & vertical lines
    val weaveColor = Color.White.copy(alpha = 0.24f)
    val stepY = 26.dp.toPx()
    var y = stepY
    while (y < size.height) {
        drawLine(weaveColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 3.dp.toPx())
        y += stepY
    }
    val stepX = 32.dp.toPx()
    var x = stepX
    while (x < size.width) {
        drawLine(weaveColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
        x += stepX
    }
    // Two plump yarn balls tucked in the corners
    val r1 = size.minDimension * 0.19f
    val c1 = Offset(size.width * 0.24f, size.height * 0.74f)
    drawCircle(color = accent, radius = r1, center = c1)
    drawArc(
        color = Color.White.copy(alpha = 0.5f),
        startAngle = -30f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(c1.x - r1 * 0.7f, c1.y - r1 * 0.7f),
        size = Size(r1 * 1.4f, r1 * 1.4f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
    )

    val r2 = size.minDimension * 0.16f
    val c2 = Offset(size.width * 0.78f, size.height * 0.22f)
    drawCircle(color = Color(0xFFFFD166), radius = r2, center = c2)
    drawArc(
        color = Color.White.copy(alpha = 0.55f),
        startAngle = 20f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(c2.x - r2 * 0.7f, c2.y - r2 * 0.7f),
        size = Size(r2 * 1.4f, r2 * 1.4f),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSunnyWindowScene(accent: Color) {
    // Diagonal warm sunbeam strip
    val beamPath = Path().apply {
        moveTo(size.width * 0.15f, 0f)
        lineTo(size.width * 0.65f, 0f)
        lineTo(size.width, size.height * 0.80f)
        lineTo(size.width * 0.55f, size.height)
        close()
    }
    drawPath(beamPath, color = accent.copy(alpha = 0.38f))

    // Warm cream window crossbars
    val paneColor = Color.White.copy(alpha = 0.62f)
    drawLine(paneColor, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), strokeWidth = 8.dp.toPx())
    drawLine(paneColor, Offset(0f, size.height * 0.52f), Offset(size.width, size.height * 0.52f), strokeWidth = 8.dp.toPx())

    // Cheerful little sun in upper right corner
    drawCircle(
        color = Color(0xFFFFD86B),
        radius = size.minDimension * 0.15f,
        center = Offset(size.width * 0.80f, size.height * 0.18f)
    )
}

private fun DrawScope.drawCozyBlanketScene(accent: Color) {
    // Quilted diamond stitch pattern
    val stitchColor = accent.copy(alpha = 0.36f)
    val step = 38.dp.toPx()
    var x = -size.height
    while (x < size.width + size.height) {
        drawLine(stitchColor, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 2.dp.toPx())
        drawLine(stitchColor, Offset(x + size.height, 0f), Offset(x, size.height), strokeWidth = 2.dp.toPx())
        x += step
    }
    // Soft ruffled blanket trim at top
    drawRoundRect(
        color = accent.copy(alpha = 0.45f),
        topLeft = Offset(12.dp.toPx(), 12.dp.toPx()),
        size = Size(size.width - 24.dp.toPx(), size.height - 24.dp.toPx()),
        cornerRadius = CornerRadius(22.dp.toPx()),
        style = Stroke(width = 4.dp.toPx())
    )
}
