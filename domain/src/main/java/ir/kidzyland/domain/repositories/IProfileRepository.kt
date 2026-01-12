package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.flow.Flow

interface IProfileRepository {

    /**
     * Me
     */
    fun isLoggedIn(): Boolean

    fun getProfile(): Flow<User?>

    suspend fun updateUserProfile(): Result<Unit>

    suspend fun logout(): Result<Unit>

    fun isMusicMute(): Boolean

    fun setMusicMute(mute: Boolean)


    fun setNightMode(mode: String)

    fun getNightMode(): String

}
