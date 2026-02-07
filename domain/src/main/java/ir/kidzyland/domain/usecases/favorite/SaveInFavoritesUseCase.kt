package ir.kidzyland.domain.usecases.favorite

import ir.kidzyland.domain.repositories.IFavouriteRepository
import javax.inject.Inject

class SaveInFavoritesUseCase @Inject constructor(
    private val iFavouriteRepository: IFavouriteRepository,
) {
    suspend operator fun invoke(postId: Long) = iFavouriteRepository.insertFav(postId)
}
