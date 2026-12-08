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
import com.gagalimo.anifectus.ui.screens.auth.ForgotPasswordScreen
import com.gagalimo.anifectus.ui.screens.auth.LoginScreen
import com.gagalimo.anifectus.ui.screens.auth.RegisterScreen
import com.gagalimo.anifectus.ui.screens.auth.SplashScreen
import com.gagalimo.anifectus.ui.screens.catalog.CatalogScreen
import com.gagalimo.anifectus.ui.screens.favorites.FavoritesScreen
import com.gagalimo.anifectus.ui.screens.forum.CreateForumThreadScreen
import com.gagalimo.anifectus.ui.screens.forum.ForumScreen
import com.gagalimo.anifectus.ui.screens.forum.ForumThreadDetailScreen
import com.gagalimo.anifectus.ui.screens.home.HomeScreen
import com.gagalimo.anifectus.ui.screens.notifications.NotificationsScreen
import com.gagalimo.anifectus.ui.screens.profile.AboutScreen
import com.gagalimo.anifectus.ui.screens.profile.EditProfileScreen
import com.gagalimo.anifectus.ui.screens.profile.HelpScreen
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
    forumRepository: ForumRepository,
    spkRepository: SpkRepository,
    notificationRepository: NotificationRepository,
    aboutRepository: AboutRepository,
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
                },
                onNavigateToForgotPassword = {
                    navController.navigate(Screen.ForgotPassword.route)
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(
                authRepository = authRepository,
                onNavigateBack = {
                    navController.popBackStack()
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
                onNavigateToForum = {
                    navController.navigate(Screen.Forum.route)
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
                onNavigateToForum = {
                    navController.navigate(Screen.CreateForumThread.createRoute(animalId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.MyAnimals.route) {
            MyAnimalsScreen(
                animalRepository = animalRepository,
                authRepository = authRepository,
                onNavigateToAddAnimal = {
                    navController.navigate(Screen.AddAnimal.route)
                },
                onNavigateToEditAnimal = { animalId ->
                    navController.navigate(Screen.EditAnimal.createRoute(animalId))
                },
                onNavigateToVerification = {
                    navController.navigate(Screen.UploadVerification.route)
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
                authRepository = authRepository,
                onNavigateToVerification = {
                    navController.navigate(Screen.UploadVerification.route)
                },
                onSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.EditAnimal.route,
            arguments = listOf(navArgument("animalId") { type = NavType.IntType })
        ) { backStackEntry ->
            AddEditAnimalScreen(
                animalRepository = animalRepository,
                authRepository = authRepository,
                animalId = backStackEntry.arguments?.getInt("animalId") ?: 0,
                onNavigateToVerification = {
                    navController.navigate(Screen.UploadVerification.route)
                },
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
                onNavigateToForum = { animalId ->
                    navController.navigate(Screen.CreateForumThread.createRoute(animalId))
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
                onNavigateToAnimalDetail = { animalId ->
                    navController.navigate(Screen.AnimalDetail.createRoute(animalId))
                },
                onNavigateBack = { navController.popBackStack() }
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

        // --- Forum ---
        composable(Screen.Forum.route) {
            ForumScreen(
                forumRepository = forumRepository,
                onNavigateToThread = { threadId ->
                    navController.navigate(Screen.ForumThread.createRoute(threadId))
                },
                onCreateThread = {
                    navController.navigate(Screen.CreateForumThread.createRoute(null))
                }
            )
        }

        composable(
            route = Screen.ForumThread.route,
            arguments = listOf(navArgument("threadId") { type = NavType.IntType })
        ) { backStackEntry ->
            ForumThreadDetailScreen(
                threadId = backStackEntry.arguments?.getInt("threadId") ?: 0,
                forumRepository = forumRepository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.CreateForumThread.route,
            arguments = listOf(navArgument("animalId") {
                type = NavType.IntType
                nullable = true
                defaultValue = null
            })
        ) { backStackEntry ->
            CreateForumThreadScreen(
                forumRepository = forumRepository,
                animalId = backStackEntry.arguments?.getInt("animalId"),
                onCreated = { threadId ->
                    navController.navigate(Screen.ForumThread.createRoute(threadId)) {
                        popUpTo(Screen.CreateForumThread.route) { inclusive = true }
                    }
                },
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
                onNavigateToEditProfile = {
                    navController.navigate(Screen.EditProfile.route)
                },
                onNavigateToMyAnimals = {
                    navController.navigate(Screen.MyAnimals.route)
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
                onNavigateToAbout = {
                    navController.navigate(Screen.About.route)
                },
                onNavigateToHelp = {
                    navController.navigate(Screen.Help.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(
                authRepository = authRepository,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.About.route) {
            AboutScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Help.route) {
            HelpScreen(
                aboutRepository = aboutRepository,
                onNavigateBack = {
                    navController.popBackStack()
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
                },
                onOpenAdoption = { applicationId ->
                    navController.navigate(Screen.AdoptionDetail.createRoute(applicationId))
                },
                onOpenAnimal = { animalId ->
                    navController.navigate(Screen.AnimalDetail.createRoute(animalId))
                },
                onOpenForum = {
                    navController.navigate(Screen.Forum.route)
                },
                onOpenForumThread = { threadId ->
                    navController.navigate(Screen.ForumThread.createRoute(threadId))
                },
                onOpenProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }
    }
}
