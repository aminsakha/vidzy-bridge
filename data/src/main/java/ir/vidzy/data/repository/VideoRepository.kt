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

    override suspend fun getRelatedVideos(videoId: Long, page: Int): Result<List<Video>> {
        return videoDataSource.getRelatedVideos(videoId, page)
    }

    override suspend fun getHomePageVideos(page: Int): Result<List<VideoGroup>> =
        videoDataSource.getHomePageVideos(page)

    override suspend fun searchForVideo(page: Int, videoName: String): Result<List<Video>> {
        return videoDataSource.searchForVideo(page, videoName)
    }

    override suspend fun getFreeVideos(page: Int, pageSize: Int): Result<List<Video>> {
        return videoDataSource.getFreeVideos(page, pageSize)
    }

    override suspend fun getHomeData(page: Int): Result<List<HomeGroup>> =
        videoDataSource.getHomePageData(page)

    override suspend fun saveVideo(video: Video): Boolean {
        return videoDataSource.saveVideo(video)
    }

    override suspend fun getAllCachedVideo(): Result<List<Video>> {
        return videoDataSource.getAllCachedVideo()
    }

    override fun getAllDownloadVideo(): Flow<List<Video>> {
        return videoDataSource.getAllDownloadVideo()
    }

    override suspend fun removeVideo(video: Video): Boolean {
        return videoDataSource.removeVideo(video)
    }

    override suspend fun downloadRequest(
        entityId: Long,
        videoQuality: Int
    ): Result<DownloadStream> {
        return videoDataSource.downloadRequest(entityId, videoQuality)
    }

    override suspend fun registerVideoForStream(
        videoId: Long,
        flavor: String,
        streamType: StreamType
    ): Result<Stream> {
        return videoDataSource.registerVideoForStream(videoId, flavor, streamType)
        override fun updateDownloadVideoAsDownloaded(video: Video): Boolean {
            return videoDataSource.updateDownloadVideoAsDownloaded(video)
        }

        override fun isExistNotCompletedVideo(): Boolean? {
            return videoDataSource.isExistNotCompletedVideo()
        }

        override suspend fun registerVideoForStream(videoId: Long): Result<Stream> {
            return videoDataSource.registerVideoForStream(videoId)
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

        override suspend fun getFilmsBanners(): Result<List<FilmBanner>> {
            return videoDataSource.getFilmsBanners()
            override suspend fun isVideoExist(entityId: Long): Boolean {
                return videoDataSource.isVideoExist(entityId)
            }

            override fun getRootDirPath(): String? {
                return videoDataSource.getRootDirPath()
            }

            override fun getNextDownloadingVideo(): Video? {
                return videoDataSource.getNextDownloadingVideo()
            }

            override fun updateAsPausedVideo(video: Video): Boolean {
                return videoDataSource.updateAsPausedVideo(video)
            }

            override suspend fun getAllFilms(
                filmName: String,
                page: Int,
                pageSize: Int
            ): Result<List<Video>> {
                return videoDataSource.getAllFilms(filmName, page, pageSize)
            }

            override fun updateAsErrorVideo(video: Video): Boolean {
                return videoDataSource.updateAsErrorVideo(video)
            }

            override fun updateAsIsDownloadingVideo(video: Video): Boolean {
                return videoDataSource.updateAsIsDownloadingVideo(video)
            }

            override fun updateVideoDownloadedBytes(entityId: Long, downloadedBytes: Int): Boolean {
                return videoDataSource.updateVideoDownloadedBytes(entityId, downloadedBytes)
            }


        }