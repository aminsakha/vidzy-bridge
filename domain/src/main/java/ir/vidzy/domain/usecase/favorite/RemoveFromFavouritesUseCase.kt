package ir.vidzy.domain.usecase.favorite

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IFavouriteRepository
import javax.inject.Inject

class RemoveFromFavouritesUseCase @Inject constructor(private val repository: IFavouriteRepository) {
    suspend operator fun invoke(entityId: Long, postId: Long): Result<Unit> {
        return repository.removeFromFavourites(entityId, postId)
    }
}