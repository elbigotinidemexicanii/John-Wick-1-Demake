package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.levels.LevelDefinitions
import com.example.game.model.CharacterId
import com.example.game.model.DialogueLine
import com.example.game.model.GameUiSnapshot
import com.example.game.render.PixelArtCatalog
import com.example.ui.theme.ArmorBlue
import com.example.ui.theme.CleanCream
import com.example.ui.theme.ContinentalGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.FocusViolet
import com.example.ui.theme.HealthRed
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PressStartFont
import com.example.ui.theme.SilkscreenFont
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.WarmAmber
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Draws an ImageBitmap strictly with FilterQuality.None so every pixel stays razor-sharp.
 */
@Composable
private fun CrispPixelImage(
    bitmap: ImageBitmap,
    contentDescription: String,
    modifier: Modifier = Modifier,
    flipHorizontal: Boolean = false
) {
    Canvas(
        modifier = modifier.semantics { this.contentDescription = contentDescription }
    ) {
        val scale = min(size.width / bitmap.width.toFloat(), size.height / bitmap.height.toFloat())
        val dw = (bitmap.width * scale).roundToInt()
        val dh = (bitmap.height * scale).roundToInt()
        val ox = ((size.width - dw) * 0.5f).roundToInt()
        val oy = (size.height - dh).roundToInt()

        withTransform({
            if (flipHorizontal) {
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset(size.width * 0.5f, size.height * 0.5f))
            }
        }) {
            drawImage(
                image = bitmap,
                dstOffset = IntOffset(ox, oy),
                dstSize = IntSize(dw, dh),
                filterQuality = FilterQuality.None
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 1. TITLE SCREEN OVERLAY (over live atmospheric pixel canvas)
// ---------------------------------------------------------------------------------------------
@Composable
fun TitleOverlay(
    state: GameUiSnapshot,
    onStartOrContinue: () -> Unit,
    onOpenChapters: () -> Unit,
    onOpenOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasProgress = state.saveData.unlockedLevel > 0 || state.saveData.currentLevel > 0
    val johnPortrait = remember { PixelArtCatalog.getPortrait(CharacterId.JOHN_WICK, "normal") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        ObsidianNight.copy(alpha = 0.88f),
                        ObsidianNight.copy(alpha = 0.55f),
                        ObsidianNight.copy(alpha = 0.78f)
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Title emblem + compact menu
            Column(
                modifier = Modifier
                    .weight(1.25f)
                    .padding(end = 16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(NeonCrimson.copy(alpha = 0.18f), RoundedCornerShape(4.dp))
                        .border(1.dp, NeonCrimson, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "DEMAKE RETRO 2D",
                        fontFamily = SilkscreenFont,
                        fontSize = 9.sp,
                        color = NeonCrimson
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "JOHN WICK",
                    fontFamily = PressStartFont,
                    fontSize = 22.sp,
                    color = CleanCream,
                    lineHeight = 28.sp
                )
                Text(
                    text = "BABA YAGA",
                    fontFamily = PressStartFont,
                    fontSize = 26.sp,
                    color = ContinentalGold,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "7 capítulos · Gun-Fu táctico · El Continental",
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 11.sp,
                    color = MutedSteel
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onStartOrContinue,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCrimson,
                            contentColor = CleanCream
                        ),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_game_button")
                    ) {
                        Text(
                            text = if (hasProgress) "CONTINUAR" else "INICIAR",
                            fontFamily = PressStartFont,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenChapters,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, ContinentalGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ContinentalGold),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("chapters_button")
                    ) {
                        Text(
                            text = "CAPÍTULOS",
                            fontFamily = SilkscreenFont,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenOptions,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PanelBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CleanCream),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("options_button")
                    ) {
                        Text(
                            text = "OPCIONES",
                            fontFamily = SilkscreenFont,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Compact status strip (gold coins + current sector)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Monedas de oro",
                            tint = ContinentalGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${state.saveData.goldCoins} ORO",
                            fontFamily = SilkscreenFont,
                            fontSize = 10.sp,
                            color = ContinentalGold
                        )
                    }
                    Text(
                        text = "·",
                        color = MutedSteel,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "SECTOR ${state.saveData.currentLevel + 1}/7",
                        fontFamily = SilkscreenFont,
                        fontSize = 10.sp,
                        color = MutedSteel
                    )
                }
            }

            // Right: Featured pixel-art portrait of John Wick (showcasing conversation art style)
            Box(
                modifier = Modifier
                    .width(172.dp)
                    .fillMaxHeight(0.88f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF211329).copy(alpha = 0.7f), ObsidianNight.copy(alpha = 0.85f))
                        )
                    )
                    .border(2.dp, ContinentalGold.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    .padding(top = 6.dp, start = 6.dp, end = 6.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                CrispPixelImage(
                    bitmap = johnPortrait,
                    contentDescription = "Retrato pixel-art de John Wick",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 2. CONVERSATION / DIALOGUE OVERLAY (mirrors `conversaci_n_ac77fb04.jpeg`)
// ---------------------------------------------------------------------------------------------
@Composable
fun DialogueOverlay(
    queue: List<DialogueLine>,
    index: Int,
    onAdvance: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val line = queue.getOrNull(index) ?: return
    val portrait = remember(line.speaker, line.mood) {
        PixelArtCatalog.getPortrait(line.speaker, line.mood)
    }

    var shownChars by remember(index, line.text) { mutableIntStateOf(0) }
    val fullyRevealed = shownChars >= line.text.length

    LaunchedEffect(index, line.text) {
        shownChars = 0
        while (shownChars < line.text.length) {
            delay(18L)
            shownChars = (shownChars + 2).coerceAtMost(line.text.length)
        }
    }

    val visibleText = line.text.take(shownChars)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xB3090612))
            .clickable {
                if (fullyRevealed) {
                    onAdvance()
                } else {
                    shownChars = line.text.length
                }
            }
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Large crisp waist-up RPG pixel portrait rising behind the dialogue box
        val portraitAlign = if (line.isRightSide) Alignment.BottomEnd else Alignment.BottomStart
        Box(
            modifier = Modifier
                .align(portraitAlign)
                .padding(
                    start = if (line.isRightSide) 0.dp else 12.dp,
                    end = if (line.isRightSide) 12.dp else 0.dp,
                    bottom = 66.dp
                )
                .width(190.dp)
                .height(232.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Subtle rim backdrop behind waist-up pixel portrait
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .fillMaxHeight(0.88f)
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                if (line.isRightSide) NeonCrimson.copy(alpha = 0.22f) else ContinentalGold.copy(alpha = 0.22f),
                                DeepPlum.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .border(
                        1.5.dp,
                        if (line.isRightSide) NeonCrimson.copy(alpha = 0.55f) else ContinentalGold.copy(alpha = 0.55f),
                        RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                    )
            )
            CrispPixelImage(
                bitmap = portrait,
                contentDescription = "Retrato de ${line.speaker.displayName}",
                flipHorizontal = line.isRightSide,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Bottom RPG Dialogue Panel
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 760.dp)
        ) {
            // Overlapping speaker nameplate + role badge
            Row(
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .fillMaxWidth(),
                horizontalArrangement = if (line.isRightSide) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(if (line.isRightSide) Color(0xFF341222) else Color(0xFF281F12))
                        .border(
                            width = 2.dp,
                            color = if (line.isRightSide) NeonCrimson else ContinentalGold,
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = line.speaker.displayName,
                        fontFamily = PressStartFont,
                        fontSize = 10.sp,
                        color = if (line.isRightSide) NeonCrimson else ContinentalGold
                    )
                    Text(
                        text = line.speaker.roleLabel,
                        fontFamily = SilkscreenFont,
                        fontSize = 9.sp,
                        color = CleanCream.copy(alpha = 0.78f)
                    )
                }
            }

            // Main bordered dialogue box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(DeepPlum.copy(alpha = 0.96f))
                    .border(
                        2.dp,
                        if (line.isRightSide) NeonCrimson.copy(alpha = 0.9f) else ContinentalGold.copy(alpha = 0.9f),
                        RoundedCornerShape(6.dp)
                    )
                    .padding(2.dp)
                    .border(1.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = visibleText,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = CleanCream,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth(0.76f)
                )

                // Counter badge bottom-left
                Text(
                    text = "${index + 1}/${queue.size}",
                    fontFamily = SilkscreenFont,
                    fontSize = 9.sp,
                    color = MutedSteel,
                    modifier = Modifier.align(Alignment.BottomStart)
                )

                // Action controls bottom-right (>= 48dp touch targets)
                Row(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onSkip,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSteel),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("dialogue_skip_button")
                    ) {
                        Text(
                            text = "OMITIR",
                            fontFamily = SilkscreenFont,
                            fontSize = 10.sp
                        )
                    }

                    Button(
                        onClick = {
                            if (fullyRevealed) onAdvance() else shownChars = line.text.length
                        },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (line.isRightSide) NeonCrimson else ContinentalGold,
                            contentColor = ObsidianNight
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("dialogue_next_button")
                    ) {
                        Text(
                            text = if (index == queue.lastIndex) "SEGUIR" else "SIGUIENTE",
                            fontFamily = SilkscreenFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 3. TOP-CORNER MINIMALIST HUD (keeps center combat lane completely open)
// ---------------------------------------------------------------------------------------------
@Composable
fun MinimalTopHud(
    state: GameUiSnapshot,
    onToggleMute: () -> Unit,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = state.saveData.hudScale.coerceIn(0.85f, 1.25f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        // TOP-LEFT: HP, Armor, Focus, Medkits, Cover/Excommunicado badges
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .width((158f * s).dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            HudMeterBar(
                label = "HP",
                value = state.hp,
                max = state.maxHp,
                fillColor = HealthRed,
                heightDp = (10f * s).dp.value
            )
            HudMeterBar(
                label = "AR",
                value = state.armor,
                max = state.maxArmor,
                fillColor = ArmorBlue,
                heightDp = (7f * s).dp.value
            )
            HudMeterBar(
                label = "FC",
                value = state.focus,
                max = state.maxFocus,
                fillColor = FocusViolet,
                heightDp = (6f * s).dp.value
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Medkit pips
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(DeepPlum.copy(alpha = 0.8f))
                        .border(1.dp, HealthRed.copy(alpha = 0.55f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "+",
                        fontFamily = PressStartFont,
                        fontSize = (7f * s).sp,
                        color = HealthRed
                    )
                    Text(
                        text = "${state.medkits}",
                        fontFamily = SilkscreenFont,
                        fontSize = (8f * s).sp,
                        color = CleanCream
                    )
                }

                if (state.inCover) {
                    HudChip(text = "COB", color = NeonCyan, scale = s)
                }
                if (state.streak >= 2) {
                    HudChip(text = "x${state.streak}", color = WarmAmber, scale = s)
                }
                if (state.threatAngleDeg != null) {
                    ThreatIndicatorArrow(angleDeg = state.threatAngleDeg)
                }
            }
        }

        // TOP-CENTER: Thin Boss bar OR Continental Safe Zone badge (stays tucked at the very top!)
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (state.bossName != null) {
                Column(
                    modifier = Modifier
                        .width(210.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(DeepPlum.copy(alpha = 0.88f))
                        .border(1.5.dp, NeonCrimson, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.bossName,
                        fontFamily = SilkscreenFont,
                        fontSize = 9.sp,
                        color = NeonCrimson,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(ObsidianNight)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(state.bossHpRatio.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(NeonCrimson)
                        )
                    }
                    if (state.bossArmorRatio > 0.01f) {
                        Spacer(modifier = Modifier.height(1.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(ObsidianNight)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(state.bossArmorRatio.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .background(ArmorBlue)
                            )
                        }
                    }
                }
            } else if (state.excommunicado) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF4A0E1E).copy(alpha = 0.92f))
                        .border(1.5.dp, NeonCrimson, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = NeonCrimson,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "EXCOMMUNICADO",
                        fontFamily = PressStartFont,
                        fontSize = 8.sp,
                        color = CleanCream
                    )
                }
            } else if (state.noFireZone) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DeepPlum.copy(alpha = 0.85f))
                        .border(1.dp, ContinentalGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = ContinentalGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "CONTINENTAL · SIN ARMAS",
                        fontFamily = SilkscreenFont,
                        fontSize = 8.sp,
                        color = ContinentalGold
                    )
                }
            }
        }

        // TOP-RIGHT: Weapon / Ammo / Coins / Wave + Mute & Pause IconButtons
        Row(
            modifier = Modifier.align(Alignment.TopEnd),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(DeepPlum.copy(alpha = 0.84f))
                    .border(1.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = state.weapon.shortLabel,
                    fontFamily = SilkscreenFont,
                    fontSize = (9f * s).sp,
                    color = ContinentalGold
                )
                val chamber = if (state.chamberBonus) "+1" else ""
                Text(
                    text = if (state.reloading) "RECARGANDO" else "${state.magAmmo}$chamber / ${state.reserveAmmo}",
                    fontFamily = JetBrainsMonoFont,
                    fontSize = (10f * s).sp,
                    color = if (state.magAmmo <= 2) NeonCrimson else CleanCream
                )
                if (state.reloading) {
                    Box(
                        modifier = Modifier
                            .width(76.dp)
                            .height(3.dp)
                            .background(ObsidianNight)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(state.reloadProgress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(WarmAmber)
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Oro",
                            tint = ContinentalGold,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "${state.coins}",
                            fontFamily = SilkscreenFont,
                            fontSize = (8f * s).sp,
                            color = ContinentalGold
                        )
                    }
                    val statusTag = when {
                        state.exitUnlocked -> "SALIDA"
                        state.noFireZone && !state.excommunicado -> "LIBRE"
                        else -> "O${(state.waveIndex + 1).coerceAtMost(state.waveTotal)}/${state.waveTotal}"
                    }
                    Text(
                        text = statusTag,
                        fontFamily = SilkscreenFont,
                        fontSize = (8f * s).sp,
                        color = if (state.exitUnlocked) SuccessMint else MutedSteel
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .background(DeepPlum.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                    .border(1.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .testTag("mute_button")
            ) {
                Icon(
                    imageVector = if (state.saveData.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (state.saveData.muted) "Activar sonido" else "Silenciar",
                    tint = CleanCream
                )
            }

            IconButton(
                onClick = onPause,
                modifier = Modifier
                    .background(DeepPlum.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                    .border(1.dp, PanelBorder, RoundedCornerShape(4.dp))
                    .testTag("pause_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pausar juego",
                    tint = CleanCream
                )
            }
        }
    }
}

@Composable
private fun HudMeterBar(
    label: String,
    value: Float,
    max: Float,
    fillColor: Color,
    heightDp: Float
) {
    val ratio = if (max > 0f) (value / max).coerceIn(0f, 1f) else 0f
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontFamily = SilkscreenFont,
            fontSize = 8.sp,
            color = fillColor,
            modifier = Modifier.width(18.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(heightDp.dp)
                .background(DeepPlum.copy(alpha = 0.88f))
                .border(1.dp, PanelBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .background(fillColor)
            )
        }
    }
}

@Composable
private fun HudChip(text: String, color: Color, scale: Float) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color, RoundedCornerShape(3.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp)
    ) {
        Text(
            text = text,
            fontFamily = SilkscreenFont,
            fontSize = (7.5f * scale).sp,
            color = color
        )
    }
}

@Composable
private fun ThreatIndicatorArrow(angleDeg: Float) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val rad = Math.toRadians(angleDeg.toDouble())
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = 6.dp.toPx()
        val tip = Offset(cx + (cos(rad) * r).toFloat(), cy + (sin(rad) * r).toFloat())
        val left = Offset(cx + (cos(rad + 2.4) * r * 0.7).toFloat(), cy + (sin(rad + 2.4) * r * 0.7).toFloat())
        val right = Offset(cx + (cos(rad - 2.4) * r * 0.7).toFloat(), cy + (sin(rad - 2.4) * r * 0.7).toFloat())
        val path = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(left.x, left.y)
            lineTo(right.x, right.y)
            close()
        }
        drawPath(path, color = NeonCrimson)
    }
}

// ---------------------------------------------------------------------------------------------
// 4. CONTINENTAL GOLD COIN SHOP MODAL
// ---------------------------------------------------------------------------------------------
private data class ShopEntry(
    val id: String,
    val title: String,
    val desc: String,
    val cost: Int
)

@Composable
fun ContinentalShopOverlay(
    state: GameUiSnapshot,
    onBuy: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val charonPortrait = remember { PixelArtCatalog.getPortrait(CharacterId.CHARON, "normal") }
    val items = remember {
        listOf(
            ShopEntry("armor_heavy", "CHALECO PESADO", "Armadura +100 y recarga completa", 4),
            ShopEntry("ammo_special", "MUNICIÓN ESPECIAL", "Reserva extra para todas tus armas", 2),
            ShopEntry("doctor_heal", "EL DOCTOR", "Salud al 100% y +2 botiquines", 1),
            ShopEntry("intel", "INTELIGENCIA", "Planos tácticos y +100% Focus", 2)
        )
    }

    ModalBackdrop(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SlateSurface)
                .border(2.dp, ContinentalGold, RoundedCornerShape(8.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Charon concierge pixel portrait
            Column(
                modifier = Modifier.width(136.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 128.dp, height = 148.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(DeepPlum)
                        .border(1.5.dp, ContinentalGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    CrispPixelImage(
                        bitmap = charonPortrait,
                        contentDescription = "Charon, conserje de The Continental",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "CHARON",
                    fontFamily = PressStartFont,
                    fontSize = 10.sp,
                    color = ContinentalGold
                )
                Text(
                    text = "CONSERJE",
                    fontFamily = SilkscreenFont,
                    fontSize = 8.sp,
                    color = MutedSteel
                )
            }

            // Right: Shop Ledger
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SERVICIOS DEL HOTEL",
                        fontFamily = PressStartFont,
                        fontSize = 11.sp,
                        color = ContinentalGold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Monedas de oro",
                            tint = ContinentalGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${state.coins}",
                            fontFamily = PressStartFont,
                            fontSize = 12.sp,
                            color = CleanCream
                        )
                    }
                }

                if (state.excommunicado) {
                    Text(
                        text = "EXCOMMUNICADO: Servicios suspendidos.",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 11.sp,
                        color = NeonCrimson
                    )
                }

                items.forEach { entry ->
                    val alreadyArmor = entry.id == "armor_heavy" && state.saveData.armorTier >= 2 && state.armor >= state.maxArmor
                    val alreadyIntel = entry.id == "intel" && state.saveData.intelUnlocked
                    val canBuy = !state.excommunicado && state.coins >= entry.cost && !alreadyArmor && !alreadyIntel

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(DeepPlum)
                            .border(1.dp, if (canBuy) ContinentalGold.copy(alpha = 0.6f) else PanelBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = entry.title,
                                fontFamily = SilkscreenFont,
                                fontSize = 10.sp,
                                color = if (canBuy) CleanCream else MutedSteel
                            )
                            Text(
                                text = entry.desc,
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 10.sp,
                                color = MutedSteel
                            )
                        }
                        Button(
                            onClick = { onBuy(entry.id) },
                            enabled = canBuy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ContinentalGold,
                                contentColor = ObsidianNight,
                                disabledContainerColor = PanelBorder.copy(alpha = 0.5f),
                                disabledContentColor = MutedSteel
                            ),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shop_buy_${entry.id}")
                        ) {
                            Text(
                                text = if (alreadyIntel || alreadyArmor) "LISTO" else "${entry.cost} ORO",
                                fontFamily = SilkscreenFont,
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(
                        onClick = onClose,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, ContinentalGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ContinentalGold),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("shop_close_button")
                    ) {
                        Text(text = "CERRAR", fontFamily = SilkscreenFont, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 5. CHAPTER SELECT MODAL (All 7 levels)
// ---------------------------------------------------------------------------------------------
@Composable
fun ChapterSelectOverlay(
    state: GameUiSnapshot,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.88f)
                .widthIn(max = 760.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SlateSurface)
                .border(2.dp, ContinentalGold.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CAPÍTULOS · ACTOS",
                    fontFamily = PressStartFont,
                    fontSize = 12.sp,
                    color = ContinentalGold
                )
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CleanCream),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("chapters_back_button")
                ) {
                    Text(text = "VOLVER", fontFamily = SilkscreenFont, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 195.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(LevelDefinitions.ALL, key = { it.id }) { lvl ->
                    val unlocked = lvl.index <= state.saveData.unlockedLevel
                    val bestRank = state.saveData.bestRanks[lvl.id]

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (unlocked) DeepPlum else ObsidianNight.copy(alpha = 0.7f))
                            .border(
                                1.5.dp,
                                when {
                                    lvl.index == state.saveData.currentLevel -> NeonCrimson
                                    unlocked -> ContinentalGold.copy(alpha = 0.6f)
                                    else -> PanelBorder.copy(alpha = 0.5f)
                                },
                                RoundedCornerShape(6.dp)
                            )
                            .clickable(enabled = unlocked) { onSelectLevel(lvl.index) }
                            .padding(10.dp)
                            .testTag("chapter_card_${lvl.index}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "0${lvl.index + 1}",
                                fontFamily = PressStartFont,
                                fontSize = 11.sp,
                                color = if (unlocked) ContinentalGold else MutedSteel
                            )
                            if (!unlocked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Capítulo bloqueado",
                                    tint = MutedSteel,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else if (bestRank != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(rankColor(bestRank).copy(alpha = 0.2f))
                                        .border(1.dp, rankColor(bestRank), RoundedCornerShape(3.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = bestRank,
                                        fontFamily = PressStartFont,
                                        fontSize = 9.sp,
                                        color = rankColor(bestRank)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lvl.title,
                            fontFamily = SilkscreenFont,
                            fontSize = 11.sp,
                            color = if (unlocked) CleanCream else MutedSteel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = lvl.subtitle,
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 10.sp,
                            color = MutedSteel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 6. PAUSE & OPTIONS MODAL
// ---------------------------------------------------------------------------------------------
@Composable
fun PauseSettingsOverlay(
    state: GameUiSnapshot,
    isFromTitle: Boolean,
    onResumeOrClose: () -> Unit,
    onRestart: () -> Unit,
    onOpenChapters: () -> Unit,
    onReturnToTitle: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleHighContrast: () -> Unit,
    onHudScaleChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .widthIn(min = 320.dp, max = 460.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SlateSurface)
                .border(2.dp, if (isFromTitle) ContinentalGold else NeonCrimson, RoundedCornerShape(8.dp))
                .padding(18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isFromTitle) "OPCIONES" else "PAUSA",
                fontFamily = PressStartFont,
                fontSize = 14.sp,
                color = if (isFromTitle) ContinentalGold else NeonCrimson
            )

            // Mute toggle
            SettingToggleRow(
                label = "AUDIO RETRO",
                checked = !state.saveData.muted,
                testTag = "toggle_audio",
                onCheckedChange = { onToggleMute() }
            )

            // High Contrast outline/rim toggle
            SettingToggleRow(
                label = "ALTO CONTRASTE",
                checked = state.saveData.highContrast,
                testTag = "toggle_high_contrast",
                onCheckedChange = { onToggleHighContrast() }
            )

            // HUD Scale slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(DeepPlum)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "ESCALA HUD",
                        fontFamily = SilkscreenFont,
                        fontSize = 10.sp,
                        color = CleanCream
                    )
                    Text(
                        text = "${(state.saveData.hudScale * 100).roundToInt()}%",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 10.sp,
                        color = ContinentalGold
                    )
                }
                Slider(
                    value = state.saveData.hudScale.coerceIn(0.85f, 1.25f),
                    onValueChange = onHudScaleChange,
                    valueRange = 0.85f..1.25f,
                    colors = SliderDefaults.colors(
                        thumbColor = ContinentalGold,
                        activeTrackColor = ContinentalGold,
                        inactiveTrackColor = PanelBorder
                    ),
                    modifier = Modifier.testTag("hud_scale_slider")
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onResumeOrClose,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFromTitle) ContinentalGold else NeonCrimson,
                        contentColor = if (isFromTitle) ObsidianNight else CleanCream
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pause_resume_button")
                ) {
                    Text(
                        text = if (isFromTitle) "LISTO" else "REANUDAR",
                        fontFamily = SilkscreenFont,
                        fontSize = 10.sp
                    )
                }

                if (!isFromTitle) {
                    OutlinedButton(
                        onClick = onRestart,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WarmAmber),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmAmber),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_restart_button")
                    ) {
                        Text(text = "REINICIAR", fontFamily = SilkscreenFont, fontSize = 10.sp)
                    }
                }
            }

            if (!isFromTitle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenChapters,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ContinentalGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ContinentalGold),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_chapters_button")
                    ) {
                        Text(text = "CAPÍTULOS", fontFamily = SilkscreenFont, fontSize = 10.sp)
                    }
                    OutlinedButton(
                        onClick = onReturnToTitle,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSteel),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pause_title_button")
                    ) {
                        Text(text = "INICIO", fontFamily = SilkscreenFont, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(DeepPlum)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = SilkscreenFont,
            fontSize = 10.sp,
            color = CleanCream
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianNight,
                checkedTrackColor = ContinentalGold,
                uncheckedThumbColor = MutedSteel,
                uncheckedTrackColor = PanelBorder
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// 7. LEVEL COMPLETE / GAME OVER / CAMPAIGN COMPLETE MODALS
// ---------------------------------------------------------------------------------------------
@Composable
fun LevelCompleteOverlay(
    state: GameUiSnapshot,
    onNextLevel: () -> Unit,
    onRetry: () -> Unit,
    onOpenChapters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = state.lastStats
    val color = rankColor(stats.rank)

    ModalBackdrop(modifier = modifier) {
        Row(
            modifier = Modifier
                .widthIn(min = 380.dp, max = 560.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SlateSurface)
                .border(2.dp, ContinentalGold, RoundedCornerShape(8.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DeepPlum)
                    .border(2.dp, color, RoundedCornerShape(8.dp))
                    .padding(horizontal = 22.dp, vertical = 16.dp)
            ) {
                Text(text = "RANGO", fontFamily = SilkscreenFont, fontSize = 9.sp, color = MutedSteel)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = stats.rank, fontFamily = PressStartFont, fontSize = 36.sp, color = color)
                if (stats.cleanClear) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "IMPECABLE", fontFamily = SilkscreenFont, fontSize = 8.sp, color = SuccessMint)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "SECTOR COMPLETADO",
                    fontFamily = PressStartFont,
                    fontSize = 11.sp,
                    color = ContinentalGold
                )
                Text(
                    text = state.levelTitle,
                    fontFamily = SilkscreenFont,
                    fontSize = 10.sp,
                    color = CleanCream
                )

                StatRow("Tiempo", "${stats.timeSeconds.roundToInt()} s")
                StatRow("Bajas", "${stats.kills}")
                StatRow("Headshots", "${stats.headshots}")
                StatRow("CQC", "${stats.cqcKills}")
                StatRow("Oro ganado", "+${stats.coinsEarned}", valueColor = ContinentalGold)

                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onNextLevel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ContinentalGold,
                            contentColor = ObsidianNight
                        ),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("next_level_button")
                    ) {
                        Text(text = "SIGUIENTE", fontFamily = SilkscreenFont, fontSize = 10.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                    }
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CleanCream),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("retry_level_button")
                    ) {
                        Text(text = "REPETIR", fontFamily = SilkscreenFont, fontSize = 10.sp)
                    }
                }
                OutlinedButton(
                    onClick = onOpenChapters,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSteel),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("complete_chapters_button")
                ) {
                    Text(text = "CAPÍTULOS", fontFamily = SilkscreenFont, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun GameOverOverlay(
    state: GameUiSnapshot,
    onRetry: () -> Unit,
    onOpenChapters: () -> Unit,
    onReturnToTitle: () -> Unit,
    modifier: Modifier = Modifier
) {
    ModalBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .widthIn(min = 320.dp, max = 440.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SlateSurface)
                .border(2.dp, NeonCrimson, RoundedCornerShape(8.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "ELIMINADO",
                fontFamily = PressStartFont,
                fontSize = 18.sp,
                color = NeonCrimson
            )
            Text(
                text = state.levelTitle,
                fontFamily = SilkscreenFont,
                fontSize = 11.sp,
                color = CleanCream
            )
            Text(
                text = "Vuelve a intentarlo. Nadie sale limpio.",
                fontFamily = JetBrainsMonoFont,
                fontSize = 11.sp,
                color = MutedSteel,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCrimson,
                    contentColor = CleanCream
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("gameover_retry_button")
            ) {
                Text(text = "REINTENTAR", fontFamily = PressStartFont, fontSize = 11.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenChapters,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ContinentalGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ContinentalGold),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gameover_chapters_button")
                ) {
                    Text(text = "CAPÍTULOS", fontFamily = SilkscreenFont, fontSize = 10.sp)
                }
                OutlinedButton(
                    onClick = onReturnToTitle,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSteel),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gameover_title_button")
                ) {
                    Text(text = "INICIO", fontFamily = SilkscreenFont, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
fun CampaignCompleteOverlay(
    state: GameUiSnapshot,
    onReplay: () -> Unit,
    onOpenChapters: () -> Unit,
    onReturnToTitle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val johnPortrait = remember { PixelArtCatalog.getPortrait(CharacterId.JOHN_WICK, "normal") }
    val puppyPortrait = remember { PixelArtCatalog.getPortrait(CharacterId.PITBULL, "normal") }

    ModalBackdrop(modifier = modifier) {
        Row(
            modifier = Modifier
                .widthIn(min = 420.dp, max = 640.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF28201E), SlateSurface))
                )
                .border(2.dp, ContinentalGold, RoundedCornerShape(8.dp))
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // John & new Pitbull puppy epilogue portraits
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 96.dp, height = 118.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF3A2D28))
                        .border(1.5.dp, ContinentalGold, RoundedCornerShape(6.dp))
                ) {
                    CrispPixelImage(
                        bitmap = johnPortrait,
                        contentDescription = "John Wick",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .size(width = 82.dp, height = 96.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF3A2D28))
                        .border(1.5.dp, WarmAmber, RoundedCornerShape(6.dp))
                ) {
                    CrispPixelImage(
                        bitmap = puppyPortrait,
                        contentDescription = "Cachorro Pitbull",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "FIN DEL CONTRATO",
                    fontFamily = PressStartFont,
                    fontSize = 13.sp,
                    color = ContinentalGold
                )
                Text(
                    text = "Viggo cayó en los muelles. En la clínica veterinaria al amanecer, un nuevo compañero camina junto a ti rumbo a casa.",
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 11.sp,
                    color = CleanCream,
                    lineHeight = 16.sp
                )
                StatRow("Monedas totales", "${state.saveData.goldCoins}", valueColor = ContinentalGold)
                StatRow("Rango final", state.lastStats.rank, valueColor = rankColor(state.lastStats.rank))

                Spacer(modifier = Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onReplay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ContinentalGold,
                            contentColor = ObsidianNight
                        ),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("campaign_replay_button")
                    ) {
                        Text(text = "REJUGAR", fontFamily = SilkscreenFont, fontSize = 10.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenChapters,
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ContinentalGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ContinentalGold),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("campaign_chapters_button")
                    ) {
                        Text(text = "CAPÍTULOS", fontFamily = SilkscreenFont, fontSize = 10.sp)
                    }
                }
                OutlinedButton(
                    onClick = onReturnToTitle,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PanelBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSteel),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("campaign_title_button")
                ) {
                    Text(text = "INICIO", fontFamily = SilkscreenFont, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun ModalBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xC2080510))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    valueColor: Color = CleanCream
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFont,
            fontSize = 11.sp,
            color = MutedSteel
        )
        Text(
            text = value,
            fontFamily = SilkscreenFont,
            fontSize = 11.sp,
            color = valueColor
        )
    }
}

private fun rankColor(rank: String): Color = when (rank) {
    "S" -> ContinentalGold
    "A" -> SuccessMint
    "B" -> NeonCyan
    else -> WarmAmber
}
