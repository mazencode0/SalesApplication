package com.ghostev.salesapp

import android.app.Application
import java.util.Locale

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val config = resources.configuration
        config.setLocale(Locale("en"))
        resources.updateConfiguration(config, resources.displayMetrics)
    }
}