package ir.kidzyland.story.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute : NavKey

@Serializable
data object ProfileRoute : NavKey

@Serializable
data object LoginRoute : NavKey
