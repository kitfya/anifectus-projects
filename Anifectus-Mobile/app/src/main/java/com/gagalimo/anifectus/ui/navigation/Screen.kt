package com.gagalimo.anifectus.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")

    object Home : Screen("home")
    object Catalog : Screen("catalog?species={species}") {
        fun createRoute(species: String?): String =
            if (species.isNullOrBlank()) "catalog" else "catalog?species=$species"
    }

    object AnimalDetail : Screen("animal_detail/{animalId}") {
        fun createRoute(animalId: Int): String = "animal_detail/$animalId"
    }

    object AdoptionForm : Screen("adoption_form/{animalId}") {
        fun createRoute(animalId: Int): String = "adoption_form/$animalId"
    }

    object Adoptions : Screen("adoptions")
    object AdoptionDetail : Screen("adoption_detail/{applicationId}") {
        fun createRoute(applicationId: Int): String = "adoption_detail/$applicationId"
    }

    object Spk : Screen("spk")
    object Favorites : Screen("favorites")

    object Conversations : Screen("conversations")
    object ChatDetail : Screen("chat_detail/{userId}") {
        fun createRoute(userId: Int): String = "chat_detail/$userId"
    }

    object Profile : Screen("profile")
    object UploadVerification : Screen("upload_verification")
    object Notifications : Screen("notifications")

    object MyAnimals : Screen("my_animals")
    object AddAnimal : Screen("add_animal")
    object About : Screen("about")
}
