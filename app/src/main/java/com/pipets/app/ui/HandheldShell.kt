package com.pipets.app.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pipets.app.model.MenuAction
import com.pipets.app.model.PetSpecies
import com.pipets.app.model.PetState
import com.pipets.app.model.ScreenMode

/**
 * Full-bleed physical retro pocket-pet handheld faceplate.
 * No floating web cards or SaaS pill overlays — the entire phone screen IS the device.
 */
@Composable
fun HandheldDevice(
    state: PetState,
    onButtonA: () -> Unit,
    onButtonB: () -> Unit,
    onButtonC: () -> Unit,
    onSelectMenuIcon: (MenuAction) -> Unit,
    onTapScreen: () -> Unit,
    onToggleShellTheme: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = state.shellTheme
    val shellTop = Color(theme.shellTopHex)
    val shellBottom = Color(theme.shellBottomHex)
    val bezelColor = Color(theme.bezelHex)
    val accentColor = Color(theme.accentHex)
    val buttonColor = Color(theme.buttonHex)
    val buttonTextColor = Color(theme.buttonTextHex)

    val isLightShell = shellTop.luminance() > 0.45f
    val engraveColor = if (isLightShell) Color(0xFF423D36) else Color(0xFFE6ECDF)
    val grooveDark = Color(0x2E000000)
    val grooveLight = if (isLightShell) Color(0x66FFFFFF) else Color(0x28FFFFFF)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(shellTop, shellBottom))),
    ) {
        // Molded ABS plastic edge bevels, subtle tactile surface seams & side grip ribs
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle side curvature shading (gives the phone a rounded physical toy body feel)
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0x26000000),
                        Color(0x0AFFFFFF),
                        Color.Transparent,
                        Color(0x0AFFFFFF),
                        Color(0x2A000000),
                    ),
                ),
            )
            // Top subtle specular rim highlight
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x22FFFFFF), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.08f,
                ),
            )
            // Bottom subtle curvature shadow
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0x26000000)),
                    startY = size.height * 0.90f,
                    endY = size.height,
                ),
            )

            // Classic Game Boy-style upper horizontal molded housing seam
            val seamY = size.height * 0.095f
            drawLine(
                color = grooveDark,
                start = Offset(0f, seamY),
                end = Offset(size.width, seamY),
                strokeWidth = 2.5f,
            )
            drawLine(
                color = grooveLight,
                start = Offset(0f, seamY + 2.5f),
                end = Offset(size.width, seamY + 2.5f),
                strokeWidth = 2f,
            )
            // Short vertical notches from top into seam (left & right)
            val leftNotchX = size.width * 0.10f
            val rightNotchX = size.width * 0.90f
            listOf(leftNotchX, rightNotchX).forEach { nx ->
                drawLine(
                    color = grooveDark,
                    start = Offset(nx, 0f),
                    end = Offset(nx, seamY),
                    strokeWidth = 2.5f,
                )
                drawLine(
                    color = grooveLight,
                    start = Offset(nx + 2.5f, 0f),
                    end = Offset(nx + 2.5f, seamY),
                    strokeWidth = 2f,
                )
            }

            // Bottom-right diagonal molded speaker grille slits (authentic DMG-01 angle)
            val grilleOriginX = size.width * 0.75f
            val grilleOriginY = size.height * 0.895f
            withTransform({
                rotate(degrees = -26f, pivot = Offset(grilleOriginX + 45f, grilleOriginY + 26f))
            }) {
                for (i in 0 until 6) {
                    val sx = grilleOriginX + i * 22f
                    drawRoundRect(
                        color = Color(0x45000000),
                        topLeft = Offset(sx, grilleOriginY),
                        size = Size(9f, 54f),
                        cornerRadius = CornerRadius(4.5f, 4.5f),
                    )
                    drawRoundRect(
                        color = grooveLight,
                        topLeft = Offset(sx + 2f, grilleOriginY + 2f),
                        size = Size(2.5f, 48f),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                }
            }
        }

        // Foreground Hardware Components
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // 1. Top Molded Branding Strip (above seam)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Tiny molded lanyard notch indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    val ledLit = state.needsAttention && (state.animTick % 2 == 0)
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                if (ledLit) {
                                    Brush.radialGradient(listOf(Color(0xFFFF6B5B), Color(0xFFD61F1F)))
                                } else {
                                    Brush.radialGradient(listOf(Color(0xFF4A3333), Color(0xFF241A1A)))
                                },
                            )
                            .border(1.dp, grooveDark, CircleShape),
                    )
                    Text(
                        text = if (state.needsAttention) "CALL" else "POWER",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp,
                        color = engraveColor.copy(alpha = 0.65f),
                    )
                }

                // Embossed PiPetS Hardware Badge
                Text(
                    text = "PiPetS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 3.sp,
                    color = accentColor,
                )

                Text(
                    text = "PP-01",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp,
                    color = engraveColor.copy(alpha = 0.55f),
                )
            }

            // 2. Sculpted Acrylic Screen Lens Assembly (with built-in sub-readout strip)
            val lensShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 42.dp, // Classic Game Boy asymmetric bottom-right curved lens!
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, lensShape, ambientColor = Color.Black, spotColor = Color.Black)
                    .clip(lensShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                bezelColor.copy(alpha = 0.96f),
                                bezelColor,
                            ),
                        ),
                    )
                    .border(2.dp, Color(0x45000000), lensShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Silkscreen header printed on the acrylic screen bezel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(accentColor.copy(alpha = 0.85f)),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0xFF4C6EA8).copy(alpha = 0.75f)),
                            )
                        }

                        Text(
                            text = "DOT MATRIX · DEX ${state.discoveredIds.size}/${PetSpecies.collectibleSpecies.size}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.6.sp,
                            color = Color(0xFFD6DCE2).copy(alpha = 0.85f),
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { onSelectMenuIcon(MenuAction.DEX) },
                        )

                        Column(
                            modifier = Modifier.width(24.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(accentColor.copy(alpha = 0.85f)),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0xFF4C6EA8).copy(alpha = 0.75f)),
                            )
                        }
                    }

                    // Recessed Olive Dot-Matrix LCD Panel
                    LcdScreen(
                        state = state,
                        onSelectMenuIcon = onSelectMenuIcon,
                        onTapCanvas = onTapScreen,
                    )

                    // Minimalist hardware silkscreen mark on lower acrylic bezel (like classic DMG-01)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp, end = 22.dp, top = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "PiPetS  POCKET",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.6.sp,
                            color = Color(0xFFD6DCE2).copy(alpha = 0.52f),
                        )
                        Text(
                            text = "48×32 LCD",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFFD6DCE2).copy(alpha = 0.38f),
                        )
                    }
                }
            }

            // 3. Engraved Mode Hint right below lens
            Text(
                text = when (state.screenMode) {
                    ScreenMode.HOME -> "PIXEL PET SIMULATOR · ${state.species.stage.label}"
                    ScreenMode.FEED_MENU -> "A:SWITCH · B:FEED · C:BACK"
                    ScreenMode.MINI_GAME -> "A:LEFT · B:RIGHT · C:EXIT"
                    ScreenMode.STATS -> "A/B:PAGE · C:BACK"
                    ScreenMode.DEX -> "A:PREV · B:NEXT · C:BACK"
                    ScreenMode.CARE_MENU -> "A:NEXT · B:SELECT · C:BACK"
                },
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.9.sp,
                color = engraveColor.copy(alpha = 0.65f),
            )

            // 4. Classic Curved 3-Button Physical Controls (A / B / C)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top,
            ) {
                SculptedRubberButton(
                    keyLabel = "A",
                    caption = when (state.screenMode) {
                        ScreenMode.MINI_GAME -> "LEFT"
                        ScreenMode.DEX -> "PREV"
                        else -> "SELECT"
                    },
                    buttonColor = buttonColor,
                    textColor = buttonTextColor,
                    engraveColor = engraveColor,
                    onClick = onButtonA,
                )

                SculptedRubberButton(
                    keyLabel = "B",
                    caption = when (state.screenMode) {
                        ScreenMode.MINI_GAME -> "RIGHT"
                        ScreenMode.DEX -> "NEXT"
                        else -> "CONFIRM"
                    },
                    buttonColor = buttonColor,
                    textColor = buttonTextColor,
                    engraveColor = engraveColor,
                    onClick = onButtonB,
                    modifier = Modifier.padding(top = 22.dp),
                )

                SculptedRubberButton(
                    keyLabel = "C",
                    caption = if (state.screenMode == ScreenMode.HOME) "PET" else "BACK",
                    buttonColor = buttonColor,
                    textColor = buttonTextColor,
                    engraveColor = engraveColor,
                    onClick = onButtonC,
                )
            }

            // 5. Game Boy-style Tilted Recessed Hardware Micro-Buttons (THEME & SOUND)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 64.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HardwarePillSwitch(
                    label = "SHELL · ${theme.displayName}",
                    activeDot = true,
                    dotColor = accentColor,
                    engraveColor = engraveColor,
                    onClick = onToggleShellTheme,
                )

                Spacer(modifier = Modifier.width(28.dp))

                HardwarePillSwitch(
                    label = if (state.soundEnabled) "SOUND · ON" else "SOUND · OFF",
                    activeDot = state.soundEnabled,
                    dotColor = Color(0xFF63D471),
                    engraveColor = engraveColor,
                    onClick = onToggleSound,
                )
            }
        }
    }
}

@Composable
private fun SculptedRubberButton(
    keyLabel: String,
    caption: String,
    buttonColor: Color,
    textColor: Color,
    engraveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressTravel by animateDpAsState(
        targetValue = if (pressed) 3.5.dp else 0.dp,
        label = "rubberPressTravel",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Recessed molded circular socket well in the plastic casing
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x3D000000),
                            Color(0x14000000),
                            Color(0x30FFFFFF),
                        ),
                    ),
                )
                .padding(5.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Cast shadow underneath button skirt
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .offset(y = 2.dp)
                    .clip(CircleShape)
                    .background(Color(0x55000000)),
            )

            // Tactile dome rubber button cap
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .offset(y = pressTravel - 1.dp)
                    .shadow(if (pressed) 1.dp else 6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                buttonColor,
                                buttonColor.copy(alpha = 0.84f),
                            ),
                        ),
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color(0x70FFFFFF), Color(0x35000000)),
                        ),
                        shape = CircleShape,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    },
                contentAlignment = Alignment.Center,
            ) {
                // Soft upper concave specular highlight
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0x28FFFFFF),
                                    Color.Transparent,
                                ),
                                center = Offset(22f, 18f),
                                radius = 64f,
                            ),
                        ),
                )
                Text(
                    text = keyLabel,
                    color = textColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                )
            }
        }

        Text(
            text = caption,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp,
            color = engraveColor.copy(alpha = 0.78f),
        )
    }
}

@Composable
private fun HardwarePillSwitch(
    label: String,
    activeDot: Boolean,
    dotColor: Color,
    engraveColor: Color,
    onClick: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val travel by animateDpAsState(if (pressed) 1.5.dp else 0.dp, label = "pillPress")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Tilted recessed rubber pill button (iconic Game Boy SELECT/START vibe)
        Box(
            modifier = Modifier
                .rotate(-14f)
                .width(58.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0x38000000))
                .padding(2.dp)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                ) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = travel)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF6B6E75), Color(0xFF474A50)),
                        ),
                    )
                    .border(1.dp, Color(0x35FFFFFF), RoundedCornerShape(7.dp))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (activeDot) dotColor else Color(0xFF2B2D30)),
                )
            }
        }

        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.4.sp,
            color = engraveColor.copy(alpha = 0.68f),
        )
    }
}
