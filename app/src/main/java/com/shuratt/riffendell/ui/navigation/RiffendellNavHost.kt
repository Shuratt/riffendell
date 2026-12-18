package com.shuratt.riffendell.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shuratt.riffendell.ui.home.HomeScreen
import com.shuratt.riffendell.ui.sheet.SheetScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class SheetRoute(val songId: Long)

@Composable
fun RiffendellNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen(
                onOpenSheet = { songId ->
                    navController.navigate(SheetRoute(songId))
                },
            )
        }
        composable<SheetRoute> {
            SheetScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
