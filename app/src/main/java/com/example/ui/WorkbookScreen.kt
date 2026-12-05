package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.WorkbookActivity
import com.example.ui.activities.AnimalSoundboardActivity
import com.example.ui.activities.FingerPaintActivity
import com.example.ui.activities.PeekABooActivity
import com.example.ui.activities.SlowBubblePopActivity
import com.example.ui.components.PalmRestSafeZone
import com.example.ui.components.ParentGateLockButton
import com.example.ui.components.ParentGateOverlay
import com.example.viewmodel.WorkbookViewModel

/**
 * Root workbook shell enforcing:
 * 1. Top 85% interactive toddler play area across the 4 offline activities.
 * 2. Bottom 15% strictly non-interactive Palm-Rest Safe Zone to prevent accidental palm touches.
 * 3. Top-left 3-second hold Parent Gate lock button for switching activities & controls.
 */
@Composable
fun WorkbookScreen(
    viewModel: WorkbookViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topAndSidesInsets = WindowInsets.safeDrawing.only(
        WindowInsetsSides.Top + WindowInsetsSides.Horizontal
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Strictly reserve the bottom 15% of total screen height free of all buttons
        val palmRestHeight = maxHeight * 0.15f

        Column(modifier = Modifier.fillMaxSize()) {
            // Top 85%: Active Toddler Play Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Crossfade(
                    targetState = uiState.currentActivity,
                    animationSpec = tween(durationMillis = 320),
                    label = "activity_transition",
                    modifier = Modifier.fillMaxSize()
                ) { activity ->
                    when (activity) {
                        WorkbookActivity.FINGER_PAINT -> {
                            FingerPaintActivity(
                                selectedBrushColor = uiState.selectedBrushColor,
                                clearTrigger = uiState.clearPaintTrigger,
                                onSelectBrushColor = viewModel::selectBrushColor,
                                onPaintTouch = viewModel::onPaintTouch,
                                modifier = Modifier.windowInsetsPadding(topAndSidesInsets)
                            )
                        }

                        WorkbookActivity.ANIMAL_SOUNDBOARD -> {
                            AnimalSoundboardActivity(
                                onCatTapped = viewModel::onCatTapped,
                                modifier = Modifier.windowInsetsPadding(topAndSidesInsets)
                            )
                        }

                        WorkbookActivity.SLOW_BUBBLE_POP -> {
                            // Full-bleed dreamy sky backdrop right up to the status bar edge
                            SlowBubblePopActivity(
                                onBubblePopped = viewModel::onBubblePopped
                            )
                        }

                        WorkbookActivity.PEEK_A_BOO -> {
                            PeekABooActivity(
                                revealedCards = uiState.revealedPeekABooCards,
                                onToggleCard = viewModel::togglePeekABooCard,
                                modifier = Modifier.windowInsetsPadding(topAndSidesInsets)
                            )
                        }
                    }
                }

                // Top-left 3-second press-and-hold Parent Gate lock icon
                ParentGateLockButton(
                    onUnlocked = viewModel::openParentGate,
                    onHoldStep = viewModel::onGateHoldStep,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .windowInsetsPadding(topAndSidesInsets)
                        .padding(start = 12.dp, top = 8.dp)
                )
            }

            // Bottom 15%: Protected non-interactive Palm-Rest Safe Zone
            PalmRestSafeZone(height = palmRestHeight)
        }

        // Parent Gate activity switcher modal overlay
        ParentGateOverlay(
            visible = uiState.isParentGateOpen,
            currentActivity = uiState.currentActivity,
            isMuted = uiState.isMuted,
            onSelectActivity = viewModel::selectActivity,
            onToggleMute = viewModel::toggleMute,
            onClearPaint = viewModel::clearPaintCanvas,
            onResetPeekABoo = viewModel::resetPeekABooCards,
            onDismiss = viewModel::closeParentGate
        )
    }
}
