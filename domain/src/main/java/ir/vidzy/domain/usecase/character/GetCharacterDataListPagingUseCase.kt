package ir.vidzy.domain.usecase.character

import androidx.paging.PagingData
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ICharacterRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetCharacterDataListPagingUseCase
@Inject
constructor(private val repositoryUseCase: ICharacterRepository) {
    operator fun invoke(characterName: String, pageSize: Int = 20): Flow<PagingData<Video>> {
        return repositoryUseCase.getCharacterDataListPaging(characterName, pageSize)
    }
}
