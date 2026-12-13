package com.pipets.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pipets.app.audio.RetroSoundEngine
import com.pipets.app.data.PetRepository
import com.pipets.app.data.PetSimulator
import com.pipets.app.model.ActiveEffect
import com.pipets.app.model.LifeStage
import com.pipets.app.model.MenuAction
import com.pipets.app.model.MiniGameOutcome
import com.pipets.app.model.MiniGameState
import com.pipets.app.model.PetSpecies
import com.pipets.app.model.PetState
import com.pipets.app.model.ScreenMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class PetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PetRepository(application.applicationContext)
    private val sound = RetroSoundEngine()

    private val _state = MutableStateFlow(PetState())
    val state: StateFlow<PetState> = _state.asStateFlow()

    private var saveCounter = 0

    init {
        viewModelScope.launch {
            val loaded = repository.loadState()
            sound.enabled = loaded.soundEnabled
            _state.value = loaded
            startAnimationLoop()
            startSimulationLoop()
        }
    }

    private fun startAnimationLoop() {
        viewModelScope.launch {
            while (true) {
                delay(450L)
                _state.update { current ->
                    var next = current.copy(animTick = current.animTick + 1)

                    // Advance active effect animations
                    if (next.activeEffect != ActiveEffect.NONE) {
                        val maxTicks = when (next.activeEffect) {
                            ActiveEffect.HATCHING -> 6
                            ActiveEffect.EVOLVING -> 7
                            ActiveEffect.CLEANING_WAVE -> 6
                            ActiveEffect.EATING_MEAL, ActiveEffect.EATING_SNACK -> 6
                            ActiveEffect.HEALING -> 5
                            ActiveEffect.HAPPY_HEART -> 4
                            ActiveEffect.NO_ACTION -> 3
                            ActiveEffect.NONE -> 0
                        }
                        if (next.effectTick + 1 >= maxTicks) {
                            next = next.copy(activeEffect = ActiveEffect.NONE, effectTick = 0)
                        } else {
                            next = next.copy(effectTick = next.effectTick + 1)
                        }
                    }

                    // Advance mini-game reveal timer
                    if (next.screenMode == ScreenMode.MINI_GAME && next.miniGame.revealTicksLeft > 0) {
                        val remaining = next.miniGame.revealTicksLeft - 1
                        if (remaining == 0) {
                            val game = next.miniGame
                            if (game.round >= game.totalRounds) {
                                // Finish mini-game and grant rewards
                                val bonusHappy = 10 + game.wins * 6
                                val bonusGrowth = 6 + game.wins * 3
                                next = next.copy(
                                    screenMode = ScreenMode.HOME,
                                    happiness = (next.happiness + bonusHappy).coerceAtMost(100),
                                    energy = (next.energy - 8).coerceAtLeast(0),
                                    growthPoints = next.growthPoints + bonusGrowth,
                                    gamesWon = next.gamesWon + game.wins,
                                    activeEffect = if (game.wins >= 2) ActiveEffect.HAPPY_HEART else ActiveEffect.NONE,
                                    effectTick = 0,
                                    statusBanner = "GAME OVER! WON ${game.wins}/${game.totalRounds} (+$bonusHappy MOOD)",
                                )
                                persistSoon(next)
                            } else {
                                next = next.copy(
                                    miniGame = game.copy(
                                        round = game.round + 1,
                                        playerGuessedRight = null,
                                        outcome = MiniGameOutcome.WAITING,
                                        revealTicksLeft = 0,
                                    ),
                                )
                            }
                        } else {
                            next = next.copy(miniGame = next.miniGame.copy(revealTicksLeft = remaining))
                        }
                    }

                    // Wandering movement on HOME screen when awake & idle
                    if (
                        next.screenMode == ScreenMode.HOME &&
                        next.species != PetSpecies.MYSTERY_EGG &&
                        !next.isLightsOff &&
                        next.activeEffect == ActiveEffect.NONE &&
                        next.animTick % 2 == 0
                    ) {
                        val step = if (next.petFacingRight) 2 else -2
                        var newX = next.petX + step
                        var newFacing = next.petFacingRight
                        if (newX >= 27) {
                            newX = 27
                            newFacing = false
                        } else if (newX <= 5) {
                            newX = 5
                            newFacing = true
                        } else if (Random.nextInt(100) < 18) {
                            newFacing = !newFacing
                        }
                        next = next.copy(petX = newX, petFacingRight = newFacing)
                    }

                    next
                }
            }
        }
    }

    private fun startSimulationLoop() {
        viewModelScope.launch {
            while (true) {
                delay(6_000L)
                var playHatch = false
                var playEvolve = false
                _state.update { current ->
                    // Don't interrupt mini-game or active hatch/evolve transitions
                    if (current.screenMode == ScreenMode.MINI_GAME ||
                        current.activeEffect == ActiveEffect.HATCHING ||
                        current.activeEffect == ActiveEffect.EVOLVING
                    ) {
                        return@update current
                    }
                    val result = PetSimulator.stepSimulation(current)
                    var updated = result.newState
                    if (result.hatched) {
                        playHatch = true
                        updated = updated.copy(
                            screenMode = ScreenMode.HOME,
                            activeEffect = ActiveEffect.HATCHING,
                            effectTick = 0,
                        )
                    } else if (result.evolved) {
                        playEvolve = true
                        updated = updated.copy(
                            screenMode = ScreenMode.HOME,
                            activeEffect = ActiveEffect.EVOLVING,
                            effectTick = 0,
                        )
                    }
                    updated
                }
                if (playHatch) sound.playHatchFanfare()
                if (playEvolve) sound.playEvolveFanfare()

                saveCounter++
                if (saveCounter >= 2 || playHatch || playEvolve) {
                    saveCounter = 0
                    repository.saveState(_state.value)
                }
            }
        }
    }

    // =========================================================================
    // HARDWARE BUTTON HANDLERS (A = Select/Left, B = Confirm/Right, C = Back)
    // =========================================================================

    fun onButtonA() {
        val current = _state.value
        when (current.screenMode) {
            ScreenMode.HOME -> {
                sound.beepSelect()
                val nextIdx = (current.selectedMenuIndex + 1) % MenuAction.entries.size
                val action = MenuAction.entries[nextIdx]
                _state.update {
                    it.copy(
                        selectedMenuIndex = nextIdx,
                        statusBanner = "SELECT: ${action.label} - PRESS B",
                    )
                }
            }

            ScreenMode.FEED_MENU -> {
                sound.beepSelect()
                _state.update { it.copy(subMenuSelection = (it.subMenuSelection + 1) % 2) }
            }

            ScreenMode.CARE_MENU -> {
                sound.beepSelect()
                _state.update { it.copy(subMenuSelection = (it.subMenuSelection + 1) % 3) }
            }

            ScreenMode.STATS -> {
                sound.beepSelect()
                _state.update { it.copy(statsPage = (it.statsPage + 1) % 2) }
            }

            ScreenMode.DEX -> {
                sound.beepSelect()
                val size = PetSpecies.collectibleSpecies.size
                _state.update {
                    val nextCursor = (it.dexCursor - 1 + size) % size
                    it.copy(
                        dexCursor = nextCursor,
                        statusBanner = dexBannerFor(nextCursor, it.discoveredIds),
                    )
                }
            }

            ScreenMode.MINI_GAME -> handleMiniGameGuess(guessRight = false)
        }
    }

    fun onButtonB() {
        val current = _state.value
        when (current.screenMode) {
            ScreenMode.HOME -> executeMenuAction(current.selectedMenu)
            ScreenMode.FEED_MENU -> performFeed(isSnack = current.subMenuSelection == 1)
            ScreenMode.CARE_MENU -> performCareMenuSelection(current.subMenuSelection)
            ScreenMode.STATS -> {
                sound.beepSelect()
                _state.update { it.copy(statsPage = (it.statsPage + 1) % 2) }
            }

            ScreenMode.DEX -> {
                sound.beepSelect()
                val size = PetSpecies.collectibleSpecies.size
                _state.update {
                    val nextCursor = (it.dexCursor + 1) % size
                    it.copy(
                        dexCursor = nextCursor,
                        statusBanner = dexBannerFor(nextCursor, it.discoveredIds),
                    )
                }
            }

            ScreenMode.MINI_GAME -> handleMiniGameGuess(guessRight = true)
        }
    }

    fun onButtonC() {
        val current = _state.value
        if (current.screenMode != ScreenMode.HOME) {
            sound.beepCancel()
            _state.update {
                it.copy(
                    screenMode = ScreenMode.HOME,
                    statusBanner = defaultHomeBanner(it),
                )
            }
            return
        }
        // Quick tap on HOME: warm egg or pet buddy
        onTapScreen()
    }

    fun onSelectMenuIcon(action: MenuAction) {
        _state.update {
            it.copy(
                selectedMenuIndex = action.ordinal,
                screenMode = ScreenMode.HOME,
            )
        }
        executeMenuAction(action)
    }

    fun onTapScreen() {
        val current = _state.value
        if (current.screenMode != ScreenMode.HOME) return
        if (current.species == PetSpecies.MYSTERY_EGG) {
            warmEgg()
        } else if (!current.isLightsOff) {
            petBuddy()
        } else {
            sound.beepCancel()
            _state.update { it.copy(statusBanner = "SHH... ${it.species.displayName} IS SLEEPING.") }
        }
    }

    fun onToggleShellTheme() {
        sound.beepSelect()
        _state.update { current ->
            val nextTheme = current.shellTheme.next()
            current.copy(
                shellTheme = nextTheme,
                statusBanner = "SHELL COLOR: ${nextTheme.displayName}",
            ).also { persistSoon(it) }
        }
    }

    fun onToggleSound() {
        val nextEnabled = !_state.value.soundEnabled
        sound.enabled = nextEnabled
        if (nextEnabled) sound.beepConfirm()
        _state.update { current ->
            current.copy(
                soundEnabled = nextEnabled,
                statusBanner = if (nextEnabled) "8-BIT AUDIO: ON" else "8-BIT AUDIO: MUTED",
            ).also { persistSoon(it) }
        }
    }

    fun persistNow() {
        viewModelScope.launch {
            repository.saveState(_state.value)
        }
    }

    // =========================================================================
    // ACTION IMPLEMENTATIONS
    // =========================================================================

    private fun executeMenuAction(action: MenuAction) {
        val current = _state.value

        // Always allow Stats, Dex, and Care menu even during Egg stage
        when (action) {
            MenuAction.STATS -> {
                sound.beepConfirm()
                _state.update {
                    it.copy(
                        screenMode = ScreenMode.STATS,
                        statsPage = 0,
                        statusBanner = "STATUS: PRESS A/B PAGE, C BACK",
                    )
                }
                return
            }

            MenuAction.DEX -> {
                sound.beepConfirm()
                _state.update {
                    it.copy(
                        screenMode = ScreenMode.DEX,
                        statusBanner = dexBannerFor(it.dexCursor, it.discoveredIds),
                    )
                }
                return
            }

            MenuAction.PET_CARE -> {
                sound.beepConfirm()
                _state.update {
                    it.copy(
                        screenMode = ScreenMode.CARE_MENU,
                        subMenuSelection = 0,
                        statusBanner = "CARE: PET / NEW EGG / SHELL",
                    )
                }
                return
            }

            else -> Unit
        }

        // During Egg stage, pressing B on other actions warms & accelerates hatching
        if (current.species == PetSpecies.MYSTERY_EGG) {
            warmEgg()
            return
        }

        // While lights are off, only LIGHT button wakes pet up
        if (current.isLightsOff && action != MenuAction.LIGHT) {
            sound.beepError()
            _state.update {
                it.copy(
                    activeEffect = ActiveEffect.NO_ACTION,
                    effectTick = 0,
                    statusBanner = "SLEEPING! TURN LIGHT ON FIRST.",
                )
            }
            return
        }

        when (action) {
            MenuAction.FEED -> {
                sound.beepConfirm()
                _state.update {
                    it.copy(
                        screenMode = ScreenMode.FEED_MENU,
                        subMenuSelection = 0,
                        statusBanner = "FEED: MEAL (+HGR) OR SNACK (+MOOD)",
                    )
                }
            }

            MenuAction.LIGHT -> {
                sound.beepConfirm()
                _state.update { state ->
                    val nextOff = !state.isLightsOff
                    state.copy(
                        isLightsOff = nextOff,
                        isSleeping = nextOff,
                        statusBanner = if (nextOff) {
                            "LIGHTS OFF. ${state.species.displayName} ZZZ..."
                        } else {
                            "LIGHTS ON! ${state.species.displayName} IS AWAKE."
                        },
                    ).also { persistSoon(it) }
                }
            }

            MenuAction.PLAY -> {
                if (current.isSick || current.energy < 12) {
                    sound.beepError()
                    _state.update {
                        it.copy(
                            activeEffect = ActiveEffect.NO_ACTION,
                            effectTick = 0,
                            statusBanner = if (it.isSick) {
                                "TOO SICK TO PLAY! USE MEDICINE."
                            } else {
                                "TOO TIRED! TURN LIGHTS OFF TO NAP."
                            },
                        )
                    }
                } else {
                    sound.beepConfirm()
                    _state.update {
                        it.copy(
                            screenMode = ScreenMode.MINI_GAME,
                            miniGame = MiniGameState(),
                            statusBanner = "LEFT OR RIGHT? PRESS A OR B!",
                        )
                    }
                }
            }

            MenuAction.MEDICINE -> {
                if (current.isSick) {
                    sound.playHappy()
                    _state.update {
                        it.copy(
                            isSick = false,
                            happiness = (it.happiness + 12).coerceAtMost(100),
                            activeEffect = ActiveEffect.HEALING,
                            effectTick = 0,
                            statusBanner = "CURED! ${it.species.displayName} FEELS GREAT!",
                        ).also { updated -> persistSoon(updated) }
                    }
                } else {
                    sound.beepError()
                    _state.update {
                        it.copy(
                            activeEffect = ActiveEffect.NO_ACTION,
                            effectTick = 0,
                            statusBanner = "${it.species.displayName} IS ALREADY HEALTHY.",
                        )
                    }
                }
            }

            MenuAction.CLEAN -> {
                if (current.poopCount > 0) {
                    sound.playClean()
                    _state.update {
                        it.copy(
                            poopCount = 0,
                            happiness = (it.happiness + 10).coerceAtMost(100),
                            growthPoints = it.growthPoints + 5,
                            activeEffect = ActiveEffect.CLEANING_WAVE,
                            effectTick = 0,
                            statusBanner = "WHOOSH! ALL POOP FLUSHED CLEAN!",
                        ).also { updated -> persistSoon(updated) }
                    }
                } else {
                    sound.beepError()
                    _state.update {
                        it.copy(
                            activeEffect = ActiveEffect.NO_ACTION,
                            effectTick = 0,
                            statusBanner = "SPOTLESS! NOTHING TO FLUSH.",
                        )
                    }
                }
            }

            else -> Unit
        }
    }

    private fun warmEgg() {
        var hatchedNow = false
        _state.update { current ->
            if (current.species != PetSpecies.MYSTERY_EGG) return@update current
            val nextProgress = (current.eggHatchProgress + 25).coerceAtMost(100)
            if (nextProgress >= 100) {
                hatchedNow = true
                val baby = PetSimulator.rollBabySpecies(current.eggPattern)
                current.copy(
                    species = baby,
                    eggHatchProgress = 100,
                    discoveredIds = current.discoveredIds + baby.id,
                    activeEffect = ActiveEffect.HATCHING,
                    effectTick = 0,
                    statusBanner = "CRACK! HATCHED INTO ${baby.displayName}!",
                ).also { persistSoon(it) }
            } else {
                current.copy(
                    eggHatchProgress = nextProgress,
                    activeEffect = ActiveEffect.HAPPY_HEART,
                    effectTick = 0,
                    statusBanner = "${current.eggPattern.displayName} WOBBLING ($nextProgress%)",
                )
            }
        }
        if (hatchedNow) {
            sound.playHatchFanfare()
        } else {
            sound.playHappy()
        }
    }

    private fun petBuddy() {
        sound.playHappy()
        _state.update { current ->
            current.copy(
                happiness = (current.happiness + 7).coerceAtMost(100),
                growthPoints = current.growthPoints + 4,
                petTaps = current.petTaps + 1,
                activeEffect = ActiveEffect.HAPPY_HEART,
                effectTick = 0,
                statusBanner = "PETTED ${current.species.displayName}! HEARTS +1",
            ).also { persistSoon(it) }
        }
    }

    private fun performFeed(isSnack: Boolean) {
        val current = _state.value
        if (!isSnack && current.hunger >= 98) {
            sound.beepError()
            _state.update {
                it.copy(
                    screenMode = ScreenMode.HOME,
                    activeEffect = ActiveEffect.NO_ACTION,
                    effectTick = 0,
                    statusBanner = "${it.species.displayName} IS FULL!",
                )
            }
            return
        }
        sound.playEat()
        _state.update { state ->
            if (isSnack) {
                state.copy(
                    screenMode = ScreenMode.HOME,
                    hunger = (state.hunger + 10).coerceAtMost(100),
                    happiness = (state.happiness + 22).coerceAtMost(100),
                    growthPoints = state.growthPoints + 6,
                    snacksFed = state.snacksFed + 1,
                    activeEffect = ActiveEffect.EATING_SNACK,
                    effectTick = 0,
                    statusBanner = "YUM! PIXEL PUDDING (+MOOD)",
                )
            } else {
                state.copy(
                    screenMode = ScreenMode.HOME,
                    hunger = (state.hunger + 28).coerceAtMost(100),
                    happiness = (state.happiness + 6).coerceAtMost(100),
                    growthPoints = state.growthPoints + 8,
                    mealsFed = state.mealsFed + 1,
                    activeEffect = ActiveEffect.EATING_MEAL,
                    effectTick = 0,
                    statusBanner = "NOM NOM! PIXEL ONIGIRI (+HGR)",
                )
            }.also { persistSoon(it) }
        }
    }

    private fun performCareMenuSelection(selection: Int) {
        when (selection) {
            0 -> { // PET
                _state.update { it.copy(screenMode = ScreenMode.HOME) }
                onTapScreen()
            }

            1 -> { // NEW EGG
                sound.playHatchFanfare()
                _state.update { current ->
                    PetSimulator.createNewEggState(current).copy(
                        screenMode = ScreenMode.HOME,
                        activeEffect = ActiveEffect.HAPPY_HEART,
                        effectTick = 0,
                    ).also { persistSoon(it) }
                }
            }

            2 -> { // SHELL
                onToggleShellTheme()
                _state.update { it.copy(screenMode = ScreenMode.HOME) }
            }
        }
    }

    private fun handleMiniGameGuess(guessRight: Boolean) {
        val current = _state.value
        val game = current.miniGame
        if (game.outcome != MiniGameOutcome.WAITING) return

        val petLooksRight = Random.nextBoolean()
        val won = (guessRight == petLooksRight)
        if (won) sound.playHappy() else sound.beepError()

        _state.update { state ->
            state.copy(
                miniGame = game.copy(
                    petLookRight = petLooksRight,
                    playerGuessedRight = guessRight,
                    wins = game.wins + if (won) 1 else 0,
                    outcome = if (won) MiniGameOutcome.WIN else MiniGameOutcome.LOSE,
                    revealTicksLeft = 3,
                ),
                statusBanner = if (won) "NICE GUESS! +1 WIN!" else "OOPS! WRONG WAY!",
            )
        }
    }

    private fun dexBannerFor(cursor: Int, discovered: Set<String>): String {
        val list = PetSpecies.collectibleSpecies
        val item = list[cursor.coerceIn(0, list.lastIndex)]
        return if (item.id in discovered) {
            "${item.displayName} [${item.trait}]: ${item.dexBio}"
        } else {
            "??? UNDISCOVERED ${item.stage.label}. TRY NEW CARE!"
        }
    }

    private fun defaultHomeBanner(state: PetState): String = when (state.species.stage) {
        LifeStage.EGG -> "${state.eggPattern.displayName} - ${state.eggPattern.flavor}"
        else -> "${state.species.displayName} [${state.species.trait}] EXP:${state.growthPoints}"
    }

    private fun persistSoon(state: PetState) {
        viewModelScope.launch {
            repository.saveState(state)
        }
    }

    override fun onCleared() {
        super.onCleared()
        sound.release()
    }
}
