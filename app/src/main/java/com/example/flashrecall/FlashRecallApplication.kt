package com.example.flashrecall

import android.app.Application
import com.example.flashrecall.util.CrashHandler

class FlashRecallApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Thread.setDefaultUncaughtExceptionHandler(CrashHandler(this))
    }
}
