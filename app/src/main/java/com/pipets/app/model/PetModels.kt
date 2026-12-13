package com.pipets.app.model

enum class LifeStage(val label: String, val lcdLabel: String) {
    EGG("神秘像素蛋", "EGG"),
    BABY("怪奇幼年期", "BABY"),
    CHILD("奇妙成长期", "CHILD"),
    ADULT("脑洞完全体", "ADULT"),
}

enum class EggPattern(val displayName: String, val flavor: String) {
    SPOTTED("斑点怪蛋", "蛋壳上长着不规则像素斑点，好像在微微发热"),
    ZAP("闪电静电蛋", "摸上去有点酥麻，里面传来微弱的 8-bit 电流声"),
    SWIRL("漩涡星云蛋", "花纹像蚊香一样转圈，晃一晃能听到咕噜声"),
    STRIPED("斑马条纹蛋", "黑白相间的复古蛋，似乎随时会蹦起来"),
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
        displayName = "神秘像素蛋",
        lcdName = "EGG",
        stage = LifeStage.EGG,
        trait = "孵化中",
        dexBio = "一颗来历不明的像素蛋，轻按 B 键可以抚摸加热加速破壳。",
    ),

    // Stage 1: Weird Babies (3)
    BLOOP(
        id = "bloop",
        displayName = "果冻单眼团",
        lcdName = "BLOOP",
        stage = LifeStage.BABY,
        trait = "弹弹软软",
        dexBio = "只有一颗大眼睛的布丁状生物，开心时会把自己弹成扁圆。",
    ),
    PLUGLET(
        id = "pluglet",
        displayName = "三脚插座芽",
        lcdName = "PLUG",
        stage = LifeStage.BABY,
        trait = "自带天线",
        dexBio = "头顶两根插头天线的怪宝宝，靠三条小短腿像螃蟹一样挪动。",
    ),
    CUBOO(
        id = "cuboo",
        displayName = "方糖小幽灵",
        lcdName = "CUBOO",
        stage = LifeStage.BABY,
        trait = "飘忽不定",
        dexBio = "方方正正的像素小阿飘，吓人失败时就会露出呆滞的方块脸。",
    ),

    // Stage 2: Weird Children (3)
    CACTOPUS(
        id = "cactopus",
        displayName = "章鱼仙人掌",
        lcdName = "CACTO",
        stage = LifeStage.CHILD,
        trait = "带刺触手",
        dexBio = "上半身是开花仙人掌，下半身长出四条章鱼脚，能干能湿。",
    ),
    CRT_SNAIL(
        id = "crt_snail",
        displayName = "电视头蜗牛",
        lcdName = "CRTSNL",
        stage = LifeStage.CHILD,
        trait = "复古信号",
        dexBio = "壳变成了一台老式显像管电视，天气不好时屏幕会冒雪花。",
    ),
    SHROOMY(
        id = "shroomy",
        displayName = "长腿蘑菇精",
        lcdName = "SHROOM",
        stage = LifeStage.CHILD,
        trait = "迈大步",
        dexBio = "顶着斑点菌伞、踩着两条超长细腿到处暴走的迷之菌类。",
    ),

    // Stage 3: Weird Adults (6)
    RAMEN_OCTO(
        id = "ramen_octo",
        displayName = "拉面章鱼王",
        lcdName = "RAMEN",
        stage = LifeStage.ADULT,
        trait = "大胃王",
        dexBio = "常年泡在像素拉面碗里的尊贵章鱼，筷子插在头顶当发簪。",
    ),
    TOAST_KNIGHT(
        id = "toast_knight",
        displayName = "吐司骑士",
        lcdName = "TOAST",
        stage = LifeStage.ADULT,
        trait = "酥脆正义",
        dexBio = "头戴黄油皇冠、手持餐叉长剑的烤吐司，誓死守护早餐桌。",
    ),
    ASTRO_NEKO(
        id = "astro_neko",
        displayName = "外星三眼猫",
        lcdName = "ASTRO",
        stage = LifeStage.ADULT,
        trait = "星际玩家",
        dexBio = "戴着太空头盔的三眼喵星人，能用第三只眼预判猜拳方向。",
    ),
    PLUNGIE(
        id = "plungie",
        displayName = "马桶搋子怪",
        lcdName = "PLUNGE",
        stage = LifeStage.ADULT,
        trait = "清洁执念",
        dexBio = "因为主人拖延扫便便而觉醒的隐藏怪兽，头顶自带强力吸盘。",
    ),
    TAPE_GHOST(
        id = "tape_ghost",
        displayName = "磁带DJ幽灵",
        lcdName = "TAPEDJ",
        stage = LifeStage.ADULT,
        trait = "熬夜电音",
        dexBio = "双磁带卷轴就是它的眼睛，戴着耳机在深夜循环 8-bit 节拍。",
    ),
    KEY_DINO(
        id = "key_dino",
        displayName = "键盘长颈龙",
        lcdName = "KEYDIN",
        stage = LifeStage.ADULT,
        trait = "清脆轴体",
        dexBio = "背脊长满机械键盘键帽的稀有像素龙，走路会发出咔哒咔哒声。",
    );

    companion object {
        val collectibleSpecies: List<PetSpecies>
            get() = entries.filter { it != MYSTERY_EGG }

        fun fromId(id: String): PetSpecies =
            entries.firstOrNull { it.id == id } ?: MYSTERY_EGG
    }
}

enum class MenuAction(val label: String, val lcdShort: String) {
    FEED("喂食", "FEED"),
    LIGHT("开关灯", "LIGHT"),
    PLAY("小游戏", "PLAY"),
    MEDICINE("治病", "MED"),
    CLEAN("清理", "CLEAN"),
    STATS("状态", "STAT"),
    DEX("奇宠图鉴", "DEX"),
    PET_CARE("抚摸/重生", "CARE"),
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
        displayName = "DMG 奶油",
        shellTopHex = 0xFFEBE5D5,
        shellBottomHex = 0xFFD6CEB9,
        bezelHex = 0xFF565A62,
        accentHex = 0xFF9E2B53,
        buttonHex = 0xFFA62C56,
        buttonTextHex = 0xFFF7EBF0,
    ),
    ATOMIC_GREEN(
        id = "atomic_green",
        displayName = "抹茶掌机",
        shellTopHex = 0xFF6B8E6E,
        shellBottomHex = 0xFF4F6F54,
        bezelHex = 0xFF2B352D,
        accentHex = 0xFFE5BE46,
        buttonHex = 0xFFE5BE46,
        buttonTextHex = 0xFF2A2616,
    ),
    SAKURA_PIXEL(
        id = "sakura",
        displayName = "樱花牛奶",
        shellTopHex = 0xFFF0CFD6,
        shellBottomHex = 0xFFDBAAB5,
        bezelHex = 0xFF50434B,
        accentHex = 0xFF7D3C54,
        buttonHex = 0xFFF9F1F3,
        buttonTextHex = 0xFF7D3C54,
    ),
    CYBER_PURPLE(
        id = "cyber_purple",
        displayName = "暗夜电紫",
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
    val growthPoints: Int = 0, // BABY -> CHILD at 100, CHILD -> ADULT at 240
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
    val statusBanner: String = "一颗神秘像素蛋正在微微摇晃！按 B 键摸摸它加速孵化",
    val lastSavedEpochMillis: Long = 0L,
) {
    val selectedMenu: MenuAction
        get() = MenuAction.entries[selectedMenuIndex.coerceIn(0, MenuAction.entries.lastIndex)]

    val needsAttention: Boolean
        get() = species != PetSpecies.MYSTERY_EGG && (isSick || hunger <= 20 || happiness <= 20 || poopCount >= 2)
}
