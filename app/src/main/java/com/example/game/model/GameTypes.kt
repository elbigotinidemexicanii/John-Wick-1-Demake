package com.example.game.model

const val LOGICAL_WIDTH = 480f
const val LOGICAL_HEIGHT = 270f
const val FIXED_DT = 1f / 60f

const val FLOOR_TOP_Y = 128f
const val FLOOR_BOTTOM_Y = 252f

enum class GameScreen {
    TITLE,
    PLAYING,
    DIALOGUE,
    CHAPTER_SELECT,
    CONTINENTAL_SHOP,
    PAUSE,
    LEVEL_COMPLETE,
    GAME_OVER,
    CAMPAIGN_COMPLETE
}

enum class LevelPaletteId {
    CASA_LLUVIA,
    TALLER_INDUSTRIAL,
    CONTINENTAL_DORADO,
    RED_CIRCLE_NEON,
    IGLESIA_FUEGO,
    SEGURIDAD_NOCTURNA,
    MUELLES_LLUVIA
}

enum class CharacterId(val displayName: String, val roleLabel: String) {
    JOHN_WICK("JOHN WICK", "BABA YAGA"),
    VIGGO("VIGGO TARASOV", "JEFE MAFIA RUSA"),
    IOSEF("IOSEF TARASOV", "HIJO DE VIGGO"),
    MARCUS("MARCUS", "MENTOR / FRANCOTIRADOR"),
    WINSTON("WINSTON", "GERENTE CONTINENTAL"),
    CHARON("CHARON", "CONSERJE"),
    MS_PERKINS("MS. PERKINS", "ASESINA"),
    AVI("AVI", "ABOGADO"),
    AURELIO("AURELIO", "MECÁNICO"),
    KIRILL("KIRILL", "MANO DERECHA"),
    FRANCIS("FRANCIS", "GUARDIA RED CIRCLE"),
    HARRY("HARRY", "ASESINO"),
    DOCTOR("EL DOCTOR", "MÉDICO DEL HOTEL"),
    CHARLIE("CHARLIE", "LIMPIEZA"),
    JIMMY("JIMMY", "POLICÍA"),
    HELEN("HELEN WICK", "ESPOSA"),
    DAISY("DAISY", "BEAGLE TRICOLOR"),
    PITBULL("CACHORRO", "PITBULL"),
    GOON_BASIC("SICARIO", "ARMADO"),
    GOON_TACTICAL("TÁCTICO", "FLANQUEO"),
    GOON_HEAVY("PESADO", "BLINDADO")
}

enum class WeaponType(
    val label: String,
    val shortLabel: String,
    val magSize: Int,
    val damage: Float,
    val headshotMult: Float,
    val spreadDeg: Float,
    val pellets: Int,
    val fireCooldown: Float,
    val reloadTime: Float,
    val tacticalReloadTime: Float,
    val knockback: Float,
    val projectileSpeed: Float,
    val breaksGuard: Boolean,
    val perShellReload: Boolean
) {
    PISTOL(
        label = "PISTOLA TÁCTICA",
        shortLabel = "HK P30L",
        magSize = 15,
        damage = 28f,
        headshotMult = 2.2f,
        spreadDeg = 2.5f,
        pellets = 1,
        fireCooldown = 0.19f,
        reloadTime = 1.10f,
        tacticalReloadTime = 0.77f,
        knockback = 45f,
        projectileSpeed = 480f,
        breaksGuard = false,
        perShellReload = false
    ),
    SHOTGUN(
        label = "ESCOPETA COMBATE",
        shortLabel = "KSG-12",
        magSize = 7,
        damage = 16f,
        headshotMult = 1.6f,
        spreadDeg = 12.0f,
        pellets = 6,
        fireCooldown = 0.62f,
        reloadTime = 0.45f,
        tacticalReloadTime = 0.36f,
        knockback = 190f,
        projectileSpeed = 420f,
        breaksGuard = true,
        perShellReload = true
    ),
    SMG(
        label = "SUBFUSIL",
        shortLabel = "MP5K",
        magSize = 28,
        damage = 19f,
        headshotMult = 1.9f,
        spreadDeg = 6.5f,
        pellets = 1,
        fireCooldown = 0.085f,
        reloadTime = 1.35f,
        tacticalReloadTime = 0.95f,
        knockback = 30f,
        projectileSpeed = 460f,
        breaksGuard = false,
        perShellReload = false
    )
}

enum class EnemyKind(
    val characterId: CharacterId,
    val maxHp: Float,
    val armor: Float,
    val moveSpeed: Float,
    val telegraphFrames: Int,
    val weapon: WeaponType,
    val fireRateMult: Float,
    val isBoss: Boolean,
    val coinsDrop: Int
) {
    BASIC(CharacterId.GOON_BASIC, 52f, 0f, 54f, 14, WeaponType.PISTOL, 1.55f, false, 1),
    TACTICAL(CharacterId.GOON_TACTICAL, 72f, 20f, 72f, 11, WeaponType.SMG, 1.25f, false, 2),
    HEAVY(CharacterId.GOON_HEAVY, 120f, 65f, 40f, 18, WeaponType.SHOTGUN, 1.75f, false, 3),
    BOSS_PERKINS(CharacterId.MS_PERKINS, 210f, 40f, 88f, 10, WeaponType.PISTOL, 0.92f, true, 6),
    BOSS_KIRILL(CharacterId.KIRILL, 290f, 90f, 68f, 11, WeaponType.SMG, 0.95f, true, 8),
    TARGET_IOSEF(CharacterId.IOSEF, 65f, 0f, 95f, 16, WeaponType.PISTOL, 1.4f, true, 6),
    BOSS_VIGGO(CharacterId.VIGGO, 340f, 85f, 76f, 9, WeaponType.PISTOL, 0.85f, true, 12)
}

enum class EnemyFsmState {
    PATROL,
    ALERT,
    COVER,
    FLANK,
    TELEGRAPH_SHOT,
    STAGGER,
    DEAD
}

data class DialogueLine(
    val speaker: CharacterId,
    val text: String,
    val isRightSide: Boolean = false,
    val mood: String = "normal" // normal, angry, sad, smirk, alert
)

data class CoverSpec(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val destructible: Boolean,
    val maxHp: Float = 90f,
    val style: String = "crate" // crate, table, pillar, bar, car, pew, container
)

data class CoverState(
    val id: Int,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val destructible: Boolean,
    val maxHp: Float,
    var hp: Float,
    val style: String,
    var broken: Boolean = false,
    var hitFlash: Float = 0f
)

data class SpawnPoint(val id: String, val x: Float, val y: Float)

data class WaveSpec(
    val enemies: List<EnemyKind>,
    val spawnIds: List<String>,
    val trigger: String = "auto", // auto, rule_break
    val waveDialogue: List<DialogueLine> = emptyList()
)

data class LevelProp(
    val kind: String, // mustang, helicopter, puddle, rug, chandelier, bar_counter, fire_pit, altar, bed, puppy_daisy, puppy_pitbull
    val x: Float,
    val y: Float,
    val w: Float = 64f,
    val h: Float = 28f
)

data class NpcActor(
    val characterId: CharacterId,
    val x: Float,
    val y: Float,
    val facingRight: Boolean = false,
    val label: String = "",
    val interactType: String = "talk", // talk, shop, exit_hint
    val dialogue: List<DialogueLine> = emptyList()
)

data class LevelDefinition(
    val index: Int,
    val id: String,
    val title: String,
    val subtitle: String,
    val role: String,
    val palette: LevelPaletteId,
    val width: Float,
    val height: Float,
    val playerStartX: Float,
    val playerStartY: Float,
    val noFireZone: Boolean = false,
    val excommunicadoOnViolation: Boolean = false,
    val covers: List<CoverSpec>,
    val spawns: Map<String, SpawnPoint>,
    val waves: List<WaveSpec>,
    val exitX: Float,
    val exitY: Float,
    val props: List<LevelProp> = emptyList(),
    val npcs: List<NpcActor> = emptyList(),
    val introDialogue: List<DialogueLine> = emptyList(),
    val outroDialogue: List<DialogueLine> = emptyList()
)

data class PlayerState(
    var x: Float = 60f,
    var y: Float = 190f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var aimAngleRad: Float = 0f,
    var hp: Float = 100f,
    var maxHp: Float = 100f,
    var armor: Float = 50f,
    var maxArmor: Float = 50f,
    var focus: Float = 40f,
    var maxFocus: Float = 100f,
    var focusActive: Boolean = false,
    var activeWeapon: WeaponType = WeaponType.PISTOL,
    var unlockedWeapons: Set<WeaponType> = setOf(WeaponType.PISTOL),
    var magAmmo: MutableMap<WeaponType, Int> = mutableMapOf(
        WeaponType.PISTOL to 15,
        WeaponType.SHOTGUN to 7,
        WeaponType.SMG to 28
    ),
    var reserveAmmo: MutableMap<WeaponType, Int> = mutableMapOf(
        WeaponType.PISTOL to 90,
        WeaponType.SHOTGUN to 21,
        WeaponType.SMG to 112
    ),
    var chamberBonus: MutableMap<WeaponType, Boolean> = mutableMapOf(
        WeaponType.PISTOL to false,
        WeaponType.SHOTGUN to false,
        WeaponType.SMG to false
    ),
    var reloading: Boolean = false,
    var reloadTimer: Float = 0f,
    var reloadDuration: Float = 1f,
    var fireCooldown: Float = 0f,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var dashDirX: Float = 1f,
    var dashDirY: Float = 0f,
    var iFramesTimer: Float = 0f,
    var cqcTimer: Float = 0f,
    var cqcCooldown: Float = 0f,
    var medkits: Int = 2,
    var inCover: Boolean = false,
    var hitFlash: Float = 0f,
    var walkAnim: Float = 0f,
    var streak: Int = 0,
    var shotRecoil: Float = 0f,
    var emptyClickCooldown: Float = 0f,
    var usedEmergencyReload: Boolean = false
)

data class EnemyState(
    val id: Int,
    val kind: EnemyKind,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = false,
    var hp: Float,
    var maxHp: Float,
    var armor: Float,
    var state: EnemyFsmState = EnemyFsmState.ALERT,
    var stateTimer: Float = 0.4f,
    var telegraphTimer: Float = 0f,
    var telegraphMax: Float = 0.23f,
    var aimAngleRad: Float = Math.PI.toFloat(),
    var fireCooldown: Float = 0.6f,
    var hitFlash: Float = 0f,
    var staggerTimer: Float = 0f,
    var walkAnim: Float = 0f,
    var burstRemaining: Int = 0,
    var targetCoverId: Int? = null,
    var guardBroken: Boolean = false
)

data class BulletState(
    var active: Boolean = false,
    var fromPlayer: Boolean = true,
    var prevX: Float = 0f,
    var prevY: Float = 0f,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var damage: Float = 20f,
    var headshotMult: Float = 1.8f,
    var knockback: Float = 40f,
    var breaksGuard: Boolean = false,
    var life: Float = 1.2f,
    var colorHex: Long = 0xFFFFE57FL
)

data class ParticleState(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var life: Float = 0f,
    var maxLife: Float = 0.4f,
    var size: Float = 2f,
    var colorHex: Long = 0xFFFFFFFFL,
    var gravity: Float = 0f,
    var persistOnFloor: Boolean = false,
    var kind: String = "spark" // spark, blood, casing, glass, flame, smoke, ring
)

data class DecalState(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val colorHex: Long,
    val kind: String // blood, casing, rubble, shard
)

data class PickupState(
    val id: Int,
    var x: Float,
    var y: Float,
    val kind: String, // coin, weapon, medkit
    val weaponType: WeaponType? = null,
    val amount: Int = 1,
    var bobPhase: Float = 0f,
    var collected: Boolean = false
)

data class FloatingTextState(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var text: String = "",
    var colorHex: Long = 0xFFFFFFFFL,
    var life: Float = 0f,
    var maxLife: Float = 0.7f
)

data class LevelStats(
    val timeSeconds: Float = 0f,
    val kills: Int = 0,
    val headshots: Int = 0,
    val cqcKills: Int = 0,
    val damageTaken: Float = 0f,
    val cleanClear: Boolean = true,
    val coinsEarned: Int = 0,
    val rank: String = "B"
)

data class SaveData(
    val unlockedLevel: Int = 0,
    val currentLevel: Int = 0,
    val goldCoins: Int = 5,
    val armorTier: Int = 1, // 0 = suit, 1 = light (+50), 2 = heavy (+100)
    val bonusAmmoTier: Int = 0,
    val intelUnlocked: Boolean = false,
    val bestRanks: Map<String, String> = emptyMap(),
    val muted: Boolean = false,
    val highContrast: Boolean = false,
    val hudScale: Float = 1.0f
)

data class GameUiSnapshot(
    val screen: GameScreen = GameScreen.TITLE,
    val levelIndex: Int = 0,
    val levelId: String = "casa_john_01",
    val levelTitle: String = "CASA DE JOHN",
    val levelSubtitle: String = "Tutorial / Asalto Nocturno",
    val palette: LevelPaletteId = LevelPaletteId.CASA_LLUVIA,
    val waveIndex: Int = 0,
    val waveTotal: Int = 1,
    val enemiesAlive: Int = 0,
    val waveCleared: Boolean = false,
    val exitUnlocked: Boolean = false,
    val excommunicado: Boolean = false,
    val noFireZone: Boolean = false,
    val alertLevel: Int = 0,
    val hp: Float = 100f,
    val maxHp: Float = 100f,
    val armor: Float = 50f,
    val maxArmor: Float = 50f,
    val focus: Float = 40f,
    val maxFocus: Float = 100f,
    val focusActive: Boolean = false,
    val weapon: WeaponType = WeaponType.PISTOL,
    val unlockedWeapons: Set<WeaponType> = setOf(WeaponType.PISTOL),
    val magAmmo: Int = 15,
    val chamberBonus: Boolean = false,
    val reserveAmmo: Int = 90,
    val reloading: Boolean = false,
    val reloadProgress: Float = 0f,
    val dashReadyRatio: Float = 1f,
    val cqcReady: Boolean = true,
    val medkits: Int = 2,
    val inCover: Boolean = false,
    val streak: Int = 0,
    val coins: Int = 5,
    val nearbyPrompt: String? = null,
    val dialogueQueue: List<DialogueLine> = emptyList(),
    val dialogueIndex: Int = 0,
    val activeNpcName: String? = null,
    val lastStats: LevelStats = LevelStats(),
    val saveData: SaveData = SaveData(),
    val bossName: String? = null,
    val bossHpRatio: Float = 0f,
    val bossArmorRatio: Float = 0f,
    val threatAngleDeg: Float? = null,
    val renderTick: Long = 0L
)
