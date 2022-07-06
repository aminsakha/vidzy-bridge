package ir.vidzy.domain.usecase

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ICharacterRepository
import javax.inject.Inject

class CharacterRepositoryUseCase @Inject constructor(private val iCharacterRepository: ICharacterRepository) {

    /**
     * character
     */
    suspend fun getCollectionCharacter(page: Int, pageSize: Int = 50) =
        iCharacterRepository.getCollectionCharacter(page, pageSize)


    suspend fun getCharacterDataList(
        characterName: String, page: Int, pageSize: Int = 50
    ): Result<List<Video>> =
        iCharacterRepository.getCharacterDataList(characterName, page, pageSize)


}