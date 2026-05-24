package ir.vidzy.domain.usecase.character

import ir.vidzy.domain.repository.ICharacterRepository
import javax.inject.Inject

class GetCharacterDataListUseCase @Inject constructor(
    private val characterRepository: ICharacterRepository
) {
    suspend operator fun invoke(
        characterName: String,
        page: Int,
        pageSize: Int = 50
    ) = characterRepository.getCharacterDataList(characterName, page, pageSize)
}