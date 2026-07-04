package ir.vidzy.domain.usecase.favorite

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.repository.IFavoriteRepository
import javax.inject.Inject

class AddToFavoritesUseCase @Inject constructor(private val repository: IFavoriteRepository) {
    suspend operator fun invoke(entityId: Long, postId: Long): Result<Unit> {
        return repository.addToFavorites(entityId, postId)
    }
}
