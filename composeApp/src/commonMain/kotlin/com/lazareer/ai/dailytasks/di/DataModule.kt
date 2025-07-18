package com.lazareer.ai.dailytasks.di

import com.lazareer.ai.dailytasks.data.local.statusAdapter
import com.lazareer.ai.dailytasks.data.remote.ApiClient
import com.lazareer.ai.dailytasks.data.remote.createMockEngine
import com.lazareer.ai.dailytasks.data.repository.TaskRepositoryImpl
import com.lazareer.ai.dailytasks.database.AppDatabase
import com.lazareer.ai.dailytasks.database.TaskEntity
import com.lazareer.ai.dailytasks.domain.repository.TaskRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import org.koin.dsl.module

val dataModule = module {
    // --- Network Dependencies ---
    single<HttpClientEngine> { createMockEngine() }
    single { ApiClient(get()) }
    single<HttpClient> { get<ApiClient>().client }

    // --- Repository Dependencies ---

    single<TaskRepository> {
        TaskRepositoryImpl(
            client = get(),
            database = get(),
        )
    }
}