package ir.vidzy.data.repository

import ir.vidzy.data.source.VideoDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.Video
import ir.vidzy.domain.model.VideoGroup
import ir.vidzy.domain.repository.IVideoRepository
import javax.inject.Inject

class VideoRepository @Inject constructor(private val videoDataSource: VideoDataSource) : IVideoRepository {

    override fun getToken(): String? {
        return videoDataSource.getToken()
    }

    override suspend fun refreshToken(): Result<String> {
        return videoDataSource.refreshToken()
    }

    override fun getDefaultQuality(): String = videoDataSource.getDefaultQuality()

    override suspend fun saveLastSeenVideo(video: Video) {
        videoDataSource.saveLastSeenVideo(video)
    }

    override suspend fun getLastSeenVideo(): Video? {
        return videoDataSource.getLastSeenVideo()
    }

    override suspend fun getVideo(videoId: Long): Result<Video> {
        return videoDataSource.getVideo(videoId)
    }

    override suspend fun createPlayEvent(entityId: Long, postId: Long) {
        videoDataSource.createPlayedEvent(entityId, postId)
    }

    override suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> {
        return videoDataSource.getRelatedVideos(videoId, page)
    }

    override suspend fun getMainPageQueryVideos(refresh: Boolean): Result<List<VideoGroup>> {
        return videoDataSource.getMainPageQueryVideos(refresh)
    }

    override suspend fun getMainPageTagsVideos(refresh: Boolean): Result<List<VideoGroup>> {
        return videoDataSource.getMainPageTagsVideos(refresh)
    }

    override suspend fun searchForVideo(page: Int, videoName: String): Result<List<Video>> {
        return videoDataSource.searchForVideo(page, videoName)
    }

}