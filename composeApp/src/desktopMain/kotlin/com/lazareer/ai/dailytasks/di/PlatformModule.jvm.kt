package com.lazareer.ai.dailytasks.di

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.lazareer.ai.dailytasks.data.local.booleanAdapter
import com.lazareer.ai.dailytasks.data.local.statusAdapter
import com.lazareer.ai.dailytasks.database.AppDatabase
import com.lazareer.ai.dailytasks.database.TaskEntity
import org.koin.dsl.module
import java.io.File

actual val platformModule = module {
    single {
        val dbName = "tasks.db"
        val dbFile = File(dbName)
        val needsCreation = !dbFile.exists()

        val driver = JdbcSqliteDriver("jdbc:sqlite:$dbName")

        if (needsCreation) {
            // Create the schema only if the database file does not exist.
            AppDatabase.Schema.create(driver)
        }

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