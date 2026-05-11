package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface IDownloadUpdatesUseCase {
    operator fun invoke(): Flow<Video>
}
