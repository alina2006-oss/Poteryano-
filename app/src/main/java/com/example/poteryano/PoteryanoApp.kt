package com.example.poteryano

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.poteryano.ui.theme.PoteryanoTheme

object Routes {
    const val HOME = "home"
    const val ADD = "add?isLost={isLost}&itemId={itemId}"
    const val MAP = "map"
    const val LIST = "list"
    const val DETAIL = "detail/{itemId}"
    const val PROFILE = "profile"

    fun add(isLost: Boolean, itemId: Int = 0) = "add?isLost=$isLost&itemId=$itemId"
    fun detail(itemId: Int) = "detail/$itemId"
}

@Composable
fun PoteryanoApp(viewModel: ItemViewModel = viewModel()) {
    val navController = rememberNavController()
    val systemInDarkTheme = isSystemInDarkTheme()
    var isDarkTheme by remember { mutableStateOf(systemInDarkTheme) }

    PoteryanoTheme(darkTheme = isDarkTheme) {
        NavHost(
            navController = navController,
            startDestination = Routes.HOME
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onSearchClick = { navController.navigate(Routes.LIST) },
                    onReportLost = { navController.navigate(Routes.add(isLost = true)) },
                    onReportFound = { navController.navigate(Routes.add(isLost = false)) },
                    onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                    onProfileClick = {
                        navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                    }
                )
            }

            composable(
                route = Routes.ADD,
                arguments = listOf(
                    navArgument("isLost") { type = NavType.BoolType; defaultValue = true },
                    navArgument("itemId") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { backStackEntry ->
                val isLost = backStackEntry.arguments?.getBoolean("isLost") ?: true
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
                AddItemScreen(
                    viewModel = viewModel,
                    isLost = isLost,
                    itemId = itemId,
                    onBack = { navController.popBackStack() },
                    onMapClick = { navController.navigate(Routes.MAP) }
                )
            }

            composable(Routes.MAP) {
                MapScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.LIST) {
                ListScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                    onHomeClick = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    onProfileClick = {
                        navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                    }
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("itemId") { type = NavType.IntType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
                DetailScreen(
                    viewModel = viewModel,
                    itemId = itemId,
                    onBack = { navController.popBackStack() },
                    onEdit = { item ->
                        navController.navigate(Routes.add(isLost = item.isLost, itemId = item.id))
                    }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleDarkTheme = { isDarkTheme = it },
                    onHomeClick = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    onSearchClick = { navController.navigate(Routes.LIST) }
                )
            }
        }
    }
}