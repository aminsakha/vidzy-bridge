package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.flow.Flow

interface IProfileRepository {

    /**
     * Me
     */
    fun isLoggedIn(): Boolean

    fun getProfile(updateFromServer: Boolean): Flow<Result<User>>

    suspend fun logout(): Result<Unit>

    fun isOnBoardingPageHasShown(): Boolean

    fun setOnBoardingPageHasShown(shown: Boolean)

    fun isMusicMute(): Boolean

    fun setMusicMute(mute: Boolean)


    fun setNightMode(mode: String)

    fun getNightMode(): String

    fun setStartDay(timeString: String)

    fun getStartDay(): String

    fun setEndDay(timeString: String)

    fun getEndDay(): String

}