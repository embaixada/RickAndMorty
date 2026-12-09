package com.example.rickandmorty.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.rickandmorty.feature.characters.presentation.screen.CharacterDetailScreen
import com.example.rickandmorty.feature.characters.presentation.screen.CharacterListScreen
import com.example.rickandmorty.feature.characters.presentation.screen.FavoriteListScreen

@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "character_list") {
        composable("character_list") {
            CharacterListScreen(
                onCharacterClick = { characterId ->
                    navController.navigate("character_detail/$characterId")
                },
                onFavoritesClick = {
                    navController.navigate("favorites")
                }
            )
        }
        composable(
            route = "character_detail/{characterId}",
            arguments = listOf(
                navArgument("characterId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val characterId = backStackEntry.arguments?.getInt("characterId") ?: return@composable
            CharacterDetailScreen(
                characterId = characterId,
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable("favorites") {
            FavoriteListScreen(
                onNavigateBack = { navController.navigateUp() },
                onCharacterClick = { characterId ->
                    navController.navigate("character_detail/$characterId")
                }
            )
        }
    }
}