package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetAllFilmsUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(filmName: String, page: Int, pageSize: Int): Result<List<Video>> {
        return repository.getAllFilms(filmName, page, pageSize)
    }
}
