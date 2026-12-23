package com.selah.bible

import android.app.Application
import com.selah.bible.di.AppContainer

class SelahApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
