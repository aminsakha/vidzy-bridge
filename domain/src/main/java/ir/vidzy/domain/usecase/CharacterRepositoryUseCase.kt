package ir.vidzy.domain.usecase

import ir.vidzy.domain.repository.ICharacterRepository
import javax.inject.Inject

class CharacterRepositoryUseCase @Inject constructor(
    private val characterRepository: ICharacterRepository
) {
    suspend operator fun invoke(page: Int, pageSize: Int = 50) =
        characterRepository.getCollectionCharacter(page, pageSize)
}