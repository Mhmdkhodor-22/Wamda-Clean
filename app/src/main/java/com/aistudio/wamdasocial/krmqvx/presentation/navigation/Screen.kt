package com.aistudio.wamdasocial.krmqvx.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
}
