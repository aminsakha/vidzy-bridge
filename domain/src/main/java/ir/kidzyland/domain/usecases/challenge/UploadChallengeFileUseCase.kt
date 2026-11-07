package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.repositories.IChallengeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UploadChallengeFileUseCase @Inject constructor(private val repository: IChallengeRepository) {
    operator fun invoke(uri: String, maxSizeBytes: Long, mimeTypes: List<String>): Flow<Result<PodSpaceUploadFile>> =
        repository.uploadFile(uri, maxSizeBytes, mimeTypes)
}
