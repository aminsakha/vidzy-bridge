package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.model.Video

interface IStartDownloadUseCase {
    suspend operator fun invoke(videoModel: Video): Boolean
}
