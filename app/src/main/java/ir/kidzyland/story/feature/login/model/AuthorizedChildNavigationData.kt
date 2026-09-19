package ir.kidzyland.story.feature.login.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthorizedChildNavigationData(
    val ssoId: Long,
    val name: String?,
    val username: String,
    val avatar: String?,
)
