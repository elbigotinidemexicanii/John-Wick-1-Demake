package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.example.game.core.GameEngine
import com.example.game.model.*
import com.example.game.render.PixelArtCatalog
import com.example.ui.theme.SilkscreenFont
import kotlin.math.*
import kotlin.random.Random

private data class PaletteColors(
    val wallTop: Color,
    val wallBottom: Color,
    val floorTop: Color,
    val floorBottom: Color,
    val gridLine: Color,
    val accentA: Color,
    val accentB: Color,
    val trim: Color
)

private fun paletteFor(id: LevelPaletteId): PaletteColors = when (id) {
    LevelPaletteId.CASA_LLUVIA -> PaletteColors(
        wallTop = Color(0xFF101926), wallBottom = Color(0xFF1B2B40),
        floorTop = Color(0xFF202B3A), floorBottom = Color(0xFF141C27),
        gridLine = Color(0xFF2F4158), accentA = Color(0xFF56B4E9),
        accentB = Color(0xFF9AC5DB), trim = Color(0xFF3E5673)
    )
    LevelPaletteId.TALLER_INDUSTRIAL -> PaletteColors(
        wallTop = Color(0xFF1F1912), wallBottom = Color(0xFF382C1E),
        floorTop = Color(0xFF2D2722), floorBottom = Color(0xFF1B1714),
        gridLine = Color(0xFF473B30), accentA = Color(0xFFFFB74D),
        accentB = Color(0xFF90A4AE), trim = Color(0xFF6B5335)
    )
    LevelPaletteId.CONTINENTAL_DORADO -> PaletteColors(
        wallTop = Color(0xFF1E1310), wallBottom = Color(0xFF3B2418),
        floorTop = Color(0xFF2C1E18), floorBottom = Color(0xFF1A110E),
        gridLine = Color(0xFF4A3324), accentA = Color(0xFFE0B341),
        accentB = Color(0xFFA82B3A), trim = Color(0xFFC49831)
    )
    LevelPaletteId.RED_CIRCLE_NEON -> PaletteColors(
        wallTop = Color(0xFF110A21), wallBottom = Color(0xFF22113B),
        floorTop = Color(0xFF1A132C), floorBottom = Color(0xFF0E0A1B),
        gridLine = Color(0xFF332056), accentA = Color(0xFFFF2E63),
        accentB = Color(0xFF00E5FF), trim = Color(0xFFD926A9)
    )
    LevelPaletteId.IGLESIA_FUEGO -> PaletteColors(
        wallTop = Color(0xFF1F181C), wallBottom = Color(0xFF42221B),
        floorTop = Color(0xFF2E2220), floorBottom = Color(0xFF1C1311),
        gridLine = Color(0xFF4F342A), accentA = Color(0xFFFF7A29),
        accentB = Color(0xFFFFD166), trim = Color(0xFF703B24)
    )
    LevelPaletteId.SEGURIDAD_NOCTURNA -> PaletteColors(
        wallTop = Color(0xFF131922), wallBottom = Color(0xFF25303F),
        floorTop = Color(0xFF282320), floorBottom = Color(0xFF171413),
        gridLine = Color(0xFF3C3632), accentA = Color(0xFF81D4FA),
        accentB = Color(0xFFFF5252), trim = Color(0xFF4F6278)
    )
    LevelPaletteId.MUELLES_LLUVIA -> PaletteColors(
        wallTop = Color(0xFF090D16), wallBottom = Color(0xFF121C2C),
        floorTop = Color(0xFF1B2430), floorBottom = Color(0xFF0C1219),
        gridLine = Color(0xFF2A384A), accentA = Color(0xFFE3F2FD),
        accentB = Color(0xFF38BDF8), trim = Color(0xFF34495E)
    )
}

@Composable
fun GameCanvas(
    engine: GameEngine,
    renderTick: Long,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Touch renderTick so Compose redraws on each 60 Hz frame
        val _frame = renderTick
        if (_frame < 0L) return@Canvas

        val canvasW = size.width
        val canvasH = size.height
        val scale = min(canvasW / LOGICAL_WIDTH, canvasH / LOGICAL_HEIGHT)
        val viewportW = LOGICAL_WIDTH * scale
        val viewportH = LOGICAL_HEIGHT * scale
        val offsetX = (canvasW - viewportW) * 0.5f
        val offsetY = (canvasH - viewportH) * 0.5f

        val lvl = engine.level
        val pal = paletteFor(lvl.palette)
        val shakeX = if (engine.shakeTimer > 0f) (Random.nextFloat() * 2f - 1f) * engine.shakeMagnitude else 0f
        val shakeY = if (engine.shakeTimer > 0f) (Random.nextFloat() * 2f - 1f) * engine.shakeMagnitude else 0f
        val camX = (engine.cameraX + engine.recoilX + shakeX).coerceIn(-8f, max(0f, lvl.width - LOGICAL_WIDTH) + 8f)
        val camY = engine.recoilY + shakeY

        // Pure black letterbox/pillarbox framing
        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            clipRect(0f, 0f, LOGICAL_WIDTH, LOGICAL_HEIGHT)
        }) {
            // World camera transform
            withTransform({
                translate(left = -camX, top = -camY)
            }) {
                drawEnvironment(lvl, pal, engine.rainPhase, engine.excommunicado)
                drawProps(lvl.props, pal, engine.rainPhase)
                drawDecals(engine.decals)
                drawExitGate(lvl.exitX, lvl.exitY, engine.exitUnlocked, engine.rainPhase, pal)

                // Depth-sorted entities (covers, NPCs, pickups, enemies, player)
                val renderables = mutableListOf<Pair<Float, () -> Unit>>()

                for (c in engine.covers) {
                    renderables.add((c.y + c.h) to { drawCover(c, pal) })
                }
                for (p in engine.pickups) {
                    if (!p.collected) {
                        renderables.add(p.y to { drawPickup(p, engine.rainPhase) })
                    }
                }
                for (npc in lvl.npcs) {
                    renderables.add(npc.y to {
                        drawNpc(npc, engine.rainPhase, engine.saveData.highContrast)
                    })
                }
                for (enemy in engine.enemies) {
                    renderables.add(enemy.y to {
                        drawEnemy(enemy, engine.saveData.highContrast, engine.rainPhase)
                    })
                }
                renderables.add(engine.player.y to {
                    drawPlayer(engine.player, engine.saveData.highContrast)
                })

                renderables.sortBy { it.first }
                renderables.forEach { it.second() }

                drawBulletsAndTelegraphs(engine)
                drawParticles(engine.particles)

                // Floating combat callouts (HEADSHOT!, PRESS CHECK, +1 ORO)
                for (ft in engine.floatingTexts) {
                    if (!ft.active) continue
                    val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
                    val res = textMeasurer.measure(
                        ft.text,
                        TextStyle(
                            fontFamily = SilkscreenFont,
                            fontSize = 6.5.sp,
                            color = Color(ft.colorHex).copy(alpha = alpha)
                        )
                    )
                    drawText(
                        res,
                        topLeft = Offset(ft.x - res.size.width * 0.5f, ft.y - 6f)
                    )
                }
            }

            // Atmospheric weather overlay (rain in Casa/Muelles, embers in Church)
            drawAtmosphere(lvl.palette, engine.rainPhase, engine.player.focusActive)

            // Off-screen exit directional arrow when sector is cleared
            if (engine.exitUnlocked && lvl.exitX > camX + LOGICAL_WIDTH - 24f) {
                val pulse = 0.6f + 0.4f * sin(engine.rainPhase * 6f)
                val ay = 135f
                val ax = LOGICAL_WIDTH - 22f + sin(engine.rainPhase * 6f) * 3f
                val arrow = Path().apply {
                    moveTo(ax, ay - 9f)
                    lineTo(ax + 11f, ay)
                    lineTo(ax, ay + 9f)
                    lineTo(ax + 3f, ay)
                    close()
                }
                drawPath(arrow, color = Color(0xFFE0B341).copy(alpha = pulse))
            }

            // Subtle Excommunicado crimson border pulse
            if (engine.excommunicado) {
                val a = 0.25f + 0.18f * sin(engine.rainPhase * 8f)
                drawRect(
                    color = Color(0xFFFF2E63).copy(alpha = a),
                    topLeft = Offset.Zero,
                    size = Size(LOGICAL_WIDTH, LOGICAL_HEIGHT),
                    style = Stroke(width = 4f)
                )
            }
        }
    }
}

private fun DrawScope.drawEnvironment(
    lvl: LevelDefinition,
    pal: PaletteColors,
    phase: Float,
    excommunicado: Boolean
) {
    // Wall backdrop
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(pal.wallTop, pal.wallBottom),
            startY = 0f,
            endY = FLOOR_TOP_Y
        ),
        topLeft = Offset(0f, 0f),
        size = Size(lvl.width, FLOOR_TOP_Y)
    )

    // Floor gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(pal.floorTop, pal.floorBottom),
            startY = FLOOR_TOP_Y,
            endY = LOGICAL_HEIGHT
        ),
        topLeft = Offset(0f, FLOOR_TOP_Y),
        size = Size(lvl.width, LOGICAL_HEIGHT - FLOOR_TOP_Y)
    )

    // Crisp pixel ground horizon line (matching reference `aventura_9ffca0a9.jpg`)
    drawLine(
        color = pal.trim,
        start = Offset(0f, FLOOR_TOP_Y),
        end = Offset(lvl.width, FLOOR_TOP_Y),
        strokeWidth = 2f
    )
    drawLine(
        color = Color(0xFF140D18),
        start = Offset(0f, FLOOR_TOP_Y + 2f),
        end = Offset(lvl.width, FLOOR_TOP_Y + 2f),
        strokeWidth = 1f
    )

    // Subtle tile lines across floor
    var tx = 0f
    while (tx < lvl.width) {
        drawLine(
            color = pal.gridLine.copy(alpha = 0.35f),
            start = Offset(tx, FLOOR_TOP_Y + 2f),
            end = Offset(tx - 16f, LOGICAL_HEIGHT),
            strokeWidth = 1f
        )
        tx += 40f
    }
    var ty = FLOOR_TOP_Y + 24f
    while (ty < LOGICAL_HEIGHT) {
        drawLine(
            color = pal.gridLine.copy(alpha = 0.25f),
            start = Offset(0f, ty),
            end = Offset(lvl.width, ty),
            strokeWidth = 1f
        )
        ty += 24f
    }

    // Location-specific architectural storytelling details
    when (lvl.palette) {
        LevelPaletteId.RED_CIRCLE_NEON -> {
            // Iconic Red Circle glowing neon rings + cyan bathhouse arches!
            var rx = 90f
            while (rx < lvl.width) {
                val pulse = 0.72f + 0.28f * sin(phase * 3.8f + rx * 0.02f)
                drawCircle(
                    color = pal.accentA.copy(alpha = 0.14f * pulse),
                    radius = 52f,
                    center = Offset(rx, 72f)
                )
                drawCircle(
                    color = pal.accentA.copy(alpha = 0.85f * pulse),
                    radius = 36f,
                    center = Offset(rx, 72f),
                    style = Stroke(width = 3f)
                )
                drawCircle(
                    color = pal.accentB.copy(alpha = 0.65f * pulse),
                    radius = 27f,
                    center = Offset(rx, 72f),
                    style = Stroke(width = 1.5f)
                )
                // Neon vertical pillars
                drawRect(pal.accentB.copy(alpha = 0.45f), Offset(rx - 74f, 18f), Size(3f, FLOOR_TOP_Y - 18f))
                rx += 220f
            }
        }
        LevelPaletteId.CONTINENTAL_DORADO -> {
            // Grand arched windows & mahogany paneling
            var wx = 55f
            while (wx < lvl.width) {
                drawRoundRect(
                    color = Color(0xFF4F3120),
                    topLeft = Offset(wx, 22f),
                    size = Size(54f, 82f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = if (excommunicado) Color(0xFF5A1624) else Color(0xFF281913),
                    topLeft = Offset(wx + 5f, 27f),
                    size = Size(44f, 72f),
                    cornerRadius = CornerRadius(20f, 20f)
                )
                drawLine(pal.accentA.copy(alpha = 0.6f), Offset(wx + 27f, 27f), Offset(wx + 27f, 99f), 1.5f)
                drawLine(pal.accentA.copy(alpha = 0.6f), Offset(wx + 5f, 64f), Offset(wx + 49f, 64f), 1.5f)
                wx += 140f
            }
        }
        LevelPaletteId.CASA_LLUVIA, LevelPaletteId.SEGURIDAD_NOCTURNA -> {
            // Modern floor-to-ceiling night glass windows
            var wx = 30f
            while (wx < lvl.width) {
                drawRect(Color(0xFF0A1220), Offset(wx, 24f), Size(86f, 88f))
                drawRect(pal.trim, Offset(wx, 24f), Size(86f, 88f), style = Stroke(2f))
                drawLine(pal.accentA.copy(alpha = 0.16f), Offset(wx + 12f, 24f), Offset(wx + 42f, 112f), 12f)
                wx += 120f
            }
        }
        LevelPaletteId.TALLER_INDUSTRIAL -> {
            // Warm overhead industrial lamp cones
            var lx = 90f
            while (lx < lvl.width) {
                drawRect(Color(0xFF42362B), Offset(lx - 18f, 14f), Size(36f, 6f))
                val cone = Path().apply {
                    moveTo(lx - 16f, 20f)
                    lineTo(lx + 16f, 20f)
                    lineTo(lx + 68f, FLOOR_TOP_Y + 40f)
                    lineTo(lx - 68f, FLOOR_TOP_Y + 40f)
                    close()
                }
                drawPath(cone, pal.accentA.copy(alpha = 0.10f))
                lx += 185f
            }
        }
        LevelPaletteId.IGLESIA_FUEGO -> {
            // Gothic stained-glass arches glowing warm orange from vault fire
            var ax = 60f
            while (ax < lvl.width) {
                val flick = 0.8f + 0.2f * sin(phase * 9f + ax)
                drawRoundRect(
                    color = pal.accentA.copy(alpha = 0.35f * flick),
                    topLeft = Offset(ax, 18f),
                    size = Size(48f, 92f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = pal.accentB.copy(alpha = 0.55f * flick),
                    topLeft = Offset(ax + 12f, 32f),
                    size = Size(24f, 64f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                ax += 150f
            }
        }
        LevelPaletteId.MUELLES_LLUVIA -> {
            // Distant harbor cranes & sweeping white spotlight beam
            var cx = 80f
            while (cx < lvl.width) {
                drawRect(Color(0xFF0F1926), Offset(cx, 16f), Size(10f, FLOOR_TOP_Y - 16f))
                drawRect(Color(0xFF0F1926), Offset(cx - 24f, 16f), Size(64f, 8f))
                cx += 230f
            }
            val beamX = 560f + sin(phase * 1.1f) * 140f
            val beam = Path().apply {
                moveTo(770f, 126f)
                lineTo(beamX - 45f, FLOOR_BOTTOM_Y)
                lineTo(beamX + 45f, FLOOR_BOTTOM_Y)
                close()
            }
            drawPath(beam, Color.White.copy(alpha = 0.08f))
        }
    }

    // Bottom floor grounding border strip
    drawLine(Color(0xFF07050C), Offset(0f, FLOOR_BOTTOM_Y + 12f), Offset(lvl.width, FLOOR_BOTTOM_Y + 12f), 2f)
}

private fun DrawScope.drawProps(props: List<LevelProp>, pal: PaletteColors, phase: Float) {
    for (p in props) {
        when (p.kind) {
            "puddle" -> {
                drawOval(
                    color = pal.accentB.copy(alpha = 0.22f),
                    topLeft = Offset(p.x, p.y),
                    size = Size(p.w, p.h)
                )
                drawOval(
                    color = pal.accentA.copy(alpha = 0.28f),
                    topLeft = Offset(p.x + p.w * 0.18f, p.y + 2f),
                    size = Size(p.w * 0.45f, p.h * 0.45f)
                )
            }
            "rug" -> {
                drawRect(Color(0xFF6B1826), Offset(p.x, p.y), Size(p.w, p.h))
                drawRect(Color(0xFFE0B341).copy(alpha = 0.65f), Offset(p.x + 3f, p.y + 3f), Size(p.w - 6f, p.h - 6f), style = Stroke(1.5f))
            }
            "chandelier" -> {
                drawLine(Color(0xFFE0B341), Offset(p.x + p.w * 0.5f, 0f), Offset(p.x + p.w * 0.5f, p.y), 2f)
                drawOval(Color(0xFFE0B341), Offset(p.x, p.y), Size(p.w, 8f))
                drawCircle(Color(0xFFFFE57F).copy(alpha = 0.22f), 32f, Offset(p.x + p.w * 0.5f, p.y + 6f))
            }
            "mustang" -> {
                // Iconic 1969 Ford Mustang Boss 429 (silver/dark gray with black racing stripes!)
                drawOval(Color(0x88000000), Offset(p.x + 2f, p.y + 25f), Size(p.w - 4f, 11f))
                drawRoundRect(Color(0xFF4A5360), Offset(p.x, p.y + 11f), Size(p.w, 16f), CornerRadius(3f, 3f))
                // Fastback roof
                val roof = Path().apply {
                    moveTo(p.x + 18f, p.y + 11f)
                    lineTo(p.x + 30f, p.y + 1f)
                    lineTo(p.x + 62f, p.y + 1f)
                    lineTo(p.x + 76f, p.y + 11f)
                    close()
                }
                drawPath(roof, Color(0xFF39414C))
                drawPath(roof, Color(0xFF14181F), style = Stroke(1.5f))
                // Windshield
                drawRect(Color(0xFF88B4CC).copy(alpha = 0.7f), Offset(p.x + 32f, p.y + 3f), Size(22f, 7f))
                // Black racing stripes
                drawRect(Color(0xFF14171D), Offset(p.x + 4f, p.y + 11f), Size(p.w - 8f, 3f))
                // Headlight & chrome bumper
                drawRect(Color(0xFFFFF3B0), Offset(p.x + p.w - 4f, p.y + 16f), Size(4f, 5f))
                drawRect(Color(0xFFD6DEE8), Offset(p.x + p.w - 2f, p.y + 23f), Size(4f, 3f))
                // Wheels
                drawCircle(Color(0xFF14161A), 7f, Offset(p.x + 20f, p.y + 27f))
                drawCircle(Color(0xFFB0BAC6), 3.5f, Offset(p.x + 20f, p.y + 27f))
                drawCircle(Color(0xFF14161A), 7f, Offset(p.x + p.w - 20f, p.y + 27f))
                drawCircle(Color(0xFFB0BAC6), 3.5f, Offset(p.x + p.w - 20f, p.y + 27f))
            }
            "helicopter" -> {
                val bob = sin(phase * 4f) * 1.5f
                drawOval(Color(0x99000000), Offset(p.x + 12f, p.y + 36f), Size(92f, 10f))
                drawRoundRect(Color(0xFF202836), Offset(p.x + 26f, p.y + 10f + bob), Size(70f, 24f), CornerRadius(10f, 10f))
                drawRect(Color(0xFF141A24), Offset(p.x + 86f, p.y + 18f + bob), Size(40f, 7f))
                drawRect(Color(0xFF38BDF8).copy(alpha = 0.55f), Offset(p.x + 30f, p.y + 14f + bob), Size(22f, 10f))
                // Spinning rotor blur
                val rw = 52f + sin(phase * 38f) * 32f
                drawLine(Color(0xFFE3F2FD), Offset(p.x + 60f - rw, p.y + 4f + bob), Offset(p.x + 60f + rw, p.y + 4f + bob), 2.5f)
            }
            "fire_pit" -> {
                val f = 0.8f + 0.25f * sin(phase * 14f + p.x)
                drawOval(Color(0xFFFF7A29).copy(alpha = 0.28f * f), Offset(p.x - 10f, p.y - 8f), Size(p.w + 20f, p.h + 16f))
                drawRect(Color(0xFF2B1C14), Offset(p.x, p.y + 10f), Size(p.w, 12f))
                for (i in 0 until 5) {
                    val fx = p.x + 8f + i * (p.w - 16f) / 4f
                    val fh = 12f + 7f * sin(phase * 16f + i * 1.4f)
                    drawCircle(if (i % 2 == 0) Color(0xFFFF5722) else Color(0xFFFFC107), 7f, Offset(fx, p.y + 10f - fh * 0.4f))
                }
            }
            "altar" -> {
                drawRect(Color(0xFF3D343A), Offset(p.x, p.y), Size(p.w, p.h))
                drawRect(Color(0xFFE0B341), Offset(p.x + 4f, p.y + 4f), Size(p.w - 8f, 3f))
            }
            "bed" -> {
                drawRect(Color(0xFF3B2418), Offset(p.x, p.y), Size(p.w, p.h))
                drawRect(Color(0xFFF0EAE0), Offset(p.x + 3f, p.y + 3f), Size(p.w - 6f, p.h - 9f))
                drawRect(Color(0xFF7D1E2E), Offset(p.x + 18f, p.y + 3f), Size(p.w - 21f, p.h - 9f))
            }
            "puppy_daisy" -> {
                val bmp = PixelArtCatalog.getSprite(CharacterId.DAISY, if (sin(phase * 5f) > 0) 0 else 1)
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(p.x.roundToInt() - 10, p.y.roundToInt() - 22),
                    dstSize = IntSize(24, 30),
                    filterQuality = FilterQuality.None
                )
            }
            "puppy_pitbull" -> {
                val bmp = PixelArtCatalog.getSprite(CharacterId.PITBULL, if (sin(phase * 5f) > 0) 0 else 1)
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(p.x.roundToInt() - 10, p.y.roundToInt() - 22),
                    dstSize = IntSize(24, 30),
                    filterQuality = FilterQuality.None
                )
            }
        }
    }
}

private fun DrawScope.drawDecals(decals: List<DecalState>) {
    for (d in decals) {
        if (d.kind == "blood") {
            drawOval(Color(d.colorHex).copy(alpha = 0.78f), Offset(d.x, d.y), Size(d.w, d.h))
        } else {
            drawRect(Color(d.colorHex).copy(alpha = 0.8f), Offset(d.x, d.y), Size(d.w, d.h))
        }
    }
}

private fun DrawScope.drawExitGate(x: Float, y: Float, unlocked: Boolean, phase: Float, pal: PaletteColors) {
    val pulse = 0.65f + 0.35f * sin(phase * 5f)
    val c = if (unlocked) Color(0xFFE0B341) else Color(0xFF5A4E6E)
    drawOval(c.copy(alpha = 0.22f * pulse), Offset(x - 18f, y - 6f), Size(36f, 16f))
    drawRect(c.copy(alpha = 0.85f), Offset(x - 12f, y - 38f), Size(24f, 40f), style = Stroke(2f))
    if (unlocked) {
        drawRect(pal.accentA.copy(alpha = 0.16f * pulse), Offset(x - 10f, y - 36f), Size(20f, 36f))
    }
}

private fun DrawScope.drawCover(c: CoverState, pal: PaletteColors) {
    if (c.broken) {
        // Broken rubble state — no longer blocks bullets!
        drawRect(Color(0xFF28202C).copy(alpha = 0.7f), Offset(c.x + 2f, c.y + c.h - 6f), Size(c.w - 4f, 6f))
        drawRect(Color(0xFF56475E), Offset(c.x + 6f, c.y + c.h - 9f), Size(8f, 4f))
        drawRect(Color(0xFF6B5335), Offset(c.x + c.w - 16f, c.y + c.h - 8f), Size(10f, 4f))
        return
    }
    val baseColor = when (c.style) {
        "pillar" -> Color(0xFF454052)
        "bar" -> Color(0xFF4E2A28)
        "table" -> Color(0xFF5C3D2E)
        "container" -> Color(0xFF223E56)
        "pew" -> Color(0xFF4D2E20)
        else -> Color(0xFF4A423A)
    }
    val flash = c.hitFlash > 0f
    // Ground shadow
    drawRect(Color(0x66000000), Offset(c.x + 2f, c.y + c.h - 2f), Size(c.w, 6f))
    // Main block with dark retro pixel outline
    drawRect(if (flash) Color.White else baseColor, Offset(c.x, c.y - 6f), Size(c.w, c.h + 6f))
    // Top rim highlight
    drawRect(pal.trim.copy(alpha = 0.85f), Offset(c.x, c.y - 6f), Size(c.w, 4f))
    drawRect(Color(0xFF140D18), Offset(c.x, c.y - 6f), Size(c.w, c.h + 6f), style = Stroke(1.5f))

    // Damage cracks for destructible cover
    if (c.destructible && c.hp < c.maxHp * 0.6f) {
        drawLine(Color(0xFF1A0D1C), Offset(c.x + 8f, c.y - 3f), Offset(c.x + 18f, c.y + 8f), 1.5f)
        drawLine(Color(0xFF1A0D1C), Offset(c.x + c.w - 10f, c.y), Offset(c.x + c.w - 18f, c.y + 12f), 1.5f)
    }
}

private fun DrawScope.drawPickup(p: PickupState, phase: Float) {
    val bob = sin(p.bobPhase + phase) * 2.5f
    when (p.kind) {
        "coin" -> {
            drawCircle(Color(0xFFE0B341).copy(alpha = 0.25f), 8f, Offset(p.x, p.y + bob))
            drawCircle(Color(0xFFE0B341), 4.5f, Offset(p.x, p.y + bob))
            drawCircle(Color(0xFF1A0D1C), 4.5f, Offset(p.x, p.y + bob), style = Stroke(1f))
            drawCircle(Color(0xFFFFF3B0), 1.5f, Offset(p.x - 1.2f, p.y + bob - 1.2f))
        }
        "weapon" -> {
            val c = if (p.weaponType == WeaponType.SHOTGUN) Color(0xFFFFA73B) else Color(0xFF00E5FF)
            drawRoundRect(c.copy(alpha = 0.28f), Offset(p.x - 10f, p.y - 5f + bob), Size(20f, 10f), CornerRadius(3f, 3f))
            drawRect(Color(0xFF1A1E26), Offset(p.x - 8f, p.y - 2f + bob), Size(16f, 4f))
            drawRect(c, Offset(p.x - 7f, p.y - 1f + bob), Size(14f, 1.5f))
        }
        "medkit" -> {
            drawRect(Color(0xFFF5EFE6), Offset(p.x - 6f, p.y - 5f + bob), Size(12f, 10f))
            drawRect(Color(0xFF1A0D1C), Offset(p.x - 6f, p.y - 5f + bob), Size(12f, 10f), style = Stroke(1f))
            drawRect(Color(0xFFEF4444), Offset(p.x - 1.5f, p.y - 3.5f + bob), Size(3f, 7f))
            drawRect(Color(0xFFEF4444), Offset(p.x - 3.5f, p.y - 1.5f + bob), Size(7f, 3f))
        }
    }
}

private fun DrawScope.drawNpc(npc: NpcActor, phase: Float, highContrast: Boolean) {
    val frame = if (sin(phase * 3f + npc.x) > 0.65f) 1 else 0
    val bmp = PixelArtCatalog.getSprite(npc.characterId, frame)
    drawOval(Color(0x70000000), Offset(npc.x - 10f, npc.y + 4f), Size(20f, 6f))
    if (highContrast) {
        drawOval(Color(0xFFE0B341).copy(alpha = 0.45f), Offset(npc.x - 12f, npc.y + 2f), Size(24f, 8f), style = Stroke(1.5f))
    }
    withTransform({
        if (!npc.facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(npc.x, npc.y))
        }
    }) {
        drawImage(
            image = bmp,
            dstOffset = IntOffset((npc.x - 14f).roundToInt(), (npc.y - 28f).roundToInt()),
            dstSize = IntSize(28, 36),
            filterQuality = FilterQuality.None
        )
    }
}

private fun DrawScope.drawPlayer(p: PlayerState, highContrast: Boolean) {
    val frame = when {
        p.dashTimer > 0f -> 3
        p.walkAnim > 0f -> if ((p.walkAnim.toInt() % 2) == 0) 1 else 2
        else -> 0
    }
    val bmp = PixelArtCatalog.getSprite(CharacterId.JOHN_WICK, frame)

    // Ground contact shadow + subtle Focus/High-Contrast rim halo
    drawOval(Color(0x99000000), Offset(p.x - 10f, p.y + 4f), Size(20f, 6f))
    if (p.focusActive) {
        drawOval(Color(0xFFA855F7).copy(alpha = 0.55f), Offset(p.x - 13f, p.y + 1f), Size(26f, 10f), style = Stroke(1.5f))
    } else if (highContrast) {
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.7f), Offset(p.x - 12f, p.y + 2f), Size(24f, 8f), style = Stroke(1.5f))
    }

    val flashAlpha = if (p.iFramesTimer > 0f) 0.55f else 1f
    withTransform({
        if (!p.facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(p.x, p.y))
        }
    }) {
        drawImage(
            image = bmp,
            dstOffset = IntOffset((p.x - 14f).roundToInt(), (p.y - 28f).roundToInt()),
            dstSize = IntSize(28, 36),
            alpha = flashAlpha,
            filterQuality = FilterQuality.None
        )
    }

    // Crisp weapon held in hand pointing along aim angle + recoil kick!
    val kick = p.shotRecoil * 3f
    val gunStart = Offset(p.x + cos(p.aimAngleRad) * (5f - kick), p.y - 8f + sin(p.aimAngleRad) * (3f - kick))
    val len = when (p.activeWeapon) {
        WeaponType.SHOTGUN -> 14f
        WeaponType.SMG -> 11f
        WeaponType.PISTOL -> 9f
    }
    val gunEnd = Offset(gunStart.x + cos(p.aimAngleRad) * len, gunStart.y + sin(p.aimAngleRad) * len)
    drawLine(Color(0xFF0F1016), gunStart, gunEnd, strokeWidth = if (p.activeWeapon == WeaponType.SHOTGUN) 4f else 3f)
    drawLine(Color(0xFF9EA3B5), gunStart, gunEnd, strokeWidth = 1.2f)

    // Muzzle flash star right when shooting
    if (p.shotRecoil > 0.65f) {
        drawCircle(Color(0xFFFFF3B0), 5.5f, gunEnd)
        drawCircle(Color(0xFFFF2E63), 3f, gunEnd)
    }

    // Hit flash tint
    if (p.hitFlash > 0f) {
        drawRect(Color(0xFFFF2E63).copy(alpha = 0.45f), Offset(p.x - 9f, p.y - 25f), Size(18f, 30f))
    }

    // CQC slash arc
    if (p.cqcTimer > 0f) {
        val dir = if (p.facingRight) 1f else -1f
        drawArc(
            color = Color(0xFFFF2E63),
            startAngle = if (dir > 0f) -60f else 120f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(p.x - 22f + dir * 8f, p.y - 24f),
            size = Size(44f, 32f),
            style = Stroke(width = 3f)
        )
    }
}

private fun DrawScope.drawEnemy(e: EnemyState, highContrast: Boolean, phase: Float) {
    if (e.state == EnemyFsmState.DEAD) return
    val frame = when {
        e.state == EnemyFsmState.STAGGER -> 3
        e.walkAnim > 0f -> if ((e.walkAnim.toInt() % 2) == 0) 1 else 2
        else -> 0
    }
    val bmp = PixelArtCatalog.getSprite(e.kind.characterId, frame)
    val scale = if (e.kind.isBoss || e.kind == EnemyKind.HEAVY) 1.16f else 1.0f
    val w = (28f * scale).roundToInt()
    val h = (36f * scale).roundToInt()

    // Ground shadow & contrast ring
    drawOval(Color(0x80000000), Offset(e.x - 10f * scale, e.y + 4f), Size(20f * scale, 6f))
    if (highContrast || e.kind.isBoss) {
        drawOval(
            Color(if (e.kind.isBoss) 0xFFFF2E63 else 0xFFFFA73B).copy(alpha = 0.55f),
            Offset(e.x - 12f * scale, e.y + 2f),
            Size(24f * scale, 8f),
            style = Stroke(1.5f)
        )
    }

    withTransform({
        if (!e.facingRight) {
            scale(scaleX = -1f, scaleY = 1f, pivot = Offset(e.x, e.y))
        }
    }) {
        drawImage(
            image = bmp,
            dstOffset = IntOffset((e.x - w / 2f).roundToInt(), (e.y - h + 8f).roundToInt()),
            dstSize = IntSize(w, h),
            filterQuality = FilterQuality.None
        )
    }

    if (e.hitFlash > 0f) {
        drawRect(Color.White.copy(alpha = 0.55f), Offset(e.x - 8f * scale, e.y - h + 10f), Size(16f * scale, h - 8f))
    }

    // Stagger indicator (CQC Double Tap opportunity!)
    if (e.state == EnemyFsmState.STAGGER) {
        val b = sin(phase * 18f) * 2f
        drawCircle(Color(0xFFFFE57F), 2.5f, Offset(e.x - 5f, e.y - h + 2f + b))
        drawCircle(Color(0xFFFF2E63), 2.5f, Offset(e.x + 5f, e.y - h + 2f - b))
    }

    // Compact enemy HP bar (only when damaged or non-boss)
    if (!e.kind.isBoss && e.hp < e.maxHp) {
        val barW = 20f
        drawRect(Color(0xFF140D18), Offset(e.x - barW * 0.5f, e.y - h + 1f), Size(barW, 3f))
        drawRect(Color(0xFFEF4444), Offset(e.x - barW * 0.5f, e.y - h + 1f), Size(barW * (e.hp / e.maxHp).coerceIn(0f, 1f), 3f))
    }
}

private fun DrawScope.drawBulletsAndTelegraphs(engine: GameEngine) {
    // Enemy telegraph sightlines & bright barrel flash (Parte V: fair 2D danger reading!)
    for (e in engine.enemies) {
        if (e.state == EnemyFsmState.TELEGRAPH_SHOT && e.telegraphMax > 0f) {
            val ratio = (1f - e.telegraphTimer / e.telegraphMax).coerceIn(0f, 1f)
            val start = Offset(e.x + cos(e.aimAngleRad) * 8f, e.y - 8f + sin(e.aimAngleRad) * 6f)
            val end = Offset(start.x + cos(e.aimAngleRad) * 95f, start.y + sin(e.aimAngleRad) * 95f)
            drawLine(
                color = Color(0xFFFF2E63).copy(alpha = 0.25f + ratio * 0.55f),
                start = start,
                end = end,
                strokeWidth = 1f + ratio * 0.8f
            )
            // Bright warning spark at barrel!
            drawCircle(
                color = Color(0xFFFFF3B0).copy(alpha = 0.5f + ratio * 0.5f),
                radius = 2f + ratio * 4f,
                center = start
            )
        }
    }

    // Bullet tracers
    for (b in engine.bullets) {
        if (!b.active) continue
        drawLine(
            color = Color(b.colorHex),
            start = Offset(b.prevX, b.prevY),
            end = Offset(b.x, b.y),
            strokeWidth = if (b.fromPlayer) 2.2f else 2.0f
        )
        drawCircle(Color.White, if (b.fromPlayer) 1.3f else 1.5f, Offset(b.x, b.y))
    }
}

private fun DrawScope.drawParticles(particles: Array<ParticleState>) {
    for (p in particles) {
        if (!p.active) continue
        val a = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawRect(
            color = Color(p.colorHex).copy(alpha = a),
            topLeft = Offset(p.x - p.size * 0.5f, p.y - p.size * 0.5f),
            size = Size(p.size, p.size)
        )
    }
}

private fun DrawScope.drawAtmosphere(palette: LevelPaletteId, phase: Float, focusActive: Boolean) {
    // Rain streaks for outdoor/night levels
    if (palette == LevelPaletteId.CASA_LLUVIA || palette == LevelPaletteId.MUELLES_LLUVIA) {
        for (i in 0 until 42) {
            val rx = ((i * 37f + phase * 120f) % (LOGICAL_WIDTH + 40f)) - 20f
            val ry = ((i * 23f + phase * 290f) % (LOGICAL_HEIGHT + 20f)) - 10f
            drawLine(
                color = Color(0x45B3E5FC),
                start = Offset(rx, ry),
                end = Offset(rx - 3f, ry + 11f),
                strokeWidth = 1f
            )
        }
    }
    // Floating embers for Church Vault fire
    if (palette == LevelPaletteId.IGLESIA_FUEGO) {
        for (i in 0 until 24) {
            val ex = (i * 29f + sin(phase * 1.5f + i) * 14f) % LOGICAL_WIDTH
            val ey = LOGICAL_HEIGHT - ((i * 19f + phase * 48f) % LOGICAL_HEIGHT)
            drawRect(Color(0x99FFD166), Offset(ex, ey), Size(2f, 2f))
        }
    }
    // Subtle violet Focus vignette
    if (focusActive) {
        drawRect(
            color = Color(0x28A855F7),
            topLeft = Offset.Zero,
            size = Size(LOGICAL_WIDTH, LOGICAL_HEIGHT)
        )
        drawRect(
            color = Color(0x99A855F7),
            topLeft = Offset.Zero,
            size = Size(LOGICAL_WIDTH, LOGICAL_HEIGHT),
            style = Stroke(width = 4f)
        )
    }
}
