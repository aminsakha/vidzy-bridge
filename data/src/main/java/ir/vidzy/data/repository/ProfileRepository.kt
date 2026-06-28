package ir.vidzy.data.repository

import ir.vidzy.data.datasource.local.ProfileLocalDataSource
import ir.vidzy.data.datasource.remote.ProfileRemoteDataSource
import ir.vidzy.data.extension.mapSuccessResultOrError
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import ir.vidzy.domain.repository.IProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ProfileRepository
@Inject
constructor(
    private val profileRemoteDataSource: ProfileRemoteDataSource,
    private val profileLocalDataSource: ProfileLocalDataSource,
) : IProfileRepository {
    private var cachedChildren: List<User>? = null

    override fun isUserLogIn(): Boolean = profileLocalDataSource.isUserLogIn()

    override fun getToken(): String? = profileLocalDataSource.getToken()

    override fun getUserProfile(): Flow<User?> = profileLocalDataSource.getChildProfile()

    override suspend fun updateUserProfile(): Result<Unit> =
        profileRemoteDataSource.updateUserProfile().mapSuccessResultOrError {
            profileLocalDataSource.saveUserProfile(
                it.name,
                it.age,
                it.image,
                it.authorized,
                it.isChild,
            )
        }

    override suspend fun getAuthorizedChildren(): Result<List<User>> {
        cachedChildren?.let { return Result.Success(it) }

        return profileRemoteDataSource.getAuthorizedChildren().also { result ->
            if (result is Result.Success) {
                cachedChildren = result.data
            }
        }
    }
}
