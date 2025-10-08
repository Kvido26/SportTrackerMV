package com.example.sporttrackermv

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
import com.example.sporttrackermv.ui.AuthViewModel
import androidx.compose.runtime.getValue
import com.example.sporttrackermv.ui.BottomNavBar
import com.example.sporttrackermv.ui.screens.ListActivitiesScreen
import com.example.sporttrackermv.ui.screens.RecordActivityScreen

@Composable
fun MainCompose(
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val navController = rememberNavController()

    val authUiState by authViewModel.authUiStateFlow.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavBar(
                navController = navController
            )
        }
    ) { innerPadding ->

        val start = when {
            authUiState.user == null -> {
                AppScreens.Auth.name
            }
            else -> {
                AppScreens.Record.name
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

            composable(AppScreens.Record.name) {
                RecordActivityScreen(
                    navController = navController
                )
            }

            composable(AppScreens.List.name)
            {
                ListActivitiesScreen()
            }
        }
    }
}
