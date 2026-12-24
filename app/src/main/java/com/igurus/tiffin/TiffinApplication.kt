package com.igurus.tiffin

import android.app.Application
import com.igurus.tiffin.core.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class TiffinApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@TiffinApplication)
            modules(appModule)
        }
    }
}
