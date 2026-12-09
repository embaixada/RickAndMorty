package com.example.rickandmorty

import android.app.Application
import com.example.core.feature.character.di.databaseModule
import com.example.rickandmorty.di.characterModule
import com.example.rickandmorty.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(networkModule, databaseModule, characterModule)
        }
    }
}