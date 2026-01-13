package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import kotlinx.coroutines.flow.Flow
import java.io.File

interface IPodSpaceRepository {

    fun uploadFile(
        file: File?,
        folderHash: String?
    ): Flow<Result<PodSpaceUploadFile>>

}
