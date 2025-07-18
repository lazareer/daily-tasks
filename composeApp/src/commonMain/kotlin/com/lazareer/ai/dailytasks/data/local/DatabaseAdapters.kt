package com.lazareer.ai.dailytasks.data.local

import app.cash.sqldelight.ColumnAdapter
import com.lazareer.ai.dailytasks.domain.model.TaskStatus

typealias BooleanFlag = Boolean

val statusAdapter = object : ColumnAdapter<TaskStatus, String> {
    override fun decode(databaseValue: String): TaskStatus = TaskStatus.valueOf(databaseValue)
    override fun encode(value: TaskStatus): String = value.name
}

val booleanAdapter = object : ColumnAdapter<BooleanFlag, Long> {
    override fun decode(databaseValue: Long): BooleanFlag = databaseValue != 0L
    override fun encode(value: BooleanFlag): Long = if (value) 1L else 0L
}