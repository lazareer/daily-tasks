package com.lazareer.ai.dailytasks

import androidx.compose.runtime.Composable
import com.lazareer.ai.dailytasks.presentation.TaskBoardViewModel
import com.lazareer.ai.dailytasks.ui.components.TaskBoardScreen
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.koinInject

@Composable
@Preview
fun App() {
    val viewModel: TaskBoardViewModel = koinInject()
    TaskBoardScreen(viewModel = viewModel)
}