package com.example.core.feature.character.di

import androidx.room.Room
import com.example.core.feature.character.data.local.room.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "rick_and_morty.db"
        ).fallbackToDestructiveMigration(true).build()
    }

    single { get<AppDatabase>().characterDao() }
}
