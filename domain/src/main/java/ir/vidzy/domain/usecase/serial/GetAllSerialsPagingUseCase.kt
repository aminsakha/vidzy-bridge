package ir.vidzy.domain.usecase.serial

import androidx.paging.PagingData
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetAllSerialsPagingUseCase @Inject constructor(private val repository: ISerialRepository) {
    operator fun invoke(pageSize: Int = 15): Flow<PagingData<Video>> {
        return repository.getAllSerialsPaging(pageSize)
    }
}
