package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.IUpdateRepository
import javax.inject.Inject

class UpdateRepositoryUseCases @Inject constructor(private val iUpdateRepository: IUpdateRepository) {

    suspend fun checkForUpdate(currentVersionCode: Int, flavor: String) =
        iUpdateRepository.checkForUpdate(currentVersionCode,flavor)

    suspend fun resetCheckUpdateFlag() = iUpdateRepository.resetCheckUpdateFlag()

    suspend fun setAppParameters(versionName: String, versionCode: Int) =
        iUpdateRepository.setAppParameters(versionName, versionCode)

    fun isDeletedProgressiveDownloaderFiles():Boolean =
        iUpdateRepository.isDeletedProgressiveDownloaderFiles()

    fun setDeletedProgressiveDownloaderFiles() = iUpdateRepository.setDeletedProgressiveDownloaderFiles()

}