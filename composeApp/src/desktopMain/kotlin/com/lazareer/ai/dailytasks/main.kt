package com.lazareer.ai.dailytasks

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.lazareer.ai.dailytasks.di.initKoin
import com.lazareer.ai.dailytasks.presentation.TaskBoardState
import com.lazareer.ai.dailytasks.presentation.TaskBoardViewModel
import com.lazareer.ai.dailytasks.ui.components.TaskBoardScreen
import org.koin.mp.KoinPlatform.getKoin

fun main() = application {
    initKoin() // Koin initialization
    val koin = getKoin()

    Window(
        onCloseRequest = ::exitApplication,
        title = "daily-tasks-ai",
    ) {
//        val viewModel = remember { koin.get<TaskBoardViewModel>() }
//        val state by viewModel.state.collectAsState()

        MaterialTheme {
            App()
        }
    }
}