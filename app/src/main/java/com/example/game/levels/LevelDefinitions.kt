package com.example.game.levels

import com.example.game.model.*

object LevelDefinitions {
    val ALL: List<LevelDefinition> = listOf(
        // 1. Casa de John (Tutorial / Asalto nocturno)
        LevelDefinition(
            index = 0,
            id = "casa_john_01",
            title = "CASA DE JOHN",
            subtitle = "Acto I · Asalto Nocturno",
            role = "tutorial_asalto",
            palette = LevelPaletteId.CASA_LLUVIA,
            width = 720f,
            height = 270f,
            playerStartX = 64f,
            playerStartY = 196f,
            covers = listOf(
                CoverSpec(180f, 195f, 40f, 20f, destructible = true, maxHp = 75f, style = "table"),
                CoverSpec(320f, 154f, 46f, 20f, destructible = false, maxHp = 999f, style = "pillar"),
                CoverSpec(455f, 198f, 44f, 20f, destructible = true, maxHp = 85f, style = "crate"),
                CoverSpec(570f, 162f, 42f, 18f, destructible = true, maxHp = 70f, style = "table")
            ),
            spawns = mapOf(
                "s1" to SpawnPoint("s1", 390f, 178f),
                "s2" to SpawnPoint("s2", 520f, 212f),
                "s3" to SpawnPoint("s3", 610f, 158f),
                "s4" to SpawnPoint("s4", 650f, 216f)
            ),
            waves = listOf(
                WaveSpec(
                    enemies = listOf(EnemyKind.BASIC, EnemyKind.BASIC),
                    spawnIds = listOf("s1", "s2")
                ),
                WaveSpec(
                    enemies = listOf(EnemyKind.BASIC, EnemyKind.TACTICAL, EnemyKind.BASIC),
                    spawnIds = listOf("s2", "s3", "s4"),
                    waveDialogue = listOf(
                        DialogueLine(
                            CharacterId.VIGGO,
                            "John... déjanos hacer las paces. Mi hijo no sabía a quién le robaba.",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.JOHN_WICK,
                            "...",
                            isRightSide = false
                        ),
                        DialogueLine(
                            CharacterId.VIGGO,
                            "Entiendo. Envíen al equipo.",
                            isRightSide = true
                        )
                    )
                )
            ),
            exitX = 670f,
            exitY = 185f,
            props = listOf(
                LevelProp("mustang", 118f, 146f, 88f, 34f),
                LevelProp("puppy_daisy", 96f, 204f, 18f, 16f),
                LevelProp("puddle", 250f, 224f, 52f, 10f),
                LevelProp("puddle", 510f, 176f, 44f, 8f)
            ),
            introDialogue = listOf(
                DialogueLine(
                    CharacterId.HELEN,
                    "No te quedes solo, John. Te dejé algo para que tengas a quién amar.",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.DAISY,
                    "¡Guau! *mueve la cola junto al Ford Mustang 1969*",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.IOSEF,
                    "¿Cuánto por el auto, viejo? Todo tiene un precio.",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "No está en venta. Que tengas buen día.",
                    isRightSide = false
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Mataron a Daisy. Se llevaron el Mustang. Rompí el cemento del sótano.",
                    isRightSide = false
                )
            ),
            outroDialogue = listOf(
                DialogueLine(
                    CharacterId.CHARLIE,
                    "¿Reservación para cenar, Sr. Wick? ¿Para cuántos?",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Cinco. En monedas de oro.",
                    isRightSide = false
                ),
                DialogueLine(
                    CharacterId.JIMMY,
                    "Buenas noches, John... ¿otra vez trabajando? Me retiro.",
                    isRightSide = true
                )
            )
        ),

        // 2. Taller de Aurelio (Transición)
        LevelDefinition(
            index = 1,
            id = "taller_aurelio_02",
            title = "TALLER DE AURELIO",
            subtitle = "Acto II · Transición",
            role = "transicion",
            palette = LevelPaletteId.TALLER_INDUSTRIAL,
            width = 640f,
            height = 270f,
            playerStartX = 64f,
            playerStartY = 194f,
            noFireZone = true,
            covers = listOf(
                CoverSpec(260f, 195f, 56f, 24f, destructible = false, maxHp = 999f, style = "crate"),
                CoverSpec(420f, 165f, 44f, 20f, destructible = false, maxHp = 999f, style = "pillar")
            ),
            spawns = emptyMap(),
            waves = emptyList(),
            exitX = 590f,
            exitY = 185f,
            props = listOf(
                LevelProp("mustang", 320f, 150f, 92f, 36f),
                LevelProp("puddle", 180f, 226f, 46f, 10f)
            ),
            npcs = listOf(
                NpcActor(
                    characterId = CharacterId.AURELIO,
                    x = 290f,
                    y = 178f,
                    facingRight = false,
                    label = "AURELIO",
                    interactType = "talk",
                    dialogue = listOf(
                        DialogueLine(
                            CharacterId.AURELIO,
                            "El hijo de Viggo trajo tu Mustang. Lo golpeé y lo eché de aquí.",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.VIGGO,
                            "Aurelio... escuché que golpeaste a mi hijo. ¿Puedo preguntar por qué?",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.AURELIO,
                            "Porque le robó el auto a John Wick. Y mató a su perro.",
                            isRightSide = false
                        ),
                        DialogueLine(
                            CharacterId.VIGGO,
                            "Oh.",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.AURELIO,
                            "Viggo puso precio a tu cabeza. Ve al Continental. Winston sabe dónde está Iosef.",
                            isRightSide = true
                        )
                    )
                )
            ),
            introDialogue = listOf(
                DialogueLine(
                    CharacterId.AURELIO,
                    "John... lamento mucho lo del perro. Tu Mustang no se toca en mi taller.",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Dime quién fue.",
                    isRightSide = false
                ),
                DialogueLine(
                    CharacterId.AURELIO,
                    "Iosef Tarasov. Acércate si quieres oír lo que dijo Viggo.",
                    isRightSide = true
                )
            ),
            outroDialogue = listOf(
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Gracias, Aurelio. Voy hacia el Continental.",
                    isRightSide = false
                )
            )
        ),

        // 3. The Continental (Hub y evento con Ms. Perkins)
        LevelDefinition(
            index = 2,
            id = "continental_03",
            title = "THE CONTINENTAL",
            subtitle = "Acto III · Regla de Oro",
            role = "hub_evento_perkins",
            palette = LevelPaletteId.CONTINENTAL_DORADO,
            width = 800f,
            height = 270f,
            playerStartX = 68f,
            playerStartY = 196f,
            noFireZone = true,
            excommunicadoOnViolation = true,
            covers = listOf(
                CoverSpec(340f, 195f, 48f, 20f, destructible = false, maxHp = 999f, style = "bar"),
                CoverSpec(515f, 162f, 44f, 20f, destructible = false, maxHp = 999f, style = "pillar"),
                CoverSpec(620f, 205f, 48f, 20f, destructible = false, maxHp = 999f, style = "table")
            ),
            spawns = mapOf(
                "p1" to SpawnPoint("p1", 590f, 178f),
                "p2" to SpawnPoint("p2", 690f, 214f),
                "p3" to SpawnPoint("p3", 470f, 148f)
            ),
            waves = listOf(
                WaveSpec(
                    enemies = listOf(EnemyKind.BOSS_PERKINS, EnemyKind.BASIC),
                    spawnIds = listOf("p1", "p2"),
                    trigger = "rule_break",
                    waveDialogue = listOf(
                        DialogueLine(
                            CharacterId.MS_PERKINS,
                            "Nada personal, John. Viggo ofrece 4 millones por romper la regla.",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.MARCUS,
                            "¡Cuidado, John! *disparo de advertencia en la almohada*",
                            isRightSide = false
                        )
                    )
                )
            ),
            exitX = 750f,
            exitY = 185f,
            props = listOf(
                LevelProp("chandelier", 240f, 42f, 62f, 28f),
                LevelProp("chandelier", 560f, 42f, 62f, 28f),
                LevelProp("rug", 110f, 186f, 520f, 34f),
                LevelProp("bed", 650f, 152f, 56f, 26f)
            ),
            npcs = listOf(
                NpcActor(
                    characterId = CharacterId.CHARON,
                    x = 195f,
                    y = 172f,
                    facingRight = false,
                    label = "CHARON · SERVICIOS",
                    interactType = "shop"
                ),
                NpcActor(
                    characterId = CharacterId.WINSTON,
                    x = 320f,
                    y = 166f,
                    facingRight = false,
                    label = "WINSTON · INFO",
                    interactType = "talk",
                    dialogue = listOf(
                        DialogueLine(
                            CharacterId.WINSTON,
                            "Jonathan. Me alegro de verte de vuelta... más o menos. Prohibido hacer negocios aquí.",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.WINSTON,
                            "Iosef está en el club Red Circle. Pero si disparas dentro del hotel, serás Excommunicado.",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.DOCTOR,
                            "Si necesitas sutura o chaleco reforzado, habla con Charon con tus monedas de oro.",
                            isRightSide = true
                        )
                    )
                ),
                NpcActor(
                    characterId = CharacterId.HARRY,
                    x = 465f,
                    y = 202f,
                    facingRight = true,
                    label = "HARRY",
                    interactType = "talk",
                    dialogue = listOf(
                        DialogueLine(
                            CharacterId.HARRY,
                            "Cuídate esta noche, John. Ms. Perkins ronda el piso superior.",
                            isRightSide = true
                        )
                    )
                )
            ),
            introDialogue = listOf(
                DialogueLine(
                    CharacterId.CHARON,
                    "Bienvenido de nuevo, Sr. Wick. ¿Una estancia tranquila o servicios del hotel?",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Busco a Iosef. Y no pienso disparar aquí... a menos que alguien rompa la regla.",
                    isRightSide = false
                )
            ),
            outroDialogue = listOf(
                DialogueLine(
                    CharacterId.WINSTON,
                    "Al salir de estas puertas, las reglas ya no protegen a Iosef. Ve al Red Circle.",
                    isRightSide = true
                )
            )
        ),

        // 4. Red Circle (Acción principal por zonas - referencia principal!)
        LevelDefinition(
            index = 3,
            id = "red_circle_04",
            title = "CLUB RED CIRCLE",
            subtitle = "Acto IV · Acción Neón",
            role = "accion_principal",
            palette = LevelPaletteId.RED_CIRCLE_NEON,
            width = 960f,
            height = 270f,
            playerStartX = 56f,
            playerStartY = 196f,
            covers = listOf(
                CoverSpec(220f, 190f, 48f, 24f, destructible = true, maxHp = 85f, style = "table"),
                CoverSpec(390f, 152f, 40f, 22f, destructible = false, maxHp = 999f, style = "pillar"),
                CoverSpec(560f, 190f, 64f, 24f, destructible = true, maxHp = 110f, style = "bar"),
                CoverSpec(730f, 158f, 44f, 22f, destructible = false, maxHp = 999f, style = "pillar"),
                CoverSpec(805f, 212f, 48f, 22f, destructible = true, maxHp = 85f, style = "crate")
            ),
            spawns = mapOf(
                "s1" to SpawnPoint("s1", 340f, 178f),
                "s2" to SpawnPoint("s2", 455f, 222f),
                "s3" to SpawnPoint("s3", 640f, 158f),
                "s4" to SpawnPoint("s4", 715f, 224f),
                "k1" to SpawnPoint("k1", 845f, 186f)
            ),
            waves = listOf(
                WaveSpec(
                    enemies = listOf(EnemyKind.BASIC, EnemyKind.TACTICAL),
                    spawnIds = listOf("s1", "s2")
                ),
                WaveSpec(
                    enemies = listOf(EnemyKind.TACTICAL, EnemyKind.HEAVY, EnemyKind.BOSS_KIRILL),
                    spawnIds = listOf("s3", "s4", "k1"),
                    waveDialogue = listOf(
                        DialogueLine(
                            CharacterId.KIRILL,
                            "¡Iosef, corre! Yo me encargo de Baba Yaga.",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.JOHN_WICK,
                            "...",
                            isRightSide = false
                        )
                    )
                )
            ),
            exitX = 910f,
            exitY = 180f,
            props = listOf(
                LevelProp("puddle", 140f, 226f, 68f, 12f),
                LevelProp("puddle", 470f, 226f, 92f, 14f),
                LevelProp("puddle", 740f, 198f, 60f, 10f)
            ),
            npcs = listOf(
                NpcActor(
                    characterId = CharacterId.FRANCIS,
                    x = 122f,
                    y = 166f,
                    facingRight = false,
                    label = "FRANCIS",
                    interactType = "talk",
                    dialogue = listOf(
                        DialogueLine(
                            CharacterId.FRANCIS,
                            "Buenas noches, Sr. Wick... ¿tiene una noche ocupada?",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.JOHN_WICK,
                            "Tómate la noche libre, Francis.",
                            isRightSide = false
                        ),
                        DialogueLine(
                            CharacterId.FRANCIS,
                            "Gracias, Sr. Wick.",
                            isRightSide = true
                        )
                    )
                )
            ),
            introDialogue = listOf(
                DialogueLine(
                    CharacterId.FRANCIS,
                    "Hace mucho que no nos veíamos, Sr. Wick. Perdió peso.",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "¿Cuántos hay dentro? Vete a casa, Francis.",
                    isRightSide = false
                )
            ),
            outroDialogue = listOf(
                DialogueLine(
                    CharacterId.KIRILL,
                    "¡Maldición... Iosef escapó! *se retira herido*",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Viggo guarda su dinero en la iglesia. Ahora le quito todo.",
                    isRightSide = false
                )
            )
        ),

        // 5. Iglesia / Bóveda de Viggo (Asalto táctico)
        LevelDefinition(
            index = 4,
            id = "iglesia_boveda_05",
            title = "IGLESIA Y BÓVEDA",
            subtitle = "Acto V · Fuego y Emboscada",
            role = "asalto_tactico",
            palette = LevelPaletteId.IGLESIA_FUEGO,
            width = 840f,
            height = 270f,
            playerStartX = 62f,
            playerStartY = 196f,
            covers = listOf(
                CoverSpec(210f, 194f, 44f, 22f, destructible = true, maxHp = 80f, style = "pew"),
                CoverSpec(310f, 195f, 44f, 26f, destructible = false, maxHp = 999f, style = "pillar"),
                CoverSpec(520f, 160f, 46f, 22f, destructible = false, maxHp = 999f, style = "pillar"),
                CoverSpec(645f, 206f, 52f, 22f, destructible = true, maxHp = 95f, style = "crate")
            ),
            spawns = mapOf(
                "s1" to SpawnPoint("s1", 395f, 174f),
                "s2" to SpawnPoint("s2", 495f, 224f),
                "s3" to SpawnPoint("s3", 680f, 168f),
                "k1" to SpawnPoint("k1", 735f, 210f)
            ),
            waves = listOf(
                WaveSpec(
                    enemies = listOf(EnemyKind.TACTICAL, EnemyKind.TACTICAL),
                    spawnIds = listOf("s1", "s2")
                ),
                WaveSpec(
                    enemies = listOf(EnemyKind.HEAVY, EnemyKind.BOSS_KIRILL),
                    spawnIds = listOf("s3", "k1"),
                    waveDialogue = listOf(
                        DialogueLine(
                            CharacterId.VIGGO,
                            "¡Todo mi dinero y chantajes en cenizas! ¡Mátenlo!",
                            isRightSide = true
                        ),
                        DialogueLine(
                            CharacterId.MARCUS,
                            "¡Agáchate, John! Te cubro desde la azotea.",
                            isRightSide = false
                        )
                    )
                )
            ),
            exitX = 790f,
            exitY = 185f,
            props = listOf(
                LevelProp("fire_pit", 420f, 162f, 70f, 26f),
                LevelProp("altar", 750f, 148f, 64f, 30f),
                LevelProp("fire_pit", 580f, 220f, 52f, 20f)
            ),
            introDialogue = listOf(
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "La bóveda de Viggo está aquí. Hora de quemar su imperio.",
                    isRightSide = false
                )
            ),
            outroDialogue = listOf(
                DialogueLine(
                    CharacterId.VIGGO,
                    "¡Basta! ¡Iosef está en la casa de seguridad al norte! ¡Te doy su ubicación!",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Gracias.",
                    isRightSide = false
                )
            )
        ),

        // 6. Casa de seguridad de Iosef (Limpieza rápida)
        LevelDefinition(
            index = 5,
            id = "casa_seguridad_06",
            title = "CASA DE SEGURIDAD",
            subtitle = "Acto VI · La Venganza",
            role = "limpieza_rapida",
            palette = LevelPaletteId.SEGURIDAD_NOCTURNA,
            width = 760f,
            height = 270f,
            playerStartX = 62f,
            playerStartY = 196f,
            covers = listOf(
                CoverSpec(290f, 195f, 48f, 22f, destructible = true, maxHp = 80f, style = "table"),
                CoverSpec(460f, 158f, 44f, 22f, destructible = false, maxHp = 999f, style = "pillar"),
                CoverSpec(570f, 210f, 48f, 20f, destructible = true, maxHp = 75f, style = "crate")
            ),
            spawns = mapOf(
                "s1" to SpawnPoint("s1", 390f, 180f),
                "s2" to SpawnPoint("s2", 525f, 222f),
                "i1" to SpawnPoint("i1", 650f, 184f)
            ),
            waves = listOf(
                WaveSpec(
                    enemies = listOf(EnemyKind.BASIC, EnemyKind.TACTICAL, EnemyKind.TARGET_IOSEF),
                    spawnIds = listOf("s1", "s2", "i1")
                )
            ),
            exitX = 710f,
            exitY = 185f,
            props = listOf(
                LevelProp("puddle", 210f, 226f, 54f, 10f),
                LevelProp("bed", 652f, 146f, 54f, 24f)
            ),
            introDialogue = listOf(
                DialogueLine(
                    CharacterId.IOSEF,
                    "¡Solo era un maldito perro! ¡Solo era un maldito—!",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "No era solo un perro.",
                    isRightSide = false
                )
            ),
            outroDialogue = listOf(
                DialogueLine(
                    CharacterId.MS_PERKINS,
                    "Viggo, Marcus estaba ayudando a John desde el tejado.",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.VIGGO,
                    "Marcus... lo pagarás. John, ve a los muelles si te atreves.",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.WINSTON,
                    "Ms. Perkins violó la regla del Continental. Queda sentenciada.",
                    isRightSide = true
                )
            )
        ),

        // 7. Muelles bajo la lluvia (Duelo final)
        LevelDefinition(
            index = 6,
            id = "muelles_lluvia_07",
            title = "MUELLES BAJO LA LLUVIA",
            subtitle = "Acto VII · Duelo Final",
            role = "duelo_final",
            palette = LevelPaletteId.MUELLES_LLUVIA,
            width = 900f,
            height = 270f,
            playerStartX = 64f,
            playerStartY = 198f,
            covers = listOf(
                CoverSpec(230f, 166f, 58f, 22f, destructible = false, maxHp = 999f, style = "container"),
                CoverSpec(410f, 200f, 60f, 22f, destructible = false, maxHp = 999f, style = "container"),
                CoverSpec(605f, 166f, 58f, 22f, destructible = false, maxHp = 999f, style = "container")
            ),
            spawns = mapOf(
                "v1" to SpawnPoint("v1", 720f, 192f),
                "s1" to SpawnPoint("s1", 560f, 224f)
            ),
            waves = listOf(
                WaveSpec(
                    enemies = listOf(EnemyKind.BOSS_VIGGO),
                    spawnIds = listOf("v1")
                )
            ),
            exitX = 850f,
            exitY = 185f,
            props = listOf(
                LevelProp("helicopter", 725f, 128f, 130f, 44f),
                LevelProp("puddle", 160f, 228f, 80f, 12f),
                LevelProp("puddle", 480f, 228f, 94f, 12f),
                LevelProp("puppy_pitbull", 854f, 204f, 20f, 16f)
            ),
            npcs = listOf(
                NpcActor(
                    characterId = CharacterId.AVI,
                    x = 795f,
                    y = 160f,
                    facingRight = false,
                    label = "AVI",
                    interactType = "talk",
                    dialogue = listOf(
                        DialogueLine(
                            CharacterId.AVI,
                            "Viggo, el helicóptero está listo. Vámonos de aquí.",
                            isRightSide = true
                        )
                    )
                )
            ),
            introDialogue = listOf(
                DialogueLine(
                    CharacterId.VIGGO,
                    "Sin armas. Sin reglas. Solo tú y yo bajo la lluvia, John.",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Por Daisy. Por Marcus.",
                    isRightSide = false
                )
            ),
            outroDialogue = listOf(
                DialogueLine(
                    CharacterId.VIGGO,
                    "Nos vemos en el infierno, John...",
                    isRightSide = true
                ),
                DialogueLine(
                    CharacterId.JOHN_WICK,
                    "Sí.",
                    isRightSide = false
                ),
                DialogueLine(
                    CharacterId.PITBULL,
                    "¡Guau! *clínica veterinaria al amanecer · camino a casa*",
                    isRightSide = true
                )
            )
        )
    )

    fun byIndex(index: Int): LevelDefinition = ALL[index.coerceIn(0, ALL.lastIndex)]
}
