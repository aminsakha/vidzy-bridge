package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class RegisterVideoForStreamUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(videoId: Long, flavor: String): Result<Stream> {
        return repository.registerVideoForStream(videoId, flavor)
    }
}
