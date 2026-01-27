package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetFilmWatchTimeIntervalUseCase @Inject constructor(private val repository: IVideoRepository) {
    operator fun invoke(): Long {
        return repository.getFilmWatchTimeInterval()
    }
}