package com.kumbarakala.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kumbarakala.data.preferences.AppPreferences
import com.kumbarakala.ui.screen.auth.LoginScreen
import com.kumbarakala.ui.screen.create.CreateStoryCardScreen
import com.kumbarakala.ui.screen.gallery.ArtisanContactScreen
import com.kumbarakala.ui.screen.gallery.GalleryScreen
import com.kumbarakala.ui.screen.gallery.ProductDetailScreen
import com.kumbarakala.ui.screen.home.HomeScreen
import com.kumbarakala.ui.screen.onboarding.OnboardingScreen
import com.kumbarakala.ui.screen.preview.CardPreviewScreen
import com.kumbarakala.ui.screen.profile.ProfileScreen
import com.kumbarakala.ui.screen.splash.SplashScreen
import com.kumbarakala.ui.screen.stories.StoriesScreen

private val mainScreenRoutes =
        setOf(
                Screen.Home.route,
                Screen.Gallery.route,
                Screen.Stories.route,
                Screen.Profile.route,
                "gallery",
                "gallery?category={category}"
        )

@Composable
fun KumbaraNavGraph(appPreferences: AppPreferences) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""
    val showBottomBar = currentRoute in mainScreenRoutes || currentRoute.startsWith("gallery")

    Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    KumbaraBottomNavBar(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                if (route != currentRoute) {
                                    navController.navigate(route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            onCreateClick = { navController.navigate(Screen.Create.route) }
                    )
                }
            }
    ) { padding ->
        Box(
                modifier =
                        Modifier.fillMaxSize()
                                .then(if (showBottomBar) Modifier.padding(padding) else Modifier)
        ) {
            NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    enterTransition = {
                        fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 }
                    },
                    exitTransition = { fadeOut(tween(200)) },
                    popEnterTransition = {
                        fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 4 }
                    },
                    popExitTransition = {
                        fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 4 }
                    }
            ) {
                composable(Screen.Splash.route) {
                    SplashScreen(
                            onNavigateNext = {
                                navController.navigate(Screen.Onboarding.route) {
                                    popUpTo(Screen.Splash.route) { inclusive = true }
                                }
                            }
                    )
                }

                composable(Screen.Onboarding.route) {
                    var hasSeenOnboarding by remember { mutableStateOf(false) }
                    val seen by appPreferences.hasSeenOnboarding.collectAsState(initial = false)
                    val loggedIn by appPreferences.isLoggedIn.collectAsState(initial = false)

                    LaunchedEffect(seen, loggedIn) {
                        if (loggedIn) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        } else if (seen) {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Onboarding.route) { inclusive = true }
                            }
                        }
                    }

                    OnboardingScreen(
                            onGetStarted = {
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                                }
                            }
                    )
                }

                composable(Screen.Login.route) {
                    LoginScreen(
                            onLoginSuccess = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            }
                    )
                }

                composable(Screen.Home.route) {
                    HomeScreen(
                            onNavigateToCreate = { navController.navigate(Screen.Create.route) },
                            onNavigateToGallery = { category ->
                                navController.navigate(Screen.Gallery.createRoute(category))
                            }
                    )
                }

                composable(
                        route = Screen.Gallery.route,
                        arguments =
                                listOf(
                                        navArgument("category") {
                                            type = NavType.StringType
                                            defaultValue = ""
                                            nullable = true
                                        }
                                )
                ) { backStackEntry ->
                    val category = backStackEntry.arguments?.getString("category")
                    GalleryScreen(
                            onProductClick = { productId ->
                                navController.navigate(Screen.ProductDetail.createRoute(productId))
                            },
                            initialCategory = category?.takeIf { it.isNotBlank() }
                    )
                }

                // Product Detail screen
                composable(
                        route = Screen.ProductDetail.route,
                        arguments = listOf(navArgument("productId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val productId = backStackEntry.arguments?.getLong("productId") ?: 0L
                    ProductDetailScreen(
                            productId = productId,
                            onBack = { navController.popBackStack() },
                            onMeetTheMaker = { artisanId ->
                                navController.navigate(Screen.ArtisanContact.createRoute(artisanId))
                            }
                    )
                }

                // Artisan Contact screen ("Meet the Maker")
                composable(
                        route = Screen.ArtisanContact.route,
                        arguments = listOf(navArgument("artisanId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val artisanId = backStackEntry.arguments?.getLong("artisanId") ?: 0L
                    ArtisanContactScreen(
                            artisanId = artisanId,
                            onBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Create.route) {
                    CreateStoryCardScreen(
                            onBack = { navController.popBackStack() },
                            onCardGenerated = { cardId ->
                                navController.navigate(Screen.Preview.createRoute(cardId)) {
                                    popUpTo(Screen.Create.route) { inclusive = true }
                                }
                            }
                    )
                }

                composable(
                        route = Screen.Preview.route,
                        arguments = listOf(navArgument("cardId") { type = NavType.StringType })
                ) {
                    CardPreviewScreen(
                            onBack = {
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            },
                            onEdit = { navController.navigate(Screen.Create.route) }
                    )
                }

                composable(Screen.Stories.route) {
                    StoriesScreen(
                            onCardClick = { cardId ->
                                navController.navigate(Screen.Preview.createRoute(cardId))
                            }
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                            onLogout = {
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                    )
                }
            }
        }
    }
}
