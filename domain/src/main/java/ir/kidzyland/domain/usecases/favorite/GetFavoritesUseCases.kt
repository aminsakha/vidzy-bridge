package ir.kidzyland.domain.usecases.favorite

import ir.kidzyland.domain.repositories.IFavouriteRepository
import javax.inject.Inject

class GetFavoritesUseCases @Inject constructor(
    private val iFavouriteRepository: IFavouriteRepository,
) {
    suspend operator fun invoke() = iFavouriteRepository.getFavourites()
}
