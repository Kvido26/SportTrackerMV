package com.example.sporttrackermv.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.sporttrackermv.ui.screens.AppScreens

@Composable
fun BottomNavBar(
    navController: NavHostController
) {
    NavigationBar(
        containerColor = Color.Gray
    ) {
        val kkt = navController.currentBackStackEntryAsState().value?.destination?.route ?: AppScreens.Record.name
        println(kkt)
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            NavigationBarItem(
                icon = {
                    Image(
                    painter = painterResource(android.R.drawable.ic_menu_gallery),
                    contentDescription = null
                ) },
                onClick = {
                    navController.navigate(AppScreens.Record.name) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = false
                    }
                },
                selected = kkt == AppScreens.Record.name
            )

            NavigationBarItem(
                icon = {
                    Image(
                        painter = painterResource(android.R.drawable.ic_menu_add),
                        contentDescription = null
                    ) },
                onClick = {
                    navController.navigate(AppScreens.List.name) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = false
                    }
                },
                selected = kkt == AppScreens.List.name
            )
        }
    }
}
