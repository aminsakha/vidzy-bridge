package ir.kidzyland.story.navigation

import androidx.navigation3.runtime.NavKey
import ir.kidzyland.story.feature.login.model.AuthorizedChildNavigationData
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute : NavKey

@Serializable data object ProfileRoute : NavKey

@Serializable data object SearchRoute : NavKey

@Serializable data object FavoritesRoute : NavKey

@Serializable data object DownloadsRoute : NavKey

@Serializable data object PhoneNumberRoute : NavKey

@Serializable data object AboutUsRoute : NavKey

@Serializable data object PrivacyPolicyRoute : NavKey

@Serializable data object AllCategoriesRoute : NavKey

@Serializable data object InteractiveStoriesRoute : NavKey

@Serializable data object ChallengeListRoute : NavKey

@Serializable data class ChallengeDetailRoute(val challengeId: Long) : NavKey

@Serializable
data class ChallengeQuestionsRoute(val challengeId: Long, val challengeTitle: String = "") : NavKey

@Serializable data class InteractiveStoryWebRoute(val url: String, val title: String) : NavKey

@Serializable data class CategoryStoriesRoute(val parentCategoryId: Long) : NavKey

@Serializable
data class CharacterStoriesRoute(val characterId: Long, val characterName: String) : NavKey

@Serializable data class PlayerRoute(val storyId: Long) : NavKey

@Serializable data class OtpRoute(val phoneNumber: String, val expiresInSeconds: Int) : NavKey

@Serializable
data class SelectChildRoute(val authorizedChildren: List<AuthorizedChildNavigationData>) : NavKey
