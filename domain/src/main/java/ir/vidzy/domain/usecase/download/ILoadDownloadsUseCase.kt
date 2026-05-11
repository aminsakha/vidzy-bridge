package ir.vidzy.domain.usecase.download

import ir.vidzy.domain.model.Video

interface ILoadDownloadsUseCase {
    suspend operator fun invoke(): List<Video>
}
