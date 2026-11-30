package com.mangareader.app

import android.app.Application
import com.mangareader.app.data.feedback.CrashLog
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MadoeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
    }
}
