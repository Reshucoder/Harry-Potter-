package com.example.domain

object GameCatalog {

    val wandsByHouse: Map<HouseId, String> = mapOf(
        HouseId.EMBERCREST to "Blackthorn & Phoenix Ember, 11¼\"",
        HouseId.ASTRAQUILL to "Silver Birch & Moonstone Core, 10¾\"",
        HouseId.THORNWICK to "Yew & Wyvern Sinew, 12\"",
        HouseId.OAKHAVEN to "English Oak & Stag Hair, 11½\""
    )

    val relics: Map<String, RelicItem> = mapOf(
        "brass_lantern" to RelicItem(
            id = "brass_lantern",
            name = "Library Brass Lantern",
            description = "Reveals subtle flickers before a rival's curse lands.",
            bonusLabel = "+5% Max Mana"
        ),
        "clockwork_sigil" to RelicItem(
            id = "clockwork_sigil",
            name = "Clocktower Sigil",
            description = "A warm bronze gear from the northern chime tower.",
            bonusLabel = "+8% Spell Power"
        ),
        "vault_ember" to RelicItem(
            id = "vault_ember",
            name = "Sunken Gargoyle Shard",
            description = "Hums softly when an incoming ward deflects dark flame.",
            bonusLabel = "+15 Max Health"
        ),
        "moon_orchid" to RelicItem(
            id = "moon_orchid",
            name = "Conservatory Moon Orchid",
            description = "Pressed glasshouse bloom steeped in restorative starlight.",
            bonusLabel = "+10% Mend Potency"
        ),
        "spire_crown" to RelicItem(
            id = "spire_crown",
            name = "Crest of the Great Spire",
            description = "Proof that you defeated the Keeper beneath the storm bell.",
            bonusLabel = "Grand Duelist"
        )
    )

    val sortingQuestions: List<SortingQuestion> = listOf(
        SortingQuestion(
            id = 1,
            prompt = "A sealed lantern pulses beneath a locked desk in the Whispering Library. What is your instinct?",
            options = listOf(
                SortingOption(
                    "Break the ward open and inspect the flame",
                    mapOf(HouseId.EMBERCREST to 3, HouseId.THORNWICK to 1)
                ),
                SortingOption(
                    "Study the runes etched around the brass clasp",
                    mapOf(HouseId.ASTRAQUILL to 3, HouseId.OAKHAVEN to 1)
                ),
                SortingOption(
                    "Slip it into your cloak to examine privately",
                    mapOf(HouseId.THORNWICK to 3, HouseId.ASTRAQUILL to 1)
                ),
                SortingOption(
                    "Fetch the librarian so no one gets hurt",
                    mapOf(HouseId.OAKHAVEN to 3, HouseId.EMBERCREST to 1)
                )
            )
        ),
        SortingQuestion(
            id = 2,
            prompt = "Which candlelit wing of Alderwyck draws you at midnight?",
            options = listOf(
                SortingOption(
                    "The hearth-lit Dueling Gallery",
                    mapOf(HouseId.EMBERCREST to 3)
                ),
                SortingOption(
                    "The soaring Observatory Spire",
                    mapOf(HouseId.ASTRAQUILL to 3)
                ),
                SortingOption(
                    "The echoing Sunken Vaults",
                    mapOf(HouseId.THORNWICK to 3)
                ),
                SortingOption(
                    "The rain-warmed Conservatory",
                    mapOf(HouseId.OAKHAVEN to 3)
                )
            )
        ),
        SortingQuestion(
            id = 3,
            prompt = "A senior duelist mocks your house before the Great Hall. How do you answer?",
            options = listOf(
                SortingOption(
                    "Challenge them to settle it beneath the torches",
                    mapOf(HouseId.EMBERCREST to 3)
                ),
                SortingOption(
                    "Dismantle their boast with one sharp observation",
                    mapOf(HouseId.ASTRAQUILL to 3)
                ),
                SortingOption(
                    "Smile politely and remember it when it counts",
                    mapOf(HouseId.THORNWICK to 3)
                ),
                SortingOption(
                    "Laugh it off and rally your housemates closer",
                    mapOf(HouseId.OAKHAVEN to 3)
                )
            )
        ),
        SortingQuestion(
            id = 4,
            prompt = "Choose the wand trait that feels truest in your hand:",
            options = listOf(
                SortingOption(
                    "Crackling warmth eager to leap forward",
                    mapOf(HouseId.EMBERCREST to 3)
                ),
                SortingOption(
                    "Fine precision humming like a silver chord",
                    mapOf(HouseId.ASTRAQUILL to 3)
                ),
                SortingOption(
                    "Cool obsidian poise coiled with hidden force",
                    mapOf(HouseId.THORNWICK to 3)
                ),
                SortingOption(
                    "Steady grain that grows stronger beside friends",
                    mapOf(HouseId.OAKHAVEN to 3)
                )
            )
        ),
        SortingQuestion(
            id = 5,
            prompt = "When the House Cup hangs by a single point, what matters most?",
            options = listOf(
                SortingOption(
                    "Taking the daring shot no one else would risk",
                    mapOf(HouseId.EMBERCREST to 3)
                ),
                SortingOption(
                    "Discovering a forgotten spell that turns the tide",
                    mapOf(HouseId.ASTRAQUILL to 3)
                ),
                SortingOption(
                    "Claiming victory with unmatched mastery",
                    mapOf(HouseId.THORNWICK to 3)
                ),
                SortingOption(
                    "Winning together so every student shares the pride",
                    mapOf(HouseId.OAKHAVEN to 3)
                )
            )
        )
    )

    // Gesture preview & template points normalized cleanly in [0, 1] x [0, 1]
    val spellRuneTemplates: Map<SpellId, List<Point2D>> = mapOf(
        // Lightning Z: top-left -> top-right -> bottom-left -> bottom-right
        SpellId.IGNIS_BOLT to listOf(
            Point2D(0.18f, 0.20f),
            Point2D(0.80f, 0.20f),
            Point2D(0.22f, 0.78f),
            Point2D(0.84f, 0.78f)
        ),
        // Circle loop: clockwise from top
        SpellId.AEGIS_WARD to (0..16).map { idx ->
            val angle = -Math.PI / 2.0 + (idx / 16.0) * Math.PI * 2.0
            Point2D(
                0.5f + 0.34f * kotlin.math.cos(angle).toFloat(),
                0.5f + 0.34f * kotlin.math.sin(angle).toFloat()
            )
        },
        // Down Chevron (V)
        SpellId.GLACIUS_LANCE to listOf(
            Point2D(0.18f, 0.22f),
            Point2D(0.50f, 0.82f),
            Point2D(0.82f, 0.22f)
        ),
        // Up Caret (^)
        SpellId.LUMORA_MEND to listOf(
            Point2D(0.18f, 0.80f),
            Point2D(0.50f, 0.18f),
            Point2D(0.82f, 0.80f)
        ),
        // Horizontal S-Wave
        SpellId.TEMPEST_ARC to listOf(
            Point2D(0.12f, 0.56f),
            Point2D(0.28f, 0.22f),
            Point2D(0.50f, 0.50f),
            Point2D(0.72f, 0.78f),
            Point2D(0.88f, 0.42f)
        ),
        // Diamond closed loop from top
        SpellId.UMBRA_BANISH to listOf(
            Point2D(0.50f, 0.12f),
            Point2D(0.84f, 0.50f),
            Point2D(0.50f, 0.88f),
            Point2D(0.16f, 0.50f),
            Point2D(0.50f, 0.12f)
        )
    )

    val chapters: List<QuestChapter> = listOf(
        QuestChapter(
            chapterIndex = 1,
            title = "The Whispering Library",
            location = "Restricted Gallery",
            summary = "Confront prefect Corvin Vance over a stolen brass lantern glowing beneath the arches.",
            narrativeText = "Dust floats through shafts of indigo moonlight between towering oak bookshelves. Corvin Vance turns smoothly, his wand already humming with amber sparks beside a sealed brass lantern.",
            choices = listOf(
                DialogueChoice(
                    id = "ch1_bold",
                    text = "Step into the torchlight and demand the lantern",
                    reaction = "Your nerve echoes through the gallery. +15 House Cup focus.",
                    bonusXp = 25,
                    bonusHousePoints = 15,
                    bonusCoins = 10
                ),
                DialogueChoice(
                    id = "ch1_clever",
                    text = "Trace his ward subtly to read its weakness",
                    reaction = "Sharp eyes catch a flicker in his stance. +20 Starcoins.",
                    bonusXp = 20,
                    bonusHousePoints = 10,
                    bonusCoins = 20
                )
            ),
            opponent = OpponentDefinition(
                id = "opp_corvin",
                name = "Corvin Vance",
                title = "Third-Year Prefect",
                houseId = HouseId.THORNWICK,
                rigType = CharacterRigType.WIZARD,
                maxHp = 110,
                attackDamage = 13,
                castIntervalMs = 3900L,
                cloakTintRgb = floatArrayOf(0.14f, 0.30f, 0.24f),
                trimTintRgb = floatArrayOf(0.76f, 0.65f, 0.34f),
                eyeGlowRgb = floatArrayOf(0.40f, 0.90f, 0.68f),
                arenaAmbientRgb = floatArrayOf(0.11f, 0.09f, 0.13f),
                signatureSpell = SpellId.IGNIS_BOLT,
                useCreaturePortrait = false
            ),
            rewardXp = 85,
            rewardCoins = 75,
            rewardHousePoints = 40,
            unlocksRelic = "brass_lantern"
        ),
        QuestChapter(
            chapterIndex = 2,
            title = "Clocktower Courtyard",
            location = "Northern Chime Arch",
            summary = "Duel frost-scholar Lyra Sterling beneath the swinging bronze pendulum.",
            narrativeText = "Cold rain mists the stone courtyard as midnight tolls above. Lyra Sterling raises a pale silver wand; frost creeps across the flagstones toward your boots.",
            choices = listOf(
                DialogueChoice(
                    id = "ch2_honor",
                    text = "Bow formally and ignite a warming ember",
                    reaction = "Lyra nods with quiet respect. +20 House Points.",
                    bonusXp = 30,
                    bonusHousePoints = 20,
                    bonusCoins = 15
                ),
                DialogueChoice(
                    id = "ch2_swift",
                    text = "Strike the moment the bell chimes twelve",
                    reaction = "Your timing steadies your pulse. +35 XP.",
                    bonusXp = 35,
                    bonusHousePoints = 12,
                    bonusCoins = 15
                )
            ),
            opponent = OpponentDefinition(
                id = "opp_lyra",
                name = "Lyra Sterling",
                title = "Frost Duelist",
                houseId = HouseId.ASTRAQUILL,
                rigType = CharacterRigType.WIZARD,
                maxHp = 145,
                attackDamage = 16,
                castIntervalMs = 3500L,
                cloakTintRgb = floatArrayOf(0.16f, 0.28f, 0.48f),
                trimTintRgb = floatArrayOf(0.76f, 0.82f, 0.92f),
                eyeGlowRgb = floatArrayOf(0.45f, 0.82f, 0.98f),
                arenaAmbientRgb = floatArrayOf(0.08f, 0.11f, 0.17f),
                signatureSpell = SpellId.GLACIUS_LANCE,
                useCreaturePortrait = false
            ),
            rewardXp = 120,
            rewardCoins = 100,
            rewardHousePoints = 55,
            unlocksSpell = SpellId.TEMPEST_ARC,
            unlocksRelic = "clockwork_sigil"
        ),
        QuestChapter(
            chapterIndex = 3,
            title = "The Sunken Vault",
            location = "Founders' Crypt",
            summary = "Break the curse awakening the ancient winged stone gargoyle.",
            narrativeText = "Torches hiss into emerald flame along the vaulted corridor. High above the wet flagstones, carved granite wings unfold—two burning eyes fix sharply upon you.",
            choices = listOf(
                DialogueChoice(
                    id = "ch3_shield",
                    text = "Anchor your stance and prime Aegis Ward",
                    reaction = "You brace cleanly against the downdraft. +25 Starcoins.",
                    bonusXp = 30,
                    bonusHousePoints = 15,
                    bonusCoins = 25
                ),
                DialogueChoice(
                    id = "ch3_taunt",
                    text = "Flare your wand high to draw the guardian down",
                    reaction = "Bold defiance echoes off the crypt. +25 House Points.",
                    bonusXp = 35,
                    bonusHousePoints = 25,
                    bonusCoins = 10
                )
            ),
            opponent = OpponentDefinition(
                id = "opp_gargoyle",
                name = "Vael the Sentinel",
                title = "Stone Gargoyle Guardian",
                houseId = HouseId.THORNWICK,
                rigType = CharacterRigType.GARGOYLE_BOSS,
                maxHp = 190,
                attackDamage = 20,
                castIntervalMs = 3400L,
                cloakTintRgb = floatArrayOf(0.32f, 0.35f, 0.33f),
                trimTintRgb = floatArrayOf(0.36f, 0.62f, 0.44f),
                eyeGlowRgb = floatArrayOf(0.32f, 0.98f, 0.56f),
                arenaAmbientRgb = floatArrayOf(0.08f, 0.13f, 0.10f),
                signatureSpell = SpellId.TEMPEST_ARC,
                useCreaturePortrait = true
            ),
            rewardXp = 165,
            rewardCoins = 135,
            rewardHousePoints = 75,
            unlocksRelic = "vault_ember"
        ),
        QuestChapter(
            chapterIndex = 4,
            title = "Forbidden Conservatory",
            location = "Glasshouse Rotunda",
            summary = "Outlast Aurelius Rowan, champion duelist guarding the Moon Orchid.",
            narrativeText = "Amber lanterns hang amid gnarled vines beneath cracked Gothic glass. Aurelius Rowan rolls his shoulders, golden embers curling up his embroidered sleeves.",
            choices = listOf(
                DialogueChoice(
                    id = "ch4_respect",
                    text = "Acknowledge his skill and steady your breath",
                    reaction = "Focus sharpens your wand work. +45 XP.",
                    bonusXp = 45,
                    bonusHousePoints = 18,
                    bonusCoins = 15
                ),
                DialogueChoice(
                    id = "ch4_claim",
                    text = "Declare your house claims the conservatory",
                    reaction = "Firelight surges along the aisle. +30 House Points.",
                    bonusXp = 35,
                    bonusHousePoints = 30,
                    bonusCoins = 15
                )
            ),
            opponent = OpponentDefinition(
                id = "opp_aurelius",
                name = "Aurelius Rowan",
                title = "House Champion",
                houseId = HouseId.EMBERCREST,
                rigType = CharacterRigType.WIZARD,
                maxHp = 225,
                attackDamage = 23,
                castIntervalMs = 3100L,
                cloakTintRgb = floatArrayOf(0.46f, 0.16f, 0.18f),
                trimTintRgb = floatArrayOf(0.92f, 0.72f, 0.30f),
                eyeGlowRgb = floatArrayOf(1.0f, 0.58f, 0.24f),
                arenaAmbientRgb = floatArrayOf(0.14f, 0.08f, 0.08f),
                signatureSpell = SpellId.IGNIS_BOLT,
                useCreaturePortrait = false
            ),
            rewardXp = 210,
            rewardCoins = 165,
            rewardHousePoints = 90,
            unlocksSpell = SpellId.UMBRA_BANISH,
            unlocksRelic = "moon_orchid"
        ),
        QuestChapter(
            chapterIndex = 5,
            title = "The Great Spire",
            location = "Storm Bell Sanctum",
            summary = "Face the Obsidian Keeper in the final reckoning for the House Cup.",
            narrativeText = "Lightning splits the vaulted skylight above the ancient bell. Floating runestones orbit the Obsidian Keeper—a towering sentinel forged of shadow and memory.",
            choices = listOf(
                DialogueChoice(
                    id = "ch5_unity",
                    text = "Channel the courage of every housemate before you",
                    reaction = "Your wand blazes pure gold. +40 House Points.",
                    bonusXp = 60,
                    bonusHousePoints = 40,
                    bonusCoins = 30
                ),
                DialogueChoice(
                    id = "ch5_arcane",
                    text = "Focus ancient runes to unmake the Keeper's seal",
                    reaction = "Arcane thunder answers your call. +70 XP & coins.",
                    bonusXp = 70,
                    bonusHousePoints = 25,
                    bonusCoins = 45
                )
            ),
            opponent = OpponentDefinition(
                id = "opp_keeper",
                name = "The Obsidian Keeper",
                title = "Archon of the Spire",
                houseId = HouseId.OAKHAVEN,
                rigType = CharacterRigType.GARGOYLE_BOSS,
                maxHp = 280,
                attackDamage = 26,
                castIntervalMs = 2850L,
                cloakTintRgb = floatArrayOf(0.18f, 0.14f, 0.26f),
                trimTintRgb = floatArrayOf(0.84f, 0.66f, 0.98f),
                eyeGlowRgb = floatArrayOf(0.76f, 0.48f, 1.0f),
                arenaAmbientRgb = floatArrayOf(0.10f, 0.08f, 0.16f),
                signatureSpell = SpellId.UMBRA_BANISH,
                useCreaturePortrait = true
            ),
            rewardXp = 320,
            rewardCoins = 250,
            rewardHousePoints = 150,
            unlocksRelic = "spire_crown"
        )
    )

    val skirmishOpponents: List<OpponentDefinition> = listOf(
        OpponentDefinition(
            id = "skirmish_maren",
            name = "Maren Holt",
            title = "Practice Duelist",
            houseId = HouseId.OAKHAVEN,
            rigType = CharacterRigType.WIZARD,
            maxHp = 115,
            attackDamage = 14,
            castIntervalMs = 3600L,
            cloakTintRgb = floatArrayOf(0.46f, 0.34f, 0.14f),
            trimTintRgb = floatArrayOf(0.88f, 0.74f, 0.40f),
            eyeGlowRgb = floatArrayOf(0.95f, 0.78f, 0.32f),
            arenaAmbientRgb = floatArrayOf(0.12f, 0.10f, 0.12f),
            signatureSpell = SpellId.IGNIS_BOLT,
            useCreaturePortrait = false
        ),
        OpponentDefinition(
            id = "skirmish_vesper",
            name = "Vesper Kane",
            title = "Night Warder",
            houseId = HouseId.THORNWICK,
            rigType = CharacterRigType.GARGOYLE_BOSS,
            maxHp = 150,
            attackDamage = 17,
            castIntervalMs = 3300L,
            cloakTintRgb = floatArrayOf(0.24f, 0.28f, 0.27f),
            trimTintRgb = floatArrayOf(0.42f, 0.72f, 0.56f),
            eyeGlowRgb = floatArrayOf(0.36f, 0.94f, 0.64f),
            arenaAmbientRgb = floatArrayOf(0.08f, 0.11f, 0.11f),
            signatureSpell = SpellId.GLACIUS_LANCE,
            useCreaturePortrait = true
        )
    )

    fun computeSortedHouse(answers: Map<Int, Int>): HouseId {
        val scores = mutableMapOf(
            HouseId.EMBERCREST to 0,
            HouseId.ASTRAQUILL to 0,
            HouseId.THORNWICK to 0,
            HouseId.OAKHAVEN to 0
        )
        answers.forEach { (qId, optIdx) ->
            val question = sortingQuestions.find { it.id == qId } ?: return@forEach
            val option = question.options.getOrNull(optIdx) ?: return@forEach
            option.houseWeights.forEach { (house, weight) ->
                scores[house] = (scores[house] ?: 0) + weight
            }
        }
        return scores.entries
            .sortedWith(compareByDescending<Map.Entry<HouseId, Int>> { it.value }.thenBy { it.key.ordinal })
            .first()
            .key
    }

    fun xpForNextLevel(level: Int): Int = 100 + (level - 1) * 55
}
