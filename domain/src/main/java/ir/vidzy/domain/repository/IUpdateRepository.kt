package ir.vidzy.domain.repository

import ir.vidzy.domain.model.UpdateInfo
import ir.vidzy.domain.base.Result


interface IUpdateRepository {

    suspend fun checkForUpdate(currentVersionCode: Int, flavor:String) : Result<UpdateInfo>

    suspend fun resetCheckUpdateFlag()

    suspend fun setAppParameters(versionName: String, versionCode: Int)

    fun isDeletedProgressiveDownloaderFiles():Boolean

    fun setDeletedProgressiveDownloaderFiles()

}