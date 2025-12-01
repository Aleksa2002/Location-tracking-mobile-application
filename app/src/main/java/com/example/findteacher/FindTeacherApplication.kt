package com.example.findteacher

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi

class FindTeacherApplication: Application() {
    lateinit var container: AppContainer

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer()
    }
}