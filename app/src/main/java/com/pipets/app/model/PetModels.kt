package com.pipets.app.model

enum class LifeStage(val label: String, val lcdLabel: String) {
    EGG("MYSTERY EGG", "EGG"),
    BABY("BABY STAGE", "BABY"),
    CHILD("CHILD STAGE", "CHILD"),
    ADULT("ADULT FORM", "ADULT"),
}

enum class EggPattern(val displayName: String, val flavor: String) {
    SPOTTED("SPOTTED EGG", "WARM PIXEL SPOTS PULSE ON ITS SHELL."),
    ZAP("ZAP EGG", "BUZZES WITH TINY 8-BIT STATIC SPARKS."),
    SWIRL("SWIRL EGG", "HYPNOTIC SPIRAL SHELL HUMMING SOFTLY."),
    STRIPED("STRIPED EGG", "RETRO MONOCHROME STRIPES READY TO POP."),
}

enum class PetSpecies(
    val id: String,
    val displayName: String,
    val lcdName: String,
    val stage: LifeStage,
    val trait: String,
    val dexBio: String,
) {
    // Stage 0: Egg placeholder
    MYSTERY_EGG(
        id = "mystery_egg",
        displayName = "MYSTERY EGG",
        lcdName = "EGG",
        stage = LifeStage.EGG,
        trait = "INCUBATING",
        dexBio = "A STRANGE PIXEL EGG. PRESS B OR TAP TO WARM IT UP.",
    ),

    // Stage 1: Weird Babies (3)
    BLOOP(
        id = "bloop",
        displayName = "BLOOP",
        lcdName = "BLOOP",
        stage = LifeStage.BABY,
        trait = "BOUNCY",
        dexBio = "ONE-EYED JELLY BLOB. SQUISHES FLAT WHEN EXCITED.",
    ),
    PLUGLET(
        id = "pluglet",
        displayName = "PLUGLET",
        lcdName = "PLUG",
        stage = LifeStage.BABY,
        trait = "STATIC",
        dexBio = "TWIN-PRONG ANTENNA BABY SCUTTLING ON THREE TINY LEGS.",
    ),
    CUBOO(
        id = "cuboo",
        displayName = "CUBOO",
        lcdName = "CUBOO",
        stage = LifeStage.BABY,
        trait = "FLOATY",
        dexBio = "SQUARE SUGAR-CUBE GHOST THAT FORGETS HOW TO BE SCARY.",
    ),

    // Stage 2: Weird Children (3)
    CACTOPUS(
        id = "cactopus",
        displayName = "CACTOPUS",
        lcdName = "CACTO",
        stage = LifeStage.CHILD,
        trait = "PRICKLY",
        dexBio = "FLOWERING CACTUS ON TOP, FOUR WIGGLY TENTACLES BELOW.",
    ),
    CRT_SNAIL(
        id = "crt_snail",
        displayName = "CRT-SNAIL",
        lcdName = "CRTSNL",
        stage = LifeStage.CHILD,
        trait = "ANALOG",
        dexBio = "CARRIES A VINTAGE CRT TV SHELL WITH RABBIT-EAR ANTENNAS.",
    ),
    SHROOMY(
        id = "shroomy",
        displayName = "SHROOMY",
        lcdName = "SHROOM",
        stage = LifeStage.CHILD,
        trait = "STRUTTY",
        dexBio = "SPOTTED MUSHROOM CAP POWER-WALKING ON ABSURDLY LONG LEGS.",
    ),

    // Stage 3: Weird Adults (6)
    RAMEN_OCTO(
        id = "ramen_octo",
        displayName = "RAMEN-OCTO",
        lcdName = "RAMEN",
        stage = LifeStage.ADULT,
        trait = "FOODIE",
        dexBio = "ROYAL OCTOPUS SOAKING IN A RAMEN BOWL WITH CHOPSTICKS.",
    ),
    TOAST_KNIGHT(
        id = "toast_knight",
        displayName = "TOAST-KNIGHT",
        lcdName = "TOAST",
        stage = LifeStage.ADULT,
        trait = "CRISPY",
        dexBio = "BUTTER-CROWNED SLICE OF TOAST WIELDING A MINI FORK SWORD.",
    ),
    ASTRO_NEKO(
        id = "astro_neko",
        displayName = "ASTRO-NEKO",
        lcdName = "ASTRO",
        stage = LifeStage.ADULT,
        trait = "COSMIC",
        dexBio = "THREE-EYED SPACE CAT PREDICTING MINI-GAMES FROM ORBIT.",
    ),
    PLUNGIE(
        id = "plungie",
        displayName = "PLUNGIE",
        lcdName = "PLUNGE",
        stage = LifeStage.ADULT,
        trait = "SUCTION",
        dexBio = "SECRET COMEDY FORM BORN WHEN POOP STAYS AROUND TOO LONG.",
    ),
    TAPE_GHOST(
        id = "tape_ghost",
        displayName = "TAPE-DJ",
        lcdName = "TAPEDJ",
        stage = LifeStage.ADULT,
        trait = "SYNTH",
        dexBio = "CASSETTE-TAPE PHANTOM SPINNING LATE-NIGHT 8-BIT BEATS.",
    ),
    KEY_DINO(
        id = "key_dino",
        displayName = "KEY-DINO",
        lcdName = "KEYDIN",
        stage = LifeStage.ADULT,
        trait = "CLICKY",
        dexBio = "LONG-NECK PIXEL DINO WITH MECHANICAL KEYCAPS ON ITS BACK.",
    );

    companion object {
        val collectibleSpecies: List<PetSpecies>
            get() = entries.filter { it != MYSTERY_EGG }

        fun fromId(id: String): PetSpecies =
            entries.firstOrNull { it.id == id } ?: MYSTERY_EGG
    }
}

enum class MenuAction(val label: String, val lcdShort: String) {
    FEED("FEED", "FEED"),
    LIGHT("LIGHT", "LIGHT"),
    PLAY("GAME", "PLAY"),
    MEDICINE("MEDICINE", "MED"),
    CLEAN("FLUSH", "CLEAN"),
    STATS("STATUS", "STAT"),
    DEX("PET DEX", "DEX"),
    PET_CARE("CARE", "CARE"),
}

enum class ScreenMode {
    HOME,
    FEED_MENU,
    MINI_GAME,
    STATS,
    DEX,
    CARE_MENU,
}

enum class ShellTheme(
    val id: String,
    val displayName: String,
    val shellTopHex: Long,
    val shellBottomHex: Long,
    val bezelHex: Long,
    val accentHex: Long,
    val buttonHex: Long,
    val buttonTextHex: Long,
) {
    CREAM_CLASSIC(
        id = "cream",
        displayName = "DMG CREAM",
        shellTopHex = 0xFFEBE5D5,
        shellBottomHex = 0xFFD6CEB9,
        bezelHex = 0xFF565A62,
        accentHex = 0xFF9E2B53,
        buttonHex = 0xFFA62C56,
        buttonTextHex = 0xFFF7EBF0,
    ),
    ATOMIC_GREEN(
        id = "atomic_green",
        displayName = "MATCHA",
        shellTopHex = 0xFF6B8E6E,
        shellBottomHex = 0xFF4F6F54,
        bezelHex = 0xFF2B352D,
        accentHex = 0xFFE5BE46,
        buttonHex = 0xFFE5BE46,
        buttonTextHex = 0xFF2A2616,
    ),
    SAKURA_PIXEL(
        id = "sakura",
        displayName = "SAKURA",
        shellTopHex = 0xFFF0CFD6,
        shellBottomHex = 0xFFDBAAB5,
        bezelHex = 0xFF50434B,
        accentHex = 0xFF7D3C54,
        buttonHex = 0xFFF9F1F3,
        buttonTextHex = 0xFF7D3C54,
    ),
    CYBER_PURPLE(
        id = "cyber_purple",
        displayName = "ATOMIC",
        shellTopHex = 0xFF53497D,
        shellBottomHex = 0xFF39315B,
        bezelHex = 0xFF201D2E,
        accentHex = 0xFF5ED4B1,
        buttonHex = 0xFF5ED4B1,
        buttonTextHex = 0xFF172B26,
    );

    fun next(): ShellTheme {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromId(id: String): ShellTheme = entries.firstOrNull { it.id == id } ?: CREAM_CLASSIC
    }
}

enum class ActiveEffect {
    NONE,
    EATING_MEAL,
    EATING_SNACK,
    CLEANING_WAVE,
    HEALING,
    HAPPY_HEART,
    HATCHING,
    EVOLVING,
    NO_ACTION,
}

enum class MiniGameOutcome {
    WAITING,
    WIN,
    LOSE,
}

data class MiniGameState(
    val round: Int = 1,
    val totalRounds: Int = 5,
    val wins: Int = 0,
    val petLookRight: Boolean = false,
    val playerGuessedRight: Boolean? = null,
    val outcome: MiniGameOutcome = MiniGameOutcome.WAITING,
    val revealTicksLeft: Int = 0,
)

data class PetState(
    val species: PetSpecies = PetSpecies.MYSTERY_EGG,
    val eggPattern: EggPattern = EggPattern.SPOTTED,
    val eggHatchProgress: Int = 0, // 0..100, hatches at 100
    val ageMinutes: Int = 0,
    val growthPoints: Int = 0, // BABY -> CHILD at 90, CHILD -> ADULT at 210
    val hunger: Int = 75, // 0..100
    val happiness: Int = 75, // 0..100
    val energy: Int = 85, // 0..100
    val poopCount: Int = 0, // 0..4
    val isSick: Boolean = false,
    val isLightsOff: Boolean = false,
    val isSleeping: Boolean = false,
    // Hidden evolution tracking stats
    val mealsFed: Int = 0,
    val snacksFed: Int = 0,
    val gamesWon: Int = 0,
    val petTaps: Int = 0,
    val neglectPoopTicks: Int = 0,
    val nightOwlTicks: Int = 0,
    val generation: Int = 1,
    // Collection & Settings
    val discoveredIds: Set<String> = emptySet(),
    val shellTheme: ShellTheme = ShellTheme.CREAM_CLASSIC,
    val soundEnabled: Boolean = true,
    // Transient UI / Device state
    val selectedMenuIndex: Int = 0,
    val screenMode: ScreenMode = ScreenMode.HOME,
    val subMenuSelection: Int = 0,
    val statsPage: Int = 0,
    val dexCursor: Int = 0,
    val activeEffect: ActiveEffect = ActiveEffect.NONE,
    val effectTick: Int = 0,
    val animTick: Int = 0,
    val petX: Int = 16,
    val petFacingRight: Boolean = true,
    val miniGame: MiniGameState = MiniGameState(),
    val statusBanner: String = "MYSTERY EGG WOBBLES! PRESS B TO HATCH.",
    val lastSavedEpochMillis: Long = 0L,
) {
    val selectedMenu: MenuAction
        get() = MenuAction.entries[selectedMenuIndex.coerceIn(0, MenuAction.entries.lastIndex)]

    val needsAttention: Boolean
        get() = species != PetSpecies.MYSTERY_EGG && (isSick || hunger <= 20 || happiness <= 20 || poopCount >= 2)
}
