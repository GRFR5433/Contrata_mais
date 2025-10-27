package com.example.contrata.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.contrata.data.AppDatabase
import com.example.contrata.data.UserSession
import com.example.contrata.screens.*
import com.example.contrata.ui.theme.SettingsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    db: AppDatabase,
    userSession: UserSession
) {
    var isDarkTheme by remember { mutableStateOf(false) }

    NavHost(navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController, userSession) }
        composable("login") { LoginScreen(navController, db, userSession) }
        composable("register") { RegisterScreen(navController, db, userSession) }
        composable("home") { HomeScreen(navController, db, userSession) }
        composable("profile") {
            ProfileScreen(navController, db, userSession,
                onLogout = {
                    userSession.clearUserId()
                    navController.navigate("login") {
                        popUpTo("profile") { inclusive = true }
                    }
                }
            )
        }
        composable("edit_profile") { EditProfileScreen(navController, db, userSession) }
        composable("settings") {
            SettingsScreen(
                navController = navController,
                userSession = userSession,
                isDarkThemeGlobal = isDarkTheme,
                onThemeChange = { isDarkTheme = it }
            )
        }
    }
}
