package com.lazareer.ai.dailytasks.di

import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.lazareer.ai.dailytasks.data.local.booleanAdapter
import com.lazareer.ai.dailytasks.data.local.statusAdapter
import com.lazareer.ai.dailytasks.database.AppDatabase
import com.lazareer.ai.dailytasks.database.TaskEntity
import org.koin.dsl.module

actual val platformModule = module {
    single {
        val driver = AndroidSqliteDriver(AppDatabase.Schema, get(), "tasks.db")
        AppDatabase(
            driver = driver,
            TaskEntityAdapter = TaskEntity.Adapter(
                statusAdapter = statusAdapter,
                isDirtyAdapter = booleanAdapter,
                isDeletedAdapter = booleanAdapter,
            )
        )
    }
}