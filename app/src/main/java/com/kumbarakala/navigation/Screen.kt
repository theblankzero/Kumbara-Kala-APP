package com.kumbarakala.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Home : Screen("home")
    data object Gallery : Screen("gallery?category={category}") {
        fun createRoute(category: String? = null) =
                if (category != null) "gallery?category=$category" else "gallery"
    }
    data object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: Long) = "product_detail/$productId"
    }
    data object ArtisanContact : Screen("artisan_contact/{artisanId}") {
        fun createRoute(artisanId: Long) = "artisan_contact/$artisanId"
    }
    data object Create : Screen("create")
    data object Preview : Screen("preview/{cardId}") {
        fun createRoute(cardId: Long) = "preview/$cardId"
    }
    data object Stories : Screen("stories")
    data object Profile : Screen("profile")
}
