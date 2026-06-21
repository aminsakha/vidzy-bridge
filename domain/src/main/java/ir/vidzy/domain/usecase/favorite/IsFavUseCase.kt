package ir.vidzy.domain.usecase.favorite

import ir.vidzy.domain.repository.IFavoriteRepository
import javax.inject.Inject

class IsFavUseCase @Inject constructor(private val repository: IFavoriteRepository) {
    suspend operator fun invoke(postId: Long): Boolean {
        return repository.isFav(postId)
    }
}
