package com.lazareer.ai.dailytasks

import android.app.Application
import com.lazareer.ai.dailytasks.di.initKoin

class DailyTasksApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
//        {
//            androidLogger()
//            androidContext(this@TaskManagerApp)
//        } // Koin initialization
    }
}