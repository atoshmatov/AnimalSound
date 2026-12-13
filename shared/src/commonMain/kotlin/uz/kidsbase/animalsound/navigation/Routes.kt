package uz.kidsbase.animalsound.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute
@Serializable
data class AnimalRoute(val id: String, val categoryId: String = "")
@Serializable
data object QuizRoute
@Serializable
data object SettingsRoute
