package ir.kidzyland.data.source.remote

import ir.kidzyland.data.api.UpdateApiService
import ir.kidzyland.data.mappers.toDomain
import ir.kidzyland.data.util.mapFirstOrError
import ir.kidzyland.domain.base.Error
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.UpdateInfo
import javax.inject.Inject

class UpdateRemoteDataSource @Inject constructor(
    private val updateApiService: UpdateApiService,
) {

    suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo> {
        return updateApiService.checkForUpdate()
            .mapFirstOrError(
                getList = { it.result },
                mapOne = { item -> item.toDomain(currentVersionCode) },
                emptyError = Error.Unknown,
            )
    }
}
