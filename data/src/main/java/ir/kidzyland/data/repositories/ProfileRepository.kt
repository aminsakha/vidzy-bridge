package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.ProfileDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.User
import ir.kidzyland.domain.repositories.IProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val profileDataSource: ProfileDataSource
) : IProfileRepository {

    override fun isLoggedIn(): Boolean {
        return profileDataSource.userNotLoggedIn().not()
    }

    override fun getProfile(): Flow<User?> {
        return profileDataSource.getProfile()
    }

    override suspend fun updateUserProfile(): Result<Unit> =
        profileDataSource.updateUserProfile()

    override suspend fun logout(): Result<Unit> {
        return profileDataSource.logout()
    }

    override fun isMusicMute(): Boolean = profileDataSource.isMusicMute()

    override fun setMusicMute(mute: Boolean) = profileDataSource.setMusicMute(mute)

    override fun setNightMode(mode: String) {
        profileDataSource.setNightMode(mode)
    }

    override fun getNightMode(): String = profileDataSource.getNightMode()

}
