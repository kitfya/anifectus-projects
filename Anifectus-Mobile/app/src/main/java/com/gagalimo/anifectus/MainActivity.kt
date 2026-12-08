package com.gagalimo.anifectus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gagalimo.anifectus.data.repository.*
import com.gagalimo.anifectus.ui.components.AnifectusBottomBar
import com.gagalimo.anifectus.ui.navigation.AnifectusNavGraph
import com.gagalimo.anifectus.ui.navigation.Screen
import com.gagalimo.anifectus.ui.theme.AnifectusMobileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnifectusMobileTheme {
                AnifectusApp()
            }
        }
    }
}

@Composable
fun AnifectusApp() {
    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current

    val authRepository = remember { AuthRepository(context) }
    val animalRepository = remember { AnimalRepository(context) }
    val adoptionRepository = remember { AdoptionRepository(context) }
    val favoriteRepository = remember { FavoriteRepository(context) }
    val forumRepository = remember { ForumRepository(context) }
    val spkRepository = remember { SpkRepository(context) }
    val notificationRepository = remember { NotificationRepository(context) }
    val aboutRepository = remember { AboutRepository(context) }

    val currentUser by authRepository.currentUser.collectAsState(initial = null)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val topLevelRoutes = setOf(
        Screen.Home.route,
        Screen.Catalog.route,
        Screen.Spk.route,
        Screen.Adoptions.route,
        Screen.MyAnimals.route,
        Screen.Forum.route,
        Screen.Profile.route
    )

    val showBottomBar = currentRoute in topLevelRoutes

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                AnifectusBottomBar(
                    currentRoute = currentRoute,
                    userRole = currentUser?.role,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        AnifectusNavGraph(
            navController = navController,
            authRepository = authRepository,
            animalRepository = animalRepository,
            adoptionRepository = adoptionRepository,
            favoriteRepository = favoriteRepository,
            forumRepository = forumRepository,
            spkRepository = spkRepository,
            notificationRepository = notificationRepository,
            aboutRepository = aboutRepository,
            modifier = Modifier.padding(innerPadding)
        )
    }
}