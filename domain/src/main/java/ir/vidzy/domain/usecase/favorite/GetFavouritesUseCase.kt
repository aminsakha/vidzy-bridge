package ir.vidzy.domain.usecase.favorite

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.IFavouriteRepository
import javax.inject.Inject

class GetFavouritesUseCase @Inject constructor(private val repository: IFavouriteRepository) {
    suspend operator fun invoke(pageNum: Int, pageSize: Int = 30): Result<List<Video>> {
        return repository.getFavourites(pageNum, pageSize)
    }
}