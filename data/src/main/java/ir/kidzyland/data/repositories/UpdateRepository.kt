package ir.kidzyland.data.repositories

import ir.kidzyland.data.source.UpdateDataSource
import ir.kidzyland.domain.models.UpdateInfo
import ir.kidzyland.domain.repositories.IUpdateRepository
import ir.kidzyland.domain.base.Result
import javax.inject.Inject

class UpdateRepository @Inject constructor(private val updateDataSource: UpdateDataSource) :
    IUpdateRepository {

    override suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo> {
        return updateDataSource.checkForUpdate(currentVersionCode)
    }

    override fun resetCheckUpdateFlag() {
        updateDataSource.resetUpdateCheckFlag()
    }


}