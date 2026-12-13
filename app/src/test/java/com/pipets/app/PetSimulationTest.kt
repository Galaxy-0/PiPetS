package com.pipets.app

import com.pipets.app.data.PetSimulator
import com.pipets.app.model.EggPattern
import com.pipets.app.model.LifeStage
import com.pipets.app.model.PetSpecies
import com.pipets.app.model.PetState
import com.pipets.app.model.ScreenMode
import com.pipets.app.sprites.LcdFrameBuilder
import com.pipets.app.sprites.PixelSprites
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PetSimulationTest {

    @Test
    fun allSpeciesSpritesHaveConsistentDimensions() {
        for (species in PetSpecies.entries) {
            val frames = PixelSprites.speciesSprite(species)
            assertEquals("Height mismatch frame0 for $species", 14, frames.frame0.size)
            assertEquals("Height mismatch frame1 for $species", 14, frames.frame1.size)
            frames.frame0.forEach { row ->
                assertEquals("Width mismatch frame0 for $species", 16, row.length)
            }
            frames.frame1.forEach { row ->
                assertEquals("Width mismatch frame1 for $species", 16, row.length)
            }
        }
        for (pattern in EggPattern.entries) {
            val frames = PixelSprites.eggSprite(pattern)
            assertEquals(14, frames.frame0.size)
            assertEquals(14, frames.frame1.size)
            frames.frame0.forEach { assertEquals(16, it.length) }
            frames.frame1.forEach { assertEquals(16, it.length) }
        }
    }

    @Test
    fun eggHatchesIntoWeirdBabyAndUnlocksDex() {
        var state = PetState(
            species = PetSpecies.MYSTERY_EGG,
            eggPattern = EggPattern.ZAP,
            eggHatchProgress = 95,
        )
        val result = PetSimulator.stepSimulation(state, Random(42))
        assertTrue(result.hatched)
        assertEquals(LifeStage.BABY, result.newState.species.stage)
        assertTrue(result.newState.species.id in result.newState.discoveredIds)
    }

    @Test
    fun branchingAdultEvolutionsProduceDistinctWeirdSpecies() {
        val baseChild = PetState(species = PetSpecies.CACTOPUS)

        assertEquals(
            PetSpecies.PLUNGIE,
            PetSimulator.chooseAdultEvolution(baseChild.copy(neglectPoopTicks = 8), Random(1)),
        )
        assertEquals(
            PetSpecies.TAPE_GHOST,
            PetSimulator.chooseAdultEvolution(baseChild.copy(nightOwlTicks = 10), Random(1)),
        )
        assertEquals(
            PetSpecies.ASTRO_NEKO,
            PetSimulator.chooseAdultEvolution(baseChild.copy(gamesWon = 6, happiness = 85), Random(1)),
        )
        assertEquals(
            PetSpecies.RAMEN_OCTO,
            PetSimulator.chooseAdultEvolution(baseChild.copy(mealsFed = 8, hunger = 90), Random(1)),
        )
        assertEquals(
            PetSpecies.KEY_DINO,
            PetSimulator.chooseAdultEvolution(baseChild.copy(petTaps = 12), Random(1)),
        )
        assertEquals(
            PetSpecies.TOAST_KNIGHT,
            PetSimulator.chooseAdultEvolution(
                baseChild.copy(hunger = 70, happiness = 70, energy = 70),
                Random(1),
            ),
        )
    }

    @Test
    fun offlineElapsedClampsStatsSafely() {
        val state = PetState(
            species = PetSpecies.BLOOP,
            hunger = 60,
            happiness = 70,
            energy = 80,
        )
        val afterTwoHours = PetSimulator.applyOfflineElapsed(state, 2 * 60 * 60 * 1000L)
        assertTrue(afterTwoHours.hunger in 0..100)
        assertTrue(afterTwoHours.happiness in 0..100)
        assertTrue(afterTwoHours.energy in 0..100)
        assertTrue(afterTwoHours.poopCount in 0..4)
        assertTrue(afterTwoHours.ageMinutes > state.ageMinutes)
    }

    @Test
    fun lcdFrameBuilderRendersAllModesAndSpecies() {
        for (mode in ScreenMode.entries) {
            val frame = LcdFrameBuilder.buildFrame(
                PetState(
                    species = PetSpecies.ASTRO_NEKO,
                    screenMode = mode,
                    discoveredIds = setOf(PetSpecies.ASTRO_NEKO.id),
                ),
            )
            assertEquals(LcdFrameBuilder.WIDTH * LcdFrameBuilder.HEIGHT, frame.size)
            assertTrue("Expected non-empty pixels for mode $mode", frame.any { it })
        }
    }
}
