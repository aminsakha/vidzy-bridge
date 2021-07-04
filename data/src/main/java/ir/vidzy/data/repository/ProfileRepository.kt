package ir.vidzy.data.repository

import ir.vidzy.data.source.ProfileDataSource
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import ir.vidzy.domain.base.Result
import javax.inject.Inject

class ProfileRepository @Inject constructor(private val profileDataSource: ProfileDataSource) : IProfileRepository {
    override suspend fun getProfile(): Result<User> {
        return profileDataSource.getProfile()
    }


}