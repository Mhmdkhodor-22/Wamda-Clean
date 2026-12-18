package com.aistudio.wamdasocial.krmqvx.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object EditProfile : Screen("edit_profile")
    data object Settings : Screen("settings")
    data object AccountSwitcher : Screen("account_switcher")
    data object CreatePost : Screen("create_post")
    data object CreateMoment : Screen("create_moment")
    data object Inbox : Screen("inbox")
    data object Chat : Screen("chat")
}
