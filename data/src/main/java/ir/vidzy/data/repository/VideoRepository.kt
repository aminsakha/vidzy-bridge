package ir.vidzy.data.repository

import ir.vidzy.data.source.VideoDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.*
import ir.vidzy.domain.repository.IVideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class VideoRepository @Inject constructor(private val videoDataSource: VideoDataSource) :
    IVideoRepository {

    override fun getToken(): String? {
        return videoDataSource.getToken()
    }

    override suspend fun refreshToken(): Result<String> {
        return videoDataSource.refreshToken()
    }

    override fun getDefaultQuality(): String = videoDataSource.getDefaultQuality()


    override suspend fun getVideo(videoId: Long): Result<Video> {
        return videoDataSource.getVideo(videoId)
    }

    override suspend fun getNextVideo(videoId: Long): Result<Video> {
        return videoDataSource.getNextVideo(videoId)
    }

    override suspend fun createPlayEvent(entityId: Long, postId: Long) {
        videoDataSource.createPlayedEvent(entityId, postId)
    }

    override suspend fun publishMiddleViewEvent(entityId: Long) {
        videoDataSource.publishMiddleViewEvent(entityId)
    }


    override suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> {
        return videoDataSource.getRelatedVideos(videoId, page)
    }

    override suspend fun getHomePageVideos(page: Int): Result<List<VideoGroup>> =
        videoDataSource.getHomePageVideos(page)

    override suspend fun searchForVideo(page: Int, videoName: String): Result<List<Video>> {
        return videoDataSource.searchForVideo(page, videoName)
    }

    override suspend fun searchFilm(page: Int, videoName: String): Result<List<Video>> {
        return videoDataSource.searchFilm(page, videoName)
    }

    override suspend fun getFreeVideos(page: Int, pageSize: Int): Result<List<Video>> {
        return videoDataSource.getFreeVideos(page, pageSize)
    }

    override suspend fun getHomeData(page: Int): Result<List<HomeGroup>> =
        videoDataSource.getHomePageData(page)

    override fun getAllowedEpisodeNumber(): String? {
        return videoDataSource.getAllowedEpisodeNumber()
    }


    override suspend fun changeVideoForStream(
        videoId: Long,
        produceLink: String
    ): Result<Stream> {
        return videoDataSource.changeVideoForStream(produceLink, videoId)
    }

    override suspend fun getVideoStreamState(videoHash: String): Result<StreamState> {
        return videoDataSource.getVideoStreamState(videoHash)
    }

    override suspend fun downloadRequest(
        entityId: Long,
        marketType: String
    ): Result<Boolean> {
        return videoDataSource.downloadRequest(entityId, marketType)
    }

    override suspend fun publishDownloadEvent(entityId: Long) {
        videoDataSource.publishDownloadEvent(entityId)
    }

    override suspend fun getFilmsBanners(): Result<List<FilmBanner>> {
        return videoDataSource.getFilmsBanners()
    }

    override suspend fun getAllFilms(
        filmName: String,
        page: Int,
        pageSize: Int
    ): Result<List<Video>> {
        return videoDataSource.getAllFilms(filmName, page, pageSize)
    }

    override fun getAllowedWatchTimeFilm(): String? {
        return videoDataSource.getAllowedWatchTimeFilm()
    }

    override fun getFilmWatchTimeInterval(): Long {
        return videoDataSource.getFilmWatchTimeInterval()
    }

    override suspend fun registerVideoForStream(
        videoId: Long,
        flavor: String
    ): Result<Stream> {
        return videoDataSource.registerVideoForStream(videoId, flavor)
    }


    override suspend fun saveWatchTime(
        entityId: Long,
        watchTime: Long,
        marketType: String
    ): Result<Boolean> {
        return videoDataSource.saveWatchTime(entityId, watchTime, marketType)
    }


    override suspend fun getUserActivityInfo(entityId: Long): Result<ActivityInfo> {
        return videoDataSource.getUserActivityInfo(entityId)
    }

    override suspend fun dislikeProduct(postId: Long, entityId: Long): Result<ActivityInfo> {
        return videoDataSource.dislikeProduct(postId, entityId)
    }

    override suspend fun likeProduct(postId: Long, entityId: Long): Result<ActivityInfo> {
        return videoDataSource.likeProduct(postId, entityId)
    }

    override suspend fun removeLikeProduct(postId: Long, entityId: Long): Result<ActivityInfo> {
        return videoDataSource.removeLikeProduct(postId, entityId)
    }

    override suspend fun removeDislikeProduct(postId: Long, entityId: Long): Result<ActivityInfo> {
        return videoDataSource.removeDislikeProduct(postId, entityId)
    }


}

