package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetAllowedWatchTimeFilmUseCase @Inject constructor(private val repository: IVideoRepository) {
    operator fun invoke(): String? {
        return repository.getAllowedWatchTimeFilm()
    }
}
