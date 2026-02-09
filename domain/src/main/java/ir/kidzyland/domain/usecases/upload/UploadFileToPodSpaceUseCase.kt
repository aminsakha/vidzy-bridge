package ir.kidzyland.domain.usecases.upload

import ir.kidzyland.domain.repositories.IPodSpaceRepository
import java.io.File
import javax.inject.Inject

class UploadFileToPodSpaceUseCase @Inject constructor(private val iPodSpaceRepository: IPodSpaceRepository) {

    operator fun invoke(file: File?, folderHash: String?) =
        iPodSpaceRepository.uploadFile(file, folderHash)

}
