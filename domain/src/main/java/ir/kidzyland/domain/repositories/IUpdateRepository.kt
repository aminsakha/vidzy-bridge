package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.UpdateInfo

interface IUpdateRepository {


    suspend fun checkForUpdate(currentVersionCode: Int): Result<UpdateInfo>

    fun resetCheckUpdateFlag()

}