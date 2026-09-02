package ir.vidzy.domain.usecase.serial

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.repository.ISerialRepository
import javax.inject.Inject

class GetAllSerialsUseCase @Inject constructor(private val repository: ISerialRepository) {
    suspend operator fun invoke(page: Int, pageSize: Int = 100): Result<List<Video>> {
        return repository.getAllSerials(page, pageSize)
    }
}
