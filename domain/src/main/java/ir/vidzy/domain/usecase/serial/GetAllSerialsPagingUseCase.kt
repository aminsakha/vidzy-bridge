package ir.vidzy.domain.usecase.serial

import androidx.paging.PagingData
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISerialRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllSerialsPagingUseCase @Inject constructor(private val repository: ISerialRepository) {
    operator fun invoke(pageSize: Int = 15): Flow<PagingData<Video>> {
        return repository.getAllSerialsPaging(pageSize)
    }
}