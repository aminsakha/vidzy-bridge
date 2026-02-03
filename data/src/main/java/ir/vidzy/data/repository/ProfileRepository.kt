package ir.vidzy.data.repository

import ir.vidzy.data.datasource.local.ProfileLocalDataSource
import ir.vidzy.data.datasource.remote.ProfileRemoteDataSource
import ir.vidzy.data.extension.mapSuccessResultOrError
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    private val profileRemoteDataSource: ProfileRemoteDataSource,
    private val profileLocalDataSource: ProfileLocalDataSource
) : IProfileRepository {

    override fun isUserLogIn(): Boolean = profileLocalDataSource.isUserLogIn()

    override fun getToken(): String? = profileLocalDataSource.getToken()

    override fun getUserProfile(): Flow<User?> = profileLocalDataSource.getChildProfile()

    override suspend fun updateUserProfile(): Result<Unit> =
        profileRemoteDataSource.updateUserProfile()
            .mapSuccessResultOrError {
                profileLocalDataSource.saveUserProfile(
                    it.name,
                    it.age,
                    it.image,
                    it.authorized,
                    it.isChild
                )
            }

    override suspend fun getAuthorizedChildren(): Result<List<User>> =
        profileRemoteDataSource.getAuthorizedChildren()
}