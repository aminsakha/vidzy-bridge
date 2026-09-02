package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Banner
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetFilmsBannersUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(): Result<List<Banner>> {
        return repository.getFilmsBanners()
    }
}
