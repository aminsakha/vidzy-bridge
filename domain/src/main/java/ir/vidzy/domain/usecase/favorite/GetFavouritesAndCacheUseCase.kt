package ir.vidzy.domain.usecase.favorite

import ir.vidzy.domain.repository.IFavoriteRepository
import javax.inject.Inject

class GetFavouritesAndCacheUseCase
@Inject
constructor(private val repository: IFavoriteRepository) {
    suspend operator fun invoke() {
        repository.getFavouritesFromServerAndSaveInDb()
    }
}
