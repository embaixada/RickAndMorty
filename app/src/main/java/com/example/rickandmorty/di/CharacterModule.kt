package com.example.rickandmorty.di

import com.example.core.feature.character.data.local.FavoriteLocalDataSourceImpl
import com.example.core.feature.character.data.local.IFavoriteLocalDataSource
import com.example.core.feature.character.data.repository.CharacterRepositoryImpl
import com.example.core.feature.character.data.repository.FavoriteRepositoryImpl
import com.example.core.feature.character.domain.repository.ICharacterRepository
import com.example.core.feature.character.domain.repository.IFavoriteRepository
import com.example.core.feature.character.domain.usecase.GetCharacterByIdUseCase
import com.example.core.feature.character.domain.usecase.GetCharactersUseCase
import com.example.rickandmorty.feature.characters.presentation.CharacterDetailViewModel
import com.example.rickandmorty.feature.characters.presentation.CharacterListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val characterModule = module {

    // Local Data Source
    single<IFavoriteLocalDataSource> {
        FavoriteLocalDataSourceImpl(
            androidContext()
        )
    }
    // Referente ao Repository
    single<ICharacterRepository> {
        CharacterRepositoryImpl(
            api = get(),
            characterDao = get()
        )
    }
    single<IFavoriteRepository> {
        FavoriteRepositoryImpl(
            get()
        )
    }

    // Referente ao  UseCase
    factory {
        GetCharactersUseCase(
            get()
        )
    }
    factory {
        GetCharacterByIdUseCase(
            get()
        )
    }

    // ViewModel
    viewModel { CharacterListViewModel(get(), get()) }
    viewModel { CharacterDetailViewModel(get(), get()) }
}