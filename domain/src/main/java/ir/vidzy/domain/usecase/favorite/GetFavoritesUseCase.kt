package ir.vidzy.domain.usecase.favorite

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IFavoriteRepository
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(private val repository: IFavoriteRepository) {
    suspend operator fun invoke(pageNum: Int, pageSize: Int = 30): Result<List<Video>> {
        return repository.getFavorites(pageNum, pageSize)
    }
}
