package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface IDownloadsListUseCase {
    operator fun invoke(): Flow<List<Video>>
}
