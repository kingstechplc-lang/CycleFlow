package com.cycleflow.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Splash : Screen("splash", "", Icons.Filled.Home, Icons.Outlined.Home)
    object Onboarding : Screen("onboarding", "", Icons.Filled.Home, Icons.Outlined.Home)
    object Login : Screen("login", "", Icons.Filled.Person, Icons.Outlined.Person)
    object Register : Screen("register", "", Icons.Filled.Person, Icons.Outlined.Person)
    object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Tools : Screen("tools", "Tools", Icons.Filled.Handyman, Icons.Outlined.Handyman)
    object Calendar : Screen("calendar", "Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth)
    object Track : Screen("track", "Track", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline)
    object Insights : Screen("insights", "Insights", Icons.Filled.Insights, Icons.Outlined.Insights)
    object AiChat : Screen("ai_chat", "AI Chat", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
    object Profile : Screen("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)

    companion object {
        val bottomNavItems = listOf(Home, Tools, Calendar, Track, Insights, AiChat, Profile)
    }
}
