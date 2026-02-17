package ir.kidzyland.data.source.local

import ir.kidzyland.data.db.dao.FavDAO
import ir.kidzyland.data.db.dao.UserDAO
import ir.kidzyland.data.models.entity.UserEntity
import ir.kidzyland.data.models.entity.toDomain
import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.domain.models.profile.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileLocalDataSource @Inject constructor(
    private val storyPreferences: StoryPreferences,
    private val userDAO: UserDAO,
    private val favDAO: FavDAO
) {

    fun getUserProfile(): Flow<User?> = userDAO.getUser().map { it?.toDomain(true) }

    suspend fun saveUserProfile(
        newAge: Int,
        newAvatar: String?,
        isAuthorized: Boolean,
        isChild: Boolean
    ) {
        var user: UserEntity? = null
        userDAO.getUser().collect {
            user = it
        }
        user?.let {
            it.age = newAge
            it.image = newAvatar
            it.isAuthorized = isAuthorized
            it.isChild = isChild
            userDAO.saveUser(it)
        }
    }

    suspend fun afterLogOutWorks() {
        userDAO.removeTable()
        favDAO.removeAll()
        storyPreferences.clearAll()
    }

    fun isMusicMute(): Boolean = storyPreferences.isBackgroundMusicMute

    fun setMusicMute(mute: Boolean) {
        storyPreferences.isBackgroundMusicMute = mute
    }

    fun setNightMode(mode: String) {
        storyPreferences.nightMode = mode
    }

    fun getNightMode(): String = storyPreferences.nightMode ?: ""

}