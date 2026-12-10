package com.movietime.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.movietime.app.screens.AboutScreen
import com.movietime.app.screens.AnimeScreen
import com.movietime.app.screens.HomeScreen
import com.movietime.app.screens.MoviesScreen
import com.movietime.app.screens.NotificationsScreen
import com.movietime.app.screens.SearchScreen
import com.movietime.app.screens.SeriesScreen
import com.movietime.app.screens.SettingsScreen
import com.movietime.app.screens.SingleMovieScreen
import com.movietime.app.screens.SingleSeriesScreen
import com.movietime.app.screens.SplashScreen
import com.movietime.app.screens.FavoritesScreen
import com.movietime.app.screens.CountryScreen
import com.movietime.app.ui.anime.AnimeViewModel
import com.movietime.app.ui.home.HomeViewModel
import com.movietime.app.ui.movies.MoviesViewModel
import com.movietime.app.ui.search.SearchViewModel
import com.movietime.app.ui.series.SeriesViewModel
import com.movietime.app.ui.country.CountryViewModel
import com.movietime.app.ui.theme.ThemeSettings
import com.movietime.app.ui.theme.ThemeManager
import com.movietime.app.data.model.FontSettings // Add this import
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppNavigation(
    navController: NavHostController,
    onThemeSettingsChanged: (ThemeSettings) -> Unit = {},
    onFontSettingsChanged: (FontSettings) -> Unit = {}, // Add this parameter
    onLanguageChanged: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val themeManager = ThemeManager(context)
    val themeSettings = themeManager.loadThemeSettings()
    
    // Create ViewModels here to preserve their state across navigation
    val homeViewModel = viewModel<HomeViewModel>()
    val moviesViewModel = viewModel<MoviesViewModel>()
    val seriesViewModel = viewModel<SeriesViewModel>()
    val animeViewModel = viewModel<AnimeViewModel>()
    val searchViewModel = viewModel<SearchViewModel>()
    val countryViewModel = viewModel<CountryViewModel>()
    
    NavHost(
        navController = navController,
        startDestination = AppScreens.Splash.route
    ) {
        composable(route = AppScreens.Splash.route) {
            val isSystemInDarkMode = isSystemInDarkTheme()
            SplashScreen(
                onTimeout = {
                    navController.popBackStack()
                    navController.navigate(AppScreens.Home.route) {
                        // Prevent re-adding splash to back stack
                        launchSingleTop = true
                    }
                },
                backgroundColor = when (themeSettings.themeMode) {
                    com.movietime.app.ui.theme.ThemeMode.DARK -> {
                        androidx.compose.ui.graphics.Color(0xFF0B0B0F)
                    }
                    com.movietime.app.ui.theme.ThemeMode.LIGHT -> {
                        androidx.compose.ui.graphics.Color(0xFFFFFFFF)
                    }
                    com.movietime.app.ui.theme.ThemeMode.SYSTEM -> {
                        if (isSystemInDarkMode) {
                            androidx.compose.ui.graphics.Color(0xFF0B0B0F)
                        } else {
                            androidx.compose.ui.graphics.Color(0xFFFFFFFF)
                        }
                    }
                }
            )
        }
        
        composable(route = AppScreens.Home.route) {
            HomeScreen(viewModel = homeViewModel, navController = navController)
        }
        composable(route = AppScreens.Notifications.route) {
            NotificationsScreen(navController = navController)
        }
        composable(route = AppScreens.Movies.route) {
            MoviesScreen(viewModel = moviesViewModel, navController = navController)
        }
        composable(route = AppScreens.Series.route) {
            SeriesScreen(viewModel = seriesViewModel, navController = navController)
        }
        composable(route = AppScreens.Anime.route) {
            AnimeScreen(viewModel = animeViewModel, navController = navController)
        }
        composable(route = AppScreens.Search.route) {
            SearchScreen(viewModel = searchViewModel, navController = navController)
        }
        composable(route = AppScreens.Settings.route) {
            SettingsScreen(onThemeSettingsChanged, onFontSettingsChanged, navController, onLanguageChanged) // Pass font settings and language callbacks
        }
        composable(route = AppScreens.Favorites.route) {
            FavoritesScreen(navController)
        }
        composable(route = AppScreens.About.route) {
            AboutScreen(navController)
        }
        composable(
            route = AppScreens.SingleMovie.route,
            arguments = listOf(navArgument("movieId") { defaultValue = "0" })
        ) { backStackEntry ->            
            val movieId = backStackEntry.arguments?.getString("movieId")?.toIntOrNull() ?: 0
            SingleMovieScreen(movieId = movieId, navController = navController)
        }
        composable(
            route = AppScreens.SingleSeries.route,
            arguments = listOf(navArgument("seriesId") { defaultValue = "0" })
        ) { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getString("seriesId")?.toIntOrNull() ?: 0
            SingleSeriesScreen(seriesId = seriesId, navController = navController)
        }
        composable(
            route = AppScreens.Country.route,
            arguments = listOf(navArgument("countryId") { defaultValue = "0" })
        ) { backStackEntry ->
            val countryId = backStackEntry.arguments?.getString("countryId")?.toIntOrNull() ?: 0
            CountryScreen(countryId = countryId, viewModel = countryViewModel, navController = navController)
        }
    }
}