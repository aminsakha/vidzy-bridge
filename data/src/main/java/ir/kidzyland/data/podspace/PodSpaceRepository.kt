package podspace

import ir.kidzyland.data.podspace.PodSpaceDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.repositories.IPodSpaceRepository
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject

class PodSpaceRepository @Inject constructor(
    private val podSpaceDataSource: PodSpaceDataSource
) : IPodSpaceRepository {

    override fun uploadFile(
        file: File?,
        folderHash: String?
    ): Flow<Result<PodSpaceUploadFile>> = podSpaceDataSource.uploadFileToPodSpace(file, folderHash)
}
