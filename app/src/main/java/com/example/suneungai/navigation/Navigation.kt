package com.example.suneungai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.suneungai.ui.screens.ChatScreen
import com.example.suneungai.ui.screens.LoginScreen
import com.example.suneungai.ui.screens.MainScreen
import com.example.suneungai.ui.screens.SettingsScreen
import com.example.suneungai.ui.screens.MockExamScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Main : Screen("main")
    object Settings : Screen("settings")
    object MockExam : Screen("mock_exam")
    object Chat : Screen("chat/{subjectId}") {
        fun createRoute(subjectId: String) = "chat/$subjectId"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Main.route) {
            MainScreen(
                onSubjectClick = { subjectId ->
                    navController.navigate(Screen.Chat.createRoute(subjectId))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                },
                onMockExamClick = {
                    navController.navigate(Screen.MockExam.route)
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = { navController.popBackStack() },
                isDarkMode = isDarkMode,
                onDarkModeChange = onDarkModeChange
            )
        }
        
        composable(Screen.MockExam.route) {
            MockExamScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""
            ChatScreen(
                subjectId = subjectId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
