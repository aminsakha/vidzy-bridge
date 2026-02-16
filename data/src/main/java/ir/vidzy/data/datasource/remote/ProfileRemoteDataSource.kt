package ir.vidzy.data.datasource.remote

import ir.vidzy.data.api.ProfileApiService
import ir.vidzy.data.datasource.BaseDataSource
import ir.vidzy.data.extension.mapEntitiesOrError
import ir.vidzy.data.extension.mapEntityOrError
import ir.vidzy.data.mappers.toDomain
import ir.vidzy.data.model.response.MetaDataResponseDto
import ir.vidzy.domain.base.Error
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.User
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRemoteDataSource @Inject constructor(
    private val profileApiService: ProfileApiService
) : BaseDataSource() {

    suspend fun updateUserProfile(): Result<MetaDataResponseDto> =
        profileApiService.getUserMetaData()
            .mapEntityOrError(
                getOne = { it.singleResult },
                mapOne = { it },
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