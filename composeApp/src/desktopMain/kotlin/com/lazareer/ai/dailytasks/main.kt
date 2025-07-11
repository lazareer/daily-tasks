package com.lazareer.ai.dailytasks

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "daily-tasks-ai",
    ) {
        App()
    }
}