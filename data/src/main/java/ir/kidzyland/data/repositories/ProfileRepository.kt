package ir.kidzyland.data.repositories

import ir.kidzyland.data.preferences.StoryPreferences
import ir.kidzyland.data.source.local.AuthLocalDataSource
import ir.kidzyland.data.source.local.ProfileLocalDataSource
import ir.kidzyland.data.source.remote.ProfileRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.base.onResult
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.repositories.IProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ProfileRepository
@Inject
constructor(
    override val storyPreferences: StoryPreferences,
    private val profileRemoteDataSource: ProfileRemoteDataSource,
    private val profileLocalDataSource: ProfileLocalDataSource,
    private val authLocalDataSource: AuthLocalDataSource,
) : BaseRepository, IProfileRepository {

    override fun getProfile(): Flow<User?> {
        return profileLocalDataSource.getUserProfile()
    }

    override suspend fun updateUserProfile(): Result<Unit> {
        val result = profileRemoteDataSource.getUserMetaData()
        if (result is Result.Success) {
            val metaData = result.data
            profileLocalDataSource.saveUserProfile(
                newAge = metaData.age,
                newAvatar = metaData.image,
                isAuthorized = metaData.authorized,
                isChild = metaData.isChild,
            )
            return Result.Success(Unit)
        }
        return Result.Error((result as Result.Error).error)
    }

    override suspend fun logout(): Result<Unit> {
        val accessToken = authLocalDataSource.getToken()
        val refreshToken = authLocalDataSource.getRefreshToken() ?: return Result.Success(Unit)

        return requireLogin {
                profileRemoteDataSource.revokeToken(
                    accessToken = accessToken,
                    refreshToken = refreshToken,
                )
            }
            .onResult { profileLocalDataSource.afterLogOutWorks() }
    }

    override fun isMusicMute(): Boolean = profileLocalDataSource.isMusicMute()

    override fun setMusicMute(mute: Boolean) {
        profileLocalDataSource.setMusicMute(mute)
    }

    override fun setNightMode(mode: String) {
        profileLocalDataSource.setNightMode(mode)
    }

    override fun getNightMode(): String = profileLocalDataSource.getNightMode()
}
