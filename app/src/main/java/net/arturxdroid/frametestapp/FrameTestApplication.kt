package net.arturxdroid.frametestapp

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import net.arturxdroid.frametestapp.di.appModules

class FrameTestApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Start Koin
        startKoin {
            androidLogger()
            androidContext(this@FrameTestApplication)
            modules(appModules)
        }
    }
}
