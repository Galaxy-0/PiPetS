package com.pipets.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pipets.app.model.EggPattern
import com.pipets.app.model.PetSpecies
import com.pipets.app.model.PetState
import com.pipets.app.model.ShellTheme
import kotlinx.coroutines.flow.first

private val Context.petDataStore by preferencesDataStore(name = "pipets_save_v1")

class PetRepository(private val context: Context) {

    private object Keys {
        val SPECIES = stringPreferencesKey("species")
        val EGG_PATTERN = stringPreferencesKey("egg_pattern")
        val EGG_PROGRESS = intPreferencesKey("egg_progress")
        val AGE_MINUTES = intPreferencesKey("age_minutes")
        val GROWTH_POINTS = intPreferencesKey("growth_points")
        val HUNGER = intPreferencesKey("hunger")
        val HAPPINESS = intPreferencesKey("happiness")
        val ENERGY = intPreferencesKey("energy")
        val POOP_COUNT = intPreferencesKey("poop_count")
        val IS_SICK = booleanPreferencesKey("is_sick")
        val IS_LIGHTS_OFF = booleanPreferencesKey("is_lights_off")
        val MEALS_FED = intPreferencesKey("meals_fed")
        val SNACKS_FED = intPreferencesKey("snacks_fed")
        val GAMES_WON = intPreferencesKey("games_won")
        val PET_TAPS = intPreferencesKey("pet_taps")
        val NEGLECT_POOP_TICKS = intPreferencesKey("neglect_poop_ticks")
        val NIGHT_OWL_TICKS = intPreferencesKey("night_owl_ticks")
        val GENERATION = intPreferencesKey("generation")
        val DISCOVERED_IDS = stringSetPreferencesKey("discovered_ids")
        val SHELL_THEME = stringPreferencesKey("shell_theme")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val LAST_SAVED_MS = longPreferencesKey("last_saved_ms")
    }

    suspend fun loadState(nowEpochMillis: Long = System.currentTimeMillis()): PetState {
        val prefs = context.petDataStore.data.first()
        val lastSaved = prefs[Keys.LAST_SAVED_MS] ?: 0L
        if (lastSaved == 0L) {
            // Brand new device: random egg pattern
            val randomEgg = EggPattern.entries.random()
            return PetState(
                eggPattern = randomEgg,
                statusBanner = "FOUND ${randomEgg.displayName}! PRESS B TO WARM.",
                lastSavedEpochMillis = nowEpochMillis,
            )
        }

        val species = PetSpecies.fromId(prefs[Keys.SPECIES] ?: PetSpecies.MYSTERY_EGG.id)
        val eggPattern = EggPattern.entries.firstOrNull { it.name == prefs[Keys.EGG_PATTERN] }
            ?: EggPattern.SPOTTED
        val lightsOff = prefs[Keys.IS_LIGHTS_OFF] ?: false

        val restored = PetState(
            species = species,
            eggPattern = eggPattern,
            eggHatchProgress = prefs[Keys.EGG_PROGRESS] ?: 0,
            ageMinutes = prefs[Keys.AGE_MINUTES] ?: 0,
            growthPoints = prefs[Keys.GROWTH_POINTS] ?: 0,
            hunger = prefs[Keys.HUNGER] ?: 75,
            happiness = prefs[Keys.HAPPINESS] ?: 75,
            energy = prefs[Keys.ENERGY] ?: 85,
            poopCount = prefs[Keys.POOP_COUNT] ?: 0,
            isSick = prefs[Keys.IS_SICK] ?: false,
            isLightsOff = lightsOff,
            isSleeping = lightsOff,
            mealsFed = prefs[Keys.MEALS_FED] ?: 0,
            snacksFed = prefs[Keys.SNACKS_FED] ?: 0,
            gamesWon = prefs[Keys.GAMES_WON] ?: 0,
            petTaps = prefs[Keys.PET_TAPS] ?: 0,
            neglectPoopTicks = prefs[Keys.NEGLECT_POOP_TICKS] ?: 0,
            nightOwlTicks = prefs[Keys.NIGHT_OWL_TICKS] ?: 0,
            generation = prefs[Keys.GENERATION] ?: 1,
            discoveredIds = prefs[Keys.DISCOVERED_IDS] ?: emptySet(),
            shellTheme = ShellTheme.fromId(prefs[Keys.SHELL_THEME] ?: ShellTheme.CREAM_CLASSIC.id),
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            statusBanner = if (species == PetSpecies.MYSTERY_EGG) {
                "${eggPattern.displayName} WARMING... PRESS B TO HATCH!"
            } else {
                "WELCOME BACK! ${species.displayName} IS CHILLING."
            },
            lastSavedEpochMillis = nowEpochMillis,
        )

        val elapsed = (nowEpochMillis - lastSaved).coerceAtLeast(0L)
        return PetSimulator.applyOfflineElapsed(restored, elapsed)
    }

    suspend fun saveState(state: PetState, nowEpochMillis: Long = System.currentTimeMillis()) {
        context.petDataStore.edit { prefs ->
            prefs[Keys.SPECIES] = state.species.id
            prefs[Keys.EGG_PATTERN] = state.eggPattern.name
            prefs[Keys.EGG_PROGRESS] = state.eggHatchProgress
            prefs[Keys.AGE_MINUTES] = state.ageMinutes
            prefs[Keys.GROWTH_POINTS] = state.growthPoints
            prefs[Keys.HUNGER] = state.hunger
            prefs[Keys.HAPPINESS] = state.happiness
            prefs[Keys.ENERGY] = state.energy
            prefs[Keys.POOP_COUNT] = state.poopCount
            prefs[Keys.IS_SICK] = state.isSick
            prefs[Keys.IS_LIGHTS_OFF] = state.isLightsOff
            prefs[Keys.MEALS_FED] = state.mealsFed
            prefs[Keys.SNACKS_FED] = state.snacksFed
            prefs[Keys.GAMES_WON] = state.gamesWon
            prefs[Keys.PET_TAPS] = state.petTaps
            prefs[Keys.NEGLECT_POOP_TICKS] = state.neglectPoopTicks
            prefs[Keys.NIGHT_OWL_TICKS] = state.nightOwlTicks
            prefs[Keys.GENERATION] = state.generation
            prefs[Keys.DISCOVERED_IDS] = state.discoveredIds
            prefs[Keys.SHELL_THEME] = state.shellTheme.id
            prefs[Keys.SOUND_ENABLED] = state.soundEnabled
            prefs[Keys.LAST_SAVED_MS] = nowEpochMillis
        }
    }
}
