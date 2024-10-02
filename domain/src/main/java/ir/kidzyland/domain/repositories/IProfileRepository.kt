package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.Avatar
import ir.kidzyland.domain.models.AvatarCategory
import ir.kidzyland.domain.models.GuestCredit
import ir.kidzyland.domain.models.User
import kotlinx.coroutines.flow.Flow

interface IProfileRepository {

    /**
     * Me
     */
    fun isLoggedIn(): Boolean

    suspend fun isMe(userId: Long): Boolean

    fun getProfile(updateFromServer: Boolean): Flow<Result<User>>

    suspend fun updateProfile(): Result<Unit>

    suspend fun updateProfile(newName: String, newAge: Int, newAvatar: String?): Result<Unit>

    suspend fun getAvatars(): Result<List<AvatarCategory>>

    suspend fun getAvatarsForLogin(): Result<List<Avatar>>

    suspend fun logout(): Result<Unit>

    fun isOnBoardingPageHasShown(): Boolean

    fun setOnBoardingPageHasShown(shown: Boolean)

    fun isMusicMute(): Boolean

    fun setMusicMute(mute: Boolean)

    fun getGuestPlayedStoryCount(): Int

    fun setGuestPlayedStoryCount(playedCount: Int)

    fun getGuestPlayLimitCount(): Int

    fun setGuestPlayLimitCount(limitCount: Int)

    fun getAdvertisingId(): String?

    fun setAdvertisingId(advertingId: String?)

    suspend fun addGuestPlayedStory(deviceId: String): Result<Boolean>

    suspend fun askForGuestCredit(deviceId: String): Result<GuestCredit>

    fun setNightMode(mode: String)

    fun getNightMode(): String

    fun setStartDay(timeString: String)

    fun getStartDay(): String

    fun setEndDay(timeString: String)

    fun getEndDay(): String

}