package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetAllProductsOfCategoryUseCase @Inject constructor(private val iStoryRepository: IStoryRepository) {

    suspend operator fun invoke(
        tagTreeCode: Long,
        pageSize: Int = 50,
    ) =
        iStoryRepository.getAllProductsOfCategory(tagTreeCode, pageSize)

}
