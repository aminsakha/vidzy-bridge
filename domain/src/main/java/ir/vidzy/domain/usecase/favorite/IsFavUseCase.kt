package ir.vidzy.domain.usecase.favorite

import ir.vidzy.domain.repository.IFavouriteRepository
import javax.inject.Inject

class IsFavUseCase @Inject constructor(private val repository: IFavouriteRepository) {
    suspend operator fun invoke(postId: Long): Boolean {
        return repository.isFav(postId)
    }
}