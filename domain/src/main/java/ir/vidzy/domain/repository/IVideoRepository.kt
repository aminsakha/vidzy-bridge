package ir.vidzy.domain.repository

import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video

interface IVideoRepository {

    suspend fun saveLastSeenVideo(video: Video)

    suspend fun getLastSeenVideo(): Video?

    suspend fun getRelatedVideos(videoId: Long): Result<List<Video>>
}