package com.example.sporttrackermv.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sporttrackermv.ui.screens.AppScreens
import com.example.sporttrackermv.ui.screens.AuthScreen
import com.example.sporttrackermv.ui.viewmodel.AuthViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import com.example.sporttrackermv.ui.screens.ListActivitiesScreen
import com.example.sporttrackermv.ui.screens.RecordActivityScreen
import com.example.sporttrackermv.ui.viewmodel.RecordActivityViewModel

@Composable
fun MainCompose(
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val authUiState by authViewModel.authUiStateFlow.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val bottomBarRoutes = remember { setOf(AppScreens.Record.name, AppScreens.List.name) }
    val showBottomBar =
        authUiState.user != null && currentRoute in bottomBarRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    navController = navController
                )
            }
        }
    ) { innerPadding ->
        // Check if user is signedIn
        val start = when {
            authUiState.user == null -> {
                AppScreens.Auth.name
            }

            else -> {
                "main"
            }
        }

        NavHost(
            navController = navController,
            startDestination = start,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppScreens.Auth.name) {
                AuthScreen(
                    authViewModel = authViewModel
                )
            }
            navigation(
                startDestination = AppScreens.Record.name,
                route = "main"
            ) {
                composable(AppScreens.Record.name) {
                    val parentEntry = remember(navController) {
                        navController.getBackStackEntry("main")
                    }
                    val recordViewModel: RecordActivityViewModel = hiltViewModel(parentEntry)

                    RecordActivityScreen(
                        recordViewModel = recordViewModel
                    )
                }

                composable(AppScreens.List.name)
                {
                    val parentEntry = remember(navController) {
                        navController.getBackStackEntry("main")
                    }
                    val recordViewModel: RecordActivityViewModel = hiltViewModel(parentEntry)

                    ListActivitiesScreen(
                        recordViewModel = recordViewModel
                    )
                }
            }
        }
    }
}
