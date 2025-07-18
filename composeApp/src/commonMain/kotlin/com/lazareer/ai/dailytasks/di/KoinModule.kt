package com.lazareer.ai.dailytasks.di

import com.lazareer.ai.dailytasks.domain.usecase.AddTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.DeleteTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.EditTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.GetTasksUseCase
import com.lazareer.ai.dailytasks.domain.usecase.SyncTasksUseCase
import com.lazareer.ai.dailytasks.domain.usecase.UpdateTaskStatusUseCase
import com.lazareer.ai.dailytasks.presentation.TaskBoardViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

// Module defining dependencies for the domain layer (use cases)
val domainModule = module {
    // We define how to create each UseCase. Koin will automatically
    // provide the required dependency (TaskRepository), as it knows how to create it from dataModule.
    singleOf(::AddTaskUseCase)
    singleOf(::DeleteTaskUseCase)
    singleOf(::EditTaskUseCase)
    singleOf(::GetTasksUseCase)
    singleOf(::SyncTasksUseCase)
    singleOf(::UpdateTaskStatusUseCase)
}

// New module for presentation layer
val presentationModule = module {
    factoryOf(::TaskBoardViewModel)
}

// List of all modules to be used in the application
val sharedModules = listOf(dataModule, domainModule, presentationModule, platformModule)