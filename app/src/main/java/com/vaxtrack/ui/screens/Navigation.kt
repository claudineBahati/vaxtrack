package com.vaxtrack.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vaxtrack.data.model.MenageVaccination
import com.vaxtrack.viewmodel.VaccinationViewModel
import kotlinx.serialization.json.Json

// ─── Routes ──────────────────────────────────────────────────────────────────

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object MenageList : Screen("menages")
    object AddMenage : Screen("add_menage")
    object EditMenage : Screen("edit_menage/{menageId}") {
        fun createRoute(menageId: String) = "edit_menage/$menageId"
    }
}

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val screen: Screen
)

// ─── Navigation principale ───────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaxTrackNavigation(
    viewModel: VaccinationViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        BottomNavItem("Tableau de bord", Icons.Default.Dashboard, Screen.Dashboard),
        BottomNavItem("Ménages", Icons.Default.Home, Screen.MenageList),
    )

    // Routes sans barre de navigation
    val routesWithoutBottomBar = listOf(Screen.AddMenage.route, "edit_menage/{menageId}")
    val showBottomBar = currentDestination?.route !in routesWithoutBottomBar

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hierarchy?.any {
                                it.route == item.screen.route
                            } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToMenages = {
                        navController.navigate(Screen.MenageList.route)
                    }
                )
            }

            composable(Screen.MenageList.route) {
                MenageListScreen(
                    viewModel = viewModel,
                    onAddMenage = {
                        viewModel.clearSelectedMenage()
                        navController.navigate(Screen.AddMenage.route)
                    },
                    onEditMenage = { menage ->
                        viewModel.selectMenageForEdit(menage)
                        navController.navigate(
                            Screen.EditMenage.createRoute(menage.id ?: "")
                        )
                    }
                )
            }

            composable(Screen.AddMenage.route) {
                MenageFormScreen(
                    viewModel = viewModel,
                    menageToEdit = null,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditMenage.route,
            ) {
                val selectedMenage by viewModel.selectedMenage.collectAsState()
                MenageFormScreen(
                    viewModel = viewModel,
                    menageToEdit = selectedMenage,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
