package com.pipets.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pipets.app.ui.PipetsApp
import com.pipets.app.viewmodel.PetViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            val isLightShell = Color(state.shellTheme.shellTopHex).luminance() > 0.45f

            LaunchedEffect(isLightShell) {
                val style = if (isLightShell) {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                } else {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = style,
                    navigationBarStyle = style,
                )
            }

            PipetsApp(
                state = state,
                onButtonA = viewModel::onButtonA,
                onButtonB = viewModel::onButtonB,
                onButtonC = viewModel::onButtonC,
                onSelectMenuIcon = viewModel::onSelectMenuIcon,
                onTapScreen = viewModel::onTapScreen,
                onToggleShellTheme = viewModel::onToggleShellTheme,
                onToggleSound = viewModel::onToggleSound,
            )
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.persistNow()
    }
}
