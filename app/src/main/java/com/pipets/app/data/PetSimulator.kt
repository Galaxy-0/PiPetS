package com.pipets.app.data

import com.pipets.app.model.EggPattern
import com.pipets.app.model.LifeStage
import com.pipets.app.model.PetSpecies
import com.pipets.app.model.PetState
import kotlin.random.Random

/**
 * Pure simulation & evolution rules for PiPetS.
 * Kept Android-free for fast, deterministic unit testing.
 */
object PetSimulator {

    const val CHILD_EVOLVE_GROWTH = 90
    const val ADULT_EVOLVE_GROWTH = 210

    /**
     * Picks one of the 3 weird baby species based on egg pattern + randomness.
     */
    fun rollBabySpecies(eggPattern: EggPattern, random: Random = Random.Default): PetSpecies {
        val weighted = when (eggPattern) {
            EggPattern.SPOTTED -> listOf(PetSpecies.BLOOP, PetSpecies.BLOOP, PetSpecies.CUBOO, PetSpecies.PLUGLET)
            EggPattern.ZAP -> listOf(PetSpecies.PLUGLET, PetSpecies.PLUGLET, PetSpecies.BLOOP, PetSpecies.CUBOO)
            EggPattern.SWIRL -> listOf(PetSpecies.CUBOO, PetSpecies.CUBOO, PetSpecies.BLOOP, PetSpecies.PLUGLET)
            EggPattern.STRIPED -> listOf(PetSpecies.BLOOP, PetSpecies.PLUGLET, PetSpecies.CUBOO)
        }
        return weighted[random.nextInt(weighted.size)]
    }

    /**
     * Determines weird CHILD evolution from care behavior.
     */
    fun chooseChildEvolution(state: PetState, random: Random = Random.Default): PetSpecies {
        return when {
            state.mealsFed >= state.gamesWon + 2 && state.hunger >= 60 -> PetSpecies.CACTOPUS
            state.gamesWon >= 2 || state.petTaps >= 5 -> PetSpecies.SHROOMY
            state.nightOwlTicks >= 3 || state.snacksFed >= 2 -> PetSpecies.CRT_SNAIL
            else -> listOf(PetSpecies.CACTOPUS, PetSpecies.CRT_SNAIL, PetSpecies.SHROOMY)
                .random(random)
        }
    }

    /**
     * Determines weird ADULT evolution from accumulated care history!
     * 6 unique branching routes so players can discover all weird creatures.
     */
    fun chooseAdultEvolution(state: PetState, random: Random = Random.Default): PetSpecies {
        // 1. Secret comedy route: left poop sitting around too long -> Plungie!
        if (state.neglectPoopTicks >= 6) {
            return PetSpecies.PLUNGIE
        }
        // 2. Night owl route: stayed awake with lights toggled / late energy -> TapeGhost!
        if (state.nightOwlTicks >= 8) {
            return PetSpecies.TAPE_GHOST
        }
        // 3. Mini-game star -> AstroNeko!
        if (state.gamesWon >= 5 && state.happiness >= 70) {
            return PetSpecies.ASTRO_NEKO
        }
        // 4. Foodie / gourmand route -> RamenOcto!
        if (state.mealsFed >= 6 && state.hunger >= 75) {
            return PetSpecies.RAMEN_OCTO
        }
        // 5. High petting / tactile care -> KeyDino!
        if (state.petTaps >= 10) {
            return PetSpecies.KEY_DINO
        }
        // 6. Balanced royal care -> ToastKnight!
        if (state.hunger >= 60 && state.happiness >= 60 && state.energy >= 50) {
            return PetSpecies.TOAST_KNIGHT
        }
        // Fallback: prefer an undiscovered adult if possible so collecting feels rewarding
        val adults = listOf(
            PetSpecies.RAMEN_OCTO,
            PetSpecies.TOAST_KNIGHT,
            PetSpecies.ASTRO_NEKO,
            PetSpecies.PLUNGIE,
            PetSpecies.TAPE_GHOST,
            PetSpecies.KEY_DINO,
        )
        val undiscovered = adults.filter { it.id !in state.discoveredIds }
        val pool = if (undiscovered.isNotEmpty()) undiscovered else adults
        return pool[random.nextInt(pool.size)]
    }

    /**
     * Advances a live simulation step (called every ~6 seconds in foreground).
     * Returns updated state and whether an evolution or hatch threshold was reached.
     */
    fun stepSimulation(
        state: PetState,
        random: Random = Random.Default,
    ): SimulationStepResult {
        // Egg warms up automatically over time (~15-20s even without tapping, faster if tapped!)
        if (state.species == PetSpecies.MYSTERY_EGG) {
            val nextProgress = (state.eggHatchProgress + 8).coerceAtMost(100)
            return if (nextProgress >= 100) {
                val baby = rollBabySpecies(state.eggPattern, random)
                SimulationStepResult(
                    newState = state.copy(
                        species = baby,
                        eggHatchProgress = 100,
                        hunger = 75,
                        happiness = 80,
                        energy = 90,
                        poopCount = 0,
                        isSick = false,
                        isLightsOff = false,
                        isSleeping = false,
                        discoveredIds = state.discoveredIds + baby.id,
                        statusBanner = "CRACK! HATCHED INTO ${baby.displayName}!",
                    ),
                    hatched = true,
                )
            } else {
                SimulationStepResult(
                    newState = state.copy(eggHatchProgress = nextProgress),
                )
            }
        }

        // Sleeping with lights off restores energy and slows decay
        var hunger = state.hunger
        var happiness = state.happiness
        var energy = state.energy
        var poopCount = state.poopCount
        var isSick = state.isSick
        var neglectPoopTicks = state.neglectPoopTicks
        var nightOwlTicks = state.nightOwlTicks
        var growth = state.growthPoints + 6
        val age = state.ageMinutes + 1

        if (state.isLightsOff) {
            energy = (energy + 7).coerceAtMost(100)
            if (age % 3 == 0) hunger = (hunger - 1).coerceAtLeast(0)
            growth += 2
        } else {
            hunger = (hunger - 2).coerceAtLeast(0)
            energy = (energy - 1).coerceAtLeast(0)
            if (energy <= 25) {
                nightOwlTicks += 1
            }
            if (poopCount > 0) {
                neglectPoopTicks += 1
                happiness = (happiness - poopCount).coerceAtLeast(0)
            } else if (hunger <= 20) {
                happiness = (happiness - 2).coerceAtLeast(0)
            } else if (age % 2 == 0) {
                happiness = (happiness - 1).coerceAtLeast(0)
            }

            // Chance to poop when fed
            if (poopCount < 4 && hunger > 15 && random.nextInt(100) < 16) {
                poopCount += 1
            }

            // Chance to get sick if too dirty or starving
            if (!isSick && (poopCount >= 3 || hunger <= 10) && random.nextInt(100) < 22) {
                isSick = true
            }
        }

        var nextState = state.copy(
            ageMinutes = age,
            growthPoints = growth,
            hunger = hunger,
            happiness = happiness,
            energy = energy,
            poopCount = poopCount,
            isSick = isSick,
            neglectPoopTicks = neglectPoopTicks,
            nightOwlTicks = nightOwlTicks,
        )

        // Check evolution thresholds!
        if (nextState.species.stage == LifeStage.BABY && nextState.growthPoints >= CHILD_EVOLVE_GROWTH) {
            val child = chooseChildEvolution(nextState, random)
            nextState = nextState.copy(
                species = child,
                discoveredIds = nextState.discoveredIds + child.id,
                happiness = (nextState.happiness + 15).coerceAtMost(100),
                statusBanner = "PIXEL FLASH! EVOLVED INTO ${child.displayName}!",
            )
            return SimulationStepResult(newState = nextState, evolved = true)
        }

        if (nextState.species.stage == LifeStage.CHILD && nextState.growthPoints >= ADULT_EVOLVE_GROWTH) {
            val adult = chooseAdultEvolution(nextState, random)
            nextState = nextState.copy(
                species = adult,
                discoveredIds = nextState.discoveredIds + adult.id,
                happiness = (nextState.happiness + 20).coerceAtMost(100),
                statusBanner = "FINAL FORM! ${adult.displayName} HAS ARRIVED!",
            )
            return SimulationStepResult(newState = nextState, evolved = true)
        }

        return SimulationStepResult(newState = nextState)
    }

    /**
     * Gentle offline catch-up when reopening the app after [elapsedMillis].
     * Caps decay so the pet gets hungry/sleepy or drops poop without punishing the player harshly.
     */
    fun applyOfflineElapsed(state: PetState, elapsedMillis: Long): PetState {
        if (elapsedMillis < 30_000L || state.species == PetSpecies.MYSTERY_EGG) {
            return state
        }
        val minutesAway = (elapsedMillis / 60_000L).toInt().coerceAtMost(120)
        if (minutesAway <= 0) return state

        val decaySteps = (minutesAway / 5).coerceIn(1, 20)
        val newHunger = if (state.isLightsOff) {
            (state.hunger - decaySteps).coerceAtLeast(25)
        } else {
            (state.hunger - decaySteps * 2).coerceAtLeast(15)
        }
        val newEnergy = if (state.isLightsOff) {
            (state.energy + decaySteps * 4).coerceAtMost(100)
        } else {
            (state.energy - decaySteps).coerceAtLeast(20)
        }
        val extraPoop = if (!state.isLightsOff && minutesAway >= 15) (minutesAway / 30).coerceAtMost(2) else 0
        val newPoop = (state.poopCount + extraPoop).coerceAtMost(4)
        val newHappiness = (state.happiness - decaySteps - extraPoop * 4).coerceAtLeast(20)
        val banner = if (minutesAway >= 5) {
            "AWAY ${minutesAway}M. ${state.species.displayName} MISSED YOU!"
        } else {
            state.statusBanner
        }

        return state.copy(
            ageMinutes = state.ageMinutes + minutesAway,
            growthPoints = state.growthPoints + (minutesAway / 2).coerceAtMost(40),
            hunger = newHunger,
            happiness = newHappiness,
            energy = newEnergy,
            poopCount = newPoop,
            statusBanner = banner,
        )
    }

    /**
     * Spawns a brand new random mystery egg while preserving Dex discoveries & generation count.
     */
    fun createNewEggState(current: PetState, random: Random = Random.Default): PetState {
        val nextPattern = EggPattern.entries
            .filter { it != current.eggPattern }
            .random(random)
        return current.copy(
            species = PetSpecies.MYSTERY_EGG,
            eggPattern = nextPattern,
            eggHatchProgress = 0,
            ageMinutes = 0,
            growthPoints = 0,
            hunger = 75,
            happiness = 75,
            energy = 85,
            poopCount = 0,
            isSick = false,
            isLightsOff = false,
            isSleeping = false,
            mealsFed = 0,
            snacksFed = 0,
            gamesWon = 0,
            petTaps = 0,
            neglectPoopTicks = 0,
            nightOwlTicks = 0,
            generation = current.generation + 1,
            statusBanner = "GEN ${current.generation + 1} ${nextPattern.displayName}! PRESS B TO HATCH.",
        )
    }

    data class SimulationStepResult(
        val newState: PetState,
        val hatched: Boolean = false,
        val evolved: Boolean = false,
    )
}
