package ir.vidzy.data.repository

import ir.vidzy.data.source.VideoDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class VideoRepository @Inject constructor(private val videoDataSource: VideoDataSource) : IVideoRepository {
    override suspend fun saveLastSeenVideo(video: Video) {
        videoDataSource.saveLastSeenVideo(video)
    }

    override suspend fun getLastSeenVideo(): Video? {
        return videoDataSource.getLastSeenVideo()
    }

    override suspend fun getRelatedVideos(videoId: Long): Result<List<Video>> {
        return videoDataSource.getRelatedVideos(videoId)
    }

    override suspend fun getMainPageQueryVideos(): Result<List<VideoGroup>> {
        return videoDataSource.getMainPageQueryVideos()
    }

    override suspend fun getMainPageTagsVideos(): Result<List<VideoGroup>> {
        return videoDataSource.getMainPageTagsVideos()
    }
}