package com.pipets.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pipets.app.model.MenuAction
import com.pipets.app.model.PetSpecies
import com.pipets.app.model.PetState
import com.pipets.app.model.ShellTheme

@Composable
fun PipetsApp(
    state: PetState,
    onButtonA: () -> Unit,
    onButtonB: () -> Unit,
    onButtonC: () -> Unit,
    onSelectMenuIcon: (MenuAction) -> Unit,
    onTapScreen: () -> Unit,
    onToggleShellTheme: () -> Unit,
    onToggleSound: () -> Unit,
) {
    HandheldDevice(
        state = state,
        onButtonA = onButtonA,
        onButtonB = onButtonB,
        onButtonC = onButtonC,
        onSelectMenuIcon = onSelectMenuIcon,
        onTapScreen = onTapScreen,
        onToggleShellTheme = onToggleShellTheme,
        onToggleSound = onToggleSound,
    )
}

@Preview(showSystemUi = true)
@Composable
private fun PipetsAppCreamPreview() {
    PipetsApp(
        state = PetState(
            species = PetSpecies.CUBOO,
            shellTheme = ShellTheme.CREAM_CLASSIC,
            discoveredIds = setOf(PetSpecies.CUBOO.id),
            statusBanner = "咔嚓！孵化出了奇奇怪怪的【方糖小幽灵】！",
        ),
        onButtonA = {},
        onButtonB = {},
        onButtonC = {},
        onSelectMenuIcon = {},
        onTapScreen = {},
        onToggleShellTheme = {},
        onToggleSound = {},
    )
}

@Preview(showSystemUi = true)
@Composable
private fun PipetsAppSakuraPreview() {
    PipetsApp(
        state = PetState(
            species = PetSpecies.RAMEN_OCTO,
            shellTheme = ShellTheme.SAKURA_PIXEL,
            discoveredIds = setOf(PetSpecies.BLOOP.id, PetSpecies.CACTOPUS.id, PetSpecies.RAMEN_OCTO.id),
            poopCount = 1,
            statusBanner = "【拉面章鱼王】正在像素拉面碗里悠闲地晃动触手！",
        ),
        onButtonA = {},
        onButtonB = {},
        onButtonC = {},
        onSelectMenuIcon = {},
        onTapScreen = {},
        onToggleShellTheme = {},
        onToggleSound = {},
    )
}
