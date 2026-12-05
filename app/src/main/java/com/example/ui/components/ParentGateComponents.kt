package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.WorkbookActivity
import com.example.ui.theme.PalmRestBg
import com.example.ui.theme.PalmRestWave
import kotlinx.coroutines.delay
import kotlin.math.ceil

private const val PARENT_GATE_HOLD_MS = 3000L

/**
 * Top-left Parent Gate trigger: requires a continuous 3-second press-and-hold
 * to prevent a 1-year-old from accidentally switching activities during a flight.
 */
@Composable
fun ParentGateLockButton(
    onUnlocked: () -> Unit,
    onHoldStep: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }
    var showBriefHint by remember { mutableStateOf(false) }
    var unlockedThisGesture by remember { mutableStateOf(false) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val outlineColor = MaterialTheme.colorScheme.outline
    val iconColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gateCd = stringResource(R.string.parent_gate_cd)

    LaunchedEffect(isHolding) {
        if (isHolding) {
            unlockedThisGesture = false
            val startTime = System.currentTimeMillis()
            var lastTickStep = 0
            while (isHolding) {
                val elapsed = System.currentTimeMillis() - startTime
                val progress = (elapsed.toFloat() / PARENT_GATE_HOLD_MS).coerceIn(0f, 1f)
                holdProgress = progress

                val currentStep = (elapsed / 1000L).toInt()
                if (currentStep in 1..2 && currentStep > lastTickStep) {
                    lastTickStep = currentStep
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onHoldStep(currentStep)
                }

                if (elapsed >= PARENT_GATE_HOLD_MS) {
                    unlockedThisGesture = true
                    isHolding = false
                    holdProgress = 0f
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onUnlocked()
                    break
                }
                delay(16L)
            }
        } else {
            if (!unlockedThisGesture && holdProgress > 0f) {
                showBriefHint = true
            }
            holdProgress = 0f
        }
    }

    LaunchedEffect(showBriefHint) {
        if (showBriefHint) {
            delay(1700L)
            showBriefHint = false
        }
    }

    val secondsRemaining = ceil(((1f - holdProgress) * 3f).toDouble()).toInt().coerceIn(1, 3)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(54.dp)
                .testTag("parent_gate_lock_button")
                .semantics { contentDescription = gateCd }
                .clip(CircleShape)
                .background(surfaceColor.copy(alpha = if (isHolding) 0.96f else 0.76f))
                .border(
                    width = 1.5.dp,
                    color = if (isHolding) primaryColor.copy(alpha = 0.65f) else outlineColor.copy(alpha = 0.55f),
                    shape = CircleShape
                )
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        isHolding = true
                        waitForUpOrCancellation()
                        isHolding = false
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                if (holdProgress > 0f) {
                    val strokePx = 4.5.dp.toPx()
                    drawArc(
                        color = primaryColor.copy(alpha = 0.18f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(size.width - strokePx, size.height - strokePx)
                    )
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = holdProgress * 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(size.width - strokePx, size.height - strokePx)
                    )
                }
            }

            Icon(
                imageVector = if (holdProgress > 0.85f) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (isHolding) primaryColor else iconColor.copy(alpha = 0.80f),
                modifier = Modifier.size(22.dp)
            )
        }

        AnimatedVisibility(
            visible = isHolding || showBriefHint,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(260))
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    text = if (isHolding) "${secondsRemaining}s..." else stringResource(R.string.parent_gate_hold_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isHolding) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Calm, strictly non-interactive bottom 15% Cat-Paw Palm-Rest Safe Zone.
 * Absorbs accidental toddler palm/wrist touches at the bottom edge of the landscape tablet.
 */
@Composable
fun PalmRestSafeZone(
    height: Dp,
    modifier: Modifier = Modifier
) {
    val palmZoneCd = stringResource(R.string.palm_rest_zone_cd)
    val pawColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag("palm_rest_safe_zone")
            .semantics { contentDescription = palmZoneCd }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = PalmRestBg)

            // Gentle scalloped wave along the top border
            val wavePath = Path().apply {
                moveTo(0f, 8.dp.toPx())
                val waveWidth = 52.dp.toPx()
                var x = 0f
                while (x < size.width + waveWidth) {
                    quadraticTo(x + waveWidth * 0.25f, 0f, x + waveWidth * 0.5f, 6.dp.toPx())
                    quadraticTo(x + waveWidth * 0.75f, 12.dp.toPx(), x + waveWidth, 6.dp.toPx())
                    x += waveWidth
                }
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = wavePath, color = PalmRestBg)

            drawLine(
                color = PalmRestWave,
                start = Offset(0f, 1.dp.toPx()),
                end = Offset(size.width, 1.dp.toPx()),
                strokeWidth = 2.dp.toPx()
            )

            // Subtle decorative trail of tiny cat paw prints across the palm-rest cushion
            val pawStep = 76.dp.toPx()
            var px = pawStep * 0.5f
            var index = 0
            while (px < size.width) {
                val py = size.height * if (index % 2 == 0) 0.48f else 0.62f
                drawTinyPawPrint(
                    center = Offset(px, py),
                    scale = 1.0f,
                    color = pawColor
                )
                px += pawStep
                index++
            }
        }
    }
}

private fun DrawScope.drawTinyPawPrint(
    center: Offset,
    scale: Float,
    color: Color
) {
    val mainR = 5.5.dp.toPx() * scale
    val toeR = 2.4.dp.toPx() * scale
    drawCircle(color = color, radius = mainR, center = Offset(center.x, center.y + 2.dp.toPx() * scale))
    drawCircle(color = color, radius = toeR, center = Offset(center.x - 6.dp.toPx() * scale, center.y - 3.5.dp.toPx() * scale))
    drawCircle(color = color, radius = toeR, center = Offset(center.x, center.y - 6.dp.toPx() * scale))
    drawCircle(color = color, radius = toeR, center = Offset(center.x + 6.dp.toPx() * scale, center.y - 3.5.dp.toPx() * scale))
}

/**
 * Landscape-optimized Parent Gate modal switcher featuring the aviator kitten badge,
 * 4 panoramic activity picker cards, mute toggle, and contextual clear/reset controls.
 */
@Composable
fun ParentGateOverlay(
    visible: Boolean,
    currentActivity: WorkbookActivity,
    isMuted: Boolean,
    onSelectActivity: (WorkbookActivity) -> Unit,
    onToggleMute: () -> Unit,
    onClearPaint: () -> Unit,
    onResetPeekABoo: () -> Unit,
    onDismiss: () -> Unit
) {
    if (visible) {
        BackHandler { onDismiss() }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(180))
    ) {
        BoxWithConstraints(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.52f))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                }
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            val useFourAcross = maxWidth >= 680.dp

            androidx.compose.animation.AnimatedVisibility(
                visible = visible,
                enter = scaleIn(initialScale = 0.93f, animationSpec = tween(220)) + fadeIn(),
                exit = scaleOut(targetScale = 0.95f, animationSpec = tween(160)) + fadeOut()
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 6.dp,
                    shadowElevation = 14.dp,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 860.dp)
                        .testTag("parent_gate_modal")
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 18.dp)
                    ) {
                        // Header row with aviator kitten icon + offline badge inline for compact landscape height
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_cat_icon_1796451381464),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.parent_gate_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = stringResource(R.string.parent_gate_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FlightTakeoff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.parent_gate_offline_badge),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("parent_gate_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.parent_gate_resume_play),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Panoramic 4-across row on landscape tablets, 2x2 fallback on compact widths
                        val activities = WorkbookActivity.entries
                        val icons = listOf(
                            Icons.Rounded.Brush,
                            Icons.Rounded.Pets,
                            Icons.Rounded.BubbleChart,
                            Icons.Rounded.AutoAwesome
                        )

                        if (useFourAcross) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                activities.forEachIndexed { idx, act ->
                                    ActivityPickerCard(
                                        activity = act,
                                        icon = icons[idx],
                                        selected = currentActivity == act,
                                        onClick = { onSelectActivity(act) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    ActivityPickerCard(
                                        activity = activities[0],
                                        icon = icons[0],
                                        selected = currentActivity == activities[0],
                                        onClick = { onSelectActivity(activities[0]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ActivityPickerCard(
                                        activity = activities[1],
                                        icon = icons[1],
                                        selected = currentActivity == activities[1],
                                        onClick = { onSelectActivity(activities[1]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    ActivityPickerCard(
                                        activity = activities[2],
                                        icon = icons[2],
                                        selected = currentActivity == activities[2],
                                        onClick = { onSelectActivity(activities[2]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    ActivityPickerCard(
                                        activity = activities[3],
                                        icon = icons[3],
                                        selected = currentActivity == activities[3],
                                        onClick = { onSelectActivity(activities[3]) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bottom parent controls row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onToggleMute,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("parent_gate_mute_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        if (isMuted) R.string.parent_gate_sound_muted
                                        else R.string.parent_gate_sound_on
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            if (currentActivity == WorkbookActivity.FINGER_PAINT) {
                                OutlinedButton(
                                    onClick = onClearPaint,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("parent_gate_clear_paint_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CleaningServices,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.parent_gate_clear_paint),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            } else if (currentActivity == WorkbookActivity.PEEK_A_BOO) {
                                OutlinedButton(
                                    onClick = onResetPeekABoo,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("parent_gate_reset_peekaboo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.parent_gate_reset_peekaboo),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Button(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("parent_gate_resume_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.parent_gate_resume_play),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityPickerCard(
    activity: WorkbookActivity,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderWidth by animateFloatAsState(
        targetValue = if (selected) 3f else 1.5f,
        label = "activity_border"
    )

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = activity.containerColor,
        border = BorderStroke(
            width = borderWidth.dp,
            color = if (selected) activity.accentColor else activity.accentColor.copy(alpha = 0.28f)
        ),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("activity_option_${activity.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(activity.accentColor.copy(alpha = 0.18f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = activity.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = activity.accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(activity.titleRes),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = stringResource(activity.descRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
