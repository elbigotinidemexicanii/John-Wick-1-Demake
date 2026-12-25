package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntSize
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.core.GameViewModel
import com.example.game.model.GameScreen
import com.example.game.model.LOGICAL_HEIGHT
import com.example.game.model.LOGICAL_WIDTH
import com.example.game.ui.CampaignCompleteOverlay
import com.example.game.ui.ChapterSelectOverlay
import com.example.game.ui.ContinentalShopOverlay
import com.example.game.ui.DialogueOverlay
import com.example.game.ui.GameCanvas
import com.example.game.ui.GameOverOverlay
import com.example.game.ui.LevelCompleteOverlay
import com.example.game.ui.MinimalTopHud
import com.example.game.ui.PauseSettingsOverlay
import com.example.game.ui.TitleOverlay
import com.example.game.ui.TouchControlsOverlay
import com.example.ui.theme.MyApplicationTheme
import kotlin.math.min

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureImmersiveBars()

        setContent {
            MyApplicationTheme {
                BabaYagaGameScreen(viewModel = gameViewModel)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            configureImmersiveBars()
        }
    }

    private fun configureImmersiveBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun BabaYagaGameScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    val focusRequester = remember { FocusRequester() }
    var showTitleOptions by remember { mutableStateOf(false) }
    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val pressedKeys = remember { mutableSetOf<Key>() }

    // Keep screen awake during active combat & dialogues
    DisposableEffect(state.screen) {
        val window = (view.context as? ComponentActivity)?.window
        if (state.screen == GameScreen.PLAYING || state.screen == GameScreen.DIALOGUE) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Request keyboard focus on mount
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Fixed-timestep 60 Hz simulation loop
    LaunchedEffect(viewModel) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = (nanos - lastNanos) / 1_000_000_000f
                    viewModel.onFrame(dt)
                }
                lastNanos = nanos
            }
        }
    }

    // Handle Android Back button cleanly across custom screens
    BackHandler(enabled = state.screen != GameScreen.TITLE || showTitleOptions) {
        when {
            showTitleOptions -> showTitleOptions = false
            state.screen == GameScreen.PLAYING -> viewModel.togglePause()
            state.screen == GameScreen.PAUSE -> viewModel.togglePause()
            state.screen == GameScreen.CONTINENTAL_SHOP -> viewModel.closeShop()
            state.screen == GameScreen.DIALOGUE -> viewModel.skipDialogue()
            state.screen == GameScreen.CHAPTER_SELECT -> viewModel.returnToTitle()
            state.screen == GameScreen.LEVEL_COMPLETE -> viewModel.returnToTitle()
            state.screen == GameScreen.GAME_OVER -> viewModel.returnToTitle()
            state.screen == GameScreen.CAMPAIGN_COMPLETE -> viewModel.returnToTitle()
        }
    }

    fun syncKeyboardMove() {
        var x = 0f
        var y = 0f
        if (Key.A in pressedKeys || Key.DirectionLeft in pressedKeys) x -= 1f
        if (Key.D in pressedKeys || Key.DirectionRight in pressedKeys) x += 1f
        if (Key.W in pressedKeys || Key.DirectionUp in pressedKeys) y -= 1f
        if (Key.S in pressedKeys || Key.DirectionDown in pressedKeys) y += 1f
        viewModel.setMoveInput(x, y)
    }

    val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onSizeChanged { viewportSize = it }
            .onPreviewKeyEvent { event ->
                val isDown = event.type == KeyEventType.KeyDown
                val isUp = event.type == KeyEventType.KeyUp
                if (!isDown && !isUp) return@onPreviewKeyEvent false

                when (state.screen) {
                    GameScreen.DIALOGUE -> {
                        if (isDown && (event.key == Key.Enter || event.key == Key.Spacebar || event.key == Key.E)) {
                            viewModel.advanceDialogue()
                            true
                        } else if (isDown && event.key == Key.Escape) {
                            viewModel.skipDialogue()
                            true
                        } else false
                    }
                    GameScreen.PLAYING -> {
                        when (event.key) {
                            Key.W, Key.A, Key.S, Key.D,
                            Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight -> {
                                if (isDown) pressedKeys.add(event.key) else pressedKeys.remove(event.key)
                                syncKeyboardMove()
                                true
                            }
                            Key.Spacebar, Key.ShiftLeft, Key.ShiftRight -> {
                                if (isDown) viewModel.dash()
                                true
                            }
                            Key.E, Key.F -> {
                                if (isDown) viewModel.cqcOrInteract()
                                true
                            }
                            Key.R -> {
                                if (isDown) viewModel.reload()
                                true
                            }
                            Key.Q, Key.One, Key.Two, Key.Three -> {
                                if (isDown) viewModel.switchWeapon()
                                true
                            }
                            Key.H -> {
                                if (isDown) viewModel.heal()
                                true
                            }
                            Key.G -> {
                                if (isDown) viewModel.toggleFocus()
                                true
                            }
                            Key.J, Key.Enter -> {
                                viewModel.setFireHeld(isDown)
                                true
                            }
                            Key.Escape, Key.P -> {
                                if (isDown) viewModel.togglePause()
                                true
                            }
                            else -> false
                        }
                    }
                    GameScreen.PAUSE -> {
                        if (isDown && (event.key == Key.Escape || event.key == Key.P)) {
                            viewModel.togglePause()
                            true
                        } else false
                    }
                    GameScreen.CONTINENTAL_SHOP -> {
                        if (isDown && event.key == Key.Escape) {
                            viewModel.closeShop()
                            true
                        } else false
                    }
                    else -> false
                }
            }
            // Optional mouse hover aim + click-to-fire for tablets / ChromeOS / desktop
            .pointerInput(state.screen, viewportSize) {
                if (state.screen != GameScreen.PLAYING) {
                    viewModel.setAimCursor(null, null)
                    return@pointerInput
                }
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: continue
                        if (change.type == PointerType.Mouse && viewportSize.width > 0 && viewportSize.height > 0) {
                            val cw = viewportSize.width.toFloat()
                            val ch = viewportSize.height.toFloat()
                            val scale = min(cw / LOGICAL_WIDTH, ch / LOGICAL_HEIGHT)
                            val ox = (cw - LOGICAL_WIDTH * scale) * 0.5f
                            val oy = (ch - LOGICAL_HEIGHT * scale) * 0.5f
                            val lx = (change.position.x - ox) / scale
                            val ly = (change.position.y - oy) / scale
                            viewModel.setAimCursor(lx + viewModel.engine.cameraX, ly)

                            when (event.type) {
                                PointerEventType.Press -> viewModel.setFireHeld(true)
                                PointerEventType.Release -> viewModel.setFireHeld(false)
                                else -> {}
                            }
                        }
                    }
                }
            }
    ) {
        // Full-bleed horizontal 480x270 integer-crisp game world canvas
        GameCanvas(
            engine = viewModel.engine,
            renderTick = state.renderTick
        )

        // Safe cutout container for HUD, touch controls, and overlays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(cutoutPadding)
        ) {
            when (state.screen) {
                GameScreen.TITLE -> {
                    TitleOverlay(
                        state = state,
                        onStartOrContinue = { viewModel.startCampaign() },
                        onOpenChapters = { viewModel.openChapterSelect() },
                        onOpenOptions = { showTitleOptions = true }
                    )
                    if (showTitleOptions) {
                        PauseSettingsOverlay(
                            state = state,
                            isFromTitle = true,
                            onResumeOrClose = { showTitleOptions = false },
                            onRestart = {},
                            onOpenChapters = {},
                            onReturnToTitle = {},
                            onToggleMute = { viewModel.toggleMute() },
                            onToggleHighContrast = { viewModel.toggleHighContrast() },
                            onHudScaleChange = { viewModel.setHudScale(it) }
                        )
                    }
                }

                GameScreen.PLAYING -> {
                    MinimalTopHud(
                        state = state,
                        onToggleMute = { viewModel.toggleMute() },
                        onPause = { viewModel.togglePause() }
                    )
                    TouchControlsOverlay(
                        state = state,
                        onMove = { x, y -> viewModel.setMoveInput(x, y) },
                        onFireHeld = { held -> viewModel.setFireHeld(held) },
                        onDash = { viewModel.dash() },
                        onCqcOrInteract = { viewModel.cqcOrInteract() },
                        onReload = { viewModel.reload() },
                        onSwitchWeapon = { viewModel.switchWeapon() },
                        onToggleFocus = { viewModel.toggleFocus() },
                        onHeal = { viewModel.heal() }
                    )
                }

                GameScreen.DIALOGUE -> {
                    MinimalTopHud(
                        state = state,
                        onToggleMute = { viewModel.toggleMute() },
                        onPause = { viewModel.togglePause() }
                    )
                    DialogueOverlay(
                        queue = state.dialogueQueue,
                        index = state.dialogueIndex,
                        onAdvance = { viewModel.advanceDialogue() },
                        onSkip = { viewModel.skipDialogue() }
                    )
                }

                GameScreen.CONTINENTAL_SHOP -> {
                    ContinentalShopOverlay(
                        state = state,
                        onBuy = { viewModel.buyShopItem(it) },
                        onClose = { viewModel.closeShop() }
                    )
                }

                GameScreen.CHAPTER_SELECT -> {
                    ChapterSelectOverlay(
                        state = state,
                        onSelectLevel = { viewModel.startLevel(it) },
                        onBack = { viewModel.returnToTitle() }
                    )
                }

                GameScreen.PAUSE -> {
                    MinimalTopHud(
                        state = state,
                        onToggleMute = { viewModel.toggleMute() },
                        onPause = { viewModel.togglePause() }
                    )
                    PauseSettingsOverlay(
                        state = state,
                        isFromTitle = false,
                        onResumeOrClose = { viewModel.togglePause() },
                        onRestart = { viewModel.restartLevel() },
                        onOpenChapters = { viewModel.openChapterSelect() },
                        onReturnToTitle = { viewModel.returnToTitle() },
                        onToggleMute = { viewModel.toggleMute() },
                        onToggleHighContrast = { viewModel.toggleHighContrast() },
                        onHudScaleChange = { viewModel.setHudScale(it) }
                    )
                }

                GameScreen.LEVEL_COMPLETE -> {
                    LevelCompleteOverlay(
                        state = state,
                        onNextLevel = { viewModel.nextLevel() },
                        onRetry = { viewModel.restartLevel() },
                        onOpenChapters = { viewModel.openChapterSelect() }
                    )
                }

                GameScreen.GAME_OVER -> {
                    GameOverOverlay(
                        state = state,
                        onRetry = { viewModel.restartLevel() },
                        onOpenChapters = { viewModel.openChapterSelect() },
                        onReturnToTitle = { viewModel.returnToTitle() }
                    )
                }

                GameScreen.CAMPAIGN_COMPLETE -> {
                    CampaignCompleteOverlay(
                        state = state,
                        onReplay = { viewModel.startLevel(0) },
                        onOpenChapters = { viewModel.openChapterSelect() },
                        onReturnToTitle = { viewModel.returnToTitle() }
                    )
                }
            }
        }
    }
}
