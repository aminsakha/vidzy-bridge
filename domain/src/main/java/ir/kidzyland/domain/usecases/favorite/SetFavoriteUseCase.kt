package ir.kidzyland.domain.usecases.favorite

import ir.kidzyland.domain.base.Result
import ir.kidzyland.domain.repositories.IFavouriteRepository
import javax.inject.Inject

class SetFavoriteUseCase @Inject constructor(
    private val repository: IFavouriteRepository,
) {
    suspend operator fun invoke(postId: Long, isFavorite: Boolean): Result<Unit> =
        if (isFavorite) repository.favPost(postId) else repository.unFavPost(postId)
}
