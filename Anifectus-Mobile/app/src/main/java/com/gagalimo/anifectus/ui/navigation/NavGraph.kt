package com.gagalimo.anifectus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.gagalimo.anifectus.data.repository.*
import com.gagalimo.anifectus.ui.screens.adoption.AdoptionDetailScreen
import com.gagalimo.anifectus.ui.screens.adoption.AdoptionFormScreen
import com.gagalimo.anifectus.ui.screens.adoption.AdoptionListScreen
import com.gagalimo.anifectus.ui.screens.animal.AddEditAnimalScreen
import com.gagalimo.anifectus.ui.screens.animal.AnimalDetailScreen
import com.gagalimo.anifectus.ui.screens.animal.MyAnimalsScreen
import com.gagalimo.anifectus.ui.screens.auth.LoginScreen
import com.gagalimo.anifectus.ui.screens.auth.RegisterScreen
import com.gagalimo.anifectus.ui.screens.auth.SplashScreen
import com.gagalimo.anifectus.ui.screens.catalog.CatalogScreen
import com.gagalimo.anifectus.ui.screens.chat.ChatDetailScreen
import com.gagalimo.anifectus.ui.screens.chat.ConversationsScreen
import com.gagalimo.anifectus.ui.screens.favorites.FavoritesScreen
import com.gagalimo.anifectus.ui.screens.home.HomeScreen
import com.gagalimo.anifectus.ui.screens.notifications.NotificationsScreen
import com.gagalimo.anifectus.ui.screens.profile.ProfileScreen
import com.gagalimo.anifectus.ui.screens.profile.UploadVerificationScreen
import com.gagalimo.anifectus.ui.screens.spk.SpkRecommendationScreen

@Composable
fun AnifectusNavGraph(
    navController: NavHostController,
    authRepository: AuthRepository,
    animalRepository: AnimalRepository,
    adoptionRepository: AdoptionRepository,
    favoriteRepository: FavoriteRepository,
    chatRepository: ChatRepository,
    spkRepository: SpkRepository,
    notificationRepository: NotificationRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // --- Authentication ---
        composable(Screen.Splash.route) {
            SplashScreen(
                tokenManager = authRepository.tokenManager,
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authRepository = authRepository,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authRepository = authRepository,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Home & Catalog ---
        composable(Screen.Home.route) {
            HomeScreen(
                animalRepository = animalRepository,
                authRepository = authRepository,
                favoriteRepository = favoriteRepository,
                onNavigateToAnimalDetail = { animalId ->
                    navController.navigate(Screen.AnimalDetail.createRoute(animalId))
                },
                onNavigateToCatalog = { initialSpecies ->
                    navController.navigate(Screen.Catalog.createRoute(initialSpecies))
                },
                onNavigateToSpk = {
                    navController.navigate(Screen.Spk.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToFavorites = {
                    navController.navigate(Screen.Favorites.route)
                },
                onNavigateToConversations = {
                    navController.navigate(Screen.Conversations.route)
                }
            )
        }

        composable(
            route = Screen.Catalog.route,
            arguments = listOf(navArgument("species") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            CatalogScreen(
                animalRepository = animalRepository,
                favoriteRepository = favoriteRepository,
                authRepository = authRepository,
                initialSpecies = backStackEntry.arguments?.getString("species"),
                onNavigateToAnimalDetail = { animalId ->
                    navController.navigate(Screen.AnimalDetail.createRoute(animalId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Animal Details & Management ---
        composable(
            route = Screen.AnimalDetail.route,
            arguments = listOf(navArgument("animalId") { type = NavType.IntType })
        ) { backStackEntry ->
            val animalId = backStackEntry.arguments?.getInt("animalId") ?: 0
            AnimalDetailScreen(
                animalId = animalId,
                animalRepository = animalRepository,
                authRepository = authRepository,
                favoriteRepository = favoriteRepository,
                onNavigateToAdoptionForm = { id ->
                    navController.navigate(Screen.AdoptionForm.createRoute(id))
                },
                onNavigateToChat = { ownerId ->
                    navController.navigate(Screen.ChatDetail.createRoute(ownerId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.MyAnimals.route) {
            MyAnimalsScreen(
                animalRepository = animalRepository,
                onNavigateToAddAnimal = {
                    navController.navigate(Screen.AddAnimal.route)
                },
                onNavigateToAnimalDetail = { animalId ->
                    navController.navigate(Screen.AnimalDetail.createRoute(animalId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AddAnimal.route) {
            AddEditAnimalScreen(
                animalRepository = animalRepository,
                onSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Adoption Flow ---
        composable(
            route = Screen.AdoptionForm.route,
            arguments = listOf(navArgument("animalId") { type = NavType.IntType })
        ) { backStackEntry ->
            val animalId = backStackEntry.arguments?.getInt("animalId") ?: 0
            AdoptionFormScreen(
                animalId = animalId,
                animalRepository = animalRepository,
                adoptionRepository = adoptionRepository,
                authRepository = authRepository,
                onSuccessSubmit = { applicationId ->
                    navController.navigate(Screen.AdoptionDetail.createRoute(applicationId)) {
                        popUpTo(Screen.AnimalDetail.route) { inclusive = false }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Adoptions.route) {
            AdoptionListScreen(
                adoptionRepository = adoptionRepository,
                authRepository = authRepository,
                onNavigateToDetail = { applicationId ->
                    navController.navigate(Screen.AdoptionDetail.createRoute(applicationId))
                }
            )
        }

        composable(
            route = Screen.AdoptionDetail.route,
            arguments = listOf(navArgument("applicationId") { type = NavType.IntType })
        ) { backStackEntry ->
            val applicationId = backStackEntry.arguments?.getInt("applicationId") ?: 0
            AdoptionDetailScreen(
                applicationId = applicationId,
                adoptionRepository = adoptionRepository,
                authRepository = authRepository,
                onNavigateToChat = { otherUserId ->
                    navController.navigate(Screen.ChatDetail.createRoute(otherUserId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- SPK Decision Support System ---
        composable(Screen.Spk.route) {
            SpkRecommendationScreen(
                spkRepository = spkRepository,
                favoriteRepository = favoriteRepository,
                onNavigateToAnimalDetail = { animalId ->
                    navController.navigate(Screen.AnimalDetail.createRoute(animalId))
                }
            )
        }

        // --- Favorites ---
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                favoriteRepository = favoriteRepository,
                onNavigateToAnimalDetail = { animalId ->
                    navController.navigate(Screen.AnimalDetail.createRoute(animalId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Chat ---
        composable(Screen.Conversations.route) {
            ConversationsScreen(
                chatRepository = chatRepository,
                onNavigateToChatDetail = { otherUserId ->
                    navController.navigate(Screen.ChatDetail.createRoute(otherUserId))
                }
            )
        }

        composable(
            route = Screen.ChatDetail.route,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            ChatDetailScreen(
                otherUserId = userId,
                chatRepository = chatRepository,
                authRepository = authRepository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // --- Profile & Verification ---
        composable(Screen.Profile.route) {
            ProfileScreen(
                authRepository = authRepository,
                onNavigateToUploadVerification = {
                    navController.navigate(Screen.UploadVerification.route)
                },
                onNavigateToMyAnimals = {
                    navController.navigate(Screen.MyAnimals.route)
                },
                onNavigateToNotifications = {
                    navController.navigate(Screen.Notifications.route)
                },
                onNavigateToFavorites = {
                    navController.navigate(Screen.Favorites.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.UploadVerification.route) {
            UploadVerificationScreen(
                authRepository = authRepository,
                onSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(
                notificationRepository = notificationRepository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
