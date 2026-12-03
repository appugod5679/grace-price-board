package com.grace.manager

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.grace.manager.data.ItemStore

/**
 * Applies the saved light/dark preference before the first Activity is created,
 * so the board opens in the right theme without a flash.
 */
class GraceApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(ItemStore(this).savedNightMode())
    }
}
