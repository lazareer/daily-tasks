package com.lazareer.ai.dailytasks

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.lazareer.ai.dailytasks.di.initKoin

fun main() = application {
    initKoin() // Koin initialization

    Window(
        onCloseRequest = ::exitApplication,
        title = "daily-tasks-ai",
    ) {
        MaterialTheme {
            App()
        }
    }
}