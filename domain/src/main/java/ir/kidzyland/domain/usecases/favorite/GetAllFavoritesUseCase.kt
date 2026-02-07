package ir.kidzyland.domain.usecases.favorite

import androidx.paging.PagingData
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.domain.repositories.IFavouriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllFavoritesUseCase @Inject constructor(
    private val iFavouriteRepository: IFavouriteRepository,
) {
    suspend operator fun invoke(pageSize: Int = 20): Flow<PagingData<Story>> =
        iFavouriteRepository.getAllFavouritesStories(pageSize)
}
