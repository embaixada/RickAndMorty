package com.example.rickandmorty.di

import com.example.rickandmorty.BuildConfig
import com.example.rickandmorty.feature.characters.data.local.FavoriteLocalDataSourceImpl
import com.example.rickandmorty.feature.characters.data.local.IFavoriteLocalDataSource
import com.example.rickandmorty.feature.characters.data.remote.RickAndMortyApi
import com.example.rickandmorty.feature.characters.data.repository.CharacterRepositoryImpl
import com.example.rickandmorty.feature.characters.data.repository.FavoriteRepositoryImpl
import com.example.rickandmorty.feature.characters.domain.repository.ICharacterRepository
import com.example.rickandmorty.feature.characters.domain.repository.IFavoriteRepository
import com.example.rickandmorty.feature.characters.domain.usecase.GetCharacterByIdUseCase
import com.example.rickandmorty.feature.characters.domain.usecase.GetCharactersUseCase
import com.example.rickandmorty.feature.characters.presentation.CharacterDetailViewModel
import com.example.rickandmorty.feature.characters.presentation.CharacterListViewModel
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

val appModule = module {
    // Referente ao Network
    single {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    }

    single {
        val json = Json { ignoreUnknownKeys = true }
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(get())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    single {
        get<Retrofit>().create(RickAndMortyApi::class.java)
    }

    // Local Data Source
    single<IFavoriteLocalDataSource> { FavoriteLocalDataSourceImpl(androidContext()) }
    // Referente ao Repository
    single<ICharacterRepository> { CharacterRepositoryImpl(get()) }
    single<IFavoriteRepository> { FavoriteRepositoryImpl(get()) }

    // Referente ao  UseCase
    factory { GetCharactersUseCase(get()) }
    factory { GetCharacterByIdUseCase(get()) }

    // ViewModel
    viewModel { CharacterListViewModel(get(), get()) }
    viewModel { CharacterDetailViewModel(get(), get()) }
}