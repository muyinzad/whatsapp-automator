package com.waautomator.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WhatsAppAutomatorApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Initialize services
    }
}
