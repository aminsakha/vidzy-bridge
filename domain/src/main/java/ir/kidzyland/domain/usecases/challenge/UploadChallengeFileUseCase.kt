package ir.kidzyland.domain.usecases.challenge

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.models.PodSpaceUploadFile
import ir.kidzyland.domain.repositories.IChallengeRepository
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class UploadChallengeFileUseCase @Inject constructor(private val repository: IChallengeRepository) {
    suspend operator fun invoke(file: File): Flow<Result<PodSpaceUploadFile>> =
        repository.uploadAudio(file)
}
