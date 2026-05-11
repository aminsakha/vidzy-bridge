package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.model.Video

interface IGetDownloadUseCase {
    suspend operator fun invoke(entityId: Long): Video?
}
