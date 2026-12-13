package uz.kidsbase.animalsound

import androidx.compose.ui.window.ComposeUIViewController
import uz.kidsbase.animalsound.di.initKoin

private var koinStarted = false

fun MainViewController() = ComposeUIViewController(
    configure = {
        if (!koinStarted) {
            koinStarted = true
            initKoin()
        }
    },
) { App() }
