package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.GameUiSnapshot
import com.example.game.model.WeaponType
import com.example.ui.theme.ArmorBlue
import com.example.ui.theme.CleanCream
import com.example.ui.theme.ContinentalGold
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.FocusViolet
import com.example.ui.theme.HealthRed
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.SilkscreenFont
import com.example.ui.theme.WarmAmber
import kotlin.math.hypot
import kotlin.math.min

/**
 * Horizontal retro-tactile controls anchored to the bottom-left and bottom-right corners,
 * leaving the entire central 16:9 combat lane unobstructed.
 */
@Composable
fun TouchControlsOverlay(
    state: GameUiSnapshot,
    onMove: (Float, Float) -> Unit,
    onFireHeld: (Boolean) -> Unit,
    onDash: () -> Unit,
    onCqcOrInteract: () -> Unit,
    onReload: () -> Unit,
    onSwitchWeapon: () -> Unit,
    onToggleFocus: () -> Unit,
    onHeal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Bottom-left floating virtual joystick
        VirtualJoystick(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 4.dp, start = 4.dp)
                .testTag("virtual_joystick"),
            onMove = onMove
        )

        // Bottom-right Gun-Fu action cluster
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 2.dp, end = 2.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Contextual prompt pill above action row when near an NPC/exit/pickup
            if (!state.nearbyPrompt.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(DeepPlum.copy(alpha = 0.9f))
                        .border(1.5.dp, ContinentalGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = state.nearbyPrompt,
                        fontFamily = SilkscreenFont,
                        fontSize = 9.sp,
                        color = ContinentalGold
                    )
                }
            }

            // Secondary tactical row: FOCUS, CURA, ARMA (if > 1)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val focusReady = state.focus >= 25f || state.focusActive
                CompactActionButton(
                    label = "FOC",
                    icon = Icons.Default.FlashOn,
                    accent = FocusViolet,
                    enabled = focusReady,
                    highlighted = state.focusActive,
                    contentDesc = "Activar Focus en cámara lenta",
                    testTag = "focus_button",
                    onClick = onToggleFocus
                )
                CompactActionButton(
                    label = "x${state.medkits}",
                    icon = Icons.Default.LocalHospital,
                    accent = HealthRed,
                    enabled = state.medkits > 0 && state.hp < state.maxHp,
                    highlighted = false,
                    contentDesc = "Usar botiquín",
                    testTag = "heal_button",
                    onClick = onHeal
                )
                if (state.unlockedWeapons.size > 1) {
                    val shortCode = when (state.weapon) {
                        WeaponType.PISTOL -> "P30"
                        WeaponType.SHOTGUN -> "KSG"
                        WeaponType.SMG -> "MP5"
                    }
                    CompactActionButton(
                        label = shortCode,
                        icon = Icons.Default.SwapHoriz,
                        accent = ArmorBlue,
                        enabled = true,
                        highlighted = false,
                        contentDesc = "Cambiar arma",
                        testTag = "switch_weapon_button",
                        onClick = onSwitchWeapon
                    )
                }
            }

            // Primary action row: REC, CQC/E, DASH, and large hold-to-fire FUEGO
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val lowAmmo = state.magAmmo <= 2
                CompactActionButton(
                    label = "REC",
                    icon = Icons.Default.Refresh,
                    accent = WarmAmber,
                    enabled = !state.reloading && state.reserveAmmo > 0,
                    highlighted = state.reloading || lowAmmo,
                    contentDesc = "Recargar arma",
                    testTag = "reload_button",
                    onClick = onReload
                )

                val interactActive = !state.nearbyPrompt.isNullOrBlank()
                val cqcLabel = if (interactActive) "E" else "CQC"
                val cqcColor = if (interactActive) ContinentalGold else NeonCrimson
                RingActionButton(
                    label = cqcLabel,
                    accent = cqcColor,
                    progress = if (state.cqcReady || interactActive) 1f else 0.35f,
                    size = 52.dp,
                    contentDesc = if (interactActive) "Interactuar" else "Ataque CQC",
                    testTag = "cqc_button",
                    onClick = onCqcOrInteract
                )

                RingActionButton(
                    label = "DASH",
                    accent = NeonCyan,
                    progress = state.dashReadyRatio,
                    size = 54.dp,
                    contentDesc = "Esquivar con dash",
                    testTag = "dash_button",
                    onClick = onDash
                )

                FireButton(
                    weapon = state.weapon,
                    disabled = state.noFireZone && !state.excommunicado,
                    onFireHeld = onFireHeld
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(124.dp)
            .semantics { contentDescription = "Joystick de movimiento" }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    val maxRadius = min(size.width, size.height) * 0.36f

                    fun update(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxRadius && dist > 0f) {
                            Offset(delta.x / dist * maxRadius, delta.y / dist * maxRadius)
                        } else {
                            delta
                        }
                        knobOffset = clamped
                        val nx = (clamped.x / maxRadius).coerceIn(-1f, 1f)
                        val ny = (clamped.y / maxRadius).coerceIn(-1f, 1f)
                        onMove(nx, ny)
                    }

                    update(down.position)
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        change.consume()
                        update(change.position)
                    } while (true)

                    active = false
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            val outerR = size.minDimension * 0.44f
            val innerR = size.minDimension * 0.19f

            drawCircle(
                color = DeepPlum.copy(alpha = if (active) 0.72f else 0.48f),
                radius = outerR,
                center = center
            )
            drawCircle(
                color = if (active) NeonCyan.copy(alpha = 0.85f) else PanelBorder.copy(alpha = 0.8f),
                radius = outerR,
                center = center,
                style = Stroke(width = 2.5.dp.toPx())
            )
            // Cardinal pixel notches
            val notch = outerR - 6.dp.toPx()
            val tickLen = 5.dp.toPx()
            drawLine(CleanCream.copy(alpha = 0.35f), Offset(center.x, center.y - notch), Offset(center.x, center.y - notch + tickLen), 2.dp.toPx())
            drawLine(CleanCream.copy(alpha = 0.35f), Offset(center.x, center.y + notch), Offset(center.x, center.y + notch - tickLen), 2.dp.toPx())
            drawLine(CleanCream.copy(alpha = 0.35f), Offset(center.x - notch, center.y), Offset(center.x - notch + tickLen, center.y), 2.dp.toPx())
            drawLine(CleanCream.copy(alpha = 0.35f), Offset(center.x + notch, center.y), Offset(center.x + notch - tickLen, center.y), 2.dp.toPx())

            val knobPos = center + knobOffset
            drawCircle(
                color = if (active) NeonCyan.copy(alpha = 0.32f) else DeepPlum.copy(alpha = 0.78f),
                radius = innerR,
                center = knobPos
            )
            drawCircle(
                color = if (active) NeonCyan else CleanCream.copy(alpha = 0.7f),
                radius = innerR,
                center = knobPos,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = if (active) CleanCream else ContinentalGold,
                radius = 4.dp.toPx(),
                center = knobPos
            )
        }
    }
}

@Composable
private fun FireButton(
    weapon: WeaponType,
    disabled: Boolean,
    onFireHeld: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val ringColor = when {
        disabled -> ContinentalGold.copy(alpha = 0.65f)
        pressed -> CleanCream
        else -> NeonCrimson
    }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(78.dp)
            .clip(CircleShape)
            .background(
                when {
                    pressed && !disabled -> NeonCrimson.copy(alpha = 0.55f)
                    disabled -> DeepPlum.copy(alpha = 0.7f)
                    else -> DeepPlum.copy(alpha = 0.80f)
                }
            )
            .border(3.dp, ringColor, CircleShape)
            .testTag("fire_button")
            .semantics { contentDescription = "Disparar arma" }
            .pointerInput(disabled) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onFireHeld(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onFireHeld(false)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (disabled) Icons.Default.Close else Icons.Default.Bolt,
                contentDescription = null,
                tint = if (disabled) ContinentalGold else CleanCream,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = if (disabled) "NO!" else "FUEGO",
                fontFamily = SilkscreenFont,
                fontSize = 9.sp,
                color = if (disabled) ContinentalGold else CleanCream
            )
            Text(
                text = weapon.shortLabel.take(3),
                fontFamily = SilkscreenFont,
                fontSize = 7.sp,
                color = ringColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun RingActionButton(
    label: String,
    accent: Color,
    progress: Float,
    size: Dp,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    val clamped = progress.coerceIn(0f, 1f)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .clip(CircleShape)
            .background(DeepPlum.copy(alpha = 0.78f))
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 3.dp.toPx()
            drawCircle(
                color = PanelBorder.copy(alpha = 0.85f),
                style = Stroke(width = stroke)
            )
            drawArc(
                color = accent.copy(alpha = if (clamped >= 0.99f) 1f else 0.7f),
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
        }
        Text(
            text = label,
            fontFamily = SilkscreenFont,
            fontSize = 9.sp,
            color = if (clamped >= 0.99f) CleanCream else accent.copy(alpha = 0.65f)
        )
    }
}

@Composable
private fun CompactActionButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    highlighted: Boolean,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit
) {
    val bg = when {
        highlighted -> accent.copy(alpha = 0.35f)
        else -> DeepPlum.copy(alpha = 0.78f)
    }
    val borderColor = when {
        highlighted -> accent
        enabled -> accent.copy(alpha = 0.8f)
        else -> PanelBorder.copy(alpha = 0.6f)
    }
    val tint = if (enabled || highlighted) CleanCream else CleanCream.copy(alpha = 0.35f)

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .testTag(testTag)
            .semantics { contentDescription = contentDesc }
            .clickable(enabled = enabled || highlighted, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled || highlighted) accent else accent.copy(alpha = 0.35f),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontFamily = SilkscreenFont,
                fontSize = 8.sp,
                color = tint
            )
        }
    }
}
