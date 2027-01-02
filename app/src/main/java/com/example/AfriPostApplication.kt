package com.example

import android.app.Application
import com.example.data.local.AfriPostDatabase
import com.example.data.local.AfriPostPreferences
import com.example.social.SocialBridge

class AfriPostApplication : Application() {
    lateinit var database: AfriPostDatabase
        private set
    lateinit var preferences: AfriPostPreferences
        private set
    lateinit var socialBridge: SocialBridge
        private set

    override fun onCreate() {
        super.onCreate()
        database = AfriPostDatabase.getInstance(this)
        preferences = AfriPostPreferences(this)
        socialBridge = SocialBridge(this)
    }
}
