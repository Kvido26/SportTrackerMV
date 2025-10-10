package com.example.sporttrackermv.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.sporttrackermv.ui.screens.AppScreens
import com.example.sporttrackermv.R
import com.example.sporttrackermv.ui.theme.navigationBarColors

@Composable
fun BottomNavBar(
    navController: NavHostController
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primary,

    ) {
        val kkt = navController.currentBackStackEntryAsState().value?.destination?.route
            ?: AppScreens.Record.name
        println(kkt)
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            NavigationBarItem(
                icon = {
                    Image(
                        modifier = Modifier.size(30.dp),
                        painter = painterResource(R.drawable.ic_write_icon),
                        contentDescription = null,
                        contentScale = ContentScale.Crop
                    )
                },
                onClick = {
                    navController.navigate(AppScreens.Record.name) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = false
                    }
                },
                selected = kkt == AppScreens.Record.name,
                colors = navigationBarColors()
            )

            NavigationBarItem(
                icon = {
                    Image(
                        modifier = Modifier.size(30.dp),
                        painter = painterResource(R.drawable.ic_list_icon),
                        contentDescription = null
                    )
                },
                onClick = {
                    navController.navigate(AppScreens.List.name) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = false
                    }
                },
                selected = kkt == AppScreens.List.name,
                colors = navigationBarColors()
            )
        }
    }
}
