package com.example.shan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flashrecall.data.FlashRecallDatabase
import com.example.flashrecall.data.PhotoRepository
import com.example.flashrecall.ui.Screen
import com.example.flashrecall.ui.bottomNavItems
import com.example.flashrecall.ui.cleanup.CleanupScreen
import com.example.flashrecall.ui.components.PermissionScreen
import com.example.flashrecall.ui.tags.TagScreen
import com.example.flashrecall.ui.tags.TagViewModelFactory
import com.example.flashrecall.ui.timeline.DayDetailScreen
import com.example.flashrecall.ui.timeline.DayDetailViewModelFactory
import com.example.flashrecall.ui.timeline.TimelineScreen
import com.example.flashrecall.ui.timeline.TimelineViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = FlashRecallDatabase.getDatabase(applicationContext)
        val repository = PhotoRepository(database.photoDao(), applicationContext)

        setContent {
            com.example.flashrecall.ui.theme.FlashRecallTheme {
                PermissionScreen(repository = repository) { FlashRecallApp(repository) }
            }
        }
    }
}

@Composable
fun FlashRecallApp(repository: PhotoRepository) {
    val navController = rememberNavController()

    Scaffold(
            bottomBar = {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val isBottomBarVisible =
                        bottomNavItems.any { it.route == currentDestination?.route }

                if (isBottomBarVisible) {
                    NavigationBar {
                        bottomNavItems.forEach { screen ->
                            NavigationBarItem(
                                    icon = { Icon(screen.icon, contentDescription = null) },
                                    label = { Text(screen.label) },
                                    selected =
                                            currentDestination?.hierarchy?.any {
                                                it.route == screen.route
                                            } == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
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
                startDestination = Screen.Cleanup.route,
                modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Cleanup.route) {
                CleanupScreen(onTrashClick = { navController.navigate(Screen.Trash.route) })
            }
            composable(Screen.Trash.route) {
                com.example.flashrecall.ui.trash.TrashScreen(
                        onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Timeline.route) {
                TimelineScreen(
                        onPhotoClick = { photoId ->
                            navController.navigate(Screen.DayDetail.createRoute(photoId))
                        },
                        viewModel = viewModel(factory = TimelineViewModelFactory(repository))
                )
            }
            composable(Screen.Tags.route) {
                TagScreen(
                        onPhotoClick = { photoId ->
                            navController.navigate(Screen.DayDetail.createRoute(photoId))
                        },
                        viewModel = viewModel(factory = TagViewModelFactory(repository))
                )
            }
            composable(
                    route = Screen.DayDetail.route,
                    arguments = listOf(navArgument("photoId") { type = NavType.LongType })
            ) { backStackEntry ->
                val photoId = backStackEntry.arguments?.getLong("photoId") ?: 0L
                DayDetailScreen(
                        photoId = photoId,
                        onBack = { navController.popBackStack() },
                        viewModel = viewModel(factory = DayDetailViewModelFactory(repository))
                )
            }
        }
    }
}
