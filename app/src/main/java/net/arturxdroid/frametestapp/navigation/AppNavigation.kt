package net.arturxdroid.frametestapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import net.arturxdroid.frametestapp.data.FavoritesDataSource
import net.arturxdroid.frametestapp.data.MediaContent
import net.arturxdroid.frametestapp.data.MediaRepository
import net.arturxdroid.frametestapp.ui.screens.CatalogScreen
import net.arturxdroid.frametestapp.ui.screens.DetailScreen
import net.arturxdroid.frametestapp.ui.screens.HomeScreen
import net.arturxdroid.frametestapp.ui.screens.PlayerScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Catalog : Screen("catalog")
    object Detail : Screen("detail/{mediaId}") {
        fun createRoute(mediaId: Int) = "detail/$mediaId"
    }
    object Player : Screen("player/{mediaId}") {
        fun createRoute(mediaId: Int) = "player/$mediaId"
    }
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val favoritesDataSource = FavoritesDataSource(context)
    val repository = MediaRepository(favoritesDataSource)
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onMediaClick = { mediaContent ->
                    navController.navigate(Screen.Detail.createRoute(mediaContent.id))
                },
                onNavigateToCatalog = {
                    navController.navigate(Screen.Catalog.route)
                }
            )
        }
        
        composable(Screen.Catalog.route) {
            CatalogScreen(
                onMediaClick = { mediaContent ->
                    navController.navigate(Screen.Detail.createRoute(mediaContent.id))
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Detail.route) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getString("mediaId")?.toIntOrNull()
            
            if (mediaId != null) {
                DetailScreen(
                    mediaId = mediaId,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onWatchClick = {
                        navController.navigate(Screen.Player.createRoute(mediaId))
                    }
                )
            }
        }
        
        composable(Screen.Player.route) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getString("mediaId")?.toIntOrNull()
            val mediaContent = mediaId?.let { repository.getMediaById(it) }
            
            if (mediaContent != null) {
                PlayerScreen(
                    mediaContent = mediaContent,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
