package com.example.game.core

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.game.audio.RetroAudioSynth
import com.example.game.model.GameUiSnapshot
import com.example.game.storage.SaveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val saveRepository = SaveRepository(application.applicationContext)
    private val audio = RetroAudioSynth()
    val engine = GameEngine(saveRepository, audio)

    private val _uiState = MutableStateFlow(engine.buildSnapshot())
    val uiState: StateFlow<GameUiSnapshot> = _uiState.asStateFlow()

    private var accumulator = 0f

    fun onFrame(deltaSeconds: Float) {
        val clamped = deltaSeconds.coerceIn(0f, 0.05f)
        accumulator += clamped
        val fixedDt = 1f / 60f
        var steps = 0
        while (accumulator >= fixedDt && steps < 3) {
            engine.tick(fixedDt)
            accumulator -= fixedDt
            steps++
        }
        if (steps == 0) {
            // Keep smooth visual cadence on high refresh displays
            _uiState.value = engine.buildSnapshot()
        } else {
            _uiState.value = engine.buildSnapshot()
        }
    }

    fun setMoveInput(x: Float, y: Float) {
        engine.moveInputX = x
        engine.moveInputY = y
    }

    fun setFireHeld(held: Boolean) {
        engine.fireHeld = held
        if (held) {
            engine.fireOnce()
        }
    }

    fun setAimCursor(worldX: Float?, worldY: Float?) {
        engine.setAimCursor(worldX, worldY)
    }

    fun dash() = engine.triggerDash()
    fun reload() = engine.triggerReload()
    fun cqcOrInteract() = engine.triggerCqcOrInteract()
    fun switchWeapon() = engine.switchWeapon()
    fun heal() = engine.triggerHeal()
    fun toggleFocus() = engine.toggleFocus()

    fun startCampaign() {
        engine.startNewOrContinueCampaign()
        _uiState.value = engine.buildSnapshot()
    }

    fun startLevel(index: Int) {
        engine.startLevel(index)
        _uiState.value = engine.buildSnapshot()
    }

    fun restartLevel() {
        engine.startLevel(engine.level.index, skipIntro = true)
        _uiState.value = engine.buildSnapshot()
    }

    fun nextLevel() {
        val next = (engine.level.index + 1).coerceAtMost(com.example.game.levels.LevelDefinitions.ALL.lastIndex)
        engine.startLevel(next)
        _uiState.value = engine.buildSnapshot()
    }

    fun advanceDialogue() {
        engine.advanceDialogue()
        _uiState.value = engine.buildSnapshot()
    }

    fun skipDialogue() {
        engine.skipDialogue()
        _uiState.value = engine.buildSnapshot()
    }

    fun openChapterSelect() {
        engine.openChapterSelect()
        _uiState.value = engine.buildSnapshot()
    }

    fun returnToTitle() {
        engine.returnToTitle()
        _uiState.value = engine.buildSnapshot()
    }

    fun togglePause() {
        engine.togglePause()
        _uiState.value = engine.buildSnapshot()
    }

    fun closeShop() {
        engine.closeShop()
        _uiState.value = engine.buildSnapshot()
    }

    fun buyShopItem(itemId: String) {
        engine.buyShopItem(itemId)
        _uiState.value = engine.buildSnapshot()
    }

    fun toggleMute() {
        engine.toggleMute()
        _uiState.value = engine.buildSnapshot()
    }

    fun toggleHighContrast() {
        engine.toggleHighContrast()
        _uiState.value = engine.buildSnapshot()
    }

    fun setHudScale(scale: Float) {
        engine.setHudScale(scale)
        _uiState.value = engine.buildSnapshot()
    }

    override fun onCleared() {
        super.onCleared()
        audio.release()
    }
}
