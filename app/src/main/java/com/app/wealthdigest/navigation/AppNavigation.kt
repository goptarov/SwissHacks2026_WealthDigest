package com.app.wealthdigest.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.wealthdigest.ui.client.ClientHomeScreen
import com.app.wealthdigest.ui.client.InterestSelectorScreen
import com.app.wealthdigest.ui.client.NewsFeedScreen
import com.app.wealthdigest.ui.manager.ClientInsightScreen
import com.app.wealthdigest.ui.manager.ManagerDashboardScreen
import com.app.wealthdigest.ui.shared.RoleSelectScreen
import com.app.wealthdigest.ui.theme.*
import com.app.wealthdigest.viewmodel.ClientViewModel
import com.app.wealthdigest.viewmodel.ManagerViewModel

sealed class Screen(val route: String) {
    object RoleSelect       : Screen("role_select")
    object ClientHome       : Screen("client_home")
    object InterestSelector : Screen("interest_selector")
    object NewsFeed         : Screen("news_feed")
    object ManagerDashboard : Screen("manager_dashboard")
    object ClientInsight    : Screen("client_insight/{clientId}") {
        fun withId(id: String) = "client_insight/$id"
    }
}

private sealed class ClientTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    object Home      : ClientTab(Screen.ClientHome.route,       "Home",      Icons.Filled.Home)
    object Brief     : ClientTab(Screen.NewsFeed.route,         "Brief",     Icons.Filled.Article)
    object Interests : ClientTab(Screen.InterestSelector.route, "Interests", Icons.Filled.Settings)

    companion object {
        val all = listOf(Home, Brief, Interests)
    }
}

@Composable
fun AppNavigation() {
    val navController    = rememberNavController()
    val clientViewModel  = viewModel<ClientViewModel>()
    val managerViewModel = viewModel<ManagerViewModel>()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val clientTabRoutes = setOf(
        Screen.ClientHome.route,
        Screen.NewsFeed.route,
        Screen.InterestSelector.route,
    )
    val showBottomBar = currentRoute in clientTabRoutes

    Scaffold(
        containerColor = NavyDeep,
        bottomBar = {
            if (showBottomBar) {
                ClientNavigationBar(navController, currentRoute)
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.RoleSelect.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            composable(Screen.RoleSelect.route) {
                RoleSelectScreen(navController)
            }
            composable(Screen.ClientHome.route) {
                ClientHomeScreen(clientViewModel)
            }
            composable(Screen.InterestSelector.route) {
                InterestSelectorScreen(clientViewModel)
            }
            composable(Screen.NewsFeed.route) {
                NewsFeedScreen(clientViewModel)
            }
            composable(Screen.ManagerDashboard.route) {
                ManagerDashboardScreen(navController, managerViewModel)
            }
            composable(Screen.ClientInsight.route) { backStack ->
                val id = backStack.arguments?.getString("clientId") ?: return@composable
                ClientInsightScreen(navController, id, managerViewModel)
            }
        }
    }
}

@Composable
private fun ClientNavigationBar(navController: NavController, currentRoute: String?) {
    Column {
        HorizontalDivider(color = BorderSubtle, thickness = 0.5.dp)
        NavigationBar(
            containerColor = NavySurface,
            tonalElevation = 0.dp,
        ) {
            ClientTab.all.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    selected = selected,
                    onClick = {
                        navController.navigate(tab.route) {
                            popUpTo(Screen.ClientHome.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor   = GoldPrimary,
                        selectedTextColor   = GoldPrimary,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor      = NavyElevated,
                    ),
                )
            }
        }
    }
}
