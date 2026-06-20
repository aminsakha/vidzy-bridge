package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.HomeSection
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetHomeDataUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(page: Int): Result<List<HomeSection>> {
        return repository.getHomeData(page)
    }
}
