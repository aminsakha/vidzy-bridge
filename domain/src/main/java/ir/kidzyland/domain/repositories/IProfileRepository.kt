package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.User

interface IProfileRepository {

    /**
     * Me
     */
    fun isLoggedIn(): Boolean

    suspend fun isMe(userId: Long): Boolean

    suspend fun getProfile(updateFromServer: Boolean): Result<User>

    suspend fun updateProfile(): Result<Unit>

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?): Result<Unit>

    suspend fun getAvatars(): Result<List<AvatarCategory>>

    suspend fun getAvatarsForLogin(): Result<List<Avatar>>

    suspend fun logout(): Result<Unit>

}