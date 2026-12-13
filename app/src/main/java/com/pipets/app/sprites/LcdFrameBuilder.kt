package com.pipets.app.sprites

import com.pipets.app.model.ActiveEffect
import com.pipets.app.model.LifeStage
import com.pipets.app.model.MiniGameOutcome
import com.pipets.app.model.PetSpecies
import com.pipets.app.model.PetState
import com.pipets.app.model.ScreenMode

/**
 * Renders the 48x32 monochrome dot-matrix LCD buffer from the current [PetState].
 */
object LcdFrameBuilder {
    const val WIDTH = 48
    const val HEIGHT = 32

    class PixelCanvas(val width: Int = WIDTH, val height: Int = HEIGHT) {
        val pixels = BooleanArray(width * height)

        fun set(x: Int, y: Int, on: Boolean = true) {
            if (x in 0 until width && y in 0 until height) {
                pixels[y * width + x] = on
            }
        }

        fun get(x: Int, y: Int): Boolean {
            if (x !in 0 until width || y !in 0 until height) return false
            return pixels[y * width + x]
        }

        fun invertAll() {
            for (i in pixels.indices) {
                pixels[i] = !pixels[i]
            }
        }

        fun drawRect(x: Int, y: Int, w: Int, h: Int, filled: Boolean = false) {
            for (dy in 0 until h) {
                for (dx in 0 until w) {
                    val isBorder = dx == 0 || dx == w - 1 || dy == 0 || dy == h - 1
                    if (filled || isBorder) {
                        set(x + dx, y + dy, true)
                    }
                }
            }
        }

        fun drawHLine(x: Int, y: Int, length: Int, dotted: Boolean = false) {
            for (dx in 0 until length) {
                if (!dotted || dx % 2 == 0) {
                    set(x + dx, y, true)
                }
            }
        }

        fun drawSprite(
            sprite: List<String>,
            x: Int,
            y: Int,
            flipX: Boolean = false,
        ) {
            for (rowIndex in sprite.indices) {
                val row = sprite[rowIndex]
                val rowWidth = row.length
                for (colIndex in 0 until rowWidth) {
                    val srcCol = if (flipX) rowWidth - 1 - colIndex else colIndex
                    if (row[srcCol] == '#') {
                        set(x + colIndex, y + rowIndex, true)
                    }
                }
            }
        }

        fun drawText(text: String, x: Int, y: Int, letterSpacing: Int = 1) {
            var cursorX = x
            for (ch in text) {
                val glyph = PixelSprites.glyph(ch)
                drawSprite(glyph, cursorX, y)
                cursorX += 3 + letterSpacing
            }
        }

        fun drawMeter(x: Int, y: Int, width: Int, percent: Int) {
            drawRect(x, y, width, 5, filled = false)
            val innerWidth = (width - 2).coerceAtLeast(0)
            val filledCols = ((percent.coerceIn(0, 100) * innerWidth) + 50) / 100
            for (dx in 0 until filledCols) {
                set(x + 1 + dx, y + 1, true)
                set(x + 1 + dx, y + 2, true)
                set(x + 1 + dx, y + 3, true)
            }
        }
    }

    fun buildFrame(state: PetState): BooleanArray {
        val canvas = PixelCanvas()
        when (state.screenMode) {
            ScreenMode.HOME -> renderHome(canvas, state)
            ScreenMode.FEED_MENU -> renderFeedMenu(canvas, state)
            ScreenMode.MINI_GAME -> renderMiniGame(canvas, state)
            ScreenMode.STATS -> renderStats(canvas, state)
            ScreenMode.DEX -> renderDex(canvas, state)
            ScreenMode.CARE_MENU -> renderCareMenu(canvas, state)
        }
        return canvas.pixels
    }

    private fun renderHome(canvas: PixelCanvas, state: PetState) {
        // Hatching animation
        if (state.activeEffect == ActiveEffect.HATCHING) {
            val frame = PixelSprites.eggCracking.frame(state.effectTick)
            canvas.drawSprite(frame, 16, 7)
            if (state.effectTick % 2 == 0) {
                canvas.drawSprite(PixelSprites.sparkle, 6, 4)
                canvas.drawSprite(PixelSprites.sparkle, 37, 6)
            } else {
                canvas.drawSprite(PixelSprites.sparkle, 9, 14)
                canvas.drawSprite(PixelSprites.sparkle, 34, 2)
            }
            canvas.drawText("HATCH!", 12, 24)
            return
        }

        // Evolution flash animation
        if (state.activeEffect == ActiveEffect.EVOLVING) {
            val sprite = PixelSprites.speciesSprite(state.species, state.eggPattern)
                .frame(state.effectTick)
            canvas.drawSprite(sprite, 16, 7)
            canvas.drawSprite(PixelSprites.sparkle, 5, if (state.effectTick % 2 == 0) 4 else 12)
            canvas.drawSprite(PixelSprites.sparkle, 38, if (state.effectTick % 2 == 0) 12 else 4)
            canvas.drawText("EVOLVE!", 10, 24)
            if (state.effectTick % 2 == 1 && state.effectTick < 4) {
                canvas.invertAll()
            }
            return
        }

        // Egg state
        if (state.species == PetSpecies.MYSTERY_EGG) {
            canvas.drawHLine(4, 23, 40, dotted = true)
            val wobbleTick = if (state.eggHatchProgress >= 75) state.animTick else (state.animTick / 2)
            val eggFrame = PixelSprites.eggSprite(state.eggPattern).frame(wobbleTick)
            val bounceY = if (state.activeEffect == ActiveEffect.HAPPY_HEART && state.effectTick % 2 == 0) 6 else 8
            canvas.drawSprite(eggFrame, 16, bounceY)
            if (state.activeEffect == ActiveEffect.HAPPY_HEART) {
                canvas.drawSprite(PixelSprites.heart, 34, 4)
            }
            canvas.drawText("EGG", 2, 26)
            canvas.drawMeter(16, 26, 30, state.eggHatchProgress)
            return
        }

        // Floor horizon
        canvas.drawHLine(2, 27, 44, dotted = true)

        // Cleaning flush wave animation
        if (state.activeEffect == ActiveEffect.CLEANING_WAVE) {
            val waveX = WIDTH - (state.effectTick * 9)
            val sprite = PixelSprites.speciesSprite(state.species).frame(state.animTick)
            if (waveX > 20) {
                canvas.drawSprite(sprite, 16, 12)
            } else {
                canvas.drawSprite(sprite, 16, 10) // happy hop after clean
                canvas.drawSprite(PixelSprites.sparkle, 34, 5)
            }
            // Draw sweeping vertical water wave
            for (x in (waveX - 4)..(waveX + 2)) {
                for (y in 2 until 28) {
                    val ripple = ((y + state.effectTick) % 3 == 0) || x == waveX
                    if (ripple) canvas.set(x, y, true)
                }
            }
            return
        }

        // Eating animation
        if (state.activeEffect == ActiveEffect.EATING_MEAL || state.activeEffect == ActiveEffect.EATING_SNACK) {
            val sprite = PixelSprites.speciesSprite(state.species).frame(state.effectTick)
            val hopY = if (state.effectTick % 2 == 0) 11 else 12
            canvas.drawSprite(sprite, 10, hopY, flipX = false)
            val foodSprite = if (state.activeEffect == ActiveEffect.EATING_MEAL) {
                PixelSprites.onigiri
            } else {
                PixelSprites.pudding
            }
            if (state.effectTick < 4) {
                // Shrink food slightly as it is eaten
                val trimTop = if (state.effectTick >= 2) 2 else 0
                canvas.drawSprite(foodSprite.drop(trimTop), 30, 17 + trimTop)
            } else {
                canvas.drawSprite(PixelSprites.heart, 31, 9)
            }
            return
        }

        // Healing animation
        if (state.activeEffect == ActiveEffect.HEALING) {
            val sprite = PixelSprites.speciesSprite(state.species).frame(state.effectTick)
            canvas.drawSprite(sprite, 12, 12)
            if (state.effectTick < 3) {
                canvas.drawSprite(PixelSprites.syringe, 32, 9 + (state.effectTick % 2))
            } else {
                canvas.drawSprite(PixelSprites.heart, 32, 8)
            }
            return
        }

        // Sleeping with lights off
        if (state.isLightsOff) {
            // Subtle twinkling pixels
            if (state.animTick % 2 == 0) {
                canvas.set(6, 4)
                canvas.set(41, 7)
            } else {
                canvas.set(9, 6)
                canvas.set(38, 4)
            }
            val sprite = PixelSprites.speciesSprite(state.species).frame(0)
            canvas.drawSprite(sprite, 15, 13)
            // Blanket line
            canvas.drawRect(13, 21, 20, 6, filled = true)
            // Floating Zzz
            val zOffset = state.animTick % 2
            canvas.drawSprite(PixelSprites.zzzSmall, 33, 6 - zOffset)
            return
        }

        // Normal wandering pet
        val sprite = PixelSprites.speciesSprite(state.species).frame(state.animTick)
        val hopY = when {
            state.activeEffect == ActiveEffect.HAPPY_HEART && state.effectTick % 2 == 0 -> 10
            state.activeEffect == ActiveEffect.NO_ACTION -> 13
            else -> 12
        }
        val flipX = !state.petFacingRight
        canvas.drawSprite(sprite, state.petX.coerceIn(4, 28), hopY, flipX = flipX)

        // Heart or feedback overlay
        if (state.activeEffect == ActiveEffect.HAPPY_HEART) {
            canvas.drawSprite(PixelSprites.heart, (state.petX + 12).coerceAtMost(39), 4 + (state.effectTick % 2))
        } else if (state.activeEffect == ActiveEffect.NO_ACTION) {
            canvas.drawText("NO!", 18, 3)
        }

        // Poops on screen
        val poopSprite = if (state.animTick % 2 == 0) PixelSprites.poopA else PixelSprites.poopB
        val poopPositions = listOf(38 to 20, 3 to 20, 31 to 21, 10 to 21)
        for (i in 0 until state.poopCount.coerceAtMost(poopPositions.size)) {
            val (px, py) = poopPositions[i]
            canvas.drawSprite(poopSprite, px, py)
        }

        // Sick skull indicator
        if (state.isSick) {
            val sy = if (state.animTick % 2 == 0) 3 else 4
            canvas.drawSprite(PixelSprites.skull, 39, sy)
        } else if (state.hunger <= 20 || state.happiness <= 20) {
            if (state.animTick % 2 == 0) {
                canvas.drawText("!", 42, 3)
            }
        }

        // Tiny status stage badge top-left
        canvas.drawText(state.species.lcdName.take(6), 2, 2)
    }

    private fun renderFeedMenu(canvas: PixelCanvas, state: PetState) {
        canvas.drawText("FEED", 16, 2)
        canvas.drawHLine(2, 8, 44)

        val mealSelected = state.subMenuSelection == 0
        if (mealSelected) canvas.drawText(">", 3, 12)
        canvas.drawText("MEAL", 8, 12)
        canvas.drawSprite(PixelSprites.onigiri, 34, 11)

        if (!mealSelected) canvas.drawText(">", 3, 21)
        canvas.drawText("SNACK", 8, 21)
        canvas.drawSprite(PixelSprites.pudding, 34, 20)
    }

    private fun renderMiniGame(canvas: PixelCanvas, state: PetState) {
        val game = state.miniGame
        canvas.drawText("R${game.round}/${game.totalRounds}", 2, 2)
        canvas.drawText("W:${game.wins}", 32, 2)
        canvas.drawHLine(2, 8, 44)

        val sprite = PixelSprites.speciesSprite(state.species).frame(state.animTick)
        when (game.outcome) {
            MiniGameOutcome.WAITING -> {
                canvas.drawSprite(sprite, 16, 10)
                canvas.drawSprite(PixelSprites.arrowLeft, 4, 14)
                canvas.drawSprite(PixelSprites.arrowRight, 39, 14)
                canvas.drawText("A:L  B:R", 9, 25)
            }
            MiniGameOutcome.WIN -> {
                canvas.drawSprite(sprite, 16, 9, flipX = !game.petLookRight)
                if (game.petLookRight) {
                    canvas.drawSprite(PixelSprites.arrowRight, 36, 13)
                } else {
                    canvas.drawSprite(PixelSprites.arrowLeft, 7, 13)
                }
                canvas.drawSprite(PixelSprites.heart, 39, 10)
                canvas.drawText("WIN!", 16, 25)
            }
            MiniGameOutcome.LOSE -> {
                canvas.drawSprite(sprite, 16, 11, flipX = !game.petLookRight)
                if (game.petLookRight) {
                    canvas.drawSprite(PixelSprites.arrowRight, 36, 14)
                } else {
                    canvas.drawSprite(PixelSprites.arrowLeft, 7, 14)
                }
                canvas.drawText("MISS", 16, 25)
            }
        }
    }

    private fun renderStats(canvas: PixelCanvas, state: PetState) {
        if (state.statsPage == 0) {
            canvas.drawText("STAT 1/2", 8, 2)
            canvas.drawHLine(2, 8, 44)
            canvas.drawText("HGR", 2, 11)
            canvas.drawMeter(16, 11, 30, state.hunger)
            canvas.drawText("HAP", 2, 18)
            canvas.drawMeter(16, 18, 30, state.happiness)
            canvas.drawText("ENG", 2, 25)
            canvas.drawMeter(16, 25, 30, state.energy)
        } else {
            canvas.drawText("STAT 2/2", 8, 2)
            canvas.drawHLine(2, 8, 44)
            canvas.drawText(state.species.lcdName.take(10), 2, 11)
            canvas.drawText("G${state.generation} ${state.species.stage.lcdLabel}", 2, 18)
            val total = PetSpecies.collectibleSpecies.size
            val found = state.discoveredIds.size
            canvas.drawText("DEX:$found/$total", 2, 25)
        }
    }

    private fun renderDex(canvas: PixelCanvas, state: PetState) {
        val list = PetSpecies.collectibleSpecies
        val idx = state.dexCursor.coerceIn(0, list.lastIndex)
        val entry = list[idx]
        val unlocked = entry.id in state.discoveredIds

        val num = (idx + 1).toString().padStart(2, '0')
        canvas.drawText("DEX $num/${list.size}", 6, 2)
        canvas.drawHLine(2, 8, 44)

        val sprite = if (unlocked) {
            PixelSprites.speciesSprite(entry).frame(state.animTick)
        } else {
            PixelSprites.mysterySilhouette
        }
        canvas.drawSprite(sprite, 16, 10)

        val nameLabel = if (unlocked) entry.lcdName else "??????"
        canvas.drawText(nameLabel.take(8), 8, 25)
        canvas.drawText("<", 2, 15)
        canvas.drawText(">", 43, 15)
    }

    private fun renderCareMenu(canvas: PixelCanvas, state: PetState) {
        canvas.drawText("CARE", 16, 2)
        canvas.drawHLine(2, 8, 44)

        val options = listOf("PET", "NEW EGG", "SHELL")
        options.forEachIndexed { idx, label ->
            val y = 11 + idx * 7
            if (state.subMenuSelection == idx) {
                canvas.drawText(">", 3, y)
            }
            canvas.drawText(label, 9, y)
        }
    }
}
