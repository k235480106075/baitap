package com.visinhvien.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.visinhvien.app.data.repository.TransactionRepository
import com.visinhvien.app.data.storage.ReceiptImageStorage
import com.visinhvien.app.ui.screens.add_edit.AddEditScreen
import com.visinhvien.app.ui.screens.add_edit.AddEditViewModel
import com.visinhvien.app.ui.screens.history.HistoryScreen
import com.visinhvien.app.ui.screens.history.HistoryViewModel
import com.visinhvien.app.ui.screens.home.HomeScreen
import com.visinhvien.app.ui.screens.home.HomeViewModel
import com.visinhvien.app.ui.screens.settings.SettingsScreen
import com.visinhvien.app.ui.screens.settings.SettingsViewModel
import com.visinhvien.app.ui.screens.stats.StatsScreen
import com.visinhvien.app.ui.screens.stats.StatsViewModel
import com.visinhvien.app.ui.theme.AppBackground
import com.visinhvien.app.ui.theme.CardSurface
import com.visinhvien.app.ui.theme.GreenLightContainer
import com.visinhvien.app.ui.theme.GreenPrimary
import com.visinhvien.app.ui.theme.TextSecondary

@Composable
fun ViSinhVienAppRoot(
    repository: TransactionRepository,
    receiptImageStorage: ReceiptImageStorage
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = bottomNavItems.any { it.route == currentRoute }
    val showFab = currentRoute == NavRoute.Home.route || currentRoute == NavRoute.History.route

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = AppBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = { navController.navigate(NavRoute.AddEdit.createRoute()) },
                    shape = CircleShape,
                    containerColor = GreenPrimary,
                    contentColor = Color.White
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Thêm giao dịch"
                    )
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = CardSurface) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(item.route) },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GreenPrimary,
                                selectedTextColor = GreenPrimary,
                                indicatorColor = GreenLightContainer,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavRoute.Home.route) {
                val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
                HomeScreen(
                    viewModel = viewModel,
                    onEditTransaction = { id ->
                        navController.navigate(NavRoute.AddEdit.createRoute(id))
                    },
                    onOpenHistory = { navigateToTab(NavRoute.History.route) },
                    onOpenSettings = { navigateToTab(NavRoute.Settings.route) }
                )
            }

            composable(NavRoute.History.route) {
                val viewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(repository))
                HistoryScreen(
                    viewModel = viewModel,
                    onEditTransaction = { id ->
                        navController.navigate(NavRoute.AddEdit.createRoute(id))
                    }
                )
            }

            composable(NavRoute.Stats.route) {
                val viewModel: StatsViewModel = viewModel(factory = StatsViewModel.Factory(repository))
                StatsScreen(viewModel = viewModel)
            }

            composable(NavRoute.Settings.route) {
                val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(repository))
                SettingsScreen(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }

            composable(
                route = NavRoute.AddEdit.route,
                arguments = listOf(
                    navArgument(NavRoute.AddEdit.ARG_ID) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val rawId = entry.arguments?.getLong(NavRoute.AddEdit.ARG_ID) ?: -1L
                val id = rawId.takeIf { it > 0L }
                val viewModel: AddEditViewModel = viewModel(
                    factory = AddEditViewModel.Factory(
                        transactionId = id,
                        repository = repository,
                        imageStorage = receiptImageStorage
                    )
                )
                AddEditScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
