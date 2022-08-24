package ir.vidzy.data.repository

import ir.vidzy.data.source.ProfileDataSource
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Avatar
import ir.vidzy.domain.model.AvatarCategory
import javax.inject.Inject

class ProfileRepository @Inject constructor(private val profileDataSource: ProfileDataSource) : IProfileRepository {
    override fun isLoggedIn(): Boolean {
        return profileDataSource.isLoggedIn()
    }

    override suspend fun getProfile(): Result<User> {
        return profileDataSource.getProfile()
    }

    override suspend fun updateProfile(
        newName: String,
        newAge: Int,
        newAvatar: String?
    ): Result<Unit> {
        return profileDataSource.updateProfile(newName, newAge, newAvatar)
    }

    override suspend fun getAvatars(): Result<List<AvatarCategory>> {
        return profileDataSource.getAvatars()
    }

    override suspend fun getAvatarsForLogin(): Result<List<Avatar>> {
        return profileDataSource.getAvatarsListForGuest()
    }

    override suspend fun getRemoteProfile(): Result<User> {
        return profileDataSource.getRemoteProfile()
    }


}