package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.audio.ToddlerSoundEngine
import com.example.model.CatFriend
import com.example.model.PaintBrushColor
import com.example.model.WorkbookActivity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class WorkbookUiState(
    val currentActivity: WorkbookActivity = WorkbookActivity.FINGER_PAINT,
    val isParentGateOpen: Boolean = false,
    val isMuted: Boolean = false,
    val selectedBrushColor: PaintBrushColor = PaintBrushColor.RAINBOW,
    val clearPaintTrigger: Int = 0,
    val revealedPeekABooCards: Set<CatFriend> = emptySet(),
    val poppedBubbleCount: Int = 0
)

class WorkbookViewModel : ViewModel() {

    val soundEngine = ToddlerSoundEngine()

    private val _uiState = MutableStateFlow(WorkbookUiState())
    val uiState: StateFlow<WorkbookUiState> = _uiState.asStateFlow()

    fun openParentGate() {
        soundEngine.playGateUnlocked()
        _uiState.update { it.copy(isParentGateOpen = true) }
    }

    fun closeParentGate() {
        _uiState.update { it.copy(isParentGateOpen = false) }
    }

    fun selectActivity(activity: WorkbookActivity) {
        _uiState.update {
            it.copy(
                currentActivity = activity,
                isParentGateOpen = false
            )
        }
    }

    fun toggleMute() {
        _uiState.update { state ->
            val nextMuted = !state.isMuted
            soundEngine.setMuted(nextMuted)
            state.copy(isMuted = nextMuted)
        }
    }

    fun selectBrushColor(brushColor: PaintBrushColor) {
        _uiState.update { it.copy(selectedBrushColor = brushColor) }
        soundEngine.playPaintSparkle(normalizedY = 0.25f, isStrokeStart = true)
    }

    fun clearPaintCanvas() {
        _uiState.update {
            it.copy(
                clearPaintTrigger = it.clearPaintTrigger + 1,
                isParentGateOpen = false
            )
        }
    }

    fun togglePeekABooCard(cat: CatFriend) {
        var willReveal = false
        _uiState.update { state ->
            val updated = state.revealedPeekABooCards.toMutableSet()
            if (updated.contains(cat)) {
                updated.remove(cat)
                willReveal = false
            } else {
                updated.add(cat)
                willReveal = true
            }
            state.copy(revealedPeekABooCards = updated)
        }
        soundEngine.playPeekABooFlip(revealed = willReveal)
        if (willReveal) {
            soundEngine.playCatSound(cat)
        }
    }

    fun resetPeekABooCards() {
        _uiState.update {
            it.copy(
                revealedPeekABooCards = emptySet(),
                isParentGateOpen = false
            )
        }
    }

    fun onCatTapped(cat: CatFriend) {
        soundEngine.playCatSound(cat)
    }

    fun onBubblePopped(sizeRatio: Float) {
        soundEngine.playBubblePop(sizeRatio)
        _uiState.update { it.copy(poppedBubbleCount = it.poppedBubbleCount + 1) }
    }

    fun onPaintTouch(normalizedY: Float, isStart: Boolean) {
        soundEngine.playPaintSparkle(normalizedY, isStart)
    }

    fun onGateHoldStep(step: Int) {
        soundEngine.playGateHoldTick(step)
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
