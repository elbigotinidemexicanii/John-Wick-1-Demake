package com.example.game.core

import com.example.game.audio.RetroAudioSynth
import com.example.game.levels.LevelDefinitions
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import kotlin.math.*
import kotlin.random.Random

/**
 * Decoupled 60 Hz fixed-timestep simulation engine for the John Wick 1 2D Demake.
 * Handles Gun-Fu combat, ballistic segment collisions, X-then-Y AABB movement,
 * enemy FSM with telegraphing frames, destructible cover, Focus slow-mo,
 * hitstop, object pooling, Continental rules, and 7-level progression.
 */
class GameEngine(
    private val saveRepository: SaveRepository,
    private val audio: RetroAudioSynth
) {
    var saveData: SaveData = saveRepository.load()
        private set

    var screen: GameScreen = GameScreen.TITLE
        private set

    var level: LevelDefinition = LevelDefinitions.byIndex(0)
        private set

    val player = PlayerState()
    val covers = mutableListOf<CoverState>()
    val enemies = mutableListOf<EnemyState>()
    val pickups = mutableListOf<PickupState>()
    val decals = mutableListOf<DecalState>()

    // Pre-allocated object pools (zero GC spikes during intense gunfights!)
    val bullets = Array(120) { BulletState() }
    val particles = Array(260) { ParticleState() }
    val floatingTexts = Array(28) { FloatingTextState() }

    // Camera with look-ahead & directional recoil
    var cameraX: Float = 0f
        private set
    var shakeTimer: Float = 0f
        private set
    var shakeMagnitude: Float = 0f
        private set
    var recoilX: Float = 0f
        private set
    var recoilY: Float = 0f
        private set

    // Timing & state
    var worldTime: Float = 0f
        private set
    var hitstopTimer: Float = 0f
        private set
    var waveIndex: Int = 0
        private set
    var waveDelayTimer: Float = 0f
        private set
    var excommunicado: Boolean = false
        private set
    var alertLevel: Int = 0
        private set
    var ruleBreakWaveTriggered: Boolean = false
        private set
    var exitUnlocked: Boolean = false
        private set
    var rainPhase: Float = 0f
        private set
    private var bassPulseTimer: Float = 0f
    private var nextEntityId: Int = 1

    // Stats for current sector
    private var levelTimer: Float = 0f
    private var kills: Int = 0
    private var headshots: Int = 0
    private var cqcKills: Int = 0
    private var damageTaken: Float = 0f
    private var coinsEarnedInLevel: Int = 0
    var lastStats: LevelStats = LevelStats()
        private set

    // Dialogue & interaction
    var dialogueQueue: List<DialogueLine> = emptyList()
        private set
    var dialogueIndex: Int = 0
        private set
    private var onDialogueFinished: (() -> Unit)? = null
    private var nearbyNpc: NpcActor? = null
    private var nearbyPickup: PickupState? = null
    private var waveDialoguesShown = mutableSetOf<Int>()

    // Input state
    var moveInputX: Float = 0f
    var moveInputY: Float = 0f
    var fireHeld: Boolean = false
    private var aimCursorX: Float? = null
    private var aimCursorY: Float? = null

    var renderTick: Long = 0L
        private set

    init {
        audio.muted = saveData.muted
    }

    fun startNewOrContinueCampaign() {
        val target = saveData.currentLevel.coerceIn(0, LevelDefinitions.ALL.lastIndex)
        startLevel(target)
    }

    fun startLevel(index: Int, skipIntro: Boolean = false) {
        level = LevelDefinitions.byIndex(index)
        saveData = saveData.copy(currentLevel = level.index)
        saveRepository.save(saveData)

        // Reset world pools
        covers.clear()
        enemies.clear()
        pickups.clear()
        decals.clear()
        bullets.forEach { it.active = false }
        particles.forEach { it.active = false }
        floatingTexts.forEach { it.active = false }
        waveDialoguesShown.clear()

        level.covers.forEachIndexed { idx, spec ->
            covers.add(
                CoverState(
                    id = idx,
                    x = spec.x,
                    y = spec.y,
                    w = spec.w,
                    h = spec.h,
                    destructible = spec.destructible,
                    maxHp = spec.maxHp,
                    hp = spec.maxHp,
                    style = spec.style
                )
            )
        }

        // Player loadout based on upgrades & level
        val maxArmor = when (saveData.armorTier) {
            0 -> 0f
            1 -> 50f
            else -> 100f
        }
        val extraMag = saveData.bonusAmmoTier * 20
        val unlocked = mutableSetOf(WeaponType.PISTOL)
        if (level.index >= 3) {
            unlocked.add(WeaponType.SHOTGUN)
            unlocked.add(WeaponType.SMG)
        } else if (level.index >= 1) {
            unlocked.add(WeaponType.SHOTGUN)
        }

        player.x = level.playerStartX
        player.y = level.playerStartY
        player.vx = 0f
        player.vy = 0f
        player.facingRight = true
        player.aimAngleRad = 0f
        player.hp = 100f
        player.maxHp = 100f
        player.armor = maxArmor
        player.maxArmor = maxArmor
        player.focus = 45f
        player.focusActive = false
        player.unlockedWeapons = unlocked
        player.activeWeapon = WeaponType.PISTOL
        player.magAmmo[WeaponType.PISTOL] = WeaponType.PISTOL.magSize
        player.magAmmo[WeaponType.SHOTGUN] = WeaponType.SHOTGUN.magSize
        player.magAmmo[WeaponType.SMG] = WeaponType.SMG.magSize
        player.reserveAmmo[WeaponType.PISTOL] = 90 + extraMag
        player.reserveAmmo[WeaponType.SHOTGUN] = 24 + (saveData.bonusAmmoTier * 6)
        player.reserveAmmo[WeaponType.SMG] = 112 + extraMag
        player.chamberBonus.keys.forEach { player.chamberBonus[it] = false }
        player.reloading = false
        player.reloadTimer = 0f
        player.fireCooldown = 0f
        player.dashTimer = 0f
        player.dashCooldown = 0f
        player.iFramesTimer = 0f
        player.cqcTimer = 0f
        player.cqcCooldown = 0f
        player.medkits = 2
        player.inCover = false
        player.hitFlash = 0f
        player.streak = 0
        player.shotRecoil = 0f
        player.usedEmergencyReload = false

        // Drop a tactical shotgun pickup in Red Circle & Casa de John for instant fun
        if (level.index == 0) {
            pickups.add(PickupState(nextEntityId++, 245f, 178f, "weapon", WeaponType.SHOTGUN))
        } else if (level.index == 3) {
            pickups.add(PickupState(nextEntityId++, 310f, 198f, "weapon", WeaponType.SHOTGUN))
            pickups.add(PickupState(nextEntityId++, 505f, 166f, "weapon", WeaponType.SMG))
        } else if (level.index == 4) {
            pickups.add(PickupState(nextEntityId++, 250f, 172f, "medkit"))
        }

        waveIndex = 0
        waveDelayTimer = 0f
        excommunicado = false
        alertLevel = 0
        ruleBreakWaveTriggered = false
        hitstopTimer = 0f
        shakeTimer = 0f
        recoilX = 0f
        recoilY = 0f
        cameraX = (player.x - LOGICAL_WIDTH * 0.35f).coerceIn(0f, max(0f, level.width - LOGICAL_WIDTH))

        levelTimer = 0f
        kills = 0
        headshots = 0
        cqcKills = 0
        damageTaken = 0f
        coinsEarnedInLevel = 0

        val hasAutoWaves = level.waves.any { it.trigger == "auto" }
        exitUnlocked = !hasAutoWaves
        if (hasAutoWaves && level.waves.isNotEmpty() && level.waves[0].trigger == "auto") {
            spawnWave(0)
        }

        if (!skipIntro && level.introDialogue.isNotEmpty()) {
            openDialogue(level.introDialogue) {
                screen = GameScreen.PLAYING
            }
        } else {
            screen = GameScreen.PLAYING
        }
        renderTick++
    }

    fun openDialogue(lines: List<DialogueLine>, onDone: (() -> Unit)? = null) {
        if (lines.isEmpty()) {
            onDone?.invoke()
            return
        }
        fireHeld = false
        dialogueQueue = lines
        dialogueIndex = 0
        onDialogueFinished = onDone
        screen = GameScreen.DIALOGUE
        audio.play("dialogue_blip", 0.4f)
        renderTick++
    }

    fun advanceDialogue() {
        if (screen != GameScreen.DIALOGUE) return
        if (dialogueIndex + 1 < dialogueQueue.size) {
            dialogueIndex++
            audio.play("dialogue_blip", 0.38f)
        } else {
            val cb = onDialogueFinished
            dialogueQueue = emptyList()
            onDialogueFinished = null
            if (cb != null) {
                cb()
            } else {
                screen = GameScreen.PLAYING
            }
        }
        renderTick++
    }

    fun skipDialogue() {
        if (screen != GameScreen.DIALOGUE) return
        val cb = onDialogueFinished
        dialogueQueue = emptyList()
        onDialogueFinished = null
        if (cb != null) cb() else screen = GameScreen.PLAYING
        renderTick++
    }

    fun openChapterSelect() {
        fireHeld = false
        screen = GameScreen.CHAPTER_SELECT
        renderTick++
    }

    fun returnToTitle() {
        fireHeld = false
        screen = GameScreen.TITLE
        renderTick++
    }

    fun togglePause() {
        when (screen) {
            GameScreen.PLAYING -> {
                fireHeld = false
                screen = GameScreen.PAUSE
            }
            GameScreen.PAUSE -> screen = GameScreen.PLAYING
            GameScreen.CONTINENTAL_SHOP -> screen = GameScreen.PLAYING
            else -> {}
        }
        renderTick++
    }

    fun closeShop() {
        if (screen == GameScreen.CONTINENTAL_SHOP) {
            screen = GameScreen.PLAYING
            renderTick++
        }
    }

    fun toggleMute() {
        val next = !saveData.muted
        saveData = saveData.copy(muted = next)
        audio.muted = next
        saveRepository.save(saveData)
        renderTick++
    }

    fun toggleHighContrast() {
        saveData = saveData.copy(highContrast = !saveData.highContrast)
        saveRepository.save(saveData)
        renderTick++
    }

    fun setHudScale(scale: Float) {
        saveData = saveData.copy(hudScale = scale.coerceIn(0.85f, 1.25f))
        saveRepository.save(saveData)
        renderTick++
    }

    fun buyShopItem(itemId: String) {
        if (excommunicado) {
            spawnFloatingText(player.x, player.y - 26f, "EXCOMMUNICADO", 0xFFFF2E63L)
            audio.play("alarm", 0.5f)
            return
        }
        when (itemId) {
            "armor_heavy" -> if (saveData.goldCoins >= 4 && saveData.armorTier < 2) {
                saveData = saveData.copy(goldCoins = saveData.goldCoins - 4, armorTier = 2)
                player.maxArmor = 100f
                player.armor = 100f
                audio.play("coin", 0.6f)
                spawnFloatingText(player.x, player.y - 24f, "CHALECO PESADO +100", 0xFF38BDF8L)
            }
            "ammo_special" -> if (saveData.goldCoins >= 2) {
                saveData = saveData.copy(
                    goldCoins = saveData.goldCoins - 2,
                    bonusAmmoTier = (saveData.bonusAmmoTier + 1).coerceAtMost(4)
                )
                player.unlockedWeapons = setOf(WeaponType.PISTOL, WeaponType.SHOTGUN, WeaponType.SMG)
                player.reserveAmmo[WeaponType.PISTOL] = (player.reserveAmmo[WeaponType.PISTOL] ?: 0) + 45
                player.reserveAmmo[WeaponType.SHOTGUN] = (player.reserveAmmo[WeaponType.SHOTGUN] ?: 0) + 12
                player.reserveAmmo[WeaponType.SMG] = (player.reserveAmmo[WeaponType.SMG] ?: 0) + 60
                audio.play("coin", 0.6f)
                spawnFloatingText(player.x, player.y - 24f, "ARSENAL COMPLETO", 0xFFE0B341L)
            }
            "doctor_heal" -> if (saveData.goldCoins >= 1) {
                saveData = saveData.copy(goldCoins = saveData.goldCoins - 1)
                player.hp = player.maxHp
                player.armor = player.maxArmor
                player.medkits = 2
                audio.play("coin", 0.55f)
                spawnFloatingText(player.x, player.y - 24f, "CURADO 100%", 0xFF34D399L)
            }
            "intel" -> if (saveData.goldCoins >= 2 && !saveData.intelUnlocked) {
                saveData = saveData.copy(goldCoins = saveData.goldCoins - 2, intelUnlocked = true)
                audio.play("coin", 0.6f)
                spawnFloatingText(player.x, player.y - 24f, "INTEL RED CIRCLE", 0xFF00E5FFL)
            }
        }
        saveRepository.save(saveData)
        renderTick++
    }

    fun setAimCursor(worldX: Float?, worldY: Float?) {
        aimCursorX = worldX
        aimCursorY = worldY
    }

    fun triggerDash() {
        if (screen != GameScreen.PLAYING) return
        if (player.dashTimer > 0f || player.dashCooldown > 0f) return
        val dx: Float
        val dy: Float
        val mag = hypot(moveInputX, moveInputY)
        if (mag > 0.15f) {
            dx = moveInputX / mag
            dy = moveInputY / mag
        } else {
            dx = if (player.facingRight) 1f else -1f
            dy = 0f
        }
        player.dashDirX = dx
        player.dashDirY = dy
        player.dashTimer = 0.18f // 11 frames @ 60 Hz
        player.iFramesTimer = 0.14f // 8 frames invulnerability
        player.dashCooldown = 0.55f
        player.facingRight = dx >= 0f
        audio.play("dash", 0.5f)
        repeat(6) {
            spawnParticle(
                player.x + Random.nextFloat() * 10f - 5f,
                player.y + 8f,
                -dx * (25f + Random.nextFloat() * 30f),
                Random.nextFloat() * 16f - 8f,
                0.22f,
                2f,
                0xFF9EA3B5L,
                kind = "smoke"
            )
        }
    }

    fun triggerReload() {
        if (screen != GameScreen.PLAYING) return
        val w = player.activeWeapon
        if (player.reloading) return
        val currentMag = player.magAmmo[w] ?: 0
        val reserve = player.reserveAmmo[w] ?: 0
        if (reserve <= 0) {
            spawnFloatingText(player.x, player.y - 22f, "SIN MUNICIÓN", 0xFFEF4444L)
            audio.play("empty", 0.5f)
            return
        }
        val cap = w.magSize + if (player.chamberBonus[w] == true) 1 else 0
        if (currentMag >= cap && player.chamberBonus[w] == true) return
        if (currentMag >= w.magSize && currentMag == 0) return

        val tactical = currentMag > 0 && !w.perShellReload
        player.reloading = true
        player.reloadDuration = if (tactical) w.tacticalReloadTime else w.reloadTime
        player.reloadTimer = player.reloadDuration
        if (currentMag == 0) player.usedEmergencyReload = true
        audio.play("reload", 0.55f)
        spawnFloatingText(
            player.x,
            player.y - 24f,
            if (tactical) "PRESS CHECK" else "RECARGA",
            if (tactical) 0xFF00E5FFL else 0xFFE0B341L
        )
    }

    fun triggerCqcOrInteract() {
        if (screen != GameScreen.PLAYING) return

        // 1. Check nearby NPC interaction (shop / dialogue)
        nearbyNpc?.let { npc ->
            if (npc.interactType == "shop") {
                if (excommunicado) {
                    spawnFloatingText(player.x, player.y - 24f, "SERVICIO BLOQUEADO", 0xFFFF2E63L)
                    audio.play("alarm", 0.5f)
                } else {
                    fireHeld = false
                    screen = GameScreen.CONTINENTAL_SHOP
                    audio.play("coin", 0.45f)
                }
                return
            } else if (npc.dialogue.isNotEmpty()) {
                openDialogue(npc.dialogue) {
                    screen = GameScreen.PLAYING
                }
                return
            }
        }

        // 2. Check nearby weapon/medkit pickup
        nearbyPickup?.let { p ->
            if (!p.collected) {
                collectPickup(p)
                return
            }
        }

        // 3. CQC / Double Tap melee execution
        if (player.cqcCooldown > 0f) return
        player.cqcTimer = 0.16f
        player.cqcCooldown = 0.36f
        val range = 40f
        var hitAny = false
        for (enemy in enemies) {
            if (enemy.state == EnemyFsmState.DEAD) continue
            val d = hypot(enemy.x - player.x, enemy.y - player.y)
            if (d <= range) {
                hitAny = true
                val backstab = (enemy.facingRight == player.facingRight) &&
                    ((player.facingRight && enemy.x >= player.x) || (!player.facingRight && enemy.x <= player.x))
                val instantExec = enemy.state == EnemyFsmState.STAGGER || backstab
                val dmg = if (instantExec && !enemy.kind.isBoss) enemy.maxHp + enemy.armor + 10f else 65f

                // Knockback & guard break!
                val dirX = if (enemy.x >= player.x) 1f else -1f
                enemy.vx += dirX * 150f
                enemy.guardBroken = true
                enemy.state = EnemyFsmState.STAGGER
                enemy.staggerTimer = if (enemy.kind.isBoss) 0.72f else 0.95f
                enemy.telegraphTimer = 0f

                damageEnemy(enemy, dmg, isHeadshot = false, isCqc = true, dirX = dirX)
                hitstopTimer = if (enemy.state == EnemyFsmState.DEAD) 0.08f else 0.05f
                triggerShake(if (enemy.state == EnemyFsmState.DEAD) 5.5f else 3.5f, 0.14f)
                spawnFloatingText(
                    enemy.x,
                    enemy.y - 28f,
                    if (enemy.state == EnemyFsmState.DEAD) "DOUBLE TAP!" else "CQC!",
                    0xFFFF2E63L
                )
            }
        }
        audio.play(if (hitAny) "cqc" else "dash", if (hitAny) 0.85f else 0.32f)
    }

    fun switchWeapon() {
        if (screen != GameScreen.PLAYING) return
        val list = WeaponType.entries.filter { it in player.unlockedWeapons }
        if (list.size <= 1) return
        val idx = list.indexOf(player.activeWeapon)
        player.activeWeapon = list[(idx + 1) % list.size]
        player.reloading = false
        player.reloadTimer = 0f
        audio.play("reload", 0.35f)
        spawnFloatingText(player.x, player.y - 24f, player.activeWeapon.shortLabel, 0xFFF5EFE6L)
    }

    fun triggerHeal() {
        if (screen != GameScreen.PLAYING) return
        if (player.medkits <= 0 || player.hp >= player.maxHp) return
        player.medkits--
        player.hp = (player.hp + 50f).coerceAtMost(player.maxHp)
        audio.play("coin", 0.45f)
        spawnFloatingText(player.x, player.y - 24f, "+50 HP", 0xFF34D399L)
    }

    fun toggleFocus() {
        if (screen != GameScreen.PLAYING) return
        if (player.focusActive) {
            player.focusActive = false
        } else if (player.focus >= 25f) {
            player.focusActive = true
            audio.play("focus_on", 0.65f)
            spawnFloatingText(player.x, player.y - 26f, "FOCUS", 0xFFA855F7L)
        }
    }

    fun fireOnce() {
        if (screen != GameScreen.PLAYING) return
        performPlayerShot()
    }

    fun tick(rawDt: Float) {
        val dt = rawDt.coerceAtMost(FIXED_DT * 2f)
        rainPhase += dt
        if (screen != GameScreen.PLAYING) {
            // Subtle rain/ambient tick on title screen
            return
        }

        // Red Circle reactive club bass pulse!
        if (level.palette == LevelPaletteId.RED_CIRCLE_NEON && !audio.muted) {
            bassPulseTimer -= dt
            if (bassPulseTimer <= 0f) {
                bassPulseTimer = if (player.focusActive || player.reloading) 0.72f else 0.48f
                audio.play("bass_pulse", if (player.focusActive) 0.16f else 0.28f)
            }
        }

        // Decay camera shake & recoil even during hitstop!
        if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
        recoilX *= 0.80f
        recoilY *= 0.80f

        // Hitstop freezes entities only, keeping controls & camera responsive
        if (hitstopTimer > 0f) {
            hitstopTimer = (hitstopTimer - dt).coerceAtLeast(0f)
            renderTick++
            return
        }

        val timeScale = if (player.focusActive) 0.45f else 1f
        val simDt = dt * timeScale
        worldTime += simDt
        levelTimer += dt

        if (player.focusActive) {
            player.focus = (player.focus - 22f * dt).coerceAtLeast(0f)
            if (player.focus <= 0f) {
                player.focusActive = false
            }
        }

        updatePlayer(dt, simDt)
        updateAim()
        if (fireHeld) {
            performPlayerShot()
        }
        updateEnemies(simDt)
        updateBullets(simDt)
        updateParticles(simDt)
        updateFloatingTexts(dt)
        updatePickupsAndPrompts(dt)
        updateWavesAndExit(dt)
        updateCamera(dt)

        renderTick++
    }

    private fun updatePlayer(dt: Float, simDt: Float) {
        if (player.fireCooldown > 0f) player.fireCooldown = (player.fireCooldown - dt).coerceAtLeast(0f)
        if (player.dashCooldown > 0f) player.dashCooldown = (player.dashCooldown - dt).coerceAtLeast(0f)
        if (player.iFramesTimer > 0f) player.iFramesTimer = (player.iFramesTimer - dt).coerceAtLeast(0f)
        if (player.cqcTimer > 0f) player.cqcTimer = (player.cqcTimer - dt).coerceAtLeast(0f)
        if (player.cqcCooldown > 0f) player.cqcCooldown = (player.cqcCooldown - dt).coerceAtLeast(0f)
        if (player.hitFlash > 0f) player.hitFlash = (player.hitFlash - dt).coerceAtLeast(0f)
        if (player.shotRecoil > 0f) player.shotRecoil = (player.shotRecoil - dt * 5f).coerceAtLeast(0f)
        if (player.emptyClickCooldown > 0f) player.emptyClickCooldown = (player.emptyClickCooldown - dt).coerceAtLeast(0f)

        // Reload timer (runs at real speed so Focus makes reloads feel surgical!)
        if (player.reloading) {
            player.reloadTimer -= dt
            if (player.reloadTimer <= 0f) {
                completeReload()
            }
        }

        // Check cover proximity
        player.inCover = covers.any { !it.broken && distToRect(player.x, player.y, it.x, it.y, it.w, it.h) < 16f }

        // Movement (exact Parte V values: 120 px/s base, 65 px/s crouch/cover, 310 px/s dash)
        val moveX: Float
        val moveY: Float
        if (player.dashTimer > 0f) {
            player.dashTimer = (player.dashTimer - dt).coerceAtLeast(0f)
            moveX = player.dashDirX * 310f * dt
            moveY = player.dashDirY * 310f * dt * 0.72f
        } else {
            val mag = hypot(moveInputX, moveInputY)
            val speed = if (player.inCover && !fireHeld) 82f else 120f
            if (mag > 0.1f) {
                val nx = moveInputX / mag
                val ny = moveInputY / mag
                moveX = nx * speed * (if (player.focusActive) dt * 0.78f else dt)
                moveY = ny * speed * 0.78f * (if (player.focusActive) dt * 0.78f else dt)
                player.walkAnim += dt * 11f
                if (aimCursorX == null) player.facingRight = nx >= -0.05f
            } else {
                moveX = 0f
                moveY = 0f
                player.walkAnim = 0f
            }
        }

        // X-then-Y AABB movement resolution (zero corner snagging!)
        moveWithCollisionX(moveX)
        moveWithCollisionY(moveY)

        // Clamp within level bounds
        player.x = player.x.coerceIn(18f, level.width - 18f)
        player.y = player.y.coerceIn(FLOOR_TOP_Y + 6f, FLOOR_BOTTOM_Y - 6f)

        // Slowly decay cover hit flashes
        for (c in covers) {
            if (c.hitFlash > 0f) c.hitFlash = (c.hitFlash - simDt).coerceAtLeast(0f)
        }
    }

    private fun moveWithCollisionX(dx: Float) {
        val halfW = 7f
        val halfH = 6f
        val targetX = player.x + dx
        var blocked = false
        for (c in covers) {
            if (c.broken) continue
            if (targetX + halfW > c.x && targetX - halfW < c.x + c.w &&
                player.y + halfH > c.y && player.y - halfH < c.y + c.h
            ) {
                blocked = true
                break
            }
        }
        if (!blocked) player.x = targetX
    }

    private fun moveWithCollisionY(dy: Float) {
        val halfW = 7f
        val halfH = 6f
        val targetY = player.y + dy
        var blocked = false
        for (c in covers) {
            if (c.broken) continue
            if (player.x + halfW > c.x && player.x - halfW < c.x + c.w &&
                targetY + halfH > c.y && targetY - halfH < c.y + c.h
            ) {
                blocked = true
                break
            }
        }
        if (!blocked) player.y = targetY
    }

    private fun updateAim() {
        val cx = aimCursorX
        val cy = aimCursorY
        if (cx != null && cy != null) {
            val dx = cx - player.x
            val dy = cy - (player.y - 6f)
            player.aimAngleRad = atan2(dy, dx)
            player.facingRight = dx >= 0f
            return
        }
        // Soft auto-aim cone for crisp horizontal touch gameplay!
        var bestEnemy: EnemyState? = null
        var bestDist = 260f
        for (e in enemies) {
            if (e.state == EnemyFsmState.DEAD) continue
            val d = hypot(e.x - player.x, e.y - player.y)
            if (d < bestDist) {
                bestDist = d
                bestEnemy = e
            }
        }
        if (bestEnemy != null) {
            val dx = bestEnemy.x - player.x
            val dy = bestEnemy.y - player.y
            player.aimAngleRad = atan2(dy, dx)
            player.facingRight = dx >= 0f
        } else if (abs(moveInputX) > 0.1f || abs(moveInputY) > 0.1f) {
            player.aimAngleRad = atan2(moveInputY, moveInputX)
            player.facingRight = moveInputX >= 0f
        } else {
            player.aimAngleRad = if (player.facingRight) 0f else PI.toFloat()
        }
    }

    private fun completeReload() {
        val w = player.activeWeapon
        val reserve = player.reserveAmmo[w] ?: 0
        val current = player.magAmmo[w] ?: 0
        if (w.perShellReload) {
            if (reserve > 0 && current < w.magSize) {
                player.magAmmo[w] = current + 1
                player.reserveAmmo[w] = reserve - 1
                audio.play("reload", 0.45f)
                if ((player.magAmmo[w] ?: 0) < w.magSize && (player.reserveAmmo[w] ?: 0) > 0) {
                    player.reloadTimer = w.reloadTime
                    player.reloadDuration = w.reloadTime
                    return
                }
            }
            player.reloading = false
        } else {
            val tacticalBonus = if (current > 0) 1 else 0
            val needed = (w.magSize - current).coerceAtLeast(0)
            val take = min(needed, reserve)
            player.magAmmo[w] = current + take + tacticalBonus
            player.reserveAmmo[w] = reserve - take
            player.chamberBonus[w] = tacticalBonus > 0
            if (tacticalBonus > 0) {
                spawnFloatingText(player.x, player.y - 26f, "+1 RECÁMARA", 0xFF00E5FFL)
            }
            player.reloading = false
        }
    }

    private fun performPlayerShot() {
        val w = player.activeWeapon
        if (player.fireCooldown > 0f || player.dashTimer > 0f) return
        if (player.reloading && w.perShellReload && (player.magAmmo[w] ?: 0) > 0) {
            player.reloading = false // Can interrupt shell reload to shoot immediately!
        } else if (player.reloading) {
            return
        }

        val currentMag = player.magAmmo[w] ?: 0
        if (currentMag <= 0) {
            if (player.emptyClickCooldown <= 0f) {
                player.emptyClickCooldown = 0.25f
                audio.play("empty", 0.5f)
                spawnFloatingText(player.x, player.y - 24f, "CLICK", 0xFF9EA3B5L)
            }
            return
        }

        // Continental No-Fire Rule Check!
        if (level.noFireZone && level.excommunicadoOnViolation && !ruleBreakWaveTriggered) {
            ruleBreakWaveTriggered = true
            excommunicado = true
            exitUnlocked = false
            alertLevel = 3
            audio.play("alarm", 0.7f)
            spawnFloatingText(player.x, player.y - 30f, "¡EXCOMMUNICADO!", 0xFFFF2E63L)
            val ruleWaveIdx = level.waves.indexOfFirst { it.trigger == "rule_break" }
            if (ruleWaveIdx >= 0) {
                val wave = level.waves[ruleWaveIdx]
                spawnWave(ruleWaveIdx)
                if (wave.waveDialogue.isNotEmpty()) {
                    openDialogue(wave.waveDialogue) { screen = GameScreen.PLAYING }
                }
            }
        }

        player.magAmmo[w] = currentMag - 1
        player.fireCooldown = w.fireCooldown
        player.shotRecoil = 1f
        if (w == WeaponType.PISTOL && (player.magAmmo[w] ?: 0) < w.magSize) {
            player.chamberBonus[w] = false
        }

        val muzzleX = player.x + cos(player.aimAngleRad) * 14f
        val muzzleY = (player.y - 7f) + sin(player.aimAngleRad) * 10f

        repeat(w.pellets) {
            val spreadRad = ((Random.nextFloat() * 2f - 1f) * w.spreadDeg * PI / 180.0).toFloat()
            val angle = player.aimAngleRad + spreadRad
            spawnBullet(
                fromPlayer = true,
                x = muzzleX,
                y = muzzleY,
                vx = cos(angle) * w.projectileSpeed,
                vy = sin(angle) * w.projectileSpeed,
                damage = w.damage,
                headshotMult = w.headshotMult,
                knockback = w.knockback,
                breaksGuard = w.breaksGuard,
                colorHex = if (w == WeaponType.SHOTGUN) 0xFFFFA73BL else 0xFFFFE57FL
            )
        }

        // Directional camera recoil + brass casing ejection
        recoilX -= cos(player.aimAngleRad) * (if (w == WeaponType.SHOTGUN) 5.5f else 2.2f)
        recoilY -= sin(player.aimAngleRad) * (if (w == WeaponType.SHOTGUN) 3.5f else 1.5f)
        triggerShake(if (w == WeaponType.SHOTGUN) 3.8f else 1.6f, 0.06f)

        spawnParticle(
            x = player.x + (if (player.facingRight) -3f else 3f),
            y = player.y - 10f,
            vx = (if (player.facingRight) -1f else 1f) * (35f + Random.nextFloat() * 25f),
            vy = -55f - Random.nextFloat() * 25f,
            life = 0.5f,
            size = 2f,
            colorHex = if (w == WeaponType.SHOTGUN) 0xFFFF2E63L else 0xFFE0B341L,
            gravity = 190f,
            persistOnFloor = true,
            kind = "casing"
        )
        // Muzzle flash sparks
        repeat(3) {
            spawnParticle(
                x = muzzleX,
                y = muzzleY,
                vx = cos(player.aimAngleRad) * (60f + Random.nextFloat() * 40f) + Random.nextFloat() * 20f - 10f,
                vy = sin(player.aimAngleRad) * (60f + Random.nextFloat() * 40f) + Random.nextFloat() * 20f - 10f,
                life = 0.08f,
                size = 2.5f,
                colorHex = 0xFFFFF3B0L,
                kind = "spark"
            )
        }

        val soundName = when (w) {
            WeaponType.PISTOL -> "pistol"
            WeaponType.SHOTGUN -> "shotgun"
            WeaponType.SMG -> "smg"
        }
        audio.play(soundName, if (w == WeaponType.SHOTGUN) 0.78f else 0.62f)
    }

    private fun updateEnemies(dt: Float) {
        for (enemy in enemies) {
            if (enemy.state == EnemyFsmState.DEAD) continue
            if (enemy.hitFlash > 0f) enemy.hitFlash = (enemy.hitFlash - dt).coerceAtLeast(0f)
            if (enemy.fireCooldown > 0f) enemy.fireCooldown = (enemy.fireCooldown - dt).coerceAtLeast(0f)

            val dx = player.x - enemy.x
            val dy = player.y - enemy.y
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            enemy.facingRight = dx >= 0f
            enemy.aimAngleRad = atan2(dy, dx)

            // Apply knockback velocity decay
            enemy.x = (enemy.x + enemy.vx * dt).coerceIn(24f, level.width - 24f)
            enemy.y = (enemy.y + enemy.vy * dt).coerceIn(FLOOR_TOP_Y + 8f, FLOOR_BOTTOM_Y - 8f)
            enemy.vx *= 0.82f
            enemy.vy *= 0.82f

            when (enemy.state) {
                EnemyFsmState.STAGGER -> {
                    enemy.staggerTimer -= dt
                    if (enemy.staggerTimer <= 0f) {
                        enemy.state = EnemyFsmState.ALERT
                        enemy.stateTimer = 0.25f
                    }
                }
                EnemyFsmState.TELEGRAPH_SHOT -> {
                    enemy.telegraphTimer -= dt
                    if (enemy.telegraphTimer <= 0f) {
                        fireEnemyShot(enemy)
                        enemy.state = if (enemy.kind == EnemyKind.TACTICAL || enemy.kind.isBoss) {
                            EnemyFsmState.FLANK
                        } else {
                            EnemyFsmState.ALERT
                        }
                        enemy.stateTimer = 0.6f + Random.nextFloat() * 0.6f
                    }
                }
                EnemyFsmState.PATROL, EnemyFsmState.ALERT -> {
                    enemy.stateTimer -= dt
                    val desiredRange = when (enemy.kind) {
                        EnemyKind.HEAVY -> 150f
                        EnemyKind.TACTICAL, EnemyKind.BOSS_PERKINS -> 135f
                        EnemyKind.BOSS_VIGGO -> 105f
                        EnemyKind.BOSS_KIRILL -> 115f
                        EnemyKind.TARGET_IOSEF -> 185f
                        else -> 165f
                    }
                    val speed = enemy.kind.moveSpeed
                    if (dist > desiredRange + 22f) {
                        moveEnemy(enemy, (dx / dist) * speed * dt, (dy / dist) * speed * 0.72f * dt)
                        enemy.walkAnim += dt * 8f
                    } else if (dist < desiredRange - 36f && enemy.kind == EnemyKind.TARGET_IOSEF) {
                        moveEnemy(enemy, -(dx / dist) * speed * dt, -(dy / dist) * speed * 0.65f * dt)
                        enemy.walkAnim += dt * 9f
                    } else {
                        enemy.walkAnim = 0f
                    }
                    if (enemy.fireCooldown <= 0f && dist < 340f) {
                        startEnemyTelegraph(enemy)
                    } else if (enemy.stateTimer <= 0f && enemy.kind == EnemyKind.TACTICAL) {
                        enemy.state = EnemyFsmState.FLANK
                        enemy.stateTimer = 0.75f
                    }
                }
                EnemyFsmState.FLANK, EnemyFsmState.COVER -> {
                    enemy.stateTimer -= dt
                    val perpX = -dy / dist
                    val perpY = dx / dist
                    val side = if (enemy.id % 2 == 0) 1f else -1f
                    moveEnemy(
                        enemy,
                        perpX * side * enemy.kind.moveSpeed * 0.8f * dt,
                        perpY * side * enemy.kind.moveSpeed * 0.55f * dt
                    )
                    enemy.walkAnim += dt * 8.5f
                    if (enemy.fireCooldown <= 0f && dist < 320f) {
                        startEnemyTelegraph(enemy)
                    } else if (enemy.stateTimer <= 0f) {
                        enemy.state = EnemyFsmState.ALERT
                        enemy.stateTimer = 0.6f
                    }
                }
                EnemyFsmState.DEAD -> {}
            }
        }
    }

    private fun startEnemyTelegraph(enemy: EnemyState) {
        enemy.state = EnemyFsmState.TELEGRAPH_SHOT
        val frames = if (enemy.kind.isBoss && enemy.hp < enemy.maxHp * 0.45f) {
            (enemy.kind.telegraphFrames - 1).coerceAtLeast(8)
        } else {
            enemy.kind.telegraphFrames
        }
        enemy.telegraphMax = frames * FIXED_DT
        enemy.telegraphTimer = enemy.telegraphMax
        audio.play("telegraph", 0.35f)
    }

    private fun fireEnemyShot(enemy: EnemyState) {
        val w = enemy.kind.weapon
        val spreadDeg = when (enemy.kind) {
            EnemyKind.BOSS_VIGGO, EnemyKind.BOSS_PERKINS -> 3.0f
            EnemyKind.HEAVY -> 11f
            EnemyKind.TACTICAL -> 5.5f
            else -> 7.0f
        }
        val pellets = if (enemy.kind == EnemyKind.HEAVY) 3 else 1
        val muzzleX = enemy.x + cos(enemy.aimAngleRad) * 12f
        val muzzleY = (enemy.y - 7f) + sin(enemy.aimAngleRad) * 8f
        repeat(pellets) {
            val spread = ((Random.nextFloat() * 2f - 1f) * spreadDeg * PI / 180.0).toFloat()
            val angle = enemy.aimAngleRad + spread
            val speed = if (enemy.kind.isBoss) 250f else 210f
            spawnBullet(
                fromPlayer = false,
                x = muzzleX,
                y = muzzleY,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                damage = if (enemy.kind == EnemyKind.HEAVY) 9f else if (enemy.kind.isBoss) 14f else 11f,
                headshotMult = 1f,
                knockback = 25f,
                breaksGuard = false,
                colorHex = 0xFFFF4D6DL
            )
        }
        enemy.fireCooldown = w.fireCooldown * enemy.kind.fireRateMult + (Random.nextFloat() * 0.55f)
        audio.play("enemy_shot", 0.42f)
    }

    private fun moveEnemy(enemy: EnemyState, dx: Float, dy: Float) {
        val nx = (enemy.x + dx).coerceIn(24f, level.width - 24f)
        val ny = (enemy.y + dy).coerceIn(FLOOR_TOP_Y + 8f, FLOOR_BOTTOM_Y - 8f)
        val blockedX = covers.any { !it.broken && nx + 7f > it.x && nx - 7f < it.x + it.w && enemy.y + 6f > it.y && enemy.y - 6f < it.y + it.h }
        if (!blockedX) enemy.x = nx
        val blockedY = covers.any { !it.broken && enemy.x + 7f > it.x && enemy.x - 7f < it.x + it.w && ny + 6f > it.y && ny - 6f < it.y + it.h }
        if (!blockedY) enemy.y = ny
    }

    private fun updateBullets(dt: Float) {
        for (b in bullets) {
            if (!b.active) continue
            b.prevX = b.x
            b.prevY = b.y
            b.x += b.vx * dt
            b.y += b.vy * dt
            b.life -= dt

            if (b.life <= 0f || b.x < 0f || b.x > level.width || b.y < FLOOR_TOP_Y - 24f || b.y > FLOOR_BOTTOM_Y + 12f) {
                b.active = false
                continue
            }

            // Segment vs solid/destructible cover collision (prevents tunneling!)
            var hitCover = false
            for (c in covers) {
                if (c.broken) continue
                if (segmentIntersectsRect(b.prevX, b.prevY, b.x, b.y, c.x, c.y, c.w, c.h)) {
                    b.active = false
                    hitCover = true
                    c.hitFlash = 0.08f
                    if (c.destructible) {
                        c.hp -= b.damage * (if (b.breaksGuard) 1.5f else 1f)
                        if (c.hp <= 0f) {
                            c.broken = true
                            audio.play("cover_break", 0.65f)
                            addDecal(c.x, c.y + 6f, c.w, c.h * 0.6f, 0xFF3A303BL, "rubble")
                            repeat(12) {
                                spawnParticle(
                                    c.x + Random.nextFloat() * c.w,
                                    c.y + Random.nextFloat() * c.h,
                                    Random.nextFloat() * 140f - 70f,
                                    -Random.nextFloat() * 90f,
                                    0.45f,
                                    3f,
                                    if (c.style == "table" || c.style == "bar") 0xFF8C6239L else 0xFF7B8596L,
                                    gravity = 220f,
                                    kind = "glass"
                                )
                            }
                        }
                    }
                    repeat(4) {
                        spawnParticle(
                            b.x, b.y,
                            Random.nextFloat() * 90f - 45f,
                            Random.nextFloat() * 90f - 45f,
                            0.14f, 2f, 0xFFFFD166L, kind = "spark"
                        )
                    }
                    break
                }
            }
            if (hitCover) continue

            if (b.fromPlayer) {
                for (enemy in enemies) {
                    if (enemy.state == EnemyFsmState.DEAD) continue
                    val hit = segmentIntersectsRect(
                        b.prevX, b.prevY, b.x, b.y,
                        enemy.x - 10f, enemy.y - 26f, 20f, 34f
                    )
                    if (hit) {
                        val isHeadshot = b.y < enemy.y - 11f
                        val finalDmg = b.damage * (if (isHeadshot) b.headshotMult else 1f)
                        val dirX = if (b.vx >= 0f) 1f else -1f
                        enemy.vx += dirX * b.knockback * (if (enemy.kind == EnemyKind.HEAVY) 0.5f else 1f)
                        if (b.breaksGuard && (enemy.kind == EnemyKind.HEAVY || enemy.kind.isBoss)) {
                            enemy.guardBroken = true
                            enemy.state = EnemyFsmState.STAGGER
                            enemy.staggerTimer = 0.55f
                        }
                        damageEnemy(enemy, finalDmg, isHeadshot = isHeadshot, isCqc = false, dirX = dirX)
                        b.active = false
                        break
                    }
                }
            } else {
                // Enemy bullet vs Player (i-frames during dash protect John!)
                if (player.iFramesTimer <= 0f) {
                    val hit = segmentIntersectsRect(
                        b.prevX, b.prevY, b.x, b.y,
                        player.x - 8f, player.y - 22f, 16f, 28f
                    )
                    if (hit) {
                        damagePlayer(b.damage)
                        b.active = false
                    }
                }
            }
        }
    }

    private fun damageEnemy(enemy: EnemyState, damage: Float, isHeadshot: Boolean, isCqc: Boolean, dirX: Float) {
        enemy.hitFlash = 0.1f
        var remaining = damage
        if (enemy.armor > 0f && !isHeadshot && !enemy.guardBroken) {
            val absorb = min(enemy.armor, remaining * 0.72f)
            enemy.armor -= absorb
            remaining -= absorb
        }
        enemy.hp -= remaining

        // Blood & spark feedback
        repeat(if (isHeadshot) 8 else 5) {
            spawnParticle(
                enemy.x, enemy.y - (if (isHeadshot) 16f else 8f),
                dirX * (40f + Random.nextFloat() * 75f),
                Random.nextFloat() * 50f - 45f,
                0.32f,
                if (isHeadshot) 2.5f else 2f,
                if (it % 3 == 0) 0xFFFF2E63L else 0xFFB81430L,
                gravity = 140f,
                persistOnFloor = it < 2,
                kind = "blood"
            )
        }

        if (enemy.hp <= 0f) {
            enemy.hp = 0f
            enemy.state = EnemyFsmState.DEAD
            kills++
            if (isHeadshot) headshots++
            if (isCqc) cqcKills++
            player.streak++
            player.focus = (player.focus + (if (isHeadshot || isCqc) 24f else 15f)).coerceAtMost(player.maxFocus)
            addDecal(enemy.x - 7f, enemy.y + 4f, 16f, 6f, 0xFF7A0E22L, "blood")

            // Hitstop & audio crit punch!
            hitstopTimer = when {
                enemy.kind.isBoss -> 0.08f
                isCqc -> 0.08f
                isHeadshot -> 0.04f
                else -> 0.02f
            }
            if (isHeadshot) {
                audio.play("headshot", 0.55f)
                spawnFloatingText(enemy.x, enemy.y - 30f, "HEADSHOT!", 0xFFFFE57FL)
            }
            triggerShake(if (enemy.kind.isBoss) 6.5f else 2.8f, 0.12f)

            // Drop gold coins
            val coinCount = enemy.kind.coinsDrop
            pickups.add(
                PickupState(
                    id = nextEntityId++,
                    x = enemy.x,
                    y = enemy.y + 4f,
                    kind = "coin",
                    amount = coinCount
                )
            )
            // Occasional weapon drop
            if (!enemy.kind.isBoss && Random.nextFloat() < 0.25f) {
                pickups.add(
                    PickupState(
                        id = nextEntityId++,
                        x = enemy.x + 12f,
                        y = enemy.y + 2f,
                        kind = "weapon",
                        weaponType = enemy.kind.weapon
                    )
                )
            }
        } else if (isHeadshot) {
            hitstopTimer = 0.03f
            audio.play("headshot", 0.45f)
            spawnFloatingText(enemy.x, enemy.y - 28f, "CRIT!", 0xFFFFE57FL)
        }
    }

    private fun damagePlayer(amount: Float) {
        player.hitFlash = 0.18f
        damageTaken += amount
        player.streak = 0
        var remaining = amount
        if (player.armor > 0f) {
            val absorb = min(player.armor, remaining * 0.65f)
            player.armor -= absorb
            remaining -= absorb
        }
        player.hp = (player.hp - remaining).coerceAtLeast(0f)
        triggerShake(4.2f, 0.12f)
        audio.play("hurt", 0.65f)
        if (player.hp <= 0f) {
            fireHeld = false
            screen = GameScreen.GAME_OVER
        }
    }

    private fun updatePickupsAndPrompts(dt: Float) {
        nearbyNpc = null
        nearbyPickup = null

        for (p in pickups) {
            if (p.collected) continue
            p.bobPhase += dt * 4f
            val d = hypot(p.x - player.x, p.y - player.y)
            if (p.kind == "coin" && d < 28f) {
                collectPickup(p)
            } else if (d < 30f && nearbyPickup == null) {
                nearbyPickup = p
            }
        }

        for (npc in level.npcs) {
            val d = hypot(npc.x - player.x, npc.y - player.y)
            if (d < 44f) {
                nearbyNpc = npc
                break
            }
        }
    }

    private fun collectPickup(p: PickupState) {
        p.collected = true
        when (p.kind) {
            "coin" -> {
                saveData = saveData.copy(goldCoins = saveData.goldCoins + p.amount)
                coinsEarnedInLevel += p.amount
                saveRepository.save(saveData)
                audio.play("coin", 0.55f)
                spawnFloatingText(p.x, p.y - 16f, "+${p.amount} ORO", 0xFFE0B341L)
            }
            "weapon" -> {
                val wt = p.weaponType ?: WeaponType.SHOTGUN
                player.unlockedWeapons = player.unlockedWeapons + wt
                player.activeWeapon = wt
                player.reserveAmmo[wt] = (player.reserveAmmo[wt] ?: 0) + wt.magSize
                audio.play("reload", 0.5f)
                spawnFloatingText(p.x, p.y - 18f, wt.shortLabel, 0xFF00E5FFL)
            }
            "medkit" -> {
                player.medkits = (player.medkits + 1).coerceAtMost(2)
                audio.play("coin", 0.45f)
                spawnFloatingText(p.x, p.y - 18f, "+1 BOTIQUÍN", 0xFF34D399L)
            }
        }
    }

    private fun updateWavesAndExit(dt: Float) {
        val aliveCount = enemies.count { it.state != EnemyFsmState.DEAD }
        if (aliveCount == 0) {
            val nextAutoIdx = level.waves.indices.firstOrNull { it > waveIndex && level.waves[it].trigger == "auto" }
            if (nextAutoIdx != null && !level.noFireZone) {
                waveDelayTimer += dt
                if (waveDelayTimer >= 0.7f) {
                    waveDelayTimer = 0f
                    waveIndex = nextAutoIdx
                    spawnWave(nextAutoIdx)
                    val wave = level.waves[nextAutoIdx]
                    if (wave.waveDialogue.isNotEmpty() && waveDialoguesShown.add(nextAutoIdx)) {
                        openDialogue(wave.waveDialogue) { screen = GameScreen.PLAYING }
                    }
                }
            } else {
                exitUnlocked = true
            }
        }

        // Exit zone transition
        if (exitUnlocked) {
            val dExit = hypot(player.x - level.exitX, player.y - level.exitY)
            if (dExit < 34f) {
                completeLevel()
            }
        }
    }

    private fun spawnWave(idx: Int) {
        val wave = level.waves.getOrNull(idx) ?: return
        wave.enemies.forEachIndexed { i, kind ->
            val spId = wave.spawnIds.getOrNull(i)
            val sp = spId?.let { level.spawns[it] } ?: SpawnPoint("fallback", level.width - 120f - i * 35f, 185f)
            enemies.add(
                EnemyState(
                    id = nextEntityId++,
                    kind = kind,
                    x = sp.x,
                    y = sp.y,
                    hp = kind.maxHp,
                    maxHp = kind.maxHp,
                    armor = kind.armor,
                    state = EnemyFsmState.ALERT,
                    fireCooldown = 0.5f + i * 0.25f
                )
            )
        }
        alertLevel = (alertLevel + 1).coerceAtMost(3)
    }

    private fun completeLevel() {
        fireHeld = false
        val cleanClear = !player.usedEmergencyReload && damageTaken < 45f && !excommunicado
        val bonus = if (cleanClear && level.waves.isNotEmpty()) 3 else 1
        val rank = when {
            damageTaken <= 20f && (headshots + cqcKills >= 2 || level.waves.isEmpty()) -> "S"
            damageTaken <= 55f -> "A"
            damageTaken <= 90f -> "B"
            else -> "C"
        }

        val updatedRanks = saveData.bestRanks.toMutableMap()
        val prev = updatedRanks[level.id]
        if (prev == null || rankOrder(rank) < rankOrder(prev)) {
            updatedRanks[level.id] = rank
        }
        val nextUnlocked = max(saveData.unlockedLevel, (level.index + 1).coerceAtMost(LevelDefinitions.ALL.lastIndex))
        saveData = saveData.copy(
            unlockedLevel = nextUnlocked,
            goldCoins = saveData.goldCoins + bonus,
            bestRanks = updatedRanks
        )
        saveRepository.save(saveData)

        lastStats = LevelStats(
            timeSeconds = levelTimer,
            kills = kills,
            headshots = headshots,
            cqcKills = cqcKills,
            damageTaken = damageTaken,
            cleanClear = cleanClear,
            coinsEarned = coinsEarnedInLevel + bonus,
            rank = rank
        )

        val isFinal = level.index == LevelDefinitions.ALL.lastIndex
        val proceed: () -> Unit = {
            screen = if (isFinal) GameScreen.CAMPAIGN_COMPLETE else GameScreen.LEVEL_COMPLETE
        }
        if (level.outroDialogue.isNotEmpty()) {
            openDialogue(level.outroDialogue, onDone = proceed)
        } else {
            proceed()
        }
        renderTick++
    }

    private fun rankOrder(r: String) = when (r) {
        "S" -> 0; "A" -> 1; "B" -> 2; else -> 3
    }

    private fun updateCamera(dt: Float) {
        val lookAhead = cos(player.aimAngleRad) * 46f
        val targetX = (player.x + lookAhead - LOGICAL_WIDTH * 0.45f)
            .coerceIn(0f, max(0f, level.width - LOGICAL_WIDTH))
        cameraX += (targetX - cameraX) * (dt * 7.5f).coerceAtMost(1f)
    }

    private fun triggerShake(mag: Float, duration: Float) {
        shakeMagnitude = max(shakeMagnitude, mag)
        shakeTimer = max(shakeTimer, duration)
    }

    private fun spawnBullet(
        fromPlayer: Boolean,
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        damage: Float,
        headshotMult: Float,
        knockback: Float,
        breaksGuard: Boolean,
        colorHex: Long
    ) {
        val slot = bullets.firstOrNull { !it.active } ?: bullets[0]
        slot.active = true
        slot.fromPlayer = fromPlayer
        slot.prevX = x
        slot.prevY = y
        slot.x = x
        slot.y = y
        slot.vx = vx
        slot.vy = vy
        slot.damage = damage
        slot.headshotMult = headshotMult
        slot.knockback = knockback
        slot.breaksGuard = breaksGuard
        slot.life = 1.15f
        slot.colorHex = colorHex
    }

    private fun spawnParticle(
        x: Float,
        y: Float,
        vx: Float,
        vy: Float,
        life: Float,
        size: Float,
        colorHex: Long,
        gravity: Float = 0f,
        persistOnFloor: Boolean = false,
        kind: String = "spark"
    ) {
        val slot = particles.firstOrNull { !it.active } ?: return
        slot.active = true
        slot.x = x
        slot.y = y
        slot.vx = vx
        slot.vy = vy
        slot.life = life
        slot.maxLife = life
        slot.size = size
        slot.colorHex = colorHex
        slot.gravity = gravity
        slot.persistOnFloor = persistOnFloor
        slot.kind = kind
    }

    private fun updateParticles(dt: Float) {
        for (p in particles) {
            if (!p.active) continue
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy += p.gravity * dt
            p.life -= dt
            if (p.life <= 0f) {
                if (p.persistOnFloor) {
                    addDecal(p.x, p.y.coerceIn(FLOOR_TOP_Y + 4f, FLOOR_BOTTOM_Y), p.size, p.size * 0.7f, p.colorHex, p.kind)
                }
                p.active = false
            }
        }
    }

    private fun addDecal(x: Float, y: Float, w: Float, h: Float, colorHex: Long, kind: String) {
        if (decals.size > 90) decals.removeAt(0)
        decals.add(DecalState(x, y, w, h, colorHex, kind))
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, colorHex: Long) {
        val slot = floatingTexts.firstOrNull { !it.active } ?: floatingTexts[0]
        slot.active = true
        slot.x = x
        slot.y = y
        slot.text = text
        slot.colorHex = colorHex
        slot.life = 0.72f
        slot.maxLife = 0.72f
    }

    private fun updateFloatingTexts(dt: Float) {
        for (ft in floatingTexts) {
            if (!ft.active) continue
            ft.y -= 18f * dt
            ft.life -= dt
            if (ft.life <= 0f) ft.active = false
        }
    }

    fun getNearbyPrompt(): String? {
        nearbyNpc?.let { return "[E] ${it.label.ifEmpty { it.characterId.displayName }}" }
        nearbyPickup?.let {
            return when (it.kind) {
                "weapon" -> "[E] ${it.weaponType?.shortLabel ?: "ARMA"}"
                "medkit" -> "[E] BOTIQUÍN"
                else -> null
            }
        }
        return null
    }

    fun buildSnapshot(): GameUiSnapshot {
        val activeBoss = enemies.firstOrNull { it.state != EnemyFsmState.DEAD && it.kind.isBoss }
        val nearestThreat = enemies
            .filter { it.state == EnemyFsmState.TELEGRAPH_SHOT }
            .minByOrNull { hypot(it.x - player.x, it.y - player.y) }
        val threatAngle = nearestThreat?.let {
            Math.toDegrees(atan2((it.y - player.y).toDouble(), (it.x - player.x).toDouble())).toFloat()
        }
        val w = player.activeWeapon
        val reloadProgress = if (player.reloading && player.reloadDuration > 0f) {
            1f - (player.reloadTimer / player.reloadDuration).coerceIn(0f, 1f)
        } else 0f
        return GameUiSnapshot(
            screen = screen,
            levelIndex = level.index,
            levelId = level.id,
            levelTitle = level.title,
            levelSubtitle = level.subtitle,
            palette = level.palette,
            waveIndex = waveIndex,
            waveTotal = level.waves.size,
            enemiesAlive = enemies.count { it.state != EnemyFsmState.DEAD },
            waveCleared = exitUnlocked,
            exitUnlocked = exitUnlocked,
            excommunicado = excommunicado,
            noFireZone = level.noFireZone,
            alertLevel = alertLevel,
            hp = player.hp,
            maxHp = player.maxHp,
            armor = player.armor,
            maxArmor = player.maxArmor,
            focus = player.focus,
            maxFocus = player.maxFocus,
            focusActive = player.focusActive,
            weapon = w,
            unlockedWeapons = player.unlockedWeapons,
            magAmmo = player.magAmmo[w] ?: 0,
            chamberBonus = player.chamberBonus[w] == true,
            reserveAmmo = player.reserveAmmo[w] ?: 0,
            reloading = player.reloading,
            reloadProgress = reloadProgress,
            dashReadyRatio = 1f - (player.dashCooldown / 0.55f).coerceIn(0f, 1f),
            cqcReady = player.cqcCooldown <= 0f,
            medkits = player.medkits,
            inCover = player.inCover,
            streak = player.streak,
            coins = saveData.goldCoins,
            nearbyPrompt = getNearbyPrompt(),
            dialogueQueue = dialogueQueue,
            dialogueIndex = dialogueIndex,
            activeNpcName = nearbyNpc?.characterId?.displayName,
            lastStats = lastStats,
            saveData = saveData,
            bossName = activeBoss?.kind?.characterId?.displayName,
            bossHpRatio = activeBoss?.let { (it.hp / it.maxHp).coerceIn(0f, 1f) } ?: 0f,
            bossArmorRatio = activeBoss?.let {
                if (it.kind.armor > 0f) (it.armor / it.kind.armor).coerceIn(0f, 1f) else 0f
            } ?: 0f,
            threatAngleDeg = threatAngle,
            renderTick = renderTick
        )
    }

    private fun distToRect(px: Float, py: Float, rx: Float, ry: Float, rw: Float, rh: Float): Float {
        val cx = px.coerceIn(rx, rx + rw)
        val cy = py.coerceIn(ry, ry + rh)
        return hypot(px - cx, py - cy)
    }

    private fun segmentIntersectsRect(
        x1: Float, y1: Float, x2: Float, y2: Float,
        rx: Float, ry: Float, rw: Float, rh: Float
    ): Boolean {
        val minX = min(x1, x2)
        val maxX = max(x1, x2)
        val minY = min(y1, y2)
        val maxY = max(y1, y2)
        if (maxX < rx || minX > rx + rw || maxY < ry || minY > ry + rh) return false
        var t0 = 0f
        var t1 = 1f
        val dx = x2 - x1
        val dy = y2 - y1
        val p = floatArrayOf(-dx, dx, -dy, dy)
        val q = floatArrayOf(x1 - rx, rx + rw - x1, y1 - ry, ry + rh - y1)
        for (i in 0..3) {
            if (p[i] == 0f) {
                if (q[i] < 0f) return false
            } else {
                val t = q[i] / p[i]
                if (p[i] < 0f) {
                    if (t > t1) return false
                    if (t > t0) t0 = t
                } else {
                    if (t < t0) return false
                    if (t < t1) t1 = t
                }
            }
        }
        return t0 <= t1
    }
}
