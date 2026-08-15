package com.myapplication

import MainView
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import data.PlatformSettings
import data.SessionManager

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize SessionManager with Android context for SharedPreferences
        SessionManager.init(PlatformSettings(this))

        setContent {
            MainView()
        }
    }
}