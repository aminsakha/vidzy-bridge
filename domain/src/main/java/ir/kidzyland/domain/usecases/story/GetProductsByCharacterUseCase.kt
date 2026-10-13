package ir.kidzyland.domain.usecases.story

import ir.kidzyland.domain.repositories.IStoryRepository
import javax.inject.Inject

class GetProductsByCharacterUseCase @Inject constructor(private val repository: IStoryRepository) {
    suspend operator fun invoke(characterId: Long, pageSize: Int = 15) =
        repository.getProductsByCharacter(characterId, pageSize)
}
