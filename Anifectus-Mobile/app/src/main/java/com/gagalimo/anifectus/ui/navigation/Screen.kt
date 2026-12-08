package com.gagalimo.anifectus.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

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

    object Forum : Screen("forum")
    object ForumThread : Screen("forum_thread/{threadId}") {
        fun createRoute(threadId: Int): String = "forum_thread/$threadId"
    }
    object CreateForumThread : Screen("forum_new?animalId={animalId}") {
        fun createRoute(animalId: Int?): String =
            if (animalId == null) "forum_new" else "forum_new?animalId=$animalId"
    }

    object Profile : Screen("profile")
    object UploadVerification : Screen("upload_verification")
    object Notifications : Screen("notifications")

    object MyAnimals : Screen("my_animals")
    object AddAnimal : Screen("add_animal")
    object EditAnimal : Screen("edit_animal/{animalId}") {
        fun createRoute(animalId: Int): String = "edit_animal/$animalId"
    }
    object About : Screen("about")
    object Help : Screen("help")
    object EditProfile : Screen("edit_profile")
}
