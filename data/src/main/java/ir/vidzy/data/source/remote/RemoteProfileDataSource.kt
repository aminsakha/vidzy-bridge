package ir.vidzy.data.source.remote

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.source.BaseDataSource
import ir.vidzy.data.source.cache.CachedProfileDataSource
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import javax.inject.Inject

class RemoteProfileDataSource @Inject constructor(
    private val cachedProfileDataSource: CachedProfileDataSource,
    private val profileApiService: ProfileApiService
) : BaseDataSource() {

    suspend fun updateUserProfile(): Result<Unit> =
        profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = {
                    cachedProfileDataSource.saveUserProfile(
                        it.name,
                        it.age,
                        it.image,
                        it.authorized,
                        it.isChild
                    )
                },
                nullError = Error.Unknown
            )

    suspend fun getAuthorizedChildren(): Result<List<User>> {
        val parentAccessToken =
            getParentTokenData()?.accessToken
                ?: return Result.Error(Error.NotLoggedIn)

        return profileApiService.getAuthorizedChildren(accessToken = parentAccessToken)
            .mapEntitiesOrError(
                getList = { it.result },
                mapItem = { it.toDomain(isCached = false) }
            )
    }


}