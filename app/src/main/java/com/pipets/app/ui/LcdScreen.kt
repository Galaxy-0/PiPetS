package com.pipets.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipets.app.model.MenuAction
import com.pipets.app.model.PetState
import com.pipets.app.model.ScreenMode
import com.pipets.app.sprites.LcdFrameBuilder
import com.pipets.app.sprites.PixelSprites

private val LcdDayBgTop = Color(0xFFB1C978)
private val LcdDayBgBottom = Color(0xFF9DB764)
private val LcdDayOffPixel = Color(0xFF93AE5C)
private val LcdDayInk = Color(0xFF1A2B12)
private val LcdDayShadow = Color(0x361A2B12)

private val LcdNightBgTop = Color(0xFF21321D)
private val LcdNightBgBottom = Color(0xFF192616)
private val LcdNightOffPixel = Color(0xFF273A23)
private val LcdNightInk = Color(0xFFA7CF6E)
private val LcdNightShadow = Color(0x45000000)

@Composable
fun LcdScreen(
    state: PetState,
    onSelectMenuIcon: (MenuAction) -> Unit,
    onTapCanvas: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isNight = state.isLightsOff && state.screenMode == ScreenMode.HOME
    val bgBrush = if (isNight) {
        Brush.verticalGradient(listOf(LcdNightBgTop, LcdNightBgBottom))
    } else {
        Brush.verticalGradient(listOf(LcdDayBgTop, LcdDayBgBottom))
    }
    val offPixelColor = if (isNight) LcdNightOffPixel else LcdDayOffPixel
    val inkColor = if (isNight) LcdNightInk else LcdDayInk
    val shadowColor = if (isNight) LcdNightShadow else LcdDayShadow

    val topActions = listOf(
        MenuAction.FEED to PixelSprites.menuIconFeed,
        MenuAction.LIGHT to PixelSprites.menuIconLight,
        MenuAction.PLAY to PixelSprites.menuIconPlay,
        MenuAction.MEDICINE to PixelSprites.menuIconMed,
    )
    val bottomActions = listOf(
        MenuAction.CLEAN to PixelSprites.menuIconClean,
        MenuAction.STATS to PixelSprites.menuIconStats,
        MenuAction.DEX to PixelSprites.menuIconDex,
        MenuAction.PET_CARE to PixelSprites.menuIconCare,
    )

    val frame = remember(
        state.screenMode,
        state.species,
        state.eggPattern,
        state.eggHatchProgress,
        state.animTick,
        state.effectTick,
        state.activeEffect,
        state.petX,
        state.petFacingRight,
        state.poopCount,
        state.isSick,
        state.isLightsOff,
        state.subMenuSelection,
        state.statsPage,
        state.dexCursor,
        state.miniGame,
        state.hunger,
        state.happiness,
        state.energy,
        state.discoveredIds,
    ) {
        LcdFrameBuilder.buildFrame(state)
    }

    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgBrush)
            .border(1.5.dp, Color(0x66000000), shape)
            .drawWithContent {
                drawContent()
                // Recessed inner drop shadow from top & left bezel lip
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x3D000000), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.08f,
                    ),
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0x2E000000), Color.Transparent),
                        startX = 0f,
                        endX = size.width * 0.045f,
                    ),
                )
                // Subtle diagonal acrylic lens reflection sheen
                val sheen = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.52f, 0f)
                    lineTo(size.width * 0.22f, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(
                    path = sheen,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0x16FFFFFF),
                            Color(0x05FFFFFF),
                            Color.Transparent,
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.45f, size.height * 0.65f),
                    ),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            LcdIconBar(
                items = topActions,
                selectedAction = if (state.screenMode == ScreenMode.HOME) state.selectedMenu else null,
                inkColor = inkColor,
                offColor = offPixelColor,
                onSelect = onSelectMenuIcon,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(LcdFrameBuilder.WIDTH.toFloat() / LcdFrameBuilder.HEIGHT.toFloat())
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTapCanvas,
                    ),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cols = LcdFrameBuilder.WIDTH
                    val rows = LcdFrameBuilder.HEIGHT
                    val cellW = size.width / cols
                    val cellH = size.height / rows
                    val gap = (cellW * 0.16f).coerceAtLeast(0.85f)
                    val pixelW = (cellW - gap).coerceAtLeast(1f)
                    val pixelH = (cellH - gap).coerceAtLeast(1f)
                    val shadowOffset = (cellW * 0.16f).coerceAtLeast(0.8f)

                    for (y in 0 until rows) {
                        val py = y * cellH
                        val rowOffset = y * cols
                        for (x in 0 until cols) {
                            val px = x * cellW
                            val isOn = frame[rowOffset + x]
                            if (isOn) {
                                drawRect(
                                    color = shadowColor,
                                    topLeft = Offset(px + shadowOffset, py + shadowOffset),
                                    size = Size(pixelW, pixelH),
                                )
                                drawRect(
                                    color = inkColor,
                                    topLeft = Offset(px, py),
                                    size = Size(pixelW, pixelH),
                                )
                            } else {
                                drawRect(
                                    color = offPixelColor,
                                    topLeft = Offset(px, py),
                                    size = Size(pixelW, pixelH),
                                )
                            }
                        }
                    }
                }
            }

            LcdIconBar(
                items = bottomActions,
                selectedAction = if (state.screenMode == ScreenMode.HOME) state.selectedMenu else null,
                inkColor = inkColor,
                offColor = offPixelColor,
                onSelect = onSelectMenuIcon,
            )

            // Native LCD pixel divider line (fuses the sub-ticker directly into the LCD glass)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .padding(horizontal = 2.dp),
            ) {
                val dot = 3.dp.toPx()
                val step = 5.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawRect(
                        color = inkColor.copy(alpha = 0.35f),
                        topLeft = Offset(x, 0f),
                        size = Size(dot, size.height),
                    )
                    x += step
                }
            }

            // Native monochrome LCD status footer (same olive liquid-crystal ink, zero external UI box)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "G${state.generation} ${state.species.displayName}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.4.sp,
                        color = inkColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LcdMicroMeter(
                            label = "H",
                            percent = state.hunger,
                            inkColor = inkColor,
                            offColor = offPixelColor,
                        )
                        LcdMicroMeter(
                            label = "M",
                            percent = state.happiness,
                            inkColor = inkColor,
                            offColor = offPixelColor,
                        )
                        LcdMicroMeter(
                            label = "E",
                            percent = state.energy,
                            inkColor = inkColor,
                            offColor = offPixelColor,
                        )
                    }
                }

                Text(
                    text = state.statusBanner.uppercase(),
                    fontSize = 9.5.sp,
                    lineHeight = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.4.sp,
                    color = inkColor.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LcdMicroMeter(
    label: String,
    percent: Int,
    inkColor: Color,
    offColor: Color,
) {
    val filledSegments = ((percent.coerceIn(0, 100) + 12) / 25).coerceIn(0, 4)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = inkColor.copy(alpha = 0.8f),
        )
        Canvas(modifier = Modifier.size(width = 19.dp, height = 7.dp)) {
            val segCount = 4
            val gap = 1.5.dp.toPx()
            val segW = (size.width - gap * (segCount - 1)) / segCount
            for (i in 0 until segCount) {
                val x = i * (segW + gap)
                val lit = i < filledSegments
                drawRect(
                    color = if (lit) inkColor else offColor,
                    topLeft = Offset(x, 0f),
                    size = Size(segW, size.height),
                )
            }
        }
    }
}

@Composable
private fun LcdIconBar(
    items: List<Pair<MenuAction, List<String>>>,
    selectedAction: MenuAction?,
    inkColor: Color,
    offColor: Color,
    onSelect: (MenuAction) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { (action, sprite) ->
            val isSelected = action == selectedAction
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isSelected) inkColor.copy(alpha = 0.14f) else Color.Transparent)
                    .border(
                        width = if (isSelected) 1.2.dp else 0.dp,
                        color = if (isSelected) inkColor.copy(alpha = 0.85f) else Color.Transparent,
                        shape = RoundedCornerShape(3.dp),
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(action) }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center,
            ) {
                PixelIconSprite(
                    sprite = sprite,
                    color = if (isSelected) inkColor else inkColor.copy(alpha = 0.28f),
                    offColor = offColor.copy(alpha = 0.28f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun PixelIconSprite(
    sprite: List<String>,
    color: Color,
    offColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val rows = sprite.size
        val cols = sprite.firstOrNull()?.length ?: return@Canvas
        val cellW = size.width / cols
        val cellH = size.height / rows
        val gap = (cellW * 0.14f).coerceAtLeast(0.4f)
        for (y in 0 until rows) {
            val row = sprite[y]
            for (x in 0 until cols) {
                val lit = row[x] == '#'
                drawRect(
                    color = if (lit) color else offColor,
                    topLeft = Offset(x * cellW, y * cellH),
                    size = Size((cellW - gap).coerceAtLeast(0.8f), (cellH - gap).coerceAtLeast(0.8f)),
                )
            }
        }
    }
}
