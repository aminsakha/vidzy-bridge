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

    override suspend fun saveLastSeenVideo(video: Video) {
        videoDataSource.saveLastSeenVideo(video)
    }

    override suspend fun getLastSeenVideo(): Video? {
        return videoDataSource.getLastSeenVideo()
    }

    override suspend fun getVideoHash(videoId: Long): Result<String> {
        return videoDataSource.getVideoHash(videoId)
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

    override suspend fun getFavourites(pageNum: Int, pageSize: Int): Result<List<Video>> {
        return videoDataSource.getFavouriteVideos(pageNum, pageSize)
    }

    override suspend fun addToFavourites(entityId: Long, postId: Long): Result<Unit> {
        return videoDataSource.addToFavourites(entityId, postId)
    }

    override suspend fun removeFromFavourites(entityId: Long, postId: Long): Result<Unit> {
        return videoDataSource.removeFromFavourites(entityId, postId)
    }
}