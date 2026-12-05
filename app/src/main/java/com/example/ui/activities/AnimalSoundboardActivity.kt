package com.example.ui.activities

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.model.CatFriend
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 4-card Cat Soundboard designed for panoramic tablet landscape display.
 * Displays 4 chunky storybook kitten cards side-by-side in landscape with bouncy spring
 * squash-stretch physics, playful wiggle, popping meow/purr/mew/chirp callouts, and paw accents.
 */
@Composable
fun AnimalSoundboardActivity(
    onCatTapped: (CatFriend) -> Unit,
    modifier: Modifier = Modifier
) {
    val cats = CatFriend.entries

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 18.dp, end = 18.dp, top = 66.dp, bottom = 12.dp)
            .testTag("animal_soundboard_grid")
    ) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            // Panoramic 4-across kitten row tailored for landscape tablets
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                cats.forEach { cat ->
                    CatSoundCard(
                        cat = cat,
                        onTap = { onCatTapped(cat) },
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
                    CatSoundCard(
                        cat = cats[0],
                        onTap = { onCatTapped(cats[0]) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    CatSoundCard(
                        cat = cats[1],
                        onTap = { onCatTapped(cats[1]) },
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
                    CatSoundCard(
                        cat = cats[2],
                        onTap = { onCatTapped(cats[2]) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    CatSoundCard(
                        cat = cats[3],
                        onTap = { onCatTapped(cats[3]) },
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
private fun CatSoundCard(
    cat: CatFriend,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var tapCount by remember { mutableIntStateOf(0) }
    var showSoundBubble by remember { mutableStateOf(false) }

    val cardScale = remember { Animatable(1f) }
    val cardRotation = remember { Animatable(0f) }
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(tapCount) {
        if (tapCount == 0) return@LaunchedEffect
        showSoundBubble = true

        val bounceJob = launch {
            cardScale.snapTo(0.88f)
            cardScale.animateTo(
                targetValue = 1.07f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            cardScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        val wiggleJob = launch {
            val dir = if (tapCount % 2 == 0) 1f else -1f
            cardRotation.animateTo(
                targetValue = 4.5f * dir,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
            cardRotation.animateTo(
                targetValue = -3f * dir,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            cardRotation.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }

        bounceJob.join()
        wiggleJob.join()
        delay(650L)
        showSoundBubble = false
    }

    val catName = stringResource(cat.nameRes)
    val catSound = stringResource(cat.soundTextRes)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = cat.cardBackground,
        border = BorderStroke(3.dp, cat.cardBorder),
        shadowElevation = 6.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = cardScale.value
                scaleY = cardScale.value
                rotationZ = cardRotation.value
            }
            .clip(MaterialTheme.shapes.large)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                tapCount++
                onTap()
            }
            .testTag("cat_card_${cat.name.lowercase()}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Illustrated storybook kitten portrait
            Image(
                painter = painterResource(cat.drawableRes),
                contentDescription = "$catName the kitten, says $catSound",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 10.dp, end = 10.dp, top = 20.dp, bottom = 44.dp)
            )

            // Warm kitten name ribbon with tiny paw icon
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, cat.cardBorder.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = cat.badgeColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = catName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Spring-popping Cat Sound Bubble ("MEOW!", "PURR!", "MEW!", "CHIRP!")
            AnimatedVisibility(
                visible = showSoundBubble,
                enter = scaleIn(
                    initialScale = 0.4f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn(),
                exit = scaleOut(targetScale = 0.7f) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = cat.badgeColor,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = catSound,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                }
            }

            // Joyful top-left paw bounce badge when tapped
            AnimatedVisibility(
                visible = showSoundBubble,
                enter = scaleIn(
                    initialScale = 0.3f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ) + fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = cat.badgeColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
