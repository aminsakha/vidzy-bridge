package ir.vidzy.data.repository

import androidx.paging.PagingData
import ir.vidzy.data.source.VideoDataSource
import ir.vidzy.domain.base.Result
import ir.vidzy.domain.model.ActivityInfo
import ir.vidzy.domain.model.FilmBanner
import ir.vidzy.domain.model.HomeGroup
import ir.vidzy.domain.model.Stream
import ir.vidzy.domain.model.Video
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


    override suspend fun getVideo(videoId: Long): Result<Video> {
        return videoDataSource.getVideo(videoId)
    }

    override suspend fun getNextVideo(videoId: Long): Result<Video> {
        return videoDataSource.getNextVideo(videoId)
    }

    override suspend fun createPlayEvent(entityId: Long, postId: Long) {
        videoDataSource.createPlayedEvent(entityId, postId)
    }


    override suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> {
        return videoDataSource.getRelatedVideos(videoId, page)
    }

    override fun getRelatedVideosPaging(videoId: Long, pageSize: Int): Flow<PagingData<Video>> =
        videoDataSource.getRelatedVideosPaging(videoId, pageSize).flow

    override suspend fun searchForVideo(page: Int, videoName: String): Result<List<Video>> {
        return videoDataSource.searchForVideo(page, videoName)
    }

    override fun searchForVideoPaging(pageSize: Int, name: String): Flow<PagingData<Video>> =
        videoDataSource.searchForVideoPaging(pageSize, name).flow

    override suspend fun searchFilm(page: Int, videoName: String): Result<List<Video>> {
        return videoDataSource.searchFilm(page, videoName)
    }

    override suspend fun getHomeData(page: Int): Result<List<HomeGroup>> =
        videoDataSource.getHomePageData(page)

    override fun getAllowedEpisodeNumber(): String? {
        return videoDataSource.getAllowedEpisodeNumber()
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

    override fun getAllFilmsPaging(pageSize: Int): Flow<PagingData<Video>> =
        videoDataSource.getAllFilmsPaging(pageSize).flow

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

    override suspend fun userCanWatch(entityId: Long, flavor: String): Result<Boolean> {
        return videoDataSource.userCanWatch(entityId,flavor)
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

    override suspend fun dislikeProduct(
        postId: Long
    ): Result<Unit> {
        return videoDataSource.dislikeProduct(postId)
    }

    override suspend fun likeProduct(
        postId: Long
    ): Result<Unit> {
        return videoDataSource.likeProduct(postId)
    }

    override suspend fun removeLikeProduct(
        postId: Long
    ): Result<Unit> {
        return videoDataSource.removeLikeProduct(postId)
    }

    override suspend fun removeDislikeProduct(
        postId: Long
    ): Result<Unit> {
        return videoDataSource.removeDislikeProduct(postId)
    }

    override suspend fun getVideoListByTag(
        tags: List<String>,
        page: Int,
        pageSize: Int
    ): Result<List<Video>> {
        return videoDataSource.getVideoListByTag(tags, page, pageSize)
    }

    override fun getVideoListByTagPaging(
        tags: List<String>,
        pageSize: Int
    ): Flow<PagingData<Video>> =
        videoDataSource.getVideoListByTagPaging(tags, pageSize).flow


}
