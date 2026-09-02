package ir.vidzy.domain.usecase.video

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ProductInfo
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class GetUserProductInfoUseCase @Inject constructor(private val repository: IVideoRepository) {
    suspend operator fun invoke(entityId: Long): Result<ProductInfo> {
        return repository.getUserActivityInfo(entityId)
    }
}
