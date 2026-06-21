package podspace

import ir.kidzyland.data.podspace.PodSpaceRemoteDataSource
import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.repositories.IPodSpaceRepository
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class PodSpaceRepository
@Inject
constructor(private val podSpaceRemoteDataSource: PodSpaceRemoteDataSource) : IPodSpaceRepository {

    override fun uploadFile(file: File?, folderHash: String?): Flow<Result<PodSpaceUploadFile>> =
        podSpaceRemoteDataSource.uploadFileToPodSpace(file, folderHash)
}
