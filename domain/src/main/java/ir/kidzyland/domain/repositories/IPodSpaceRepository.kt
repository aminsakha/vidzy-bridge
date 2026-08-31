package ir.kidzyland.domain.repositories

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import java.io.File
import kotlinx.coroutines.flow.Flow

interface IPodSpaceRepository {

    fun uploadFile(file: File?, folderHash: String?): Flow<Result<PodSpaceUploadFile>>
}
