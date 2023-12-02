package ir.vidzy.data.repository

import ir.vidzy.data.source.UpdateDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.repository.IUpdateRepository
import javax.inject.Inject

class UpdateRepository @Inject constructor(private val updateDataSource: UpdateDataSource) :
    IUpdateRepository {

    override suspend fun checkForUpdate(
        currentVersionCode: Int,
        flavor: String
    ): Result<UpdateInfo> {
        return updateDataSource.checkForUpdate(currentVersionCode, flavor)
    }

    override suspend fun resetCheckUpdateFlag() {
        updateDataSource.resetUpdateCheckFlag()
    }

    override suspend fun setAppParameters(versionName: String, versionCode: Int) {
        updateDataSource.setAppParameters(versionName, versionCode)
    }

    override fun isDeletedProgressiveDownloaderFiles(): Boolean {
        return updateDataSource.isDeletedProgressiveDownloaderFiles()
    }

    override fun setDeletedProgressiveDownloaderFiles() {
        updateDataSource.setDeletedProgressiveDownloaderFiles()
    }


}