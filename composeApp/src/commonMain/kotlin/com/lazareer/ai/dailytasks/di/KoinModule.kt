package com.lazareer.ai.dailytasks.di

import com.lazareer.ai.dailytasks.data.remote.ApiClient
import com.lazareer.ai.dailytasks.data.remote.FakeTaskApi
import com.lazareer.ai.dailytasks.data.remote.createMockEngine
import com.lazareer.ai.dailytasks.data.repository.TaskRepositoryImpl
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import com.lazareer.ai.dailytasks.domain.usecase.AddTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.DeleteTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.EditTaskUseCase
import com.lazareer.ai.dailytasks.domain.usecase.GetTasksUseCase
import com.lazareer.ai.dailytasks.domain.usecase.UpdateTaskStatusUseCase
import com.lazareer.ai.dailytasks.presentation.TaskBoardViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

// Module defining dependencies for the data layer
val dataModule = module {
    // We define that when TaskRepository is requested, Koin should create
    // and provide a single instance (singleton) of TaskRepositoryImpl.
    singleOf(::TaskRepositoryImpl) bind TaskRepository::class
    singleOf(::FakeTaskApi)
    single<HttpClientEngine> { createMockEngine() }
    singleOf(::ApiClient)
    single<HttpClient> { get<ApiClient>().client }
}

// Module defining dependencies for the domain layer (use cases)
val domainModule = module {
    // We define how to create each UseCase. Koin will automatically
    // provide the required dependency (TaskRepository), as it knows how to create it from dataModule.
    singleOf(::AddTaskUseCase)
    singleOf(::DeleteTaskUseCase)
    singleOf(::EditTaskUseCase)
    singleOf(::GetTasksUseCase)
    singleOf(::UpdateTaskStatusUseCase)
    // TODO: Add definitions for AddTaskUseCase, UpdateTaskUseCase etc. here.
    // np. singleOf(::AddTaskUseCase)
}

// New module for presentation layer
val presentationModule = module {
    factoryOf(::TaskBoardViewModel)
}

// List of all modules to be used in the application
val sharedModules = listOf(dataModule, domainModule, presentationModule)